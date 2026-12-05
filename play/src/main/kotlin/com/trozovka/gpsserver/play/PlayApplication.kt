package com.trozovka.gpsserver.play

import android.app.Application
import com.trozovka.gpsserver.core.entitlement.EntitlementHost

class PlayApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        EntitlementHost.install(PlayEntitlementManager(this))
    }
}
