package com.trozovka.gpsserver.core.ui

import android.widget.Toast
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Info
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import com.trozovka.gpsserver.core.service.GpsServerService
import kotlinx.coroutines.delay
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
    nightScreen: Boolean = false,
    onNightScreenChange: (Boolean) -> Unit = {},
) {
    val context = LocalContext.current
    var portText by remember { mutableStateOf(preferences.port.toString()) }
    var portError by remember { mutableStateOf<String?>(null) }

    val tierName = EntitlementHost.current().tierName
    val maxRuntimeMillis by produceState<Long?>(initialValue = null) {
        value = EntitlementHost.current().maxRuntimeMillis()
    }
    val runtimeDescription = when (val runtime = maxRuntimeMillis) {
        null -> "$tierName: no time limit"
        else -> "$tierName: ${sessionLength(runtime)} per session"
    }
    // Time left in this session: moved here from the first page (John, 8 Dec 2026).
    val isRunning by GpsServerService.isRunning.collectAsState()
    val firstFixAt by GpsServerService.startTimeMillis.collectAsState()
    var now by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(isRunning) {
        while (isRunning) {
            now = System.currentTimeMillis()
            delay(1000)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                modifier = Modifier.background(BarBrush),
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent, titleContentColor = Color.White, navigationIconContentColor = Color.White),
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
            SettingsButtonRow("How to use", icon = Icons.Filled.Info, badge = Badge.Blue, onClick = onOpenHowTo)
            Spacer(Modifier.height(12.dp))
            UpdateAndSuggestRows(context.applicationInfo.loadLabel(context.packageManager).toString(), AppInfo.versionName(context))
            Spacer(Modifier.height(12.dp))
            SettingsSwitchRow("Night screen", nightScreen, icon = Icons.Filled.Star, badge = Badge.Violet) { on ->
                onNightScreenChange(on)
                Toast.makeText(context, if (on) "Night screen on" else "Day screen on", Toast.LENGTH_SHORT).show()
            }
            Spacer(Modifier.height(12.dp))
            SettingsCard {
            Text("Runtime", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(runtimeDescription, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 4.dp))
            Text(
                if (isRunning) {
                    val left = Readouts.timeLeft(true, firstFixAt, maxRuntimeMillis, now)
                    if (maxRuntimeMillis != null && firstFixAt == null) "Time left: $left (counts from the first position)" else "Time left: $left"
                } else {
                    "Time left: shows while running"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            }
            Spacer(Modifier.height(16.dp))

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

            onAllowBackground?.let {
                HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))
                // Day: a cyan edge, as the second buttons of the day screen. Night: the grey edge as before.
                OutlinedButton(
                    onClick = it,
                    border = BorderStroke(1.dp, if (LocalNightScreen.current) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.primary),
                ) { Text("Allow running in the background") }
                Text(
                    "Keeps the server running when the phone saves battery.",
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            EntitlementHost.current().SettingsExtras()

            Spacer(Modifier.height(16.dp))
            SettingsCard {
            Text("About", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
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
                "For personal use and practice only. Not approved equipment and never a back-up for the ship's own. " +
                    "An independent app, not made by the OpenCPN project.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 12.dp),
            )
            }
        }
    }
}

/**
 * The How to use page: cards swiped sideways. Opened from Settings.
 * The card with the address and port shows this phone's own figures.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HowToScreen(preferences: AppPreferences, onBack: () -> Unit) {
    val packageName = LocalContext.current.packageName
    val usb = !AppPages.isPlayBuild(packageName)  // the Google Play build speaks of Wi-Fi only
    val addresses = remember { com.trozovka.gpsserver.core.network.NetworkInterfaces.listAddressesFor(packageName) }
    val cards = listOf(
        HowToCard(
            "Your phone as the GPS for OpenCPN",
            listOf(
                "This phone sends its GPS position to OpenCPN on your laptop, " + (if (usb) "by USB cable or by Wi-Fi. " else "by Wi-Fi. ") +
                    "The ship shows on the chart as if a GPS were plugged in. No internet needed.",
                "Why: a laptop has no GPS of its own. With this, OpenCPN on your own laptop shows where the phone is, " +
                    "for practising chart work and for following the voyage off watch.",
                "It is for personal use only, where the company's rules allow. The phone and the ship's receiver " +
                    "hear the same satellites, so when the two agree it proves little.",
            ),
        ),
        HowToCard(
            "Join the phone and the laptop",
            if (!usb) listOf("The same Wi-Fi for both, or the phone's own hotspot.") else listOf(
                "USB cable: plug the phone into the laptop. On the phone turn on USB tethering " +
                    "(phone Settings, search \"USB tethering\"). Mobile data can stay off.",
                "Or Wi-Fi: the same Wi-Fi for both, or the phone's own hotspot.",
            ),
            number = 1,
        ),
        HowToCard(
            "Tap the round Start button",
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
                if (addresses.isEmpty()) "Address: the one shown on the first page." else "Address: " + addresses.joinToString(" or ") { "${it.address} (${it.kind})" },
                "Port: ${preferences.port}",
                "Tick Receive Input. Leave Output unticked.",
                "Address changed (other Wi-Fi, at sea)? Options > Connections, select this connection, Edit, type the new address, Apply.",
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
                modifier = Modifier.background(BarBrush),
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent, titleContentColor = Color.White, navigationIconContentColor = Color.White),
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
