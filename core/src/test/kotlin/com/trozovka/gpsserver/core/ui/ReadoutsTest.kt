package com.trozovka.gpsserver.core.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class ReadoutsTest {
    @Test
    fun latitudeInDegreesAndMinutes() {
        assertEquals("53° 07.407' N", Readouts.latitude(53.12345))
        assertEquals("01° 30.000' S", Readouts.latitude(-1.5))
        assertEquals("00° 00.000' N", Readouts.latitude(0.0))
    }

    @Test
    fun longitudeHasThreeDegreeFigures() {
        assertEquals("009° 59.256' E", Readouts.longitude(9.9876))
        assertEquals("122° 15.000' W", Readouts.longitude(-122.25))
    }

    @Test
    fun minutesThatRoundUpGoToTheNextDegree() {
        assertEquals("54° 00.000' N", Readouts.latitude(53.9999999))
    }

    @Test
    fun alwaysADecimalPointWhateverThePhoneLanguage() {
        val saved = java.util.Locale.getDefault()
        try {
            java.util.Locale.setDefault(java.util.Locale.GERMANY)
            assertEquals("53° 07.407' N", Readouts.latitude(53.12345))
            assertEquals("1:00:00", Readouts.timeLeft(true, 0L, 3_600_000L, 0L))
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
