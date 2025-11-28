package com.salikkhan.projectants.network

import android.annotation.SuppressLint
import android.content.Context
import android.content.IntentFilter
import android.net.wifi.p2p.WifiP2pConfig
import android.net.wifi.p2p.WifiP2pDevice
import android.net.wifi.p2p.WifiP2pGroup
import android.net.wifi.p2p.WifiP2pInfo
import android.net.wifi.p2p.WifiP2pManager
import android.os.Looper
import android.util.Log
import com.salikkhan.projectants.model.GroupInfo
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.BufferedReader
import java.io.IOException
import java.io.InputStreamReader
import java.io.PrintWriter
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket

@SuppressLint("MissingPermission")
object P2PManager : WifiP2pManager.ConnectionInfoListener, WifiP2pManager.GroupInfoListener {

    private const val TAG = "P2PManager"
    private const val PORT = 8888

    private lateinit var wifiP2pManager: WifiP2pManager
    private lateinit var channel: WifiP2pManager.Channel
    private var receiver: WifiDirectBroadcastReceiver? = null
    private var socketHandler: SocketHandler? = null

    private val _peers = MutableStateFlow<List<WifiP2pDevice>>(emptyList())
    val peers: StateFlow<List<WifiP2pDevice>> get() = _peers

    private val _thisDevice = MutableStateFlow<WifiP2pDevice?>(null)
    val thisDevice: StateFlow<WifiP2pDevice?> get() = _thisDevice

    private val _connectionStatus = MutableStateFlow(false)
    val connectionStatus: StateFlow<Boolean> get() = _connectionStatus

    private val _groupInfo = MutableStateFlow<GroupInfo?>(null)
    val groupInfo: StateFlow<GroupInfo?> get() = _groupInfo

    private val _receivedData = MutableStateFlow<String?>(null)
    val receivedData: StateFlow<String?> get() = _receivedData

    private val peerListListener = WifiP2pManager.PeerListListener { peerList ->
        _peers.value = peerList.deviceList.toList()
    }

    fun initialize(context: Context) {
        wifiP2pManager = context.getSystemService(Context.WIFI_P2P_SERVICE) as WifiP2pManager
        channel = wifiP2pManager.initialize(context, Looper.getMainLooper(), null)
        receiver = WifiDirectBroadcastReceiver(wifiP2pManager, channel, this, peerListListener)

        val intentFilter = IntentFilter().apply {
            addAction(WifiP2pManager.WIFI_P2P_STATE_CHANGED_ACTION)
            addAction(WifiP2pManager.WIFI_P2P_PEERS_CHANGED_ACTION)
            addAction(WifiP2pManager.WIFI_P2P_CONNECTION_CHANGED_ACTION)
            addAction(WifiP2pManager.WIFI_P2P_THIS_DEVICE_CHANGED_ACTION)
        }
        context.registerReceiver(receiver, intentFilter)
    }

    fun unregister(context: Context) {
        context.unregisterReceiver(receiver)
    }

    fun updateThisDevice(device: WifiP2pDevice?) {
        _thisDevice.value = device
    }

    fun startDiscovery(onSuccess: () -> Unit, onFailure: (Int) -> Unit) {
        wifiP2pManager.discoverPeers(channel, object : WifiP2pManager.ActionListener {
            override fun onSuccess() = onSuccess()
            override fun onFailure(reason: Int) = onFailure(reason)
        })
    }

    fun connect(device: WifiP2pDevice, onSuccess: () -> Unit, onFailure: (Int) -> Unit) {
        val config = WifiP2pConfig().apply { deviceAddress = device.deviceAddress }
        wifiP2pManager.connect(channel, config, object : WifiP2pManager.ActionListener {
            override fun onSuccess() = onSuccess()
            override fun onFailure(reason: Int) = onFailure(reason)
        })
    }

    override fun onConnectionInfoAvailable(info: WifiP2pInfo) {
        if (!info.groupFormed) return

        _connectionStatus.value = true

        // CRITICAL FIX: Only create a new handler if one doesn't exist or our role has changed.
        if (socketHandler == null) {
            socketHandler = if (info.isGroupOwner) {
                Log.d(TAG, "This device is Group Owner. Starting server...")
                wifiP2pManager.requestGroupInfo(channel, this)
                ServerHandler().apply { start() }
            } else {
                Log.d(TAG, "This device is a Client. Connecting...")
                _groupInfo.value = null
                ClientHandler(info.groupOwnerAddress).apply { start() }
            }
        }
    }

    override fun onGroupInfoAvailable(group: WifiP2pGroup?) {
        group?.let {
            _groupInfo.value = GroupInfo(it.networkName, it.passphrase, it.isGroupOwner)
        }
    }

    fun sendData(data: String) {
        socketHandler?.write(data)
    }

    fun disconnect() {
        socketHandler?.disconnect()
        socketHandler = null
        _groupInfo.value = null
        _connectionStatus.value = false // Explicitly set disconnected status
        // Let the broadcast receiver handle removing the group
    }
    
    // Called from BroadcastReceiver when connection is truly lost
    fun handleDisconnection() {
        wifiP2pManager.removeGroup(channel, object : WifiP2pManager.ActionListener {
            override fun onSuccess() { Log.d(TAG, "Group removed successfully.") }
            override fun onFailure(reason: Int) { Log.d(TAG, "Group removal failed: $reason") }
        })
    }

    private fun onDataReceived(data: String) {
        Log.d(TAG, "Data received: $data")
        _receivedData.value = data
    }

    // --- Socket Handler Implementations ---
    interface SocketHandler {
        fun start()
        fun write(data: String)
        fun disconnect()
    }

    class ServerHandler : SocketHandler {
        private val coroutineScope = CoroutineScope(Dispatchers.IO)
        private var serverSocket: ServerSocket? = null
        private val clientWriters = mutableListOf<PrintWriter>()

        override fun start() {
            coroutineScope.launch {
                try {
                    serverSocket = ServerSocket(PORT)
                    while (isActive) {
                        val client = serverSocket!!.accept()
                        Log.d(TAG, "Client connected: ${client.inetAddress}")
                        val writer = PrintWriter(client.getOutputStream(), true)
                        synchronized(clientWriters) { clientWriters.add(writer) }
                        launchClientReader(client, writer)
                    }
                } catch (e: IOException) {
                    Log.e(TAG, "Server error", e)
                    disconnect()
                }
            }
        }

        private fun launchClientReader(client: Socket, writer: PrintWriter) {
            coroutineScope.launch {
                try {
                    val reader = BufferedReader(InputStreamReader(client.getInputStream()))
                    reader.forEachLine { line ->
                        onDataReceived(line) // Show on this device's UI
                        broadcast(line, writer) // Forward to other clients
                    }
                } catch (e: IOException) {
                    Log.w(TAG, "Client read error: ${e.message}")
                } finally {
                    synchronized(clientWriters) { clientWriters.remove(writer) }
                    try { client.close() } catch (e: IOException) {}
                }
            }
        }

        override fun write(data: String) {
            onDataReceived(data) // Show on host's own UI
            broadcast(data, null) // Send to all clients
        }

        private fun broadcast(data: String, originator: PrintWriter?) {
            coroutineScope.launch {
                synchronized(clientWriters) {
                    clientWriters.forEach { writer ->
                        if (writer != originator) {
                            writer.println(data)
                        }
                    }
                }
            }
        }

        override fun disconnect() {
            try {
                coroutineScope.launch {
                    synchronized(clientWriters) {
                        clientWriters.forEach { it.close() }
                        clientWriters.clear()
                    }
                    serverSocket?.close()
                    serverSocket = null
                }.cancel()
            } catch (e: Exception) {
                Log.e(TAG, "Failed to close server socket", e)
            }
        }
    }

    class ClientHandler(private val hostAddress: InetAddress) : SocketHandler {
        private val coroutineScope = CoroutineScope(Dispatchers.IO)
        private var clientSocket: Socket? = null
        private var writer: PrintWriter? = null

        override fun start() {
            coroutineScope.launch {
                try {
                    clientSocket = Socket()
                    clientSocket?.connect(java.net.InetSocketAddress(hostAddress, PORT), 5000)
                    writer = PrintWriter(clientSocket!!.getOutputStream(), true)
                    Log.d(TAG, "Connected to server.")
                    val reader = BufferedReader(InputStreamReader(clientSocket!!.getInputStream()))
                    reader.forEachLine { line -> onDataReceived(line) }
                } catch (e: IOException) {
                    Log.e(TAG, "Client error", e)
                    disconnect()
                }
            }
        }

        override fun write(data: String) {
            coroutineScope.launch {
                writer?.println(data)
            }
        }

        override fun disconnect() {
            try {
                clientSocket?.close()
            } catch (e: IOException) {
                Log.e(TAG, "Failed to close client socket", e)
            }
        }
    }
}
