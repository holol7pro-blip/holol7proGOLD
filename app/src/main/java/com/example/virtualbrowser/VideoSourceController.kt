package com.example.virtualbrowser

import android.content.Context
import android.net.Uri

/**
 * App-side settings boundary. Actual frame decoding and delivery to websites
 * must be implemented in Chromium's native media-capture pipeline.
 */
class VideoSourceController(context: Context) {
    private val store = VideoSettingsStore(context)

    fun settings(): VideoSettings = store.load()
    fun selectVideo(uri: Uri) = store.saveVideoUri(uri)
    fun setDisplayMode(mode: DisplayMode) = store.saveDisplayMode(mode)
    fun setLoop(enabled: Boolean) = store.saveLoop(enabled)
}
