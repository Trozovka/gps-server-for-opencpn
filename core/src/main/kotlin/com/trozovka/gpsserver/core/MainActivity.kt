package com.trozovka.gpsserver.core

import com.trozovka.gpsserver.core.ui.TrozovkaTheme
import com.trozovka.gpsserver.core.ui.DayPage
import com.trozovka.gpsserver.core.ui.NightPage
import android.graphics.drawable.ColorDrawable
import androidx.compose.ui.graphics.toArgb
import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.widget.Toast
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import com.trozovka.gpsserver.core.service.GpsServerService
import com.trozovka.gpsserver.core.settings.AppPreferences
import com.trozovka.gpsserver.core.ui.MainScreen
import com.trozovka.gpsserver.core.ui.SettingsScreen

class MainActivity : ComponentActivity() {

    private var startAfterPermissions = false
    private lateinit var preferences: AppPreferences

    /** True from the tap on Start until the server runs or the start is given up. Shown on the button. */
    private var starting by mutableStateOf(false)

    private val requestForegroundPermissions = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { results ->
        if (results[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        ) {
            requestBackgroundLocationIfNeeded()
        } else {
            startAfterPermissions = false
            starting = false
            // Feedback on every tap: say why nothing started.
            val approximateOnly = results[Manifest.permission.ACCESS_COARSE_LOCATION] == true
            Toast.makeText(
                this,
                if (approximateOnly) "Not started. Allow Precise location for this app." else "Not started. This app needs Location to work.",
                Toast.LENGTH_LONG,
            ).show()
        }
    }

    private val requestBackgroundLocation = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) {
        requestBatteryOptimizationExemptionIfNeeded()
    }

    private val batteryOptimizationSettings = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) {
        if (startAfterPermissions) {
            startAfterPermissions = false
            startServer()
        }
    }

    /** Night screen (dark) or day screen (light, the default). Saved in the preferences. */
    private var nightScreen by mutableStateOf(false)

    /**
     * The top bar is the app colour on both screens, so the status bar icons stay light. The bottom
     * (navigation bar) icons sit on the page colour: light icons at night, dark icons by day.
     * The window colour behind the page follows too, so nothing flashes in the other colour.
     */
    private fun applyScreenColours(night: Boolean) {
        val transparent = android.graphics.Color.TRANSPARENT
        // Only for old phones that cannot show dark bottom icons: a grey band behind the light ones.
        val darkScrim = android.graphics.Color.argb(0x80, 0x1B, 0x1B, 0x1B)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(transparent),
            navigationBarStyle = if (night) SystemBarStyle.dark(transparent) else SystemBarStyle.light(transparent, darkScrim),
        )
        window.setBackgroundDrawable(ColorDrawable(if (night) NightPage.toArgb() else DayPage.toArgb()))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        preferences = AppPreferences(applicationContext)
        nightScreen = preferences.nightScreen
        applyScreenColours(nightScreen)
        super.onCreate(savedInstanceState)
        // The button stops showing "Starting..." once the server runs or reports why it could not.
        lifecycleScope.launch {
            GpsServerService.isRunning.collect { if (it) starting = false }
        }
        lifecycleScope.launch {
            GpsServerService.startError.collect { if (it != null) starting = false }
        }
        setContent {
            TrozovkaTheme(night = nightScreen) {
                // Saveable: the page stays the same when the phone is turned or the system redraws the app.
                var showSettings by rememberSaveable { mutableStateOf(false) }
                // How to use opens from Settings and goes back to Settings.
                var showHowTo by rememberSaveable { mutableStateOf(false) }
                BackHandler(enabled = showSettings) { showSettings = false }
                BackHandler(enabled = showHowTo) { showHowTo = false }
                if (showHowTo) {
                    com.trozovka.gpsserver.core.ui.HowToScreen(preferences = preferences, onBack = { showHowTo = false })
                } else if (showSettings) {
                    SettingsScreen(
                        preferences = preferences,
                        onBack = { showSettings = false },
                        onAllowBackground = if (canAskForBackgroundRunning()) ::openBatteryScreen else null,
                        onOpenHowTo = { showHowTo = true },
                        nightScreen = nightScreen,
                        onNightScreenChange = { on ->
                            preferences.nightScreen = on
                            nightScreen = on
                            applyScreenColours(on)
                        },
                    )
                } else {
                    MainScreen(
                        preferences = preferences,
                        starting = starting,
                        onStartRequested = ::beginStartFlow,
                        onStopRequested = ::stopServer,
                        onOpenSettings = { showSettings = true },
                    )
                }
            }
        }
    }


    private fun beginStartFlow() {
        if (starting) return
        starting = true
        startAfterPermissions = true
        val needed = mutableListOf<String>()
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            needed += Manifest.permission.ACCESS_FINE_LOCATION
            needed += Manifest.permission.ACCESS_COARSE_LOCATION
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            needed += Manifest.permission.POST_NOTIFICATIONS
        }

        if (needed.isNotEmpty()) {
            requestForegroundPermissions.launch(needed.toTypedArray())
        } else {
            requestBackgroundLocationIfNeeded()
        }
    }

    private fun requestBackgroundLocationIfNeeded() {
        val backgroundGranted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_BACKGROUND_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED

        if (!backgroundGranted && declaresPermission(Manifest.permission.ACCESS_BACKGROUND_LOCATION)) {
            requestBackgroundLocation.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
        } else {
            requestBatteryOptimizationExemptionIfNeeded()
        }
    }

    private fun requestBatteryOptimizationExemptionIfNeeded() {
        if (canAskForBackgroundRunning() && !preferences.batteryScreenShown) {
            preferences.batteryScreenShown = true
            openBatteryScreen()
        } else {
            startAfterPermissions = false
            startServer()
        }
    }

    private fun canAskForBackgroundRunning(): Boolean {
        val powerManager = getSystemService(POWER_SERVICE) as PowerManager
        return !powerManager.isIgnoringBatteryOptimizations(packageName) &&
            declaresPermission(Manifest.permission.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
    }

    private fun openBatteryScreen() {
        val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
            data = Uri.parse("package:$packageName")
        }
        try {
            batteryOptimizationSettings.launch(intent)
        } catch (e: ActivityNotFoundException) {
            // Some phones have no such screen. Then start without it instead of closing the app.
            if (startAfterPermissions) {
                startAfterPermissions = false
                startServer()
            }
        }
    }

    /** Store builds may leave a permission out of their manifest; then it must not be requested. */
    private fun declaresPermission(permission: String): Boolean =
        packageManager.getPackageInfo(packageName, PackageManager.GET_PERMISSIONS)
            .requestedPermissions?.contains(permission) == true

    private fun startServer() {
        val intent = Intent(this, GpsServerService::class.java).apply {
            putExtra(GpsServerService.EXTRA_PORT, preferences.port)
            // No bind address on purpose: the server listens on every network of the phone (0.0.0.0).
            // Binding the saved IP broke the server whenever the phone got a new address (v1.0.2 fix).
        }
        try {
            ContextCompat.startForegroundService(this, intent)
        } catch (e: RuntimeException) {
            // Android 12 and newer refuse this when the app is not on the screen at that moment.
            starting = false
            Toast.makeText(this, "Could not start. Tap Start again.", Toast.LENGTH_LONG).show()
            return
        }
        // Safety net: never leave the button on "Starting..." if the service does not come up.
        window.decorView.postDelayed({ starting = false }, 10_000L)
    }

    private fun stopServer() {
        // stopService needs no foreground rules, so it works on every Android version.
        stopService(Intent(this, GpsServerService::class.java))
    }
}
