package com.mrala.tabyou

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONArray
import org.mozilla.geckoview.ContentBlocking
import org.mozilla.geckoview.GeckoRuntime
import org.mozilla.geckoview.GeckoRuntimeSettings
import org.mozilla.geckoview.StorageController

enum class AppThemeMode(val label: String) {
    DARK("Dark"),
    LIGHT("Light"),
    SYSTEM("System")
}

enum class ThemePalette(val label: String, val swatchHex: Long) {
    MIDNIGHT_COBALT("Midnight Cobalt", 0xFF4C8DFF),
    NORDIC_FROST("Nordic Frost", 0xFF88C0D0),
    EMERALD_FOREST("Emerald Forest", 0xFF34D399),
    AMETHYST_DUSK("Amethyst Dusk", 0xFFA78BFA),
    CRIMSON_CARBON("Crimson Carbon", 0xFFF43F5E),
    DAYLIGHT_PAPER("Daylight Paper", 0xFF2563EB),
    CHROME_BLUE("Chrome Blue", 0xFF0B57D0),
    CHROME_TEAL("Chrome Teal", 0xFF006A6A),
    CHROME_SAGE("Chrome Sage", 0xFF386A20),
    CHROME_VIOLET("Chrome Violet", 0xFF6750A4),
    CHROME_ROSE("Chrome Rose", 0xFF984061),
    CHROME_AMBER("Chrome Amber", 0xFF825500),
    CHROME_CHARCOAL("Chrome Charcoal", 0xFF444746),
    BRAVE_CLASSIC("Brave Classic", 0xFFFB542B),
    BRAVE_LION_ORANGE("Brave Lion", 0xFFFF7654),
    BRAVE_NIGHT_PURPLE("Brave Night", 0xFF4C54D2),
    BRAVE_MIDNIGHT("Brave Midnight", 0xFF3399FF)
}

enum class StartupBehavior(val label: String) {
    START_PAGE("Open Start Page"),
    CONTINUE_SESSION("Continue where you left off"),
    CUSTOM_URL("Open a specific page")
}

enum class SearchEnginePreset(val label: String, val template: String) {
    DUCKDUCKGO("DuckDuckGo", "https://duckduckgo.com/?q=%s"),
    GOOGLE("Google", "https://www.google.com/search?q=%s"),
    STARTPAGE("Startpage", "https://www.startpage.com/sp/search?query=%s"),
    BRAVE("Brave Search", "https://search.brave.com/search?q=%s"),
    WIKIPEDIA("Wikipedia", "https://en.wikipedia.org/wiki/Special:Search?search=%s"),
    CUSTOM("Custom URL", "https://duckduckgo.com/?q=%s")
}

enum class TrackingLevel(val label: String) {
    STRICT("Strict"),
    STANDARD("Standard"),
    OFF("Off")
}

enum class HttpsOnlyMode(val label: String) {
    ALWAYS("Always"),
    PRIVATE_ONLY("Private Tabs Only"),
    OFF("Off")
}

enum class DohPreset(val label: String, val uri: String) {
    OFF("Off (System DNS)", ""),
    CLOUDFLARE("Cloudflare (1.1.1.1)", "https://mozilla.cloudflare-dns.com/dns-query"),
    CLOUDFLARE_MALWARE("Cloudflare Security (1.1.1.2)", "https://security.cloudflare-dns.com/dns-query"),
    CLOUDFLARE_FAMILY("Cloudflare Family (1.1.1.3)", "https://family.cloudflare-dns.com/dns-query"),
    QUAD9("Quad9 Malware-Blocking (9.9.9.9)", "https://dns.quad9.net/dns-query"),
    QUAD9_ECS("Quad9 + ECS (9.9.9.11)", "https://dns11.quad9.net/dns-query"),
    ADGUARD("AdGuard DNS (Default)", "https://dns.adguard-dns.com/dns-query"),
    ADGUARD_FAMILY("AdGuard Family", "https://family.adguard-dns.com/dns-query"),
    MULLVAD("Mullvad DNS (No-Log)", "https://dns.mullvad.net/dns-query"),
    MULLVAD_ADBLOCK("Mullvad AdBlock", "https://adblock.dns.mullvad.net/dns-query"),
    NEXTDNS("NextDNS (Public)", "https://dns.nextdns.io"),
    GOOGLE("Google Public DNS", "https://dns.google/dns-query"),
    CUSTOM("Custom DoH URL", "")
}

enum class SidebarCollapseMode(val label: String) {
    HIDDEN("Fully Collapse"),
    ICON_RAIL("Icons Only (56dp)")
}

enum class SitePermissionType(val label: String, val key: String) {
    CAMERA("Camera", "camera"),
    MICROPHONE("Microphone", "microphone"),
    LOCATION("Location", "location"),
    NOTIFICATIONS("Notifications", "notifications")
}

enum class SitePermissionMode(val label: String) {
    ASK("Ask"),
    ALLOW("Allow"),
    DENY("Block")
}

data class SessionTemplate(
    val id: String,
    val name: String,
    val urls: List<String>,
    val createdAt: Long = System.currentTimeMillis()
)

object SessionTemplateCodec {
    private fun b64Enc(s: String): String =
        java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(s.toByteArray(Charsets.UTF_8))

    private fun b64Dec(s: String): String =
        String(java.util.Base64.getUrlDecoder().decode(s), Charsets.UTF_8)

    fun encode(templates: List<SessionTemplate>): String =
        templates.joinToString("\n") { t ->
            val encodedUrls = t.urls.joinToString(",") { b64Enc(it) }
            "${b64Enc(t.id)}|${b64Enc(t.name)}|${t.createdAt}|$encodedUrls"
        }

    fun decode(encoded: String): List<SessionTemplate> {
        if (encoded.isBlank()) return emptyList()
        return runCatching {
            encoded.lineSequence()
                .filter { it.isNotBlank() }
                .mapNotNull { line ->
                    val parts = line.split('|')
                    if (parts.size < 4) return@mapNotNull null
                    val id = b64Dec(parts[0])
                    val name = b64Dec(parts[1])
                    val createdAt = parts[2].toLongOrNull() ?: 0L
                    val urls = parts[3].split(',').filter { it.isNotBlank() }.map { b64Dec(it) }
                    if (urls.isEmpty()) null else SessionTemplate(id = id, name = name, urls = urls, createdAt = createdAt)
                }
                .toList()
        }.getOrDefault(emptyList())
    }

    /** Formats a split group's URLs and layout into a clean shareable text block. */
    fun formatSplitGroupShareText(title: String, layoutLabel: String, urls: List<String>): String =
        buildString {
            appendLine("$title ($layoutLabel)")
            urls.forEachIndexed { idx, url ->
                appendLine("${idx + 1}. $url")
            }
        }.trimEnd()
}

/**
 * Reactive, persisted browser settings matching Chrome/Brave Desktop categories,
 * applied live to [GeckoRuntimeSettings].
 */
class BrowserSettingsState(context: Context, val profileId: String = "default") {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(
        if (profileId == "default") "tabyou_settings" else "tabyou_settings_$profileId",
        Context.MODE_PRIVATE
    )

    // Appearance
    var themeMode by mutableStateOf(
        enumValueOfOrDefault(prefs.getString("theme_mode", null), AppThemeMode.DARK)
    )
    var themePalette by mutableStateOf(
        enumValueOfOrDefault(prefs.getString("theme_palette", null), ThemePalette.MIDNIGHT_COBALT)
    )
    var sidebarOnRight by mutableStateOf(prefs.getBoolean("sidebar_on_right", false))
    var compactSidebar by mutableStateOf(prefs.getBoolean("compact_sidebar", false))
    var autoCollapseSidebar by mutableStateOf(prefs.getBoolean("auto_collapse_sidebar", false))
    var sidebarCollapseMode by mutableStateOf(
        enumValueOfOrDefault(prefs.getString("sidebar_collapse_mode", null), SidebarCollapseMode.HIDDEN)
    )
    var bottomAddressBar by mutableStateOf(prefs.getBoolean("bottom_address_bar", false))
    var phoneAddressBarAtBottom by mutableStateOf(prefs.getBoolean("phone_address_bar_bottom", false))
    var addressBarGesturesEnabled by mutableStateOf(prefs.getBoolean("address_bar_gestures_enabled", false))
    var showHomeButton by mutableStateOf(prefs.getBoolean("show_home_button", true))
    var fontSizeFactor by mutableFloatStateOf(prefs.getFloat("font_size_factor", 1.0f))
    var webFontsEnabled by mutableStateOf(prefs.getBoolean("web_fonts_enabled", true))
    var fontInflationEnabled by mutableStateOf(prefs.getBoolean("font_inflation_enabled", false))

    // On Startup
    var startupBehavior by mutableStateOf(
        enumValueOfOrDefault(prefs.getString("startup_behavior", null), StartupBehavior.START_PAGE)
    )
    var startupCustomUrl by mutableStateOf(prefs.getString("startup_custom_url", "https://github.com/") ?: "https://github.com/")

    // Search Engine
    var searchEnginePreset by mutableStateOf(
        enumValueOfOrDefault(prefs.getString("search_preset", null), SearchEnginePreset.DUCKDUCKGO)
    )
    var customSearchTemplate by mutableStateOf(
        prefs.getString("custom_search_template", "https://duckduckgo.com/?q=%s") ?: "https://duckduckgo.com/?q=%s"
    )

    // Privacy & Security
    var trackingLevel by mutableStateOf(
        enumValueOfOrDefault(prefs.getString("tracking_level", null), TrackingLevel.STRICT)
    )
    var isolateCrossSiteCookies by mutableStateOf(prefs.getBoolean("isolate_cookies", true))
    var httpsOnlyMode by mutableStateOf(
        enumValueOfOrDefault(prefs.getString("https_only", null), HttpsOnlyMode.PRIVATE_ONLY)
    )
    var dohPreset by mutableStateOf(
        enumValueOfOrDefault(prefs.getString("doh_preset", null), DohPreset.OFF)
    )
    var customDohUri by mutableStateOf(prefs.getString("custom_doh_uri", "") ?: "")
    var javaScriptEnabled by mutableStateOf(prefs.getBoolean("js_enabled", true))
    var clearHistoryOnExit by mutableStateOf(prefs.getBoolean("clear_history_on_exit", false))
    var clearSiteDataOnExit by mutableStateOf(prefs.getBoolean("clear_site_data_on_exit", false))
    var stripTrackingParams by mutableStateOf(prefs.getBoolean("strip_tracking_params", true))
    var autoDismissCookieBanners by mutableStateOf(prefs.getBoolean("auto_dismiss_cookie_banners", false))
    var askWhereToSaveDownloads by mutableStateOf(prefs.getBoolean("ask_where_to_save_downloads", false))
    var dynamicColorEnabled by mutableStateOf(prefs.getBoolean("dynamic_color_enabled", false))
    var amoledTrueBlack by mutableStateOf(prefs.getBoolean("amoled_true_black", false))
    var workspaceRoutingRules by mutableStateOf(prefs.getString("workspace_routing_rules", "") ?: "")
    var readerTheme by mutableStateOf(prefs.getString("reader_theme", "dark") ?: "dark")
    var readerFontFamily by mutableStateOf(prefs.getString("reader_font_family", "sans-serif") ?: "sans-serif")
    var readerFontSizePx by mutableIntStateOf(prefs.getInt("reader_font_size_px", 18).coerceIn(13, 30))
    var readerLineHeight by mutableFloatStateOf(prefs.getFloat("reader_line_height", 1.65f).coerceIn(1.2f, 2.4f))
    var readerMaxWidthCh by mutableIntStateOf(prefs.getInt("reader_max_width_ch", 68).coerceIn(45, 95))

    fun saveReaderPreferences() {
        prefs.edit()
            .putString("reader_theme", readerTheme)
            .putString("reader_font_family", readerFontFamily)
            .putInt("reader_font_size_px", readerFontSizePx)
            .putFloat("reader_line_height", readerLineHeight)
            .putInt("reader_max_width_ch", readerMaxWidthCh)
            .apply()
    }
    var sitePermissionsJson by mutableStateOf(prefs.getString("site_permissions_json", "") ?: "")
    var totalTrackersBlocked by mutableIntStateOf(prefs.getInt("stats_trackers_blocked", 0))
    var totalTrackingParamsStripped by mutableIntStateOf(prefs.getInt("stats_params_stripped", 0))
    var shieldsDisabledHosts by mutableStateOf(
        prefs.getStringSet("shields_disabled_hosts", emptySet())?.toSet() ?: emptySet()
    )
    var cookieBannerDisabledHosts by mutableStateOf(
        prefs.getStringSet("cookie_banner_disabled_hosts", emptySet())?.toSet() ?: emptySet()
    )

    fun isShieldsUpForHost(host: String): Boolean {
        val clean = PrivacyStatsFormatter.normalizeHost(host)
        return clean.isEmpty() || clean !in shieldsDisabledHosts
    }

    fun setShieldsUpForHost(host: String, up: Boolean) {
        val clean = PrivacyStatsFormatter.normalizeHost(host)
        if (clean.isEmpty()) return
        shieldsDisabledHosts = if (up) shieldsDisabledHosts - clean else shieldsDisabledHosts + clean
        prefs.edit().putStringSet("shields_disabled_hosts", shieldsDisabledHosts).apply()
    }

    fun isCookieBannerAutoDismissForHost(host: String): Boolean {
        if (!autoDismissCookieBanners) return false
        val clean = PrivacyStatsFormatter.normalizeHost(host)
        return clean.isEmpty() || clean !in cookieBannerDisabledHosts
    }

    fun setCookieBannerAutoDismissForHost(host: String, enabled: Boolean) {
        val clean = PrivacyStatsFormatter.normalizeHost(host)
        if (clean.isEmpty()) return
        cookieBannerDisabledHosts = if (enabled) cookieBannerDisabledHosts - clean else cookieBannerDisabledHosts + clean
        prefs.edit().putStringSet("cookie_banner_disabled_hosts", cookieBannerDisabledHosts).apply()
    }

    fun recordTrackerBlocked() {
        totalTrackersBlocked++
        prefs.edit().putInt("stats_trackers_blocked", totalTrackersBlocked).apply()
    }

    fun recordTrackingParamStripped() {
        totalTrackingParamsStripped++
        prefs.edit().putInt("stats_params_stripped", totalTrackingParamsStripped).apply()
    }

    fun resetPrivacyStats() {
        totalTrackersBlocked = 0
        totalTrackingParamsStripped = 0
        prefs.edit()
            .putInt("stats_trackers_blocked", 0)
            .putInt("stats_params_stripped", 0)
            .apply()
    }

    fun getSitePermission(host: String, type: SitePermissionType): SitePermissionMode {
        val cleanHost = host.trim().lowercase()
        if (cleanHost.isBlank() || sitePermissionsJson.isBlank()) return SitePermissionMode.ASK
        return runCatching {
            val root = org.json.JSONObject(sitePermissionsJson)
            val siteObj = root.optJSONObject(cleanHost) ?: return SitePermissionMode.ASK
            enumValueOfOrDefault(siteObj.optString(type.key, ""), SitePermissionMode.ASK)
        }.getOrDefault(SitePermissionMode.ASK)
    }

    fun setSitePermission(host: String, type: SitePermissionType, mode: SitePermissionMode) {
        val cleanHost = host.trim().lowercase()
        if (cleanHost.isBlank()) return
        val root = runCatching {
            if (sitePermissionsJson.isBlank()) org.json.JSONObject() else org.json.JSONObject(sitePermissionsJson)
        }.getOrDefault(org.json.JSONObject())
        val siteObj = root.optJSONObject(cleanHost) ?: org.json.JSONObject()
        if (mode == SitePermissionMode.ASK) {
            siteObj.remove(type.key)
        } else {
            siteObj.put(type.key, mode.name)
        }
        if (siteObj.length() == 0) {
            root.remove(cleanHost)
        } else {
            root.put(cleanHost, siteObj)
        }
        sitePermissionsJson = root.toString()
        prefs.edit().putString("site_permissions_json", sitePermissionsJson).apply()
    }

    fun getAllSitePermissionHosts(): List<String> {
        if (sitePermissionsJson.isBlank()) return emptyList()
        return runCatching {
            val root = org.json.JSONObject(sitePermissionsJson)
            buildList {
                root.keys().forEach { add(it) }
            }.sorted()
        }.getOrDefault(emptyList())
    }

    fun clearSitePermissions(host: String) {
        val cleanHost = host.trim().lowercase()
        if (cleanHost.isBlank() || sitePermissionsJson.isBlank()) return
        runCatching {
            val root = org.json.JSONObject(sitePermissionsJson)
            root.remove(cleanHost)
            sitePermissionsJson = root.toString()
            prefs.edit().putString("site_permissions_json", sitePermissionsJson).apply()
        }
    }

    // Performance & Input
    var desktopUserAgent by mutableStateOf(prefs.getBoolean("desktop_ua", true))
    var doubleTapZoomingEnabled by mutableStateOf(prefs.getBoolean("double_tap_zoom", true))
    var inputAutoZoomEnabled by mutableStateOf(prefs.getBoolean("input_auto_zoom", true))
    var autoSleepMinutes by mutableIntStateOf(prefs.getInt("auto_sleep_minutes", 30))
    var treeStyleTabsEnabled by mutableStateOf(prefs.getBoolean("tree_style_tabs", true))
    var neverSleepDomains by mutableStateOf(prefs.getString("never_sleep_domains", "") ?: "")

    // Sync Metadata (non-secret)
    var syncModeWebDav by mutableStateOf(prefs.getBoolean("sync_mode_webdav", true))
    var syncWebDavUrl by mutableStateOf(prefs.getString("sync_webdav_url", "") ?: "")
    var syncWebDavUser by mutableStateOf(prefs.getString("sync_webdav_user", "") ?: "")
    var syncGitRepoUrl by mutableStateOf(prefs.getString("sync_git_repo_url", "") ?: "")
    var lastSyncLabel by mutableStateOf(prefs.getString("last_sync_label", "Never synced") ?: "Never synced")
    var requireBiometricForVault by mutableStateOf(prefs.getBoolean("require_biometric_vault", false))
    var scheduledSyncHours by mutableIntStateOf(prefs.getInt("scheduled_sync_hours", 0))
    var autoSyncEnabled by mutableStateOf(prefs.getBoolean("auto_sync_enabled", false))
    var syncWifiOnly by mutableStateOf(prefs.getBoolean("sync_wifi_only", true))
    var lastSyncError by mutableStateOf(prefs.getString("last_sync_error", "") ?: "")
    var customShortcutsJson by mutableStateOf(prefs.getString("custom_shortcuts_json", "") ?: "")
    var customBangsJson by mutableStateOf(prefs.getString("custom_bangs_json", "") ?: "")
    var sessionTemplatesJson by mutableStateOf(prefs.getString("session_templates_json", "") ?: "")

    fun getSessionTemplates(): List<SessionTemplate> = SessionTemplateCodec.decode(sessionTemplatesJson)

    fun saveSessionTemplate(name: String, urls: List<String>) {
        val cleanName = name.trim()
        val cleanUrls = urls.map { it.trim() }.filter { it.isNotBlank() }
        if (cleanName.isBlank() || cleanUrls.isEmpty()) return
        val current = getSessionTemplates().toMutableList()
        current.add(0, SessionTemplate(id = "tpl_${System.currentTimeMillis()}", name = cleanName, urls = cleanUrls))
        sessionTemplatesJson = SessionTemplateCodec.encode(current)
        prefs.edit().putString("session_templates_json", sessionTemplatesJson).apply()
    }

    fun deleteSessionTemplate(id: String) {
        val filtered = getSessionTemplates().filterNot { it.id == id }
        sessionTemplatesJson = SessionTemplateCodec.encode(filtered)
        prefs.edit().putString("session_templates_json", sessionTemplatesJson).apply()
    }

    fun getCustomBangsMap(): Map<String, String> {
        if (customBangsJson.isBlank()) return emptyMap()
        return runCatching {
            val obj = org.json.JSONObject(customBangsJson)
            buildMap {
                obj.keys().forEach { k -> put(k.lowercase(), obj.optString(k)) }
            }
        }.getOrDefault(emptyMap())
    }

    fun setCustomBang(rawBang: String, rawTemplate: String) {
        val cleanBang = rawBang.trim().lowercase().let { if (it.startsWith("!")) it else "!$it" }
        val cleanTemplate = rawTemplate.trim()
        if (cleanBang.length < 2 || !cleanTemplate.contains("%s")) return
        val map = getCustomBangsMap().toMutableMap()
        map[cleanBang] = cleanTemplate
        val obj = org.json.JSONObject()
        map.forEach { (k, v) -> obj.put(k, v) }
        customBangsJson = obj.toString()
        prefs.edit().putString("custom_bangs_json", customBangsJson).apply()
    }

    fun removeCustomBang(bang: String) {
        val map = getCustomBangsMap().toMutableMap()
        if (map.remove(bang.lowercase()) != null) {
            val obj = org.json.JSONObject()
            map.forEach { (k, v) -> obj.put(k, v) }
            customBangsJson = obj.toString()
            prefs.edit().putString("custom_bangs_json", customBangsJson).apply()
        }
    }

    fun getShortcutKey(actionId: String): String {
        val map = parseShortcutsMap()
        return map[actionId] ?: DEFAULT_SHORTCUTS[actionId] ?: ""
    }

    fun setShortcutKey(actionId: String, keyChar: String) {
        val clean = keyChar.trim().uppercase().take(1)
        if (clean.isBlank()) return
        val map = parseShortcutsMap().toMutableMap()
        map[actionId] = clean
        val obj = org.json.JSONObject()
        map.forEach { (k, v) -> obj.put(k, v) }
        customShortcutsJson = obj.toString()
        prefs.edit().putString("custom_shortcuts_json", customShortcutsJson).apply()
    }

    fun resetShortcuts() {
        customShortcutsJson = ""
        prefs.edit().remove("custom_shortcuts_json").apply()
    }

    /**
     * Resets browser preferences back to clean defaults without touching
     * saved passwords, bookmarks, history, downloads, or session templates.
     */
    fun resetPreferencesToDefaults(runtime: GeckoRuntime) {
        themeMode = AppThemeMode.DARK
        themePalette = ThemePalette.MIDNIGHT_COBALT
        sidebarOnRight = false
        compactSidebar = false
        autoCollapseSidebar = false
        sidebarCollapseMode = SidebarCollapseMode.HIDDEN
        bottomAddressBar = false
        phoneAddressBarAtBottom = false
        addressBarGesturesEnabled = false
        showHomeButton = true
        fontSizeFactor = 1.0f
        webFontsEnabled = true
        fontInflationEnabled = false
        startupBehavior = StartupBehavior.START_PAGE
        searchEnginePreset = SearchEnginePreset.DUCKDUCKGO
        trackingLevel = TrackingLevel.STRICT
        isolateCrossSiteCookies = true
        httpsOnlyMode = HttpsOnlyMode.PRIVATE_ONLY
        dohPreset = DohPreset.OFF
        javaScriptEnabled = true
        stripTrackingParams = true
        autoDismissCookieBanners = false
        desktopUserAgent = true
        autoSleepMinutes = 30
        treeStyleTabsEnabled = true
        saveAndApply(runtime)
    }

    private fun parseShortcutsMap(): Map<String, String> {
        if (customShortcutsJson.isBlank()) return emptyMap()
        return runCatching {
            val obj = org.json.JSONObject(customShortcutsJson)
            buildMap {
                obj.keys().forEach { k -> put(k, obj.optString(k)) }
            }
        }.getOrDefault(emptyMap())
    }

    val activeSearchTemplate: String
        get() = if (searchEnginePreset == SearchEnginePreset.CUSTOM) {
            customSearchTemplate.ifBlank { UrlResolver.DEFAULT_SEARCH_TEMPLATE }
        } else {
            searchEnginePreset.template
        }

    fun saveAndApply(runtime: GeckoRuntime) {
        prefs.edit()
            .putString("theme_mode", themeMode.name)
            .putString("theme_palette", themePalette.name)
            .putBoolean("sidebar_on_right", sidebarOnRight)
            .putBoolean("compact_sidebar", compactSidebar)
            .putBoolean("auto_collapse_sidebar", autoCollapseSidebar)
            .putString("sidebar_collapse_mode", sidebarCollapseMode.name)
            .putBoolean("bottom_address_bar", bottomAddressBar)
            .putBoolean("phone_address_bar_bottom", phoneAddressBarAtBottom)
            .putBoolean("address_bar_gestures_enabled", addressBarGesturesEnabled)
            .putBoolean("show_home_button", showHomeButton)
            .putFloat("font_size_factor", fontSizeFactor)
            .putBoolean("web_fonts_enabled", webFontsEnabled)
            .putBoolean("font_inflation_enabled", fontInflationEnabled)
            .putString("startup_behavior", startupBehavior.name)
            .putString("startup_custom_url", startupCustomUrl)
            .putString("search_preset", searchEnginePreset.name)
            .putString("custom_search_template", customSearchTemplate)
            .putString("tracking_level", trackingLevel.name)
            .putBoolean("isolate_cookies", isolateCrossSiteCookies)
            .putString("https_only", httpsOnlyMode.name)
            .putString("doh_preset", dohPreset.name)
            .putString("custom_doh_uri", customDohUri)
            .putBoolean("js_enabled", javaScriptEnabled)
            .putBoolean("clear_history_on_exit", clearHistoryOnExit)
            .putBoolean("clear_site_data_on_exit", clearSiteDataOnExit)
            .putBoolean("strip_tracking_params", stripTrackingParams)
            .putBoolean("auto_dismiss_cookie_banners", autoDismissCookieBanners)
            .putBoolean("ask_where_to_save_downloads", askWhereToSaveDownloads)
            .putBoolean("dynamic_color_enabled", dynamicColorEnabled)
            .putBoolean("amoled_true_black", amoledTrueBlack)
            .putString("workspace_routing_rules", workspaceRoutingRules)
            .putString("site_permissions_json", sitePermissionsJson)
            .putBoolean("desktop_ua", desktopUserAgent)
            .putBoolean("double_tap_zoom", doubleTapZoomingEnabled)
            .putBoolean("input_auto_zoom", inputAutoZoomEnabled)
            .putInt("auto_sleep_minutes", autoSleepMinutes)
            .putBoolean("tree_style_tabs", treeStyleTabsEnabled)
            .putString("never_sleep_domains", neverSleepDomains)
            .putBoolean("sync_mode_webdav", syncModeWebDav)
            .putString("sync_webdav_url", syncWebDavUrl)
            .putString("sync_webdav_user", syncWebDavUser)
            .putString("sync_git_repo_url", syncGitRepoUrl)
            .putString("last_sync_label", lastSyncLabel)
            .putBoolean("require_biometric_vault", requireBiometricForVault)
            .putInt("scheduled_sync_hours", scheduledSyncHours)
            .putBoolean("auto_sync_enabled", autoSyncEnabled)
            .putBoolean("sync_wifi_only", syncWifiOnly)
            .putString("last_sync_error", lastSyncError)
            .putString("custom_shortcuts_json", customShortcutsJson)
            .putString("custom_bangs_json", customBangsJson)
            .putString("session_templates_json", sessionTemplatesJson)
            .apply()

        applyToRuntime(runtime)
    }

    fun applyToRuntime(runtime: GeckoRuntime) {
        val s = runtime.settings

        runCatching {
            s.setPreferredColorScheme(
                when (themeMode) {
                    AppThemeMode.DARK -> GeckoRuntimeSettings.COLOR_SCHEME_DARK
                    AppThemeMode.LIGHT -> GeckoRuntimeSettings.COLOR_SCHEME_LIGHT
                    AppThemeMode.SYSTEM -> GeckoRuntimeSettings.COLOR_SCHEME_SYSTEM
                }
            )
        }
        runCatching {
            s.setAutomaticFontSizeAdjustment(false)
            s.setFontSizeFactor(fontSizeFactor.coerceIn(0.7f, 1.8f))
            s.setWebFontsEnabled(webFontsEnabled)
            s.setFontInflationEnabled(fontInflationEnabled)
            s.setDoubleTapZoomingEnabled(doubleTapZoomingEnabled)
            s.setInputAutoZoomEnabled(inputAutoZoomEnabled)
        }
        runCatching { s.setJavaScriptEnabled(javaScriptEnabled) }
        runCatching {
            val langTag = LocaleHelper.getCurrentLanguageTag(appContext)
            if (langTag.isNotEmpty()) {
                s.setLocales(arrayOf(langTag))
            } else {
                s.setLocales(arrayOf())
            }
        }

        runCatching {
            s.setAllowInsecureConnections(
                when (httpsOnlyMode) {
                    HttpsOnlyMode.ALWAYS -> GeckoRuntimeSettings.HTTPS_ONLY
                    HttpsOnlyMode.PRIVATE_ONLY -> GeckoRuntimeSettings.HTTPS_ONLY_PRIVATE
                    HttpsOnlyMode.OFF -> GeckoRuntimeSettings.ALLOW_ALL
                }
            )
        }

        runCatching {
            val dohUri = when (dohPreset) {
                DohPreset.OFF -> ""
                DohPreset.CUSTOM -> customDohUri.trim()
                else -> dohPreset.uri
            }
            if (dohPreset == DohPreset.OFF || dohUri.isBlank()) {
                s.setTrustedRecursiveResolverMode(GeckoRuntimeSettings.TRR_MODE_OFF)
            } else {
                s.setTrustedRecursiveResolverUri(dohUri)
                s.setTrustedRecursiveResolverMode(GeckoRuntimeSettings.TRR_MODE_FIRST)
            }
        }

        runCatching {
            s.contentBlocking.setEnhancedTrackingProtectionLevel(
                when (trackingLevel) {
                    TrackingLevel.STRICT -> ContentBlocking.EtpLevel.STRICT
                    TrackingLevel.STANDARD -> ContentBlocking.EtpLevel.DEFAULT
                    TrackingLevel.OFF -> ContentBlocking.EtpLevel.NONE
                }
            )
            s.contentBlocking.setCookieBehavior(
                if (isolateCrossSiteCookies) {
                    ContentBlocking.CookieBehavior.ACCEPT_FIRST_PARTY_AND_ISOLATE_OTHERS
                } else {
                    ContentBlocking.CookieBehavior.ACCEPT_NON_TRACKERS
                }
            )
        }
    }

    fun clearBrowsingData(
        runtime: GeckoRuntime,
        clearCookies: Boolean,
        clearCache: Boolean,
        clearSiteData: Boolean,
        onComplete: () -> Unit
    ) {
        var flags = 0L
        if (clearCookies) flags = flags or StorageController.ClearFlags.COOKIES
        if (clearCache) flags = flags or StorageController.ClearFlags.ALL_CACHES
        if (clearSiteData) flags = flags or StorageController.ClearFlags.SITE_DATA
        if (flags == 0L) {
            onComplete()
            return
        }
        runtime.storageController.clearData(flags).accept({ onComplete() }, { onComplete() })
    }

    fun clearDataForHost(
        runtime: GeckoRuntime,
        host: String,
        onComplete: () -> Unit = {}
    ) {
        val cleanHost = host.trim().lowercase()
        if (cleanHost.isBlank()) {
            onComplete()
            return
        }
        val flags = StorageController.ClearFlags.COOKIES or
            StorageController.ClearFlags.SITE_DATA or
            StorageController.ClearFlags.ALL_CACHES
        runtime.storageController.clearDataFromHost(cleanHost, flags).accept({ onComplete() }, { onComplete() })
    }

    fun saveLastSessionUrls(urls: List<String>) {
        val arr = JSONArray()
        urls.filter { it.isNotBlank() }.take(20).forEach { arr.put(it) }
        prefs.edit().putString("last_session_urls", arr.toString()).apply()
    }

    fun loadLastSessionUrls(): List<String> {
        val raw = prefs.getString("last_session_urls", null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val u = arr.optString(i, "")
                    if (u.isNotBlank()) add(u)
                }
            }
        }.getOrDefault(emptyList())
    }

    companion object {
        val DEFAULT_SHORTCUTS = linkedMapOf(
            "new_tab" to "T",
            "close_tab" to "W",
            "command_palette" to "K",
            "focus_address" to "L",
            "toggle_sidebar" to "B",
            "toggle_split" to "\\",
            "bookmark" to "D",
            "find" to "F"
        )

        val SHORTCUT_LABELS = mapOf(
            "new_tab" to "New Tab",
            "close_tab" to "Close Tab",
            "command_palette" to "Command Palette",
            "focus_address" to "Focus Address Bar",
            "toggle_sidebar" to "Toggle Sidebar",
            "toggle_split" to "Toggle Split View",
            "bookmark" to "Bookmark Page",
            "find" to "Find in Page"
        )

        inline fun <reified T : Enum<T>> enumValueOfOrDefault(name: String?, default: T): T {
            if (name.isNullOrBlank()) return default
            return runCatching { enumValueOf<T>(name) }.getOrDefault(default)
        }
    }
}

object PrivacyStatsFormatter {
    fun normalizeHost(host: String): String = host.trim().lowercase()

    fun formatTimeSaved(trackersBlocked: Int): String {
        val seconds = (trackersBlocked.coerceAtLeast(0) * 5) / 100
        return when {
            seconds >= 3600 -> "${seconds / 3600}h"
            seconds >= 60 -> "${seconds / 60}m"
            else -> "${seconds}s"
        }
    }
}

object WorkspaceRouter {
    fun parseRules(raw: String): List<Pair<String, String>> =
        raw.lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.startsWith("#") && it.contains("=") }
            .mapNotNull { line ->
                val idx = line.indexOf('=')
                val domain = line.substring(0, idx).trim().lowercase().removePrefix("www.")
                val workspace = line.substring(idx + 1).trim()
                if (domain.isEmpty() || workspace.isEmpty()) null else domain to workspace
            }
            .toList()

    fun matchWorkspaceName(host: String, rawRules: String): String? {
        val cleanHost = host.trim().lowercase().removePrefix("www.")
        if (cleanHost.isEmpty()) return null
        return parseRules(rawRules).firstOrNull { (domain, _) ->
            cleanHost == domain || cleanHost.endsWith(".$domain")
        }?.second
    }
}
