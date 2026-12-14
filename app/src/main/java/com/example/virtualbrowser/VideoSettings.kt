package com.example.virtualbrowser

import android.content.Context
import android.net.Uri

enum class DisplayMode { FIT, CROP }

data class VideoSettings(
    val videoUri: Uri? = null,
    val displayMode: DisplayMode = DisplayMode.FIT,
    val loop: Boolean = true,
    val width: Int = 1200,
    val height: Int = 1600,
    val fps: Int = 30,
    val includeAudio: Boolean = false
)

class VideoSettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences("virtual_camera", Context.MODE_PRIVATE)

    fun load(): VideoSettings {
        val uri = prefs.getString("video_uri", null)?.let(Uri::parse)
        val mode = runCatching {
            DisplayMode.valueOf(prefs.getString("display_mode", "FIT") ?: "FIT")
        }.getOrDefault(DisplayMode.FIT)
        return VideoSettings(
            videoUri = uri,
            displayMode = mode,
            loop = prefs.getBoolean("loop", true)
        )
    }

    fun saveVideoUri(uri: Uri) {
        prefs.edit().putString("video_uri", uri.toString()).apply()
    }

    fun saveDisplayMode(mode: DisplayMode) {
        prefs.edit().putString("display_mode", mode.name).apply()
    }

    fun saveLoop(enabled: Boolean) {
        prefs.edit().putBoolean("loop", enabled).apply()
    }
}
