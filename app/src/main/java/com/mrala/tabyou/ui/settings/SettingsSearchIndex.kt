package com.mrala.tabyou.ui.settings

/**
 * Pure-Kotlin searchable index for TabYou Settings categories and power-user controls.
 * Supports multi-language keywords (English + Arabic ready).
 */
data class SettingsSearchEntry(
    val categoryId: String,
    val title: String,
    val subtitle: String,
    val keywords: List<String>
)

object SettingsSearchIndex {
    val entries: List<SettingsSearchEntry> = listOf(
        SettingsSearchEntry(
            categoryId = "APPEARANCE",
            title = "Appearance & Layout",
            subtitle = "Theme, color palette, font size, sidebar, address bar",
            keywords = listOf("theme", "dark", "light", "palette", "color", "font", "sidebar", "address bar", "bottom", "gesture", "swipe", "language", "مظهر", "ثيم", "لون", "ألوان", "خط", "لغة", "شريط")
        ),
        SettingsSearchEntry(
            categoryId = "STARTUP",
            title = "On Startup & Sessions",
            subtitle = "Start page, restore session, named templates",
            keywords = listOf("startup", "home", "session", "template", "restore", "tabs", "بداية", "جلسة", "قالب")
        ),
        SettingsSearchEntry(
            categoryId = "SEARCH",
            title = "Search Engine",
            subtitle = "Default search engine and custom !bang shortcuts",
            keywords = listOf("search", "google", "duckduckgo", "brave", "bang", "shortcut", "بحث", "محرك", "اختصار")
        ),
        SettingsSearchEntry(
            categoryId = "PRIVACY",
            title = "Privacy & Security",
            subtitle = "Trackers, HTTPS-only, encrypted DNS, cookies, site permissions",
            keywords = listOf("privacy", "security", "tracker", "https", "dns", "doh", "cookie", "banner", "javascript", "permission", "camera", "mic", "location", "خصوصية", "حماية", "أذونات")
        ),
        SettingsSearchEntry(
            categoryId = "PERFORMANCE",
            title = "Downloads & Performance",
            subtitle = "Download folder, auto-sleep tabs, desktop site, shortcuts",
            keywords = listOf("download", "saf", "folder", "sleep", "memory", "desktop", "tree", "keyboard", "shortcut", "تنزيل", "تنزيلات", "مجلد", "أداء")
        ),
        SettingsSearchEntry(
            categoryId = "BACKUP_SYNC",
            title = "Backup & Sync",
            subtitle = "Encrypted backup, WebDAV/Git sync, auto-sync, browser import",
            keywords = listOf("backup", "sync", "webdav", "git", "wifi", "import", "export", "argon2", "نسخ", "نسخ احتياطي", "مزامنة", "استيراد")
        ),
        SettingsSearchEntry(
            categoryId = "EXTENSIONS",
            title = "Extensions & Scripts",
            subtitle = "Firefox .xpi add-ons, userscripts, custom CSS/JS",
            keywords = listOf("extension", "addon", "xpi", "amo", "userscript", "css", "js", "إضافات")
        ),
        SettingsSearchEntry(
            categoryId = "PASSWORDS",
            title = "Passwords & 2FA",
            subtitle = "Encrypted vault, biometrics, TOTP authenticator, health audit",
            keywords = listOf("password", "vault", "totp", "2fa", "biometric", "fingerprint", "autofill", "csv", "كلمات المرور", "كلمة سر", "خزنة", "بصمة")
        ),
        SettingsSearchEntry(
            categoryId = "UPDATES",
            title = "Updates & About",
            subtitle = "Version info, in-app GitHub updates, changelog",
            keywords = listOf("update", "version", "about", "apk", "release", "تحديث", "تحديثات", "إصدار", "حول")
        )
    )

    fun filter(rawQuery: String): List<SettingsSearchEntry> {
        val q = rawQuery.trim().lowercase()
        if (q.isEmpty()) return entries
        return entries.filter { item ->
            item.title.lowercase().contains(q) ||
                item.subtitle.lowercase().contains(q) ||
                item.keywords.any { it.lowercase().contains(q) }
        }
    }
}
