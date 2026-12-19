package com.trozovka.gpsserver.core.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Trozovka maritime apps: a light day screen (the default, readable in sunlight) and the calm dark
// night screen (easy on the eyes on a dark bridge), chosen in Settings.
// Teal = on / OK / navigation bar. Orange = attention only (alarm, stop, problems).
val TealBar = Color(0xFF00695C)
val Teal = Color(0xFF26A69A)
val Orange = Color(0xFFF4511E)
val Slate = Color(0xFF263238)
val SlateRaised = Color(0xFF2E3C43)
val OnDark = Color(0xFFECEFF1)
val OnDarkMuted = Color(0xFFB0BEC5)

// Day screen. Text contrast on white / on the pale teal cards (WCAG ratio):
// Ink 14.7 / 12.8, InkMuted 5.4 / 4.7, TealBar 6.6 / 5.8, OrangeText 5.6 / 4.9. White on TealBar 6.6.
val DayWhite = Color(0xFFFFFFFF)
val DayRaised = Color(0xFFE6F2F0)
val Ink = Color(0xFF1B2B2E)
val InkMuted = Color(0xFF546E7A)
val OrangeText = Color(0xFFBF360C)

private val TrozovkaDark = darkColorScheme(
    primary = Teal,
    onPrimary = Color.White,
    secondary = Teal,
    onSecondary = Color.White,
    tertiary = Orange,
    background = Slate,
    onBackground = OnDark,
    surface = Slate,
    onSurface = OnDark,
    surfaceVariant = SlateRaised,
    onSurfaceVariant = OnDarkMuted,
    error = Orange,
    onError = Color.White,
    outline = Color(0xFF546E7A),
)

private val TrozovkaDay = lightColorScheme(
    primary = TealBar,
    onPrimary = Color.White,
    primaryContainer = DayRaised,
    onPrimaryContainer = Ink,
    secondary = TealBar,
    onSecondary = Color.White,
    secondaryContainer = DayRaised,
    onSecondaryContainer = Ink,
    tertiary = OrangeText,
    onTertiary = Color.White,
    background = DayWhite,
    onBackground = Ink,
    surface = DayWhite,
    onSurface = Ink,
    surfaceVariant = DayRaised,
    onSurfaceVariant = InkMuted,
    surfaceTint = TealBar,
    // Neutral greys instead of the Material purple tints (dialogs, switch track).
    surfaceContainerLowest = DayWhite,
    surfaceContainerLow = Color(0xFFF7F9F9),
    surfaceContainer = Color(0xFFF4F7F7),
    surfaceContainerHigh = Color(0xFFF4F7F7),
    surfaceContainerHighest = Color(0xFFE3E9EA),
    inverseSurface = Ink,
    inverseOnSurface = DayWhite,
    error = OrangeText,
    onError = Color.White,
    outline = Color(0xFFB0BEC5),
    outlineVariant = Color(0xFFCFD8DC),
)

/** True on the night (dark) screen. For the few places that differ by more than a colour. */
val LocalNightScreen = staticCompositionLocalOf { false }

@Composable
fun TrozovkaTheme(night: Boolean = false, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalNightScreen provides night) {
        MaterialTheme(colorScheme = if (night) TrozovkaDark else TrozovkaDay) { TabletFit(content) }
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
