package com.trozovka.gpsserver.play

import android.content.Context

class ProStore(context: Context) {
    private val prefs = context.getSharedPreferences("play_pro", Context.MODE_PRIVATE)

    var pro: Boolean
        get() = prefs.getBoolean("pro", false)
        set(value) = prefs.edit().putBoolean("pro", value).apply()
}
