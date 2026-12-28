package com.mrala.tabyou.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import android.app.Activity
import androidx.annotation.StringRes
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mrala.tabyou.AppThemeMode
import com.mrala.tabyou.AppUpdater
import com.mrala.tabyou.BuildConfig
import com.mrala.tabyou.DohPreset
import com.mrala.tabyou.HttpsOnlyMode
import com.mrala.tabyou.InstalledBrowserDetector
import com.mrala.tabyou.LocaleHelper
import com.mrala.tabyou.R
import com.mrala.tabyou.ReleaseInfo
import com.mrala.tabyou.SearchEnginePreset
import com.mrala.tabyou.SidebarCollapseMode
import com.mrala.tabyou.SitePermissionMode
import com.mrala.tabyou.SitePermissionType
import com.mrala.tabyou.StartupBehavior
import com.mrala.tabyou.TabYouState
import com.mrala.tabyou.ThemePalette
import com.mrala.tabyou.UrlResolver
import com.mrala.tabyou.TrackingLevel
import com.mrala.tabyou.VaultSyncManager
import com.mrala.tabyou.VersionHelper
import com.mrala.tabyou.ui.settings.SelectableChip
import com.mrala.tabyou.ui.settings.SettingsCard
import com.mrala.tabyou.ui.settings.SettingsExpandableCard
import com.mrala.tabyou.ui.settings.SettingsSearchBar
import com.mrala.tabyou.ui.settings.SettingsSearchIndex
import com.mrala.tabyou.ui.settings.SettingsStatusBadge
import com.mrala.tabyou.ui.settings.SettingsSummaryRow
import com.mrala.tabyou.ui.settings.ToggleRow
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private enum class SettingsCategory(
    @StringRes val titleRes: Int,
    val icon: ImageVector
) {
    APPEARANCE(R.string.settings_cat_appearance, Icons.Default.Palette),
    STARTUP(R.string.settings_cat_startup, Icons.Default.PowerSettingsNew),
    SEARCH(R.string.settings_cat_search, Icons.Default.Search),
    PRIVACY(R.string.settings_cat_privacy, Icons.Default.Security),
    PERFORMANCE(R.string.settings_cat_performance, Icons.Default.Speed),
    EXTENSIONS(R.string.settings_cat_extensions, Icons.Default.Extension),
    PASSWORDS(R.string.settings_cat_passwords, Icons.Default.Key),
    BACKUP_SYNC(R.string.settings_cat_backup_sync, Icons.Default.Backup),
    UPDATES(R.string.settings_cat_updates, Icons.Default.SystemUpdate)
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TabYouSettingsPage(
    state: TabYouState,
    vaultManager: VaultSyncManager,
    appUpdater: AppUpdater,
    onExportSaf: (String) -> Unit,
    onImportSaf: (String) -> Unit,
    onPickDownloadFolder: () -> Unit,
    onImportBookmarksHtml: () -> Unit = {},
    onImportPasswordsCsv: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val c = LocalTabYouColors.current
    val context = LocalContext.current
    val currentLanguageTag = remember(context) { LocaleHelper.getCurrentLanguageTag(context) }
    val settings = state.settings
    var selectedCategory by remember { mutableStateOf(SettingsCategory.APPEARANCE) }
    var statusText by remember { mutableStateOf<String?>(null) }

    var passphrase by remember { mutableStateOf("") }
    var syncModeWebDav by remember { mutableStateOf(settings?.syncModeWebDav ?: true) }
    var webDavUrl by remember { mutableStateOf(settings?.syncWebDavUrl.orEmpty()) }
    var webDavUser by remember { mutableStateOf(settings?.syncWebDavUser.orEmpty()) }
    var webDavPass by remember { mutableStateOf("") }
    var gitRepoUrl by remember { mutableStateOf(settings?.syncGitRepoUrl.orEmpty()) }
    var gitPat by remember { mutableStateOf("") }
    var latestRelease by remember { mutableStateOf<ReleaseInfo?>(null) }
    var settingsSearchQuery by remember { mutableStateOf("") }
    var showMobileCategoryDetail by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun categorySubtitle(cat: SettingsCategory): String = when (cat) {
        SettingsCategory.APPEARANCE -> "${settings?.themeMode?.label ?: "Dark"} • ${settings?.themePalette?.label ?: "Cobalt"}"
        SettingsCategory.STARTUP -> settings?.startupBehavior?.label ?: "Open Start Page"
        SettingsCategory.SEARCH -> settings?.searchEnginePreset?.label ?: "DuckDuckGo"
        SettingsCategory.PRIVACY -> "${settings?.trackingLevel?.label ?: "Strict"} • HTTPS-Only"
        SettingsCategory.PERFORMANCE -> if (settings?.desktopUserAgent != false) "Desktop default • ${settings?.autoSleepMinutes ?: 30}m sleep" else "Mobile default • ${settings?.autoSleepMinutes ?: 30}m sleep"
        SettingsCategory.BACKUP_SYNC -> settings?.lastSyncLabel ?: "Never synced"
        SettingsCategory.EXTENSIONS -> "${state.extensionManager?.installedExtensions?.size ?: 0} add-ons • ${state.userScripts.size} scripts"
        SettingsCategory.PASSWORDS -> "${state.passwordVault?.entries?.size ?: 0} saved logins"
        SettingsCategory.UPDATES -> "TabYou v${BuildConfig.VERSION_NAME}"
    }

    val matchingCategoryIds = remember(settingsSearchQuery) {
        SettingsSearchIndex.filter(settingsSearchQuery).map { it.categoryId }.toSet()
    }
    val visibleCategories = remember(matchingCategoryIds) {
        SettingsCategory.entries.filter { it.name in matchingCategoryIds }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(c.bgSidebar)
    ) {
        val isCompact = maxWidth < 600.dp

        @Composable
        fun SettingsMobileHub() {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(c.bgSidebar)
                    .padding(14.dp)
            ) {
                Text(
                    text = stringResource(R.string.settings_title),
                    color = c.textPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(10.dp))
                SettingsSearchBar(
                    query = settingsSearchQuery,
                    onQueryChange = { settingsSearchQuery = it }
                )
                Spacer(modifier = Modifier.height(12.dp))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (visibleCategories.isEmpty()) {
                        Text(
                            text = stringResource(R.string.settings_no_matches),
                            color = c.textMuted,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(vertical = 24.dp)
                        )
                    } else {
                        visibleCategories.forEach { cat ->
                            SettingsSummaryRow(
                                icon = cat.icon,
                                title = stringResource(cat.titleRes),
                                subtitle = categorySubtitle(cat),
                                onClick = {
                                    selectedCategory = cat
                                    showMobileCategoryDetail = true
                                    settingsSearchQuery = ""
                                }
                            )
                        }
                    }
                }
            }
        }

        @Composable
        fun CategoryRailVertical() {
            Column(
                modifier = Modifier
                    .width(250.dp)
                    .fillMaxHeight()
                    .background(c.bgFrame)
                    .padding(16.dp)
            ) {
                Text(
                    text = stringResource(R.string.settings_title),
                    color = c.textPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(10.dp))
                SettingsSearchBar(
                    query = settingsSearchQuery,
                    onQueryChange = { settingsSearchQuery = it }
                )
                Spacer(modifier = Modifier.height(12.dp))

                Column(
                    modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    visibleCategories.forEach { cat ->
                        val active = selectedCategory == cat
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) c.bgSurface else Color.Transparent)
                                .clickable { selectedCategory = cat }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = cat.icon,
                                contentDescription = null,
                                tint = if (active) c.accent else c.textSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(cat.titleRes),
                                    color = if (active) c.textPrimary else c.textSecondary,
                                    fontSize = 13.sp,
                                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                                    maxLines = 1
                                )
                                Text(
                                    text = categorySubtitle(cat),
                                    color = c.textMuted,
                                    fontSize = 10.sp,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        @Composable
        fun SettingsContentPane(contentModifier: Modifier) {
            Column(
                modifier = contentModifier.padding(if (isCompact) 14.dp else 24.dp)
            ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (isCompact) {
                    IconButton(onClick = { showMobileCategoryDetail = false }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.settings_back_to_settings),
                            tint = c.textPrimary
                        )
                    }
                }
                Text(
                    text = stringResource(selectedCategory.titleRes),
                    color = c.textPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = c.divider)
            Spacer(modifier = Modifier.height(16.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (selectedCategory) {
                    SettingsCategory.APPEARANCE -> {
                        if (settings != null) {
                            SettingsCard(stringResource(R.string.settings_color_palette)) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    ThemePalette.entries.chunked(2).forEach { pair ->
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            pair.forEach { pal ->
                                                val selected = settings.themePalette == pal
                                                Row(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .background(if (selected) c.accent.copy(alpha = 0.18f) else c.bgSurface)
                                                        .border(
                                                            width = 1.dp,
                                                            color = if (selected) c.accent else c.divider,
                                                            shape = RoundedCornerShape(10.dp)
                                                        )
                                                        .clickable {
                                                            settings.themePalette = pal
                                                            if (pal == ThemePalette.DAYLIGHT_PAPER) {
                                                                settings.themeMode = AppThemeMode.LIGHT
                                                            }
                                                            settings.saveAndApply(state.runtime)
                                                        }
                                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(14.dp)
                                                            .clip(CircleShape)
                                                            .background(Color(pal.swatchHex))
                                                    )
                                                    Spacer(modifier = Modifier.width(10.dp))
                                                    Text(
                                                        text = pal.label,
                                                        color = c.textPrimary,
                                                        fontSize = 13.sp,
                                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                                                    )
                                                }
                                            }
                                            if (pair.size == 1) {
                                                Spacer(modifier = Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                            }
                            SettingsCard(stringResource(R.string.settings_language_title)) {
                                Text(
                                    text = stringResource(R.string.settings_language_subtitle),
                                    color = c.textSecondary,
                                    fontSize = 12.sp
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    LocaleHelper.SUPPORTED_LANGUAGES.chunked(2).forEach { rowLangs ->
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                            rowLangs.forEach { lang ->
                                                val chipLabel = when (lang.tag) {
                                                    LocaleHelper.TAG_SYSTEM -> stringResource(R.string.language_system)
                                                    "en" -> stringResource(R.string.language_english)
                                                    "ar" -> stringResource(R.string.language_arabic)
                                                    else -> lang.nativeName
                                                }
                                                SelectableChip(
                                                    label = chipLabel,
                                                    selected = currentLanguageTag == lang.tag,
                                                    onClick = {
                                                        (context as? Activity)?.let { act ->
                                                            LocaleHelper.applyLanguage(act, lang.tag)
                                                        }
                                                    },
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                            if (rowLangs.size == 1) {
                                                Spacer(modifier = Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = stringResource(R.string.language_restart_hint),
                                    color = c.textMuted,
                                    fontSize = 11.sp
                                )
                            }
                            SettingsCard(stringResource(R.string.settings_theme_mode)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    AppThemeMode.entries.forEach { mode ->
                                        SelectableChip(
                                            label = mode.label,
                                            selected = settings.themeMode == mode,
                                            onClick = {
                                                settings.themeMode = mode
                                                settings.saveAndApply(state.runtime)
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                ToggleRow(
                                    title = stringResource(R.string.settings_dynamic_color_title),
                                    subtitle = stringResource(R.string.settings_dynamic_color_sub),
                                    checked = settings.dynamicColorEnabled
                                ) {
                                    settings.dynamicColorEnabled = it
                                    settings.saveAndApply(state.runtime)
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                ToggleRow(
                                    title = stringResource(R.string.settings_amoled_black_title),
                                    subtitle = stringResource(R.string.settings_amoled_black_sub),
                                    checked = settings.amoledTrueBlack
                                ) {
                                    settings.amoledTrueBlack = it
                                    settings.saveAndApply(state.runtime)
                                }
                            }
                            SettingsCard(stringResource(R.string.settings_workspace_layout)) {
                                ToggleRow(
                                    title = stringResource(R.string.settings_sidebar_right_title),
                                    subtitle = stringResource(R.string.settings_sidebar_right_sub),
                                    checked = settings.sidebarOnRight
                                ) {
                                    settings.sidebarOnRight = it
                                    settings.saveAndApply(state.runtime)
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                ToggleRow(
                                    title = stringResource(R.string.settings_compact_sidebar_title),
                                    subtitle = stringResource(R.string.settings_compact_sidebar_sub),
                                    checked = settings.compactSidebar
                                ) {
                                    settings.compactSidebar = it
                                    settings.saveAndApply(state.runtime)
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                ToggleRow(
                                    title = stringResource(R.string.settings_auto_collapse_title),
                                    subtitle = stringResource(R.string.settings_auto_collapse_sub),
                                    checked = settings.autoCollapseSidebar
                                ) {
                                    settings.autoCollapseSidebar = it
                                    settings.saveAndApply(state.runtime)
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(stringResource(R.string.settings_when_collapsed), color = c.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    SidebarCollapseMode.entries.forEach { mode ->
                                        SelectableChip(
                                            label = mode.label,
                                            selected = settings.sidebarCollapseMode == mode,
                                            onClick = {
                                                settings.sidebarCollapseMode = mode
                                                settings.saveAndApply(state.runtime)
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                ToggleRow(
                                    title = stringResource(R.string.settings_bottom_bar_title),
                                    subtitle = stringResource(R.string.settings_bottom_bar_sub),
                                    checked = settings.bottomAddressBar
                                ) {
                                    settings.bottomAddressBar = it
                                    settings.saveAndApply(state.runtime)
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                ToggleRow(
                                    title = stringResource(R.string.settings_phone_bottom_bar_title),
                                    subtitle = stringResource(R.string.settings_phone_bottom_bar_sub),
                                    checked = settings.phoneAddressBarAtBottom
                                ) {
                                    settings.phoneAddressBarAtBottom = it
                                    settings.saveAndApply(state.runtime)
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                ToggleRow(
                                    title = stringResource(R.string.settings_bar_gestures_title),
                                    subtitle = stringResource(R.string.settings_bar_gestures_sub),
                                    checked = settings.addressBarGesturesEnabled
                                ) {
                                    settings.addressBarGesturesEnabled = it
                                    settings.saveAndApply(state.runtime)
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                ToggleRow(
                                    title = stringResource(R.string.settings_show_home_title),
                                    subtitle = stringResource(R.string.settings_show_home_sub),
                                    checked = settings.showHomeButton
                                ) {
                                    settings.showHomeButton = it
                                    settings.saveAndApply(state.runtime)
                                }
                            }
                            SettingsCard(stringResource(R.string.settings_fonts_title, (settings.fontSizeFactor * 100).roundToInt())) {
                                Slider(
                                    value = settings.fontSizeFactor,
                                    onValueChange = {
                                        settings.fontSizeFactor = it
                                        settings.saveAndApply(state.runtime)
                                    },
                                    valueRange = 0.75f..1.6f
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                ToggleRow(
                                    title = stringResource(R.string.settings_web_fonts_title),
                                    subtitle = stringResource(R.string.settings_web_fonts_sub),
                                    checked = settings.webFontsEnabled
                                ) {
                                    settings.webFontsEnabled = it
                                    settings.saveAndApply(state.runtime)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                ToggleRow(
                                    title = stringResource(R.string.settings_font_inflation_title),
                                    subtitle = stringResource(R.string.settings_font_inflation_sub),
                                    checked = settings.fontInflationEnabled
                                ) {
                                    settings.fontInflationEnabled = it
                                    settings.saveAndApply(state.runtime)
                                }
                            }
                        }
                    }

                    SettingsCategory.STARTUP -> {
                        if (settings != null) {
                            SettingsCard(stringResource(R.string.settings_when_starts)) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    StartupBehavior.entries.forEach { behavior ->
                                        SelectableChip(
                                            label = behavior.label,
                                            selected = settings.startupBehavior == behavior,
                                            onClick = {
                                                settings.startupBehavior = behavior
                                                settings.saveAndApply(state.runtime)
                                            },
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                                if (settings.startupBehavior == StartupBehavior.CUSTOM_URL) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    OutlinedTextField(
                                        value = settings.startupCustomUrl,
                                        onValueChange = {
                                            settings.startupCustomUrl = it
                                            settings.saveAndApply(state.runtime)
                                        },
                                        label = { Text(stringResource(R.string.settings_startup_url)) },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                            SettingsCard(stringResource(R.string.settings_session_templates)) {
                                var templateName by remember { mutableStateOf("") }
                                Text(
                                    text = "Save your current open tabs as a reusable session template and reopen them anytime.",
                                    color = c.textSecondary,
                                    fontSize = 12.sp
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = templateName,
                                        onValueChange = { templateName = it },
                                        placeholder = { Text(stringResource(R.string.settings_template_placeholder)) },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Button(onClick = {
                                        if (state.saveCurrentSessionAsTemplate(templateName)) {
                                            statusText = "Saved template '${templateName.trim()}'"
                                            templateName = ""
                                        }
                                    }) {
                                        Text(stringResource(R.string.settings_save_tabs))
                                    }
                                }
                                val templates = settings.getSessionTemplates()
                                if (templates.isEmpty()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "No session templates saved yet.",
                                        color = c.textMuted,
                                        fontSize = 12.sp
                                    )
                                } else {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        templates.forEach { tpl ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(c.bgSurface)
                                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(tpl.name, color = c.textPrimary, fontWeight = FontWeight.Medium, fontSize = 13.sp)
                                                    Text("${tpl.urls.size} tabs", color = c.textMuted, fontSize = 11.sp)
                                                }
                                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    OutlinedButton(onClick = {
                                                        state.openSessionTemplate(tpl)
                                                        statusText = "Opened template '${tpl.name}'"
                                                    }) {
                                                        Text(stringResource(R.string.mgr_open), fontSize = 11.sp)
                                                    }
                                                    TextButton(onClick = { settings.deleteSessionTemplate(tpl.id) }) {
                                                        Text(stringResource(R.string.action_delete), color = Color(0xFFF87171), fontSize = 11.sp)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    SettingsCategory.SEARCH -> {
                        if (settings != null) {
                            SettingsCard(stringResource(R.string.settings_default_search)) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    SearchEnginePreset.entries.forEach { preset ->
                                        SelectableChip(
                                            label = preset.label,
                                            selected = settings.searchEnginePreset == preset,
                                            onClick = {
                                                settings.searchEnginePreset = preset
                                                settings.saveAndApply(state.runtime)
                                            },
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                                if (settings.searchEnginePreset == SearchEnginePreset.CUSTOM) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    OutlinedTextField(
                                        value = settings.customSearchTemplate,
                                        onValueChange = {
                                            settings.customSearchTemplate = it
                                            settings.saveAndApply(state.runtime)
                                        },
                                        label = { Text(stringResource(R.string.settings_custom_search_url)) },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                            SettingsCard(stringResource(R.string.settings_builtin_bangs)) {
                                Text(
                                    "!ddg (DuckDuckGo) · !g (Google) · !yt (YouTube) · !gh (GitHub) · !w (Wikipedia) · !amo (Add-ons)",
                                    color = c.textSecondary,
                                    fontSize = 13.sp
                                )
                            }
                            SettingsExpandableCard(
                                title = stringResource(R.string.settings_custom_bangs_title),
                                subtitle = stringResource(R.string.settings_custom_bangs_sub)
                            ) {
                                var bangKey by remember { mutableStateOf("") }
                                var bangUrl by remember { mutableStateOf("") }
                                val customBangs = settings.getCustomBangsMap()
                                if (customBangs.isNotEmpty()) {
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        customBangs.forEach { (k, v) ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(c.bgSurface)
                                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(k, color = c.accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(v, color = c.textSecondary, fontSize = 11.sp, maxLines = 1, modifier = Modifier.weight(1f))
                                                TextButton(onClick = { settings.removeCustomBang(k) }) {
                                                    Text(stringResource(R.string.sidebar_remove), color = Color(0xFFF87171), fontSize = 11.sp)
                                                }
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                }
                                OutlinedTextField(
                                    value = bangKey,
                                    onValueChange = { bangKey = it },
                                    label = { Text(stringResource(R.string.settings_bang_label)) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(
                                    value = bangUrl,
                                    onValueChange = { bangUrl = it },
                                    label = { Text(stringResource(R.string.settings_bang_template_label)) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    onClick = {
                                        if (bangKey.isNotBlank() && bangUrl.contains("%s")) {
                                            settings.setCustomBang(bangKey, bangUrl)
                                            statusText = "Saved custom bang ${bangKey.trim()}"
                                            bangKey = ""
                                            bangUrl = ""
                                        } else {
                                            statusText = "Include %s in the URL template"
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = c.accent),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(stringResource(R.string.settings_add_custom_bang))
                                }
                            }
                        }
                    }

                    SettingsCategory.PRIVACY -> {
                        if (settings != null) {
                            SettingsCard(
                                title = stringResource(R.string.privacy_stats_title),
                                subtitle = stringResource(R.string.privacy_stats_sub)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(
                                        Triple(
                                            settings.totalTrackersBlocked.toString(),
                                            stringResource(R.string.privacy_stats_trackers),
                                            Color(0xFF34D399)
                                        ),
                                        Triple(
                                            settings.totalTrackingParamsStripped.toString(),
                                            stringResource(R.string.privacy_stats_links),
                                            c.accent
                                        ),
                                        Triple(
                                            com.mrala.tabyou.PrivacyStatsFormatter.formatTimeSaved(settings.totalTrackersBlocked),
                                            stringResource(R.string.privacy_stats_time),
                                            c.textPrimary
                                        )
                                    ).forEach { (value, label, tint) ->
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(c.bgSurface)
                                                .padding(vertical = 10.dp, horizontal = 8.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(
                                                text = value,
                                                color = tint,
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = label,
                                                color = c.textMuted,
                                                fontSize = 10.sp,
                                                maxLines = 1,
                                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    TextButton(onClick = { settings.resetPrivacyStats() }) {
                                        Text(stringResource(R.string.privacy_stats_reset), fontSize = 12.sp, color = c.textSecondary)
                                    }
                                }
                            }
                            SettingsCard(
                                title = stringResource(R.string.settings_block_trackers_title),
                                subtitle = stringResource(R.string.settings_block_trackers_sub)
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    TrackingLevel.entries.forEach { lvl ->
                                        SelectableChip(
                                            label = lvl.label,
                                            selected = settings.trackingLevel == lvl,
                                            onClick = {
                                                settings.trackingLevel = lvl
                                                settings.saveAndApply(state.runtime)
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                ToggleRow(
                                    title = stringResource(R.string.settings_tcp_title),
                                    subtitle = stringResource(R.string.settings_tcp_sub),
                                    checked = settings.isolateCrossSiteCookies
                                ) {
                                    settings.isolateCrossSiteCookies = it
                                    settings.saveAndApply(state.runtime)
                                }
                            }
                            SettingsCard(stringResource(R.string.settings_https_only)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    HttpsOnlyMode.entries.forEach { mode ->
                                        SelectableChip(
                                            label = mode.label,
                                            selected = settings.httpsOnlyMode == mode,
                                            onClick = {
                                                settings.httpsOnlyMode = mode
                                                settings.saveAndApply(state.runtime)
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                            SettingsExpandableCard(
                                title = stringResource(R.string.settings_encrypted_dns_title),
                                subtitle = stringResource(R.string.settings_encrypted_dns_sub)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    DohPreset.entries.forEach { preset ->
                                        SelectableChip(
                                            label = preset.label,
                                            selected = settings.dohPreset == preset,
                                            onClick = {
                                                settings.dohPreset = preset
                                                settings.saveAndApply(state.runtime)
                                            },
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                                if (settings.dohPreset == DohPreset.CUSTOM) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    OutlinedTextField(
                                        value = settings.customDohUri,
                                        onValueChange = {
                                            settings.customDohUri = it
                                            settings.saveAndApply(state.runtime)
                                        },
                                        label = { Text(stringResource(R.string.settings_custom_doh_url)) },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                            SettingsCard(stringResource(R.string.settings_site_content)) {
                                ToggleRow(
                                    title = stringResource(R.string.settings_strip_tracking_title),
                                    subtitle = stringResource(R.string.settings_strip_tracking_sub),
                                    checked = settings.stripTrackingParams
                                ) {
                                    settings.stripTrackingParams = it
                                    settings.saveAndApply(state.runtime)
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                ToggleRow(
                                    title = stringResource(R.string.settings_cookie_banners_title),
                                    subtitle = stringResource(R.string.settings_cookie_banners_sub),
                                    checked = settings.autoDismissCookieBanners
                                ) {
                                    settings.autoDismissCookieBanners = it
                                    settings.saveAndApply(state.runtime)
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                ToggleRow(
                                    title = stringResource(R.string.settings_js_title),
                                    subtitle = stringResource(R.string.settings_js_sub),
                                    checked = settings.javaScriptEnabled
                                ) {
                                    settings.javaScriptEnabled = it
                                    settings.saveAndApply(state.runtime)
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                ToggleRow(
                                    title = stringResource(R.string.settings_clear_history_exit_title),
                                    subtitle = stringResource(R.string.settings_clear_history_exit_sub),
                                    checked = settings.clearHistoryOnExit
                                ) {
                                    settings.clearHistoryOnExit = it
                                    settings.saveAndApply(state.runtime)
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                ToggleRow(
                                    title = stringResource(R.string.settings_clear_cookies_exit_title),
                                    subtitle = stringResource(R.string.settings_clear_cookies_exit_sub),
                                    checked = settings.clearSiteDataOnExit
                                ) {
                                    settings.clearSiteDataOnExit = it
                                    settings.saveAndApply(state.runtime)
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                var domainToClear by remember { mutableStateOf("") }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = domainToClear,
                                        onValueChange = { domainToClear = it },
                                        placeholder = { Text("example.com") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedButton(onClick = {
                                        if (domainToClear.isNotBlank()) {
                                            val target = domainToClear.trim()
                                            settings.clearDataForHost(state.runtime, target) {
                                                statusText = "Cleared site data for $target"
                                            }
                                            domainToClear = ""
                                        }
                                    }) {
                                        Text(stringResource(R.string.settings_clear_site))
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = {
                                            state.clearHistory()
                                            statusText = "History cleared."
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(stringResource(R.string.settings_clear_history))
                                    }
                                    Button(
                                        onClick = {
                                            statusText = "Clearing cookies & cache…"
                                            settings.clearBrowsingData(
                                                state.runtime,
                                                clearCookies = true,
                                                clearCache = true,
                                                clearSiteData = true
                                            ) {
                                                statusText = "Cookies, cache, and site data cleared."
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(stringResource(R.string.settings_clear_cookies_cache))
                                    }
                                }
                            }
                            SettingsExpandableCard(
                                title = stringResource(R.string.settings_site_perms_title),
                                subtitle = stringResource(R.string.settings_site_perms_sub)
                            ) {
                                var permHostInput by remember { mutableStateOf("") }
                                val activeHost = runCatching {
                                    android.net.Uri.parse(state.focusedTab?.url.orEmpty()).host?.lowercase()
                                }.getOrNull().orEmpty()
                                Text(
                                    text = "Override Camera, Microphone, Location, and Notifications per domain (tap a chip to cycle Ask → Allow → Block).",
                                    color = c.textSecondary,
                                    fontSize = 12.sp
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = permHostInput,
                                        onValueChange = { permHostInput = it },
                                        placeholder = { Text(activeHost.ifBlank { "example.com" }) },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Button(onClick = {
                                        val target = permHostInput.trim().lowercase().ifBlank { activeHost }
                                        if (target.isNotBlank()) {
                                            settings.setSitePermission(target, SitePermissionType.LOCATION, SitePermissionMode.DENY)
                                            permHostInput = ""
                                            statusText = "Added permission rule for $target"
                                        }
                                    }) {
                                        Text(stringResource(R.string.start_add_button))
                                    }
                                }
                                val permHosts = settings.getAllSitePermissionHosts()
                                if (permHosts.isEmpty()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "No per-site overrides yet. Add a domain above.",
                                        color = c.textMuted,
                                        fontSize = 12.sp
                                    )
                                } else {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        permHosts.forEach { host ->
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(c.bgSurface)
                                                    .padding(10.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = host,
                                                        color = c.textPrimary,
                                                        fontWeight = FontWeight.Medium,
                                                        fontSize = 13.sp
                                                    )
                                                    TextButton(onClick = { settings.clearSitePermissions(host) }) {
                                                        Text(stringResource(R.string.action_reset), color = Color(0xFFF87171), fontSize = 12.sp)
                                                    }
                                                }
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    SitePermissionType.entries.forEach { pType ->
                                                        val mode = settings.getSitePermission(host, pType)
                                                        SelectableChip(
                                                            label = "${pType.label.take(3)}: ${mode.label}",
                                                            selected = mode != SitePermissionMode.ASK,
                                                            onClick = {
                                                                val next = when (mode) {
                                                                    SitePermissionMode.ASK -> SitePermissionMode.ALLOW
                                                                    SitePermissionMode.ALLOW -> SitePermissionMode.DENY
                                                                    SitePermissionMode.DENY -> SitePermissionMode.ASK
                                                                }
                                                                settings.setSitePermission(host, pType, next)
                                                            },
                                                            modifier = Modifier.weight(1f)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    SettingsCategory.PERFORMANCE -> {
                        if (settings != null) {
                            SettingsCard(stringResource(R.string.settings_browsing_memory)) {
                                ToggleRow(
                                    title = stringResource(R.string.settings_desktop_ua_title),
                                    subtitle = stringResource(R.string.settings_desktop_ua_sub),
                                    checked = settings.desktopUserAgent
                                ) {
                                    settings.desktopUserAgent = it
                                    settings.saveAndApply(state.runtime)
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                ToggleRow(
                                    title = stringResource(R.string.settings_double_tap_zoom_title),
                                    subtitle = stringResource(R.string.settings_double_tap_zoom_sub),
                                    checked = settings.doubleTapZoomingEnabled
                                ) {
                                    settings.doubleTapZoomingEnabled = it
                                    settings.saveAndApply(state.runtime)
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                ToggleRow(
                                    title = stringResource(R.string.settings_auto_zoom_inputs_title),
                                    subtitle = stringResource(R.string.settings_auto_zoom_inputs_sub),
                                    checked = settings.inputAutoZoomEnabled
                                ) {
                                    settings.inputAutoZoomEnabled = it
                                    settings.saveAndApply(state.runtime)
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(stringResource(R.string.settings_auto_sleep_label), color = c.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                Spacer(modifier = Modifier.height(6.dp))
                                var sleepInput by remember(settings.autoSleepMinutes) {
                                    mutableStateOf(settings.autoSleepMinutes.toString())
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = sleepInput,
                                        onValueChange = { raw ->
                                            val digits = raw.filter { it.isDigit() }
                                            sleepInput = digits
                                            val parsed = digits.toIntOrNull()?.coerceIn(0, 1440) ?: 0
                                            settings.autoSleepMinutes = parsed
                                            settings.saveAndApply(state.runtime)
                                        },
                                        label = { Text(stringResource(R.string.settings_minutes_label)) },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = if (settings.autoSleepMinutes == 0) "Never" else "${settings.autoSleepMinutes}m",
                                        color = c.accent,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                OutlinedTextField(
                                    value = settings.neverSleepDomains,
                                    onValueChange = {
                                        settings.neverSleepDomains = it
                                        settings.saveAndApply(state.runtime)
                                    },
                                    label = { Text(stringResource(R.string.settings_never_sleep_label)) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                ToggleRow(
                                    title = stringResource(R.string.settings_tree_tabs_title),
                                    subtitle = stringResource(R.string.settings_tree_tabs_sub),
                                    checked = settings.treeStyleTabsEnabled
                                ) {
                                    settings.treeStyleTabsEnabled = it
                                    settings.saveAndApply(state.runtime)
                                }
                            }
                            SettingsExpandableCard(
                                title = stringResource(R.string.settings_keyboard_shortcuts_title),
                                subtitle = stringResource(R.string.settings_keyboard_shortcuts_sub)
                            ) {
                                com.mrala.tabyou.BrowserSettingsState.DEFAULT_SHORTCUTS.keys.forEach { actionId ->
                                    val label = com.mrala.tabyou.BrowserSettingsState.SHORTCUT_LABELS[actionId] ?: actionId
                                    val curKey = settings.getShortcutKey(actionId)
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(label, color = c.textPrimary, fontSize = 13.sp, modifier = Modifier.weight(1f))
                                        OutlinedTextField(
                                            value = curKey,
                                            onValueChange = { v ->
                                                if (v.isNotBlank()) {
                                                    settings.setShortcutKey(actionId, v)
                                                }
                                            },
                                            singleLine = true,
                                            prefix = { Text("Ctrl+", color = c.textMuted, fontSize = 12.sp) },
                                            modifier = Modifier.width(104.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedButton(onClick = {
                                    settings.resetShortcuts()
                                    statusText = "Keyboard shortcuts reset to defaults"
                                }) {
                                    Text(stringResource(R.string.settings_reset_shortcut_defaults))
                                }
                            }
                            SettingsCard(
                                title = stringResource(R.string.settings_downloads_folder_title),
                                subtitle = stringResource(R.string.settings_downloads_folder_sub)
                            ) {
                                val dm = state.downloadManager
                                val activeProfileId = state.profileManager?.activeProfileId ?: "default"
                                val defaultLabel = com.mrala.tabyou.DownloadManagerHelper.profileDownloadSubfolder(activeProfileId)
                                val folder = dm?.downloadFolderUri?.takeIf { it.isNotBlank() } ?: "App-private $defaultLabel (per-profile default)"
                                Text(stringResource(R.string.settings_profile_label, activeProfileId), color = c.textMuted, fontSize = 11.sp)
                                Text(stringResource(R.string.settings_destination_label, folder), color = c.textSecondary, fontSize = 12.sp)
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = onPickDownloadFolder,
                                        colors = ButtonDefaults.buttonColors(containerColor = c.accent),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(stringResource(R.string.settings_choose_saf_folder))
                                    }
                                    if (!dm?.downloadFolderUri.isNullOrBlank()) {
                                        OutlinedButton(onClick = {
                                            dm?.clearSafFolder()
                                            statusText = "Reset downloads to $defaultLabel"
                                        }) {
                                            Text(stringResource(R.string.action_reset))
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                ToggleRow(
                                    title = stringResource(R.string.settings_ask_save_title),
                                    subtitle = stringResource(R.string.settings_ask_save_sub),
                                    checked = settings.askWhereToSaveDownloads
                                ) {
                                    settings.askWhereToSaveDownloads = it
                                    settings.saveAndApply(state.runtime)
                                }
                            }
                            SettingsExpandableCard(
                                title = stringResource(R.string.settings_routing_rules_title),
                                subtitle = stringResource(R.string.settings_routing_rules_sub)
                            ) {
                                OutlinedTextField(
                                    value = settings.workspaceRoutingRules,
                                    onValueChange = {
                                        settings.workspaceRoutingRules = it
                                        settings.saveAndApply(state.runtime)
                                    },
                                    placeholder = { Text(stringResource(R.string.settings_routing_rules_hint), fontSize = 12.sp) },
                                    minLines = 3,
                                    maxLines = 6,
                                    textStyle = androidx.compose.ui.text.TextStyle(
                                        color = c.textPrimary,
                                        fontSize = 12.sp,
                                        textDirection = androidx.compose.ui.text.style.TextDirection.Ltr
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    SettingsCategory.BACKUP_SYNC -> {
                        val ctx = androidx.compose.ui.platform.LocalContext.current
                        val detectedBrowsers = remember { InstalledBrowserDetector.detectInstalledBrowsers(ctx) }
                        var selectedBrowser by remember { mutableStateOf(detectedBrowsers.firstOrNull()) }

                        SettingsCard(stringResource(R.string.settings_import_wizard)) {
                            if (detectedBrowsers.isEmpty()) {
                                Text(
                                    "No other major browsers detected on this tablet. You can still import any standard bookmarks.html or passwords.csv file.",
                                    color = c.textSecondary,
                                    fontSize = 12.sp
                                )
                            } else {
                                Text(
                                    "Detected on this tablet (${detectedBrowsers.size}):",
                                    color = c.textSecondary,
                                    fontSize = 12.sp
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    detectedBrowsers.forEach { br ->
                                        SelectableChip(
                                            label = br.displayName,
                                            selected = selectedBrowser?.packageName == br.packageName,
                                            onClick = { selectedBrowser = br },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                                selectedBrowser?.let { br ->
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(br.exportHint, color = c.textSecondary, fontSize = 12.sp)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    OutlinedButton(onClick = {
                                        if (!InstalledBrowserDetector.launchBrowser(ctx, br.packageName)) {
                                            statusText = "Could not launch ${br.displayName}"
                                        }
                                    }) {
                                        Text(stringResource(R.string.settings_open_browser_export, br.displayName))
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                "Imported password CSVs are encrypted in Android Keystore and automatically deleted from storage.",
                                color = c.textMuted,
                                fontSize = 11.sp
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = onImportBookmarksHtml,
                                    colors = ButtonDefaults.buttonColors(containerColor = c.accent),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(stringResource(R.string.settings_import_bookmarks_html))
                                }
                                OutlinedButton(
                                    onClick = onImportPasswordsCsv,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(stringResource(R.string.settings_import_passwords_csv))
                                }
                            }
                            val savedCount = state.passwordVault?.entries?.size ?: 0
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "Keystore Vault: $savedCount saved logins",
                                    color = c.textSecondary,
                                    fontSize = 12.sp
                                )
                                if (savedCount > 0) {
                                    OutlinedButton(
                                        onClick = {
                                            state.passwordVault?.clearAll()
                                            statusText = "Password vault wiped."
                                        }
                                    ) {
                                        Text(stringResource(R.string.settings_wipe_passwords), color = Color(0xFFF87171), fontSize = 12.sp)
                                    }
                                }
                            }
                        }

                        SettingsCard(
                            title = stringResource(R.string.settings_local_backup_title),
                            subtitle = stringResource(R.string.settings_local_backup_sub)
                        ) {
                            OutlinedTextField(
                                value = passphrase,
                                onValueChange = { passphrase = it },
                                label = { Text(stringResource(R.string.settings_encryption_passphrase)) },
                                visualTransformation = PasswordVisualTransformation(),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        if (passphrase.isBlank()) {
                                            statusText = "Enter an encryption passphrase first."
                                        } else {
                                            onExportSaf(passphrase)
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = c.accent),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(stringResource(R.string.settings_export_vault))
                                }
                                OutlinedButton(
                                    onClick = {
                                        if (passphrase.isBlank()) {
                                            statusText = "Enter the decryption passphrase first."
                                        } else {
                                            onImportSaf(passphrase)
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(stringResource(R.string.settings_import_vault))
                                }
                            }
                        }

                        SettingsExpandableCard(
                            title = stringResource(R.string.settings_cloud_sync_title),
                            subtitle = stringResource(R.string.settings_cloud_sync_sub)
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                SelectableChip("WebDAV", syncModeWebDav, { syncModeWebDav = true }, Modifier.weight(1f))
                                SelectableChip("Git Repo", !syncModeWebDav, { syncModeWebDav = false }, Modifier.weight(1f))
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            if (syncModeWebDav) {
                                OutlinedTextField(
                                    value = webDavUrl,
                                    onValueChange = { webDavUrl = it },
                                    label = { Text(stringResource(R.string.settings_webdav_url)) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(
                                    value = webDavUser,
                                    onValueChange = { webDavUser = it },
                                    label = { Text(stringResource(R.string.settings_username)) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(
                                    value = webDavPass,
                                    onValueChange = { webDavPass = it },
                                    label = { Text(stringResource(R.string.settings_app_password)) },
                                    visualTransformation = PasswordVisualTransformation(),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            } else {
                                OutlinedTextField(
                                    value = gitRepoUrl,
                                    onValueChange = { gitRepoUrl = it },
                                    label = { Text(stringResource(R.string.settings_git_repo_url)) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(
                                    value = gitPat,
                                    onValueChange = { gitPat = it },
                                    label = { Text(stringResource(R.string.settings_git_pat)) },
                                    visualTransformation = PasswordVisualTransformation(),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = {
                                    if (passphrase.isBlank()) {
                                        statusText = "Encryption passphrase is required."
                                        return@Button
                                    }
                                    statusText = "Syncing encrypted vault…"
                                    scope.launch {
                                        val res = if (syncModeWebDav) {
                                            vaultManager.syncWebDav(webDavUrl, webDavUser, webDavPass, passphrase, state)
                                        } else {
                                            vaultManager.syncGit(gitRepoUrl, gitPat, passphrase, state)
                                        }
                                        settings?.let { s ->
                                            s.syncModeWebDav = syncModeWebDav
                                            s.syncWebDavUrl = webDavUrl
                                            s.syncWebDavUser = webDavUser
                                            s.syncGitRepoUrl = gitRepoUrl
                                            s.lastSyncLabel = "Last synced: ${java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.US).format(java.util.Date())}"
                                            s.saveAndApply(state.runtime)
                                        }
                                        res.onSuccess {
                                            settings?.let { s ->
                                                s.lastSyncError = ""
                                                s.saveAndApply(state.runtime)
                                            }
                                        }.onFailure { err ->
                                            settings?.let { s ->
                                                s.lastSyncError = err.message ?: "Sync failed"
                                                s.saveAndApply(state.runtime)
                                            }
                                        }
                                        statusText = res.fold(onSuccess = { it }, onFailure = { "Sync error: ${it.message}" })
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = c.accent),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(stringResource(R.string.settings_sync_vault_now))
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = settings?.lastSyncLabel ?: "Never synced",
                                    color = c.textMuted,
                                    fontSize = 11.sp
                                )
                                Text(
                                    text = "HTTPS-only • Argon2id",
                                    color = Color(0xFF34D399),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            val syncErr = settings?.lastSyncError.orEmpty()
                            if (syncErr.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Last sync error: $syncErr",
                                    color = Color(0xFFF87171),
                                    fontSize = 11.sp
                                )
                            }
                            if (settings != null) {
                                Spacer(modifier = Modifier.height(8.dp))
                                ToggleRow(
                                    title = stringResource(R.string.settings_auto_sync_title),
                                    subtitle = stringResource(R.string.settings_auto_sync_sub),
                                    checked = settings.autoSyncEnabled
                                ) {
                                    settings.autoSyncEnabled = it
                                    settings.saveAndApply(state.runtime)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                ToggleRow(
                                    title = stringResource(R.string.settings_wifi_sync_title),
                                    subtitle = stringResource(R.string.settings_wifi_sync_sub),
                                    checked = settings.syncWifiOnly
                                ) {
                                    settings.syncWifiOnly = it
                                    settings.saveAndApply(state.runtime)
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(stringResource(R.string.settings_backup_interval), color = c.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            Spacer(modifier = Modifier.height(6.dp))
                            val currentHours = settings?.scheduledSyncHours ?: 0
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(0 to "Off", 6 to "6h", 12 to "12h", 24 to "Daily").forEach { (hrs, label) ->
                                    SelectableChip(
                                        label = label,
                                        selected = currentHours == hrs,
                                        onClick = {
                                            settings?.let { s ->
                                                s.scheduledSyncHours = hrs
                                                s.saveAndApply(state.runtime)
                                                com.mrala.tabyou.VaultSyncScheduler.schedule(ctx, hrs)
                                                statusText = if (hrs == 0) "Scheduled auto-backup disabled" else "Scheduled auto-backup every ${hrs}h"
                                            }
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }

                    SettingsCategory.EXTENSIONS -> {
                        val extMgr = state.extensionManager
                        SettingsCard(stringResource(R.string.settings_extensions_installed)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${extMgr?.installedExtensions?.size ?: 0} extensions installed",
                                    color = c.textSecondary,
                                    fontSize = 12.sp
                                )
                                Button(
                                    onClick = { state.openNewTab(UrlResolver.AMO_EXTENSIONS_URL, makePrimary = true) },
                                    colors = ButtonDefaults.buttonColors(containerColor = c.accent)
                                ) {
                                    Text(stringResource(R.string.settings_browse_amo))
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            val exts = extMgr?.installedExtensions.orEmpty()
                            if (exts.isEmpty()) {
                                Text(
                                    "No extensions installed yet. Browse AMO Store to install AdGuard, uBlock Origin, Dark Reader, Bitwarden, etc.",
                                    color = c.textMuted,
                                    fontSize = 12.sp
                                )
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    exts.forEach { ext ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(c.bgSurface)
                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = ext.metaData.name ?: ext.id,
                                                    color = c.textPrimary,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                                Text(
                                                    text = "v${ext.metaData.version.orEmpty()}",
                                                    color = c.textMuted,
                                                    fontSize = 11.sp
                                                )
                                            }
                                            if (ext.metaData.optionsPageUrl != null) {
                                                TextButton(onClick = { extMgr?.openOptionsPage(ext) }) {
                                                    Text(stringResource(R.string.settings_options), color = c.accent, fontSize = 12.sp)
                                                }
                                            }
                                            Switch(
                                                checked = ext.metaData.enabled,
                                                onCheckedChange = { enabled ->
                                                    extMgr?.setExtensionEnabled(ext, enabled)
                                                }
                                            )
                                            TextButton(onClick = { extMgr?.uninstallExtension(ext) }) {
                                                Text(stringResource(R.string.sidebar_remove), color = Color(0xFFF87171), fontSize = 12.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    SettingsCategory.PASSWORDS -> {
                        val ctx = androidx.compose.ui.platform.LocalContext.current
                        val autofillActive = remember { InstalledBrowserDetector.isSystemAutofillEnabled(ctx) }
                        SettingsCard(stringResource(R.string.settings_autofill_android)) {
                            Text(
                                text = "System Autofill Service: ${if (autofillActive) "Enabled" else "Not configured"}",
                                color = if (autofillActive) Color(0xFF34D399) else c.textSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Use Bitwarden, Google Password Manager, 1Password, or Proton Pass directly inside TabYou without exporting CSVs.",
                                color = c.textMuted,
                                fontSize = 11.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(onClick = { InstalledBrowserDetector.openSystemAutofillSettings(ctx) }) {
                                Text(stringResource(R.string.settings_configure_autofill))
                            }
                        }

                        val vault = state.passwordVault
                        val clipboard = LocalClipboardManager.current
                        var pwSearch by remember { mutableStateOf("") }
                        var newOrigin by remember { mutableStateOf("") }
                        var newUser by remember { mutableStateOf("") }
                        var newPass by remember { mutableStateOf("") }
                        var newTotp by remember { mutableStateOf("") }
                        var revealedIds by remember { mutableStateOf(setOf<String>()) }
                        var totpTick by remember { mutableStateOf(0) }
                        androidx.compose.runtime.LaunchedEffect(Unit) {
                            while (true) {
                                kotlinx.coroutines.delay(1000L)
                                totpTick++
                            }
                        }
                        var vaultBiometricUnlocked by remember { mutableStateOf(false) }
                        val bioRequired = settings?.requireBiometricForVault == true

                        fun requestBiometricUnlock(onUnlocked: () -> Unit) {
                            val act = ctx as? androidx.fragment.app.FragmentActivity
                            if (!bioRequired || vaultBiometricUnlocked || act == null) {
                                vaultBiometricUnlocked = true
                                onUnlocked()
                                return
                            }
                            val executor = androidx.core.content.ContextCompat.getMainExecutor(ctx)
                            val prompt = androidx.biometric.BiometricPrompt(
                                act,
                                executor,
                                object : androidx.biometric.BiometricPrompt.AuthenticationCallback() {
                                    override fun onAuthenticationSucceeded(result: androidx.biometric.BiometricPrompt.AuthenticationResult) {
                                        vaultBiometricUnlocked = true
                                        onUnlocked()
                                    }
                                    override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                                        statusText = "Vault locked: $errString"
                                    }
                                }
                            )
                            val info = androidx.biometric.BiometricPrompt.PromptInfo.Builder()
                                .setTitle("Unlock TabYou Password Vault")
                                .setSubtitle("Verify your identity to view or copy saved passwords")
                                .setAllowedAuthenticators(
                                    androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG or
                                        androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
                                )
                                .build()
                            prompt.authenticate(info)
                        }

                        SettingsCard(stringResource(R.string.settings_vault_security)) {
                            ToggleRow(
                                title = stringResource(R.string.settings_bio_lock_title),
                                subtitle = stringResource(R.string.settings_bio_lock_sub),
                                checked = bioRequired,
                                onCheckedChange = { enabled ->
                                    settings?.let { s ->
                                        s.requireBiometricForVault = enabled
                                        s.saveAndApply(state.runtime)
                                    }
                                }
                            )
                        }

                        val audit = remember(vault?.entries?.toList()) {
                            com.mrala.tabyou.PasswordHealthAuditor.audit(vault?.entries.orEmpty())
                        }
                        SettingsExpandableCard(
                            title = stringResource(R.string.settings_password_audit_title),
                            subtitle = stringResource(R.string.settings_password_audit_sub)
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${audit.totalCount}", color = c.textPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                    Text(stringResource(R.string.settings_audit_saved), color = c.textMuted, fontSize = 11.sp)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${audit.weakCount}", color = if (audit.weakCount > 0) Color(0xFFF59E0B) else Color(0xFF34D399), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                    Text(stringResource(R.string.settings_audit_weak), color = c.textMuted, fontSize = 11.sp)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${audit.reusedCount}", color = if (audit.reusedCount > 0) Color(0xFFF87171) else Color(0xFF34D399), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                    Text(stringResource(R.string.settings_audit_reused), color = c.textMuted, fontSize = 11.sp)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${audit.twoFaCount}", color = c.accent, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                    Text("2FA Active", color = c.textMuted, fontSize = 11.sp)
                                }
                            }
                        }

                        SettingsCard(stringResource(R.string.settings_add_login)) {
                            OutlinedTextField(
                                value = newOrigin,
                                onValueChange = { newOrigin = it },
                                label = { Text(stringResource(R.string.settings_origin_label)) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = newUser,
                                    onValueChange = { newUser = it },
                                    label = { Text(stringResource(R.string.settings_username_email)) },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = newPass,
                                    onValueChange = { newPass = it },
                                    label = { Text(stringResource(R.string.settings_password)) },
                                    visualTransformation = PasswordVisualTransformation(),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(
                                value = newTotp,
                                onValueChange = { newTotp = it },
                                label = { Text("2FA / TOTP Secret or otpauth:// (optional)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = {
                                    if (newOrigin.isNotBlank() && newUser.isNotBlank() && newPass.isNotBlank()) {
                                        vault?.addOrUpdateEntry(newOrigin, newUser, newPass, newTotp)
                                        statusText = "Saved login for $newOrigin"
                                        newOrigin = ""
                                        newUser = ""
                                        newPass = ""
                                        newTotp = ""
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = c.accent),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(stringResource(R.string.settings_save_login_vault))
                            }
                        }

                        SettingsCard(stringResource(R.string.settings_saved_passwords, vault?.entries?.size ?: 0)) {
                            OutlinedTextField(
                                value = pwSearch,
                                onValueChange = { pwSearch = it },
                                label = { Text(stringResource(R.string.settings_search_logins)) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            val q = pwSearch.trim().lowercase()
                            val filtered = vault?.entries?.filter {
                                q.isEmpty() || it.origin.lowercase().contains(q) || it.username.lowercase().contains(q)
                            }.orEmpty()
                            if (filtered.isEmpty()) {
                                Text(stringResource(R.string.settings_no_matching_logins), color = c.textMuted, fontSize = 12.sp)
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    filtered.forEach { entry ->
                                        val isRevealed = entry.id in revealedIds
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(c.bgSurface)
                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(entry.origin, color = c.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                                Text(entry.username, color = c.textSecondary, fontSize = 12.sp)
                                                Text(
                                                    text = if (isRevealed) entry.password else "••••••••••••",
                                                    color = c.textMuted,
                                                    fontSize = 11.sp
                                                )
                                                if (entry.totpSecret.isNotBlank()) {
                                                    val code = remember(totpTick, entry.totpSecret) {
                                                        com.mrala.tabyou.TotpGenerator.generateCode(entry.totpSecret)
                                                    }
                                                    val rem = remember(totpTick) {
                                                        com.mrala.tabyou.TotpGenerator.secondsRemaining()
                                                    }
                                                    if (code != null) {
                                                        Text(
                                                            text = "2FA: $code (${rem}s)",
                                                            color = c.accent,
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.SemiBold,
                                                            modifier = Modifier.clickable {
                                                                requestBiometricUnlock {
                                                                    clipboard.setText(AnnotatedString(code))
                                                                    statusText = "2FA code $code copied"
                                                                }
                                                            }
                                                        )
                                                    }
                                                }
                                            }
                                            TextButton(onClick = {
                                                if (isRevealed) {
                                                    revealedIds = revealedIds - entry.id
                                                } else {
                                                    requestBiometricUnlock {
                                                        revealedIds = revealedIds + entry.id
                                                    }
                                                }
                                            }) {
                                                Text(if (isRevealed) "Hide" else "Show", color = c.textSecondary, fontSize = 12.sp)
                                            }
                                            TextButton(onClick = {
                                                requestBiometricUnlock {
                                                    clipboard.setText(AnnotatedString(entry.password))
                                                    statusText = "Password copied for ${entry.origin}"
                                                }
                                            }) {
                                                Text(stringResource(R.string.action_copy), color = c.accent, fontSize = 12.sp)
                                            }
                                            TextButton(onClick = {
                                                vault?.removeEntry(entry.id)
                                                statusText = "Deleted login for ${entry.origin}"
                                            }) {
                                                Text(stringResource(R.string.action_delete), color = Color(0xFFF87171), fontSize = 12.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    SettingsCategory.UPDATES -> {
                        var showSecretAshes by remember { mutableStateOf(false) }
                        var showResetConfirm by remember { mutableStateOf(false) }

                        SettingsCard(stringResource(R.string.settings_about_card)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.updates_installed_version, BuildConfig.VERSION_NAME),
                                    color = c.textPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.combinedClickable(
                                        onClick = {},
                                        onLongClick = { showSecretAshes = true }
                                    )
                                )
                                SettingsStatusBadge(stringResource(R.string.badge_r8_optimized), c.accent)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Repo: github.com/Mr-ALA/tabyou-android", color = c.textSecondary, fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        statusText = "Checking GitHub Releases…"
                                        scope.launch {
                                            val res = appUpdater.checkLatestRelease()
                                            res.onSuccess { info ->
                                                latestRelease = info
                                                val newer = VersionHelper.isNewerVersion(BuildConfig.VERSION_NAME, info.tagName)
                                                statusText = if (newer) "Update available: ${info.tagName}" else "You are up to date (${info.tagName})."
                                            }.onFailure { err ->
                                                statusText = "Update check failed: ${err.message}"
                                            }
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = c.accent)
                                ) {
                                    Text(stringResource(R.string.updates_check_button))
                                }

                                val apkUrl = latestRelease?.apkDownloadUrl
                                if (apkUrl != null && VersionHelper.isNewerVersion(BuildConfig.VERSION_NAME, latestRelease!!.tagName)) {
                                    OutlinedButton(
                                        onClick = {
                                            statusText = "Downloading APK…"
                                            scope.launch {
                                                appUpdater.downloadAndInstallApk(apkUrl).onFailure { err ->
                                                    statusText = "Install failed: ${err.message}"
                                                }
                                            }
                                        }
                                    ) {
                                        Text(stringResource(R.string.settings_install_version, latestRelease!!.tagName))
                                    }
                                }
                            }
                            if (appUpdater.isDownloading) {
                                Spacer(modifier = Modifier.height(10.dp))
                                LinearProgressIndicator(
                                    progress = { appUpdater.downloadProgress },
                                    modifier = Modifier.fillMaxWidth().height(3.dp).clip(RoundedCornerShape(2.dp)),
                                    color = c.accent,
                                    trackColor = c.bgSurface
                                )
                            }
                            latestRelease?.notes?.takeIf { it.isNotBlank() }?.let { notes ->
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = notes,
                                    color = c.textSecondary,
                                    fontSize = 12.sp
                                )
                            }
                        }
                        SettingsExpandableCard(
                            title = stringResource(R.string.settings_shortcut_ref_title),
                            subtitle = stringResource(R.string.settings_shortcut_ref_sub)
                        ) {
                            val shortcuts = listOf(
                                "Ctrl+T" to "New Tab",
                                "Ctrl+W" to "Close Tab",
                                "Ctrl+Shift+T" to "Reopen Closed Tab",
                                "Ctrl+K" to "Command Palette",
                                "Ctrl+L" to "Focus Address Bar",
                                "Ctrl+F" to "Find in Page",
                                "Ctrl+R" to "Reload Page",
                                "Ctrl+B" to "Toggle Sidebar",
                                "Ctrl+\\" to "Toggle Split View",
                                "Ctrl+D" to "Bookmark Page",
                                "Ctrl+Shift+I" to "In-Page Console (Eruda)",
                                "Ctrl+," to "Open Settings",
                                "F11 / Ctrl+Shift+F" to "Focus Mode (Fullscreen)"
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                shortcuts.forEach { (keyCombo, desc) ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(desc, color = c.textSecondary, fontSize = 12.sp)
                                        Text(keyCombo, color = c.accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }

                        if (settings != null) {
                            SettingsCard(stringResource(R.string.quick_setup_title)) {
                                Text(
                                    text = stringResource(R.string.quick_setup_subtitle),
                                    color = c.textSecondary,
                                    fontSize = 12.sp
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(stringResource(R.string.settings_language_title), color = c.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                Spacer(modifier = Modifier.height(6.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    LocaleHelper.SUPPORTED_LANGUAGES.chunked(2).forEach { rowLangs ->
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                            rowLangs.forEach { lang ->
                                                val chipLabel = when (lang.tag) {
                                                    LocaleHelper.TAG_SYSTEM -> stringResource(R.string.language_system)
                                                    "en" -> stringResource(R.string.language_english)
                                                    "ar" -> stringResource(R.string.language_arabic)
                                                    else -> lang.nativeName
                                                }
                                                SelectableChip(
                                                    label = chipLabel,
                                                    selected = currentLanguageTag == lang.tag,
                                                    onClick = {
                                                        (context as? Activity)?.let { act ->
                                                            LocaleHelper.applyLanguage(act, lang.tag)
                                                        }
                                                    },
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                            if (rowLangs.size == 1) {
                                                Spacer(modifier = Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(stringResource(R.string.settings_theme_mode_short), color = c.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    AppThemeMode.entries.forEach { mode ->
                                        SelectableChip(
                                            label = mode.label,
                                            selected = settings.themeMode == mode,
                                            onClick = {
                                                settings.themeMode = mode
                                                settings.saveAndApply(state.runtime)
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                ToggleRow(
                                    title = stringResource(R.string.settings_phone_bottom_bar_quick_title),
                                    subtitle = stringResource(R.string.settings_phone_bottom_bar_quick_sub),
                                    checked = settings.phoneAddressBarAtBottom
                                ) {
                                    settings.phoneAddressBarAtBottom = it
                                    settings.saveAndApply(state.runtime)
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                OutlinedButton(
                                    onClick = { showResetConfirm = true },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(stringResource(R.string.reset_settings_button), color = Color(0xFFF87171))
                                }
                            }
                        }

                        if (showResetConfirm && settings != null) {
                            AlertDialog(
                                onDismissRequest = { showResetConfirm = false },
                                containerColor = c.bgSidebar,
                                title = {
                                    Text(
                                        stringResource(R.string.reset_settings_confirm_title),
                                        color = c.textPrimary,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                },
                                text = {
                                    Text(
                                        stringResource(R.string.reset_settings_confirm_body),
                                        color = c.textSecondary,
                                        fontSize = 13.sp
                                    )
                                },
                                confirmButton = {
                                    Button(
                                        onClick = {
                                            settings.resetPreferencesToDefaults(state.runtime)
                                            showResetConfirm = false
                                            statusText = "Settings reset to defaults."
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626))
                                    ) {
                                        Text(stringResource(R.string.action_reset))
                                    }
                                },
                                dismissButton = {
                                    TextButton(onClick = { showResetConfirm = false }) {
                                        Text(stringResource(R.string.action_cancel), color = c.textSecondary)
                                    }
                                }
                            )
                        }

                        if (showSecretAshes) {
                            AlertDialog(
                                onDismissRequest = { showSecretAshes = false },
                                containerColor = c.bgSidebar,
                                title = { Text(stringResource(R.string.settings_ashes_title, state.burnedAshes.size), color = c.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold) },
                                text = {
                                    if (state.burnedAshes.isEmpty()) {
                                        Text(stringResource(R.string.settings_ashes_empty), color = c.textMuted, fontSize = 12.sp)
                                    } else {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            state.burnedAshes.forEach { ashes ->
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(c.bgSurface)
                                                        .padding(10.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(ashes.workspaceName, color = c.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                                        Text("${ashes.tabs.size} tabs", color = c.textMuted, fontSize = 11.sp)
                                                    }
                                                    TextButton(onClick = {
                                                        state.restoreBurnedAshes(ashes.id)
                                                        showSecretAshes = false
                                                    }) {
                                                        Text(stringResource(R.string.settings_ashes_restore), color = c.accent, fontSize = 12.sp)
                                                    }
                                                    TextButton(onClick = { state.shredBurnedAshes(ashes.id) }) {
                                                        Text(stringResource(R.string.settings_ashes_shred), color = Color(0xFFF87171), fontSize = 12.sp)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                },
                                confirmButton = {
                                    TextButton(onClick = { showSecretAshes = false }) {
                                        Text(stringResource(R.string.action_close), color = c.textSecondary)
                                    }
                                }
                            )
                        }
                    }
                }
            }

            statusText?.let { msg ->
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = c.divider)
                Spacer(modifier = Modifier.height(8.dp))
                Text(msg, color = Color(0xFF34D399), fontSize = 13.sp)
            }
        }
        }

        if (isCompact) {
            if (showMobileCategoryDetail) {
                SettingsContentPane(Modifier.fillMaxSize())
            } else {
                SettingsMobileHub()
            }
        } else {
            Row(modifier = Modifier.fillMaxSize()) {
                CategoryRailVertical()
                SettingsContentPane(Modifier.weight(1f).fillMaxHeight())
            }
        }
    }
}
