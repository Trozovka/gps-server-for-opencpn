package com.trozovka.gpsserver.play

object ProStatus {
    /**
     * Pro is remembered on the phone so it works offline at sea. [owned] is null when Google Play
     * could not be asked. "Not owned" only counts while online, for example after a refund.
     */
    fun update(remembered: Boolean, owned: Boolean?, online: Boolean): Boolean = when {
        owned == null -> remembered
        owned -> true
        online -> false
        else -> remembered
    }
}
