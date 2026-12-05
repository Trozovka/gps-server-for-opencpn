package com.trozovka.gpsserver.core.entitlement

/**
 * Service-locator set by each app module's Application class at startup, so :core's UI
 * and service never link against Google Play Billing or know which tier they're running under.
 */
object EntitlementHost {
    private var manager: EntitlementManager = FreeEntitlementManager()

    fun install(entitlementManager: EntitlementManager) {
        manager = entitlementManager
    }

    fun current(): EntitlementManager = manager
}
