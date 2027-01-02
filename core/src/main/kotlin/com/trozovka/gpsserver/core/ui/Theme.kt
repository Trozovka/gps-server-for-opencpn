package com.trozovka.gpsserver.core.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// The look of January 2027: the cyan of the icon with its yellow, white cards on a pale page by day,
// and a calm dark page at night, chosen in Settings. Green = running / OK. Orange = attention only.
val Accent = Color(0xFF056B80)
val AccentNight = Color(0xFF4CCBDD)
val Sun = Color(0xFFFFC933)
val Orange = Color(0xFFFF7A50)
val NightPage = Color(0xFF0F1D26)
val NightCard = Color(0xFF1B303C)
val OnDark = Color(0xFFECEFF1)
val OnDarkMuted = Color(0xFFB0C4CE)

// Day screen. Contrast on white / on the pale page (WCAG ratio): Ink 14.7 / 13, InkMuted 6.4 / 5.7, Accent 6.1 / 5.4, OrangeText 5.6 / 5.
val DayWhite = Color(0xFFFFFFFF)
val DayPage = Color(0xFFEDF6F9)
val DayTint = Color(0xFFD5EFF4)
val Ink = Color(0xFF12292F)
val InkMuted = Color(0xFF48626C)
val OrangeText = Color(0xFFBF360C)

/** The bar at the top of every page. White words on it: 4.6 or better on its whole length. */
val BarBrush = Brush.horizontalGradient(listOf(Color(0xFF04526A), Color(0xFF067A8F)))

/** The round badges beside the rows in Settings; white signs on them. */
object Badge {
    val Blue = Color(0xFF1D6BDC)
    val Green = Color(0xFF1B8043)
    val Orange = Color(0xFFD0500F)
    val Violet = Color(0xFF6D48C9)
    val Amber = Color(0xFFB57A00)
    val Cyan = Color(0xFF067A8F)
    val Steps = listOf(Cyan, Blue, Green, Orange, Violet)
}

/** The filled Start button while the server runs. */
val RunningGreen = Color(0xFF1E8E3E)

private val NightColours = darkColorScheme(
    primary = AccentNight,
    onPrimary = Color(0xFF05232B),
    primaryContainer = Color(0xFF164556),
    onPrimaryContainer = OnDark,
    secondary = AccentNight,
    onSecondary = Color(0xFF05232B),
    tertiary = Orange,
    background = NightPage,
    onBackground = OnDark,
    surface = NightPage,
    onSurface = OnDark,
    surfaceVariant = NightCard,
    onSurfaceVariant = OnDarkMuted,
    surfaceContainerLow = NightCard,
    surfaceContainer = NightCard,
    surfaceContainerHigh = NightCard,
    surfaceContainerHighest = Color(0xFF264250),
    error = Orange,
    onError = Color(0xFF2A0D04),
    outline = Color(0xFF6E8A97),
    outlineVariant = Color(0xFF2D4754),
)

private val DayColours = lightColorScheme(
    primary = Accent,
    onPrimary = Color.White,
    primaryContainer = DayTint,
    onPrimaryContainer = Ink,
    secondary = Accent,
    onSecondary = Color.White,
    secondaryContainer = DayTint,
    onSecondaryContainer = Ink,
    tertiary = OrangeText,
    onTertiary = Color.White,
    background = DayPage,
    onBackground = Ink,
    surface = DayPage,
    onSurface = Ink,
    surfaceVariant = DayWhite,
    onSurfaceVariant = InkMuted,
    surfaceTint = Accent,
    surfaceContainerLowest = DayWhite,
    surfaceContainerLow = DayWhite,
    surfaceContainer = DayWhite,
    surfaceContainerHigh = DayWhite,
    surfaceContainerHighest = Color(0xFFDCEAEE),
    inverseSurface = Ink,
    inverseOnSurface = DayWhite,
    error = OrangeText,
    onError = Color.White,
    outline = Color(0xFF8FA9B3),
    outlineVariant = Color(0xFFCBDDE3),
)

/** True on the night (dark) screen. For the few places that differ by more than a colour. */
val LocalNightScreen = staticCompositionLocalOf { false }

@Composable
fun TrozovkaTheme(night: Boolean = false, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalNightScreen provides night) {
        MaterialTheme(colorScheme = if (night) NightColours else DayColours) { TabletFit(content) }
    }
}

/**
 * Tablets: the screens were laid out for a phone, so on a big screen they looked thin and empty.
 * Here everything is drawn larger (as if the screen were about 480 dp wide), so a tablet shows
 * the same screen as a phone, only bigger. Phones are not touched.
 */
@Composable
fun TabletFit(content: @Composable () -> Unit) {
    val sw = androidx.compose.ui.platform.LocalConfiguration.current.smallestScreenWidthDp
    if (sw < 600) { content(); return }
    val k = (sw / 480f).coerceIn(1f, 1.7f)
    val d = androidx.compose.ui.platform.LocalDensity.current
    CompositionLocalProvider(
        androidx.compose.ui.platform.LocalDensity provides androidx.compose.ui.unit.Density(d.density * k, d.fontScale),
        content = content,
    )
}
