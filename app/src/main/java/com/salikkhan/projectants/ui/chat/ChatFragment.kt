package com.salikkhan.projectants.ui.chat

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.salikkhan.projectants.databinding.FragmentChatBinding
import com.salikkhan.projectants.logic.AntsProtocol
import com.salikkhan.projectants.network.P2PManager
import kotlinx.coroutines.launch

class ChatFragment : Fragment() {

    private var _binding: FragmentChatBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentChatBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.sendButton.setOnClickListener {
            val message = binding.messageEditText.text.toString()
            if (message.isNotEmpty()) {
                sendMessage(message)
            }
        }

        observeIncomingData()
    }

    private fun sendMessage(message: String, pheromoneOverride: Int? = null) {
        val prefs = requireActivity().getSharedPreferences("AntsPrefs", Context.MODE_PRIVATE)
        val initialPheromone = pheromoneOverride ?: (prefs.getInt("hopDistance", 4) + 1)

        val hexVector = AntsProtocol.compressToVector(message)
        val packet = "$hexVector;$initialPheromone" // Packet format: <hex_vector>;<pheromone_level>

        log("Sent: $packet")
        P2PManager.sendData(packet)

        if(pheromoneOverride == null) {
            binding.messageEditText.text.clear()
        }
    }

    private fun observeIncomingData() {
        viewLifecycleOwner.lifecycleScope.launch {
            P2PManager.receivedData.collect { data ->
                if (data != null) {
                    log("Received: $data")
                    handleIncomingPacket(data)
                }
            }
        }
    }

    private fun handleIncomingPacket(packet: String) {
        val parts = packet.split(';')
        if (parts.size != 2) return // Invalid packet

        val receivedVector = parts[0]
        val packetPheromone = parts[1].toIntOrNull() ?: 0

        // Simulate forwarding logic
        val prefs = requireActivity().getSharedPreferences("AntsPrefs", Context.MODE_PRIVATE)
        val myPheromoneDecay = prefs.getFloat("decayRate", 0.5f)
        val myPheromoneThreshold = ((prefs.getInt("hopDistance", 4) + 1) * myPheromoneDecay).toInt()

        if (AntsProtocol.shouldForwardPacket(packetPheromone, myPheromoneThreshold)) {
            val nextPheromone = packetPheromone - 1
            if (nextPheromone > 0) {
                log("Forwarding packet with pheromone: $nextPheromone")
                // In a real multi-peer scenario, you would re-broadcast this.
                // Here, we simulate by sending it back to the connected peer for demonstration.
                sendMessage(receivedVector, nextPheromone)
            }
        }
    }

    private fun log(message: String) {
        val currentLog = binding.hexLogTextView.text.toString()
        binding.hexLogTextView.text = "$currentLog\n$message"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}