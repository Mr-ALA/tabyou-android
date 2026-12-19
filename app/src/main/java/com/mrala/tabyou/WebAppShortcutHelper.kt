package com.mrala.tabyou

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Handler
import android.os.Looper
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import java.net.HttpURLConnection
import java.net.URL

/**
 * Pins any website as a standalone chromeless Web App shortcut and launches secondary TabYou windows.
 */
object WebAppShortcutHelper {
    const val EXTRA_WEBAPP_MODE = "tabyou_webapp_mode"

    fun pinSiteToHomeScreen(context: Context, title: String, url: String): Boolean {
        if (!ShortcutManagerCompat.isRequestPinShortcutSupported(context)) return false
        val appCtx = context.applicationContext
        val cleanTitle = title.trim().ifBlank {
            runCatching { Uri.parse(url).host }.getOrNull().orEmpty().ifBlank { "Web App" }
        }
        val host = runCatching { Uri.parse(url).host }.getOrNull().orEmpty()
        Thread {
            val favicon = if (host.isNotBlank()) fetchFaviconBitmap(host) else null
            Handler(Looper.getMainLooper()).post {
                val launchIntent = Intent(appCtx, WebAppActivity::class.java).apply {
                    action = Intent.ACTION_VIEW
                    data = Uri.parse(url)
                    putExtra(EXTRA_WEBAPP_MODE, true)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_DOCUMENT or Intent.FLAG_ACTIVITY_MULTIPLE_TASK or Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                val icon = if (favicon != null) {
                    IconCompat.createWithBitmap(favicon)
                } else {
                    IconCompat.createWithResource(appCtx, R.mipmap.ic_launcher)
                }
                val shortcut = ShortcutInfoCompat.Builder(appCtx, "pwa_${url.hashCode()}")
                    .setShortLabel(cleanTitle.take(24))
                    .setLongLabel(cleanTitle.take(48))
                    .setIcon(icon)
                    .setIntent(launchIntent)
                    .build()
                ShortcutManagerCompat.requestPinShortcut(appCtx, shortcut, null)
            }
        }.start()
        return true
    }

    private fun fetchFaviconBitmap(host: String): Bitmap? = runCatching {
        val conn = URL("https://www.google.com/s2/favicons?domain=$host&sz=128").openConnection() as HttpURLConnection
        conn.connectTimeout = 3000
        conn.readTimeout = 3000
        conn.inputStream.use { BitmapFactory.decodeStream(it) }
    }.getOrNull()

    fun openNewTabYouWindow(context: Context, url: String? = null) {
        val intent = Intent(context, SecondaryBrowserActivity::class.java).apply {
            if (!url.isNullOrBlank()) {
                action = Intent.ACTION_VIEW
                data = Uri.parse(url)
            }
            addFlags(Intent.FLAG_ACTIVITY_NEW_DOCUMENT or Intent.FLAG_ACTIVITY_MULTIPLE_TASK or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    fun openInMainBrowser(context: Context, url: String) {
        val intent = Intent(context, MainActivity::class.java).apply {
            action = Intent.ACTION_VIEW
            data = Uri.parse(url)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}
