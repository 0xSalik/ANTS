package com.salikkhan.projectants.ui.home

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.salikkhan.projectants.databinding.FragmentHomeBinding
import com.salikkhan.projectants.network.P2PManager
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import android.net.wifi.p2p.WifiP2pDevice

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var peerAdapter: PeerAdapter
    private val discoveryTimeoutHandler = Handler(Looper.getMainLooper())
    private var isDiscoveryActive = false

    private val requestPermissions = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
        if (permissions.getOrDefault(Manifest.permission.ACCESS_FINE_LOCATION, false) ||
            (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && permissions.getOrDefault(Manifest.permission.NEARBY_WIFI_DEVICES, false))) {
            startDiscovery()
        } else {
            Toast.makeText(requireContext(), "Permissions are required for P2P discovery.", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        observeConnectionStatus()
        observePeersAndThisDevice()
        observeGroupInfo()

        binding.connectButton.setOnClickListener {
            if (P2PManager.connectionStatus.value) {
                P2PManager.disconnect()
            } else {
                checkPermissionsAndDiscover()
            }
        }

        binding.searchAgainButton.setOnClickListener {
            checkPermissionsAndDiscover()
        }

        binding.credentialsButton.setOnClickListener {
            showCredentialsDialog()
        }
    }

    private fun setupRecyclerView() {
        peerAdapter = PeerAdapter { device ->
            if (device.deviceAddress != P2PManager.thisDevice.value?.deviceAddress) {
                P2PManager.connect(device,
                    onSuccess = { Toast.makeText(context, "Connecting to ${device.deviceName}", Toast.LENGTH_SHORT).show() },
                    onFailure = { reason -> Toast.makeText(context, "Connection failed: $reason", Toast.LENGTH_SHORT).show() }
                )
            }
        }
        binding.peersRecyclerView.apply {
            layoutManager = GridLayoutManager(context, 3)
            adapter = peerAdapter
        }
    }

    private fun observeConnectionStatus() {
        viewLifecycleOwner.lifecycleScope.launch {
            P2PManager.connectionStatus.collect { isConnected ->
                if (isConnected) {
                    binding.statusText.text = "Status: Connected"
                    binding.connectButton.text = "Disconnect"
                    binding.timeoutLayout.visibility = View.GONE
                    isDiscoveryActive = false
                    discoveryTimeoutHandler.removeCallbacksAndMessages(null)
                } else {
                    binding.statusText.text = "Status: Disconnected"
                    binding.connectButton.text = "Connect"
                }
            }
        }
    }

    private fun observePeersAndThisDevice() {
        viewLifecycleOwner.lifecycleScope.launch {
            combine(P2PManager.peers, P2PManager.thisDevice) { peers, thisDevice ->
                val combinedList = mutableListOf<WifiP2pDevice>()
                thisDevice?.let { combinedList.add(it) }
                peers.forEach { peer ->
                    if (peer.deviceAddress != thisDevice?.deviceAddress) {
                        combinedList.add(peer)
                    }
                }
                combinedList
            }.collect { deviceList ->
                peerAdapter.submitList(deviceList)
                if (deviceList.size > 1) {
                    binding.peersRecyclerView.visibility = View.VISIBLE
                    binding.timeoutLayout.visibility = View.GONE
                    discoveryTimeoutHandler.removeCallbacksAndMessages(null)
                }
            }
        }
    }

    private fun observeGroupInfo() {
        viewLifecycleOwner.lifecycleScope.launch {
            P2PManager.groupInfo.collect { groupInfo ->
                binding.credentialsButton.visibility = if (groupInfo?.isGroupOwner == true) {
                    View.VISIBLE
                } else {
                    View.GONE
                }
            }
        }
    }

    private fun showCredentialsDialog() {
        P2PManager.groupInfo.value?.let { info ->
            AlertDialog.Builder(requireContext())
                .setTitle("Supernode Credentials")
                .setMessage("Connect your Supernode laptop to this Wi-Fi Direct network:\n\nSSID (Network Name):\n${info.ssid}\n\nPassword:\n${info.passphrase}")
                .setPositiveButton("OK", null)
                .show()
        } ?: Toast.makeText(requireContext(), "Credentials are not available.", Toast.LENGTH_SHORT).show()
    }

    private fun checkPermissionsAndDiscover() {
        val permissionsToRequest = mutableListOf<String>().apply {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                add(Manifest.permission.ACCESS_FINE_LOCATION)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.NEARBY_WIFI_DEVICES) != PackageManager.PERMISSION_GRANTED) {
                add(Manifest.permission.NEARBY_WIFI_DEVICES)
            }
        }

        if (permissionsToRequest.isNotEmpty()) {
            requestPermissions.launch(permissionsToRequest.toTypedArray())
        } else {
            startDiscovery()
        }
    }

    private fun startDiscovery() {
        isDiscoveryActive = true
        binding.peersRecyclerView.visibility = View.VISIBLE
        binding.timeoutLayout.visibility = View.GONE
        P2PManager.thisDevice.value?.let { peerAdapter.submitList(listOf(it)) }

        P2PManager.startDiscovery(
            onSuccess = {
                binding.statusText.text = "Status: Discovering..."
                Toast.makeText(context, "Peer discovery started.", Toast.LENGTH_SHORT).show()
                discoveryTimeoutHandler.postDelayed({
                    if (isDiscoveryActive && peerAdapter.itemCount <= 1) {
                        isDiscoveryActive = false
                        binding.statusText.text = "Status: Disconnected"
                        binding.peersRecyclerView.visibility = View.GONE
                        binding.timeoutLayout.visibility = View.VISIBLE
                    }
                }, 15000)
            },
            onFailure = { reason ->
                isDiscoveryActive = false
                binding.statusText.text = "Status: Error"
                Toast.makeText(context, "Discovery failed: $reason", Toast.LENGTH_SHORT).show()
            }
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
        discoveryTimeoutHandler.removeCallbacksAndMessages(null)
    }
}
