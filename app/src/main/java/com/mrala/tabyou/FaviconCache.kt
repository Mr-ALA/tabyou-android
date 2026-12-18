package com.mrala.tabyou

import android.graphics.BitmapFactory
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL
import java.util.concurrent.ConcurrentHashMap

/**
 * Fetches and caches site favicons in memory by hostname.
 */
object FaviconCache {
    val icons = mutableStateMapOf<String, ImageBitmap>()
    private val inFlight = ConcurrentHashMap.newKeySet<String>()

    fun extractHost(url: String?): String? {
        if (url.isNullOrBlank()) return null
        if (!url.startsWith("http://") && !url.startsWith("https://")) return null
        return runCatching { URI(url).host?.lowercase() }.getOrNull()
    }

    fun getOrFetch(url: String?): ImageBitmap? {
        val host = extractHost(url) ?: return null
        icons[host]?.let { return it }

        if (inFlight.add(host)) {
            CoroutineScope(Dispatchers.IO).launch {
                val bmp = fetchBitmap("https://$host/favicon.ico")
                    ?: fetchBitmap("https://www.google.com/s2/favicons?domain=$host&sz=64")
                if (bmp != null) {
                    icons[host] = bmp.asImageBitmap()
                }
                inFlight.remove(host)
            }
        }
        return null
    }

    private fun fetchBitmap(targetUrl: String): android.graphics.Bitmap? {
        return runCatching {
            val conn = (URL(targetUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = true
                connectTimeout = 5000
                readTimeout = 5000
            }
            if (conn.responseCode in 200..299) {
                conn.inputStream.use { BitmapFactory.decodeStream(it) }
            } else {
                null
            }.also { conn.disconnect() }
        }.getOrNull()
    }
}
