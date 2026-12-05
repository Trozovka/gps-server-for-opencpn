package com.trozovka.gpsserver.play

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProStatusTest {
    @Test fun nothingBoughtIsFree() = assertFalse(ProStatus.update(false, owned = false, online = true))
    @Test fun boughtIsPro() = assertTrue(ProStatus.update(false, owned = true, online = true))
    @Test fun proSurvivesAnEmptyOfflineAnswer() = assertTrue(ProStatus.update(true, owned = false, online = false))
    @Test fun unreachablePlayChangesNothing() {
        assertTrue(ProStatus.update(true, owned = null, online = true))
        assertFalse(ProStatus.update(false, owned = null, online = true))
    }
    @Test fun refundEndsProOnline() = assertFalse(ProStatus.update(true, owned = false, online = true))
}
