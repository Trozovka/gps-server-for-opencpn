package com.trozovka.gpsserver.core.ui

import java.util.Locale
import kotlin.math.abs

/**
 * The figures on the first page, written the way a ship's GPS shows them. Plain functions, so they
 * are tested on the computer. Locale.US: always a decimal point, never a comma.
 */
object Readouts {

    /** 53.1234567 -> "53° 07.407' N". */
    fun latitude(degrees: Double): String = degreesMinutes(degrees, 2, if (degrees < 0) "S" else "N")

    /** 9.9876 -> "009° 59.256' E". */
    fun longitude(degrees: Double): String = degreesMinutes(degrees, 3, if (degrees < 0) "W" else "E")

    private fun degreesMinutes(value: Double, degreeDigits: Int, hemisphere: String): String {
        // Round to thousandths of a minute first, so 59.9996' becomes the next whole degree.
        val totalThousandths = Math.round(abs(value) * 60_000.0)
        val wholeDegrees = totalThousandths / 60_000
        val minutes = (totalThousandths % 60_000) / 1000.0
        return String.format(Locale.US, "%0${degreeDigits}d° %06.3f' %s", wholeDegrees, minutes, hemisphere)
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
