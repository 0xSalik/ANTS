package com.salikkhan.projectants.model

import android.net.wifi.p2p.WifiP2pDevice

data class Device(
    val device: WifiP2pDevice,
    val isSelf: Boolean = false
)
