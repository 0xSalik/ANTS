package com.salikkhan.projectants

import android.app.Application
import com.salikkhan.projectants.network.P2PManager

class ProjectANTSApp : Application() {
    override fun onCreate() {
        super.onCreate()
        P2PManager.initialize(this)
    }
}