package com.trozovka.gpsserver.core.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Email
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.net.URLEncoder

/**
 * Where "Check for updates" and "Suggest an improvement" lead. The app itself never goes on the
 * internet for this: it only asks the phone to open a page in another app (Google Play, the
 * browser, the mail app).
 */
object AppPages {
    /** The public GitHub repository with the direct-download files. */
    const val GITHUB_REPO = "gps-server-for-opencpn"
    const val SUGGESTION_ADDRESS = "hello@captainmunar.com"

    /** The Google Play build is the one whose package name ends in ".play". */
    fun isPlayBuild(packageName: String): Boolean = packageName.endsWith(".play")

    /** The support page (GitHub Sponsors and Ko-fi), one address that never goes stale. */
    const val SUPPORT_PAGE = "https://captainmunar.com/support/"

    /** Null in the Google Play build, so that build shows no support line (Play payment rules). */
    fun supportPage(packageName: String): String? = if (isPlayBuild(packageName)) null else SUPPORT_PAGE

    /** The pages to try, in order. The first one the phone can open is used. */
    fun updatePages(packageName: String): List<String> =
        if (isPlayBuild(packageName)) {
            listOf(
                "market://details?id=$packageName",
                "https://play.google.com/store/apps/details?id=$packageName",
            )
        } else {
            listOf("https://github.com/Trozovka/$GITHUB_REPO/releases/latest")
        }

    fun suggestionSubject(appName: String, version: String): String = "$appName v$version: suggestion"

    fun suggestionMail(appName: String, version: String): String =
        "mailto:$SUGGESTION_ADDRESS?subject=" +
            URLEncoder.encode(suggestionSubject(appName, version), "UTF-8").replace("+", "%20")
}

/** Opens the first address that some app on the phone accepts. False when none does. */
private fun openOutside(context: Context, action: String, addresses: List<String>): Boolean =
    addresses.any { address ->
        runCatching {
            context.startActivity(Intent(action, Uri.parse(address)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }.isSuccess
    }

/** The round coloured sign at the left of a row. */
@Composable
private fun RowBadge(icon: ImageVector?, badge: Color) {
    if (icon == null) return
    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(end = 14.dp).size(38.dp).clip(CircleShape).background(badge)) {
        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
    }
}

/** A white card (dark at night) for the parts of Settings that are only read. */
@Composable
fun SettingsCard(content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) { Column(Modifier.padding(16.dp), content = content) }
}

/** A full-width row in Settings that looks and acts like a button: easy to hit with a thumb. */
@Composable
fun SettingsButtonRow(title: String, subtitle: String? = null, icon: ImageVector? = null, badge: Color = Badge.Cyan, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        color = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            RowBadge(icon, badge)
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
                subtitle?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** A full-width on/off row in Settings, in the same style as [SettingsButtonRow]. A tap anywhere on the row switches it. */
@Composable
fun SettingsSwitchRow(title: String, checked: Boolean, icon: ImageVector? = null, badge: Color = Badge.Cyan, onCheckedChange: (Boolean) -> Unit) {
    Surface(
        onClick = { onCheckedChange(!checked) },
        color = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            RowBadge(icon, badge)
            Text(title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
            // Day: the "off" switch in grey-blue, so it shows on the pale card in sunlight. Night: as Material draws it.
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = if (LocalNightScreen.current) {
                    SwitchDefaults.colors()
                } else {
                    SwitchDefaults.colors(uncheckedThumbColor = InkMuted, uncheckedBorderColor = InkMuted, uncheckedTrackColor = DayWhite)
                },
            )
        }
    }
}

/** The two Settings rows after "How to use". Each tap opens another app, or says why it cannot. */
@Composable
fun UpdateAndSuggestRows(appName: String, version: String) {
    val context = LocalContext.current
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SettingsButtonRow("Check for updates", "You have v$version", Icons.Filled.Refresh, Badge.Green) {
            if (openOutside(context, Intent.ACTION_VIEW, AppPages.updatePages(context.packageName))) {
                Toast.makeText(context, "Opening the app page", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "No browser found", Toast.LENGTH_SHORT).show()
            }
        }
        SettingsButtonRow("Suggest an improvement", "By email to ${AppPages.SUGGESTION_ADDRESS}", Icons.Filled.Email, Badge.Orange) {
            if (openOutside(context, Intent.ACTION_SENDTO, listOf(AppPages.suggestionMail(appName, version)))) {
                Toast.makeText(context, "Opening your mail app", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "No mail app found", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
