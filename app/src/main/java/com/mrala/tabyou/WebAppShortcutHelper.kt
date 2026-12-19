package com.mrala.tabyou

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat

/**
 * Pins any website as a standalone chromeless Web App shortcut and launches secondary TabYou windows.
 */
object WebAppShortcutHelper {
    const val EXTRA_WEBAPP_MODE = "tabyou_webapp_mode"

    fun pinSiteToHomeScreen(context: Context, title: String, url: String): Boolean {
        if (!ShortcutManagerCompat.isRequestPinShortcutSupported(context)) return false
        val cleanTitle = title.trim().ifBlank {
            runCatching { Uri.parse(url).host }.getOrNull().orEmpty().ifBlank { "Web App" }
        }
        val launchIntent = Intent(context, WebAppActivity::class.java).apply {
            action = Intent.ACTION_VIEW
            data = Uri.parse(url)
            putExtra(EXTRA_WEBAPP_MODE, true)
            addFlags(Intent.FLAG_ACTIVITY_NEW_DOCUMENT or Intent.FLAG_ACTIVITY_MULTIPLE_TASK or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val shortcut = ShortcutInfoCompat.Builder(context, "pwa_${url.hashCode()}")
            .setShortLabel(cleanTitle.take(24))
            .setLongLabel(cleanTitle.take(48))
            .setIcon(IconCompat.createWithResource(context, R.mipmap.ic_launcher))
            .setIntent(launchIntent)
            .build()
        return ShortcutManagerCompat.requestPinShortcut(context, shortcut, null)
    }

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
