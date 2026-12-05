package com.trozovka.gpsserver.core.entitlement

import androidx.compose.runtime.Composable

/**
 * What this build/session is allowed to do. The free tier's implementation lives here and
 * is used by the direct-download build (:app). The Google Play build (:play) installs its own
 * implementation into [EntitlementHost], which asks Google Play whether the Pro unlock is owned.
 */
interface EntitlementManager {
    val tierName: String

    /** Null means unlimited runtime. */
    suspend fun maxRuntimeMillis(): Long?

    /**
     * Tier-specific content appended to the shared Settings screen, e.g. the Pro unlock
     * section of the Google Play build. Default is empty so :core's Settings screen needs no
     * per-tier forking.
     */
    @Composable
    fun SettingsExtras() {}

    /**
     * Shown when a capped session hits its runtime limit. The Google Play build overrides this
     * to point at the Pro unlock in its own Settings screen.
     */
    val capExpiredMessage: String
        get() = "Free sessions last 2 hours. Press Start to run another one, or get the Pro unlock on Google Play for no time limit."
}

class FreeEntitlementManager : EntitlementManager {
    override val tierName = "Free"

    override suspend fun maxRuntimeMillis(): Long = FREE_RUNTIME_CAP_MILLIS

    companion object {
        const val FREE_RUNTIME_CAP_MILLIS = 2L * 60 * 60 * 1000
    }
}
