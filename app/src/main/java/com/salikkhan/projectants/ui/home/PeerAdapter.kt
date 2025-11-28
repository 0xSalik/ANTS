package com.salikkhan.projectants.ui.home

import android.net.wifi.p2p.WifiP2pDevice
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.salikkhan.projectants.databinding.ItemPeerBinding

class PeerAdapter(private val onItemClick: (WifiP2pDevice) -> Unit) :
    ListAdapter<WifiP2pDevice, PeerAdapter.PeerViewHolder>(PeerDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PeerViewHolder {
        val binding = ItemPeerBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PeerViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PeerViewHolder, position: Int) {
        val item = getItem(position)
        holder.bind(item)
        holder.itemView.setOnClickListener { onItemClick(item) }
    }

    class PeerViewHolder(private val binding: ItemPeerBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(device: WifiP2pDevice) {
            binding.peerName.text = device.deviceName
            binding.peerStatus.text = getStatusText(device.status)
        }

        private fun getStatusText(status: Int): String {
            return when (status) {
                WifiP2pDevice.AVAILABLE -> "Available"
                WifiP2pDevice.INVITED -> "Invited"
                WifiP2pDevice.CONNECTED -> "Connected"
                WifiP2pDevice.FAILED -> "Failed"
                WifiP2pDevice.UNAVAILABLE -> "Unavailable"
                else -> "Unknown"
            }
        }
    }

    private class PeerDiffCallback : DiffUtil.ItemCallback<WifiP2pDevice>() {
        override fun areItemsTheSame(oldItem: WifiP2pDevice, newItem: WifiP2pDevice):
                Boolean = oldItem.deviceAddress == newItem.deviceAddress

        override fun areContentsTheSame(oldItem: WifiP2pDevice, newItem: WifiP2pDevice):
                Boolean = oldItem == newItem
    }
}
