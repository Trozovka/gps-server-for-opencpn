package com.trozovka.gpsserver.core.ui

import android.os.SystemClock
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.trozovka.gpsserver.core.entitlement.EntitlementHost
import com.trozovka.gpsserver.core.network.NetworkInterfaces
import com.trozovka.gpsserver.core.service.GpsServerService
import com.trozovka.gpsserver.core.settings.AppPreferences
import kotlinx.coroutines.delay

/**
 * The first page. Stopped: the drawing, the big round Start button and what to type into OpenCPN.
 * Running: the same page, the button turns green, and Lat/Lon and Heading show. No other page opens.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    preferences: AppPreferences,
    starting: Boolean = false,
    onStartRequested: () -> Unit = {},
    onStopRequested: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
) {
    val context = LocalContext.current
    val appLabel = remember { context.applicationInfo.loadLabel(context.packageManager).toString() }
    val versionName = remember { runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull() ?: "?" }
    val isRunning by GpsServerService.isRunning.collectAsState()
    val latestFix by GpsServerService.latestFix.collectAsState()
    val connectedClient by GpsServerService.connectedClient.collectAsState()
    val clients by GpsServerService.clients.collectAsState()
    val capExpired by GpsServerService.capExpired.collectAsState()
    val startError by GpsServerService.startError.collectAsState()
    val satellites by GpsServerService.satellites.collectAsState()
    val gpsEnabled by GpsServerService.gpsEnabled.collectAsState()

    var selectedAddress by remember { mutableStateOf(preferences.boundAddress) }
    var addresses by remember { mutableStateOf(NetworkInterfaces.listAddressesFor(context.packageName)) }

    // Keep the list current (USB tethering, Wi-Fi, hotspot changes) and never keep an address the phone no longer has.
    LaunchedEffect(Unit) {
        while (true) {
            delay(3000)
            val now = NetworkInterfaces.listAddressesFor(context.packageName)
            if (now != addresses) addresses = now
        }
    }
    LaunchedEffect(addresses) {
        val numbers = addresses.map { it.address }
        if (selectedAddress != null && selectedAddress !in numbers) {
            selectedAddress = null
            preferences.boundAddress = null
        }
        if (selectedAddress == null && numbers.size == 1) {
            selectedAddress = numbers.first()
            preferences.boundAddress = numbers.first()
        }
    }

    // Ticks once a second so "lost" shows when positions stop coming.
    var tick by remember { mutableStateOf(0L) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            tick++
        }
    }

    val fixAge = remember(tick, latestFix) {
        latestFix?.let { SystemClock.elapsedRealtime() - it.measuredAtElapsedMillis }
    }
    val gpsOn = latestFix != null && (fixAge ?: Long.MAX_VALUE) <= 20_000L
    val gpsStatus = when {
        !gpsEnabled -> "off. Turn on Location on this phone"
        latestFix == null -> "searching, ${satellites?.seen ?: 0} satellites heard (can take 20 minutes or more)"
        !gpsOn -> "lost (no new position), ${satellites?.used ?: 0} satellites used"
        else -> "locked, ${satellites?.used ?: 0} satellites used"
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                modifier = Modifier.background(BarBrush),
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(appLabel, fontWeight = FontWeight.Bold)
                        Text("v$versionName", style = MaterialTheme.typography.labelSmall, color = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Filled.Settings, contentDescription = "Settings")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.Transparent, titleContentColor = Color.White, actionIconContentColor = Color.White,
                ),
            )
        },
    ) { padding ->
        val onPower: () -> Unit = { if (isRunning) onStopRequested() else onStartRequested() }
        val title: @Composable () -> Unit = {
            Text(
                "Your phone as the GPS for OpenCPN",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        val error: @Composable () -> Unit = {
            startError?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            }
        }
        val lamps: @Composable () -> Unit = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusLine(on = gpsOn, text = "GPS: $gpsStatus")
                StatusLine(
                    on = clients.isNotEmpty(),
                    text = when (clients.size) {
                        0 -> "OpenCPN: not connected"
                        1 -> "OpenCPN: connected"
                        else -> "OpenCPN: connected (${clients.size} laptops)"
                    },
                )
            }
        }
        val position: @Composable (Boolean) -> Unit = { compact ->
            PositionCard(
                compact = compact,
                lat = latestFix?.let { Readouts.latitude(it.latitude) } ?: "--",
                lon = latestFix?.let { Readouts.longitude(it.longitude) } ?: "--",
                heading = Readouts.heading(latestFix?.bearingDegrees),
                stale = latestFix != null && !gpsOn,
            )
        }
        val address: @Composable () -> Unit = {
            Column {
                // What to type into OpenCPN: without it the laptop cannot connect, so it stays on this page.
                IpPicker(
                    addresses = addresses,
                    selected = selectedAddress,
                    port = preferences.port,
                    onSelect = { picked ->
                        selectedAddress = picked
                        preferences.boundAddress = picked
                    },
                )
                if (isRunning && clients.isNotEmpty()) {
                    Text(
                        "Laptop: ${if (clients.size > 1) clients.joinToString(", ") { it.address } else connectedClient?.address ?: clients.first().address}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 6.dp, start = 4.dp),
                    )
                }
            }
        }

        val cfg = LocalConfiguration.current
        // The sky of the icon at the top of the page, fading into the page.
        val sky = if (LocalNightScreen.current) Color(0xFF12384A) else Color(0xFFBFE8F1)
        val side = Modifier.background(Brush.verticalGradient(listOf(sky, MaterialTheme.colorScheme.background))).padding(padding).windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
        if (cfg.screenWidthDp > cfg.screenHeightDp && cfg.screenWidthDp >= 560) {
            // Phone held sideways: the button on the left half, the words on the right half.
            Row(modifier = side.fillMaxSize()) {
                BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxSize()) {
                    val room = maxHeight - 24.dp
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                            .heightIn(min = maxHeight)
                            .padding(start = 24.dp, top = 12.dp, end = 12.dp, bottom = 12.dp),
                    ) {
                        // The drawing shows only when it fits without scrolling.
                        DrawingIfRoom(room) {
                            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                PowerButton(running = isRunning, starting = starting, size = 120.dp, onClick = onPower)
                            }
                        }
                    }
                }
                // Running: tighter spacing and smaller figures, so lamps, Lat/Lon and the address card fit
                // the right half without scrolling (it still scrolls on smaller screens).
                Column(
                    verticalArrangement = Arrangement.spacedBy(if (isRunning) 10.dp else 16.dp),
                    modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())
                        .padding(start = 12.dp, top = if (isRunning) 8.dp else 16.dp, end = 24.dp, bottom = if (isRunning) 8.dp else 16.dp),
                ) {
                    if (!isRunning) title()
                    error()
                    if (isRunning) {
                        lamps()
                        position(true)
                    }
                    address()
                }
            }
        } else {
            // Upright: drawing, button, then the figures and the address, with room between them.
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(if (isRunning) 16.dp else 24.dp),
                modifier = side
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 20.dp),
            ) {
                // Running or starting: no drawing and no title, so the button, lamps, Lat/Lon and the
                // address card fit on one screen without scrolling (A54 test, 8 Dec 2026).
                if (!isRunning && !starting) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.widthIn(max = 480.dp)) {
                        MainDrawing(height = 120.dp)
                        title()
                    }
                }
                PowerButton(running = isRunning, starting = starting, size = 152.dp, onClick = onPower)
                Column(verticalArrangement = Arrangement.spacedBy(if (isRunning) 16.dp else 20.dp), modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth()) {
                    error()
                    if (isRunning) {
                        lamps()
                        position(false)
                    }
                    address()
                }
            }
        }
    }

    if (capExpired) {
        AlertDialog(
            onDismissRequest = { GpsServerService.acknowledgeCapExpired() },
            title = { Text("Session limit reached") },
            text = { Text(EntitlementHost.current().capExpiredMessage) },
            confirmButton = {
                Button(onClick = { GpsServerService.acknowledgeCapExpired() }) {
                    Text("OK")
                }
            },
        )
    }
}

/** Lat, Lon and Heading, large, the only figures on the first page while running. */
@Composable
private fun PositionCard(lat: String, lon: String, heading: String, stale: Boolean, compact: Boolean = false) {
    val valueColor = if (stale) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
    val big = if (compact) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge
    Surface(color = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.onSurface, shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = if (compact) 8.dp else 14.dp),
            verticalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 12.dp),
        ) {
            FigureRow("Lat", lat, big, valueColor)
            FigureRow("Lon", lon, big, valueColor)
            FigureRow("Heading", heading, big, valueColor)
        }
    }
}

@Composable
private fun FigureRow(label: String, value: String, style: androidx.compose.ui.text.TextStyle, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.widthIn(min = 88.dp))
        Text(value, style = style, fontFamily = FontFamily.Monospace, color = color)
    }
}

/** One status line with a round lamp: green = good, red = not yet. */
@Composable
private fun StatusLine(on: Boolean, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .padding(end = 10.dp)
                .size(14.dp)
                .clip(CircleShape)
                .background(if (on) Color(0xFF2FA84F) else Color(0xFFE53935)),
        )
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}
