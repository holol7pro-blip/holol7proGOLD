package com.example.virtualbrowser

import android.view.View

/**
 * Integration seam for the Chromium Android embedder.
 * This placeholder does not wrap WebView and does not provide website camera capture.
 */
interface BrowserEngineAdapter {
    val view: View
    fun loadUrl(url: String)
    fun destroy()
}

class ChromiumIntegrationPending : RuntimeException(
    "Chromium embedder has not been connected yet."
)
