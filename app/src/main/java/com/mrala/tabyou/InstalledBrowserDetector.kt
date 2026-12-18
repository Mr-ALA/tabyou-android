package com.mrala.tabyou

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.view.autofill.AutofillManager

data class DetectedBrowser(
    val packageName: String,
    val displayName: String,
    val exportHint: String
)

/**
 * Detects other installed browsers on the tablet and provides guided export/import
 * instructions plus Android system Autofill Service integration.
 */
object InstalledBrowserDetector {
    private val knownBrowsers = listOf(
        DetectedBrowser(
            packageName = "com.brave.browser",
            displayName = "Brave",
            exportHint = "1. Open Brave → Menu → Bookmarks → Export bookmarks (.html).\n2. For logins: Settings → Password Manager → Settings → Export passwords (.csv)."
        ),
        DetectedBrowser(
            packageName = "com.android.chrome",
            displayName = "Google Chrome",
            exportHint = "1. Open Chrome → Bookmarks → Export bookmarks (.html).\n2. For logins: Settings → Google Password Manager → Settings → Export passwords (.csv)."
        ),
        DetectedBrowser(
            packageName = "org.mozilla.firefox",
            displayName = "Firefox",
            exportHint = "1. Open Firefox → Settings → Passwords → Export logins (.csv).\n2. Use Firefox Sync or desktop export for bookmarks (.html)."
        ),
        DetectedBrowser(
            packageName = "com.microsoft.emmx",
            displayName = "Microsoft Edge",
            exportHint = "1. Open Edge → Favorites → Export favorites (.html).\n2. For logins: Settings → Passwords → Export passwords (.csv)."
        ),
        DetectedBrowser(
            packageName = "com.vivaldi.browser",
            displayName = "Vivaldi",
            exportHint = "1. Open Vivaldi → Bookmarks → Export (.html).\n2. Settings → Passwords → Export passwords (.csv)."
        ),
        DetectedBrowser(
            packageName = "com.opera.browser",
            displayName = "Opera",
            exportHint = "1. Open Opera → Settings → Passwords → Export (.csv) or Bookmarks export (.html)."
        ),
        DetectedBrowser(
            packageName = "com.sec.android.app.sbrowser",
            displayName = "Samsung Internet",
            exportHint = "1. Open Samsung Internet → Bookmarks / Saved pages export, or use Samsung Pass for Autofill."
        ),
        DetectedBrowser(
            packageName = "com.duckduckgo.mobile.android",
            displayName = "DuckDuckGo",
            exportHint = "1. Open DuckDuckGo → Settings → Passwords → Export (.csv) & Bookmarks → Export (.html)."
        ),
        DetectedBrowser(
            packageName = "com.kiwibrowser.browser",
            displayName = "Kiwi Browser",
            exportHint = "1. Open Kiwi → Bookmarks / Passwords → Export (.html / .csv)."
        )
    )

    fun detectInstalledBrowsers(context: Context): List<DetectedBrowser> {
        val pm = context.packageManager
        return knownBrowsers.filter { browser ->
            runCatching {
                pm.getPackageInfo(browser.packageName, 0)
                true
            }.getOrDefault(false)
        }
    }

    fun launchBrowser(context: Context, packageName: String): Boolean {
        val intent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return false
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
        return true
    }

    fun isSystemAutofillEnabled(context: Context): Boolean {
        return runCatching {
            val afm = context.getSystemService(AutofillManager::class.java)
            afm?.hasEnabledAutofillServices() == true
        }.getOrDefault(false)
    }

    fun openSystemAutofillSettings(context: Context) {
        val intent = Intent(Settings.ACTION_REQUEST_SET_AUTOFILL_SERVICE).apply {
            data = Uri.parse("package:${context.packageName}")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching {
            context.startActivity(intent)
        }.onFailure {
            val fallback = Intent(Settings.ACTION_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(fallback) }
        }
    }
}
