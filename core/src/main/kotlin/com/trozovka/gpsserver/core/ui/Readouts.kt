package com.trozovka.gpsserver.core.ui

import java.util.Locale
import kotlin.math.abs

/**
 * The figures on the first page, written the way a ship's GPS shows them. Plain functions, so they
 * are tested on the computer. Locale.US: always a decimal point, never a comma.
 */
object Readouts {

    /** As on a chart and in PocketVDR: 14.3237 -> "14°-19.42' N". */
    fun latitude(degrees: Double): String = degreesMinutes(degrees, 2, if (degrees >= 0) "N" else "S")

    /** 120.9505 -> "120°-57.03' E". */
    fun longitude(degrees: Double): String = degreesMinutes(degrees, 3, if (degrees >= 0) "E" else "W")

    private fun degreesMinutes(value: Double, degreeDigits: Int, hemisphere: String): String {
        // Whole hundredths of a minute, rounded half up in decimal arithmetic. 59.995' carries into
        // the next degree, so 60.00 never shows. Same logic as PocketVDR.
        val hundredths = java.math.BigDecimal.valueOf(abs(value))
            .multiply(java.math.BigDecimal.valueOf(6000))
            .setScale(0, java.math.RoundingMode.HALF_UP)
            .toLong()
        val wholeDegrees = hundredths / 6000
        val minuteHundredths = hundredths % 6000
        return String.format(
            Locale.ROOT,
            "%0${degreeDigits}d°-%02d.%02d' %s",
            wholeDegrees, minuteHundredths / 100, minuteHundredths % 100, hemisphere,
        )
    }

    /** True heading in whole degrees, three figures: 7.4 -> "007°". Null (no heading yet) -> "--". */
    fun heading(degrees: Float?): String {
        if (degrees == null) return "--"
        val whole = ((Math.round(degrees.toDouble()) % 360 + 360) % 360).toInt()
        return String.format(Locale.US, "%03d°", whole)
    }

    /**
     * Time left in this session. Null [maxRuntimeMillis] = no limit. The time counts from the first
     * position, so until then the full session is left.
     */
    fun timeLeft(running: Boolean, firstFixAtMillis: Long?, maxRuntimeMillis: Long?, nowMillis: Long): String = when {
        !running -> "--"
        maxRuntimeMillis == null -> "No limit"
        else -> {
            val elapsed = if (firstFixAtMillis == null) 0L else nowMillis - firstFixAtMillis
            val seconds = ((maxRuntimeMillis - elapsed) / 1000).coerceAtLeast(0)
            String.format(Locale.US, "%d:%02d:%02d", seconds / 3600, (seconds / 60) % 60, seconds % 60)
        }
    }
}
