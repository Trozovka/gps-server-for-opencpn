package com.trozovka.gpsserver.core.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.trozovka.gpsserver.core.entitlement.EntitlementHost
import com.trozovka.gpsserver.core.settings.AppInfo
import com.trozovka.gpsserver.core.settings.AppPreferences

private const val MIN_PORT = 1024
private const val MAX_PORT = 65535

internal fun sessionLength(millis: Long): String {
    val minutes = millis / 60_000
    return if (minutes >= 60 && minutes % 60 == 0L) {
        if (minutes == 60L) "1 hour" else "${minutes / 60} hours"
    } else if (minutes == 1L) "1 minute" else "$minutes minutes"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    preferences: AppPreferences,
    onBack: () -> Unit,
    onAllowBackground: (() -> Unit)? = null,
    onOpenHowTo: () -> Unit = {},
) {
    val context = LocalContext.current
    var portText by remember { mutableStateOf(preferences.port.toString()) }
    var portError by remember { mutableStateOf<String?>(null) }
    var metricUnits by remember { mutableStateOf(preferences.metricUnits) }

    val tierName = EntitlementHost.current().tierName
    val maxRuntimeMillis by produceState<Long?>(initialValue = null) {
        value = EntitlementHost.current().maxRuntimeMillis()
    }
    val runtimeDescription = when (val runtime = maxRuntimeMillis) {
        null -> "$tierName: Unlimited (until stopped)"
        else -> "$tierName: ${sessionLength(runtime)} per session"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = TealBar, titleContentColor = Color.White, navigationIconContentColor = Color.White),
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            Text(
                "How to use",
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenHowTo).padding(vertical = 8.dp),
            )
            UpdateAndSuggestRows(context.applicationInfo.loadLabel(context.packageManager).toString(), AppInfo.versionName(context))
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            Text("Runtime")
            Text(runtimeDescription, style = MaterialTheme.typography.bodySmall)

            HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

            OutlinedTextField(
                value = portText,
                onValueChange = { value ->
                    portText = value
                    val parsed = value.toIntOrNull()
                    portError = when {
                        parsed == null -> "Enter a number"
                        parsed !in MIN_PORT..MAX_PORT -> "Port must be $MIN_PORT-$MAX_PORT"
                        else -> null
                    }
                    if (parsed != null && portError == null) {
                        preferences.port = parsed
                    }
                },
                label = { Text("Server port") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = portError != null,
                supportingText = { portError?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth(),
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("Metric units (display only)")
                Checkbox(
                    checked = metricUnits,
                    onCheckedChange = {
                        metricUnits = it
                        preferences.metricUnits = it
                    },
                )
            }

            onAllowBackground?.let {
                OutlinedButton(onClick = it) { Text("Allow running in the background") }
                Text(
                    "Keeps the server running when the phone saves battery.",
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            EntitlementHost.current().SettingsExtras()

            HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

            Text("About", style = MaterialTheme.typography.titleMedium)
            Text(
                "${context.applicationInfo.loadLabel(context.packageManager)}${if (tierName.equals("Free", ignoreCase = true)) "" else " $tierName"} v${AppInfo.versionName(context)}",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 8.dp),
            )
            Text("Developed by John Winsome Munar, Master Mariner", style = MaterialTheme.typography.bodyMedium)
            AboutWebsiteAndEmail(MaterialTheme.typography.bodyMedium)
            Text("GitHub: github.com/Trozovka", style = MaterialTheme.typography.bodyMedium)
            // The one place the app carries this note.
            Text(
                "A backup and practice GPS source. Not a certified navigation input; do not make it your only means of fixing the position.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 12.dp),
            )
        }
    }
}

/**
 * The How to use page: cards swiped sideways. Opened from the first page and from Settings.
 * The card with the address and port shows this phone's own figures.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HowToScreen(preferences: AppPreferences, onBack: () -> Unit) {
    val addresses = remember { com.trozovka.gpsserver.core.network.NetworkInterfaces.listIPv4Addresses() }
    val cards = listOf(
        HowToCard(
            "Your phone as the GPS for OpenCPN",
            listOf(
                "This phone sends its GPS position to OpenCPN on your laptop over Wi-Fi. " +
                    "The ship shows on the chart as if a GPS were plugged in. No cable, no internet.",
                "Why: a laptop has no GPS of its own. With this, your own laptop becomes a second, independent picture " +
                    "of where the ship is, and a way to practise chart work with OpenCPN.",
            ),
        ),
        HowToCard(
            "Same Wi-Fi",
            listOf("Put the phone and the laptop on the same Wi-Fi.", "The phone's own hotspot works."),
            number = 1,
        ),
        HowToCard(
            "Tap Start",
            listOf(
                "Allow Location when the phone asks.",
                "If it asks about the battery, allow that too. This keeps it running with the screen off.",
            ),
            number = 2,
        ),
        HowToCard(
            "In OpenCPN, add a connection",
            listOf("Options > Connections > Add Connection.", "Choose Network, then TCP."),
            number = 3,
        ),
        HowToCard(
            "Type the address and port",
            listOf(
                if (addresses.isEmpty()) "Address: the one shown on the first page." else "Address: ${addresses.joinToString(" or ")}",
                "Port: ${preferences.port}",
                "Tick Receive Input. Leave Output unticked.",
            ),
            number = 4,
        ),
        HowToCard(
            "Watch the two lamps",
            listOf(
                "GPS green: the phone has a position. The first one can take 20 minutes or more.",
                "OpenCPN green: the laptop is connected. In a few seconds the ship shows on the chart.",
            ),
            number = 5,
        ),
        HowToCard(
            "Free and Pro",
            listOf(
                "Free: every function works. A session lasts 2 hours, then press Start for another one.",
                "Pro (one payment, on Google Play): no time limit.",
            ),
        ),
    )
    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = TealBar, titleContentColor = Color.White, navigationIconContentColor = Color.White),
                title = { Text("How to use") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { padding ->
        HowToPager(cards, onDone = onBack, modifier = Modifier.padding(padding))
    }
}
