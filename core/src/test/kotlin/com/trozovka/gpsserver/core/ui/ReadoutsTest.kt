package com.trozovka.gpsserver.core.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class ReadoutsTest {
    @Test
    fun sameFormatAsPocketVdr() {
        assertEquals("14°-19.42' N", Readouts.latitude(14 + 19.42 / 60))
        assertEquals("120°-57.03' E", Readouts.longitude(120 + 57.03 / 60))
        assertEquals("00°-00.00' N", Readouts.latitude(0.0))
        assertEquals("00°-00.00' N", Readouts.latitude(-0.0))
        assertEquals("000°-00.00' E", Readouts.longitude(0.0))
    }

    @Test
    fun southAndWest() {
        assertEquals("33°-51.36' S", Readouts.latitude(-(33 + 51.36 / 60)))
        assertEquals("074°-00.36' W", Readouts.longitude(-(74 + 0.36 / 60)))
        assertEquals("180°-00.00' W", Readouts.longitude(-180.0))
    }

    @Test
    fun minutesNeverShowSixty() {
        assertEquals("15°-00.00' N", Readouts.latitude(14 + 59.995 / 60))
        assertEquals("121°-00.00' W", Readouts.longitude(-(120 + 59.999 / 60)))
        assertEquals("14°-59.99' N", Readouts.latitude(14 + 59.994 / 60))
    }

    @Test
    fun alwaysADecimalPointWhateverThePhoneLanguage() {
        val saved = java.util.Locale.getDefault()
        try {
            for (locale in listOf(java.util.Locale.GERMANY, java.util.Locale.forLanguageTag("ar-EG"), java.util.Locale.forLanguageTag("fa-IR"))) {
                java.util.Locale.setDefault(locale)
                assertEquals("14°-19.42' N", Readouts.latitude(14 + 19.42 / 60))
                assertEquals("120°-57.03' E", Readouts.longitude(120 + 57.03 / 60))
                assertEquals("007°", Readouts.heading(7f))
                assertEquals("1:00:00", Readouts.timeLeft(true, 0L, 3_600_000L, 0L))
            }
        } finally {
            java.util.Locale.setDefault(saved)
        }
    }

    @Test
    fun headingInThreeFigures() {
        assertEquals("--", Readouts.heading(null))
        assertEquals("007°", Readouts.heading(7.4f))
        assertEquals("000°", Readouts.heading(359.6f))
        assertEquals("270°", Readouts.heading(270f))
    }

    @Test
    fun timeLeftCountsFromTheFirstPosition() {
        val twoHours = 2L * 60 * 60 * 1000
        assertEquals("--", Readouts.timeLeft(false, null, twoHours, 0L))
        assertEquals("No limit", Readouts.timeLeft(true, 1_000L, null, 5_000L))
        assertEquals("2:00:00", Readouts.timeLeft(true, null, twoHours, 999_999L))
        assertEquals("1:58:59", Readouts.timeLeft(true, 10_000L, twoHours, 10_000L + 61_000L))
        assertEquals("0:00:00", Readouts.timeLeft(true, 0L, twoHours, twoHours + 5_000L))
    }
}
