package com.mrala.tabyou.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.mrala.tabyou.AppThemeMode
import com.mrala.tabyou.AppUpdater
import com.mrala.tabyou.BuildConfig
import com.mrala.tabyou.DohPreset
import com.mrala.tabyou.HttpsOnlyMode
import com.mrala.tabyou.ReleaseInfo
import com.mrala.tabyou.SearchEnginePreset
import com.mrala.tabyou.StartupBehavior
import com.mrala.tabyou.TabYouState
import com.mrala.tabyou.TrackingLevel
import com.mrala.tabyou.VaultSyncManager
import com.mrala.tabyou.VersionHelper
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private enum class SettingsCategory(val label: String, val icon: ImageVector) {
    APPEARANCE("Appearance", Icons.Default.Palette),
    STARTUP("On Startup", Icons.Default.PowerSettingsNew),
    SEARCH("Search Engine", Icons.Default.Search),
    PRIVACY("Privacy & Security", Icons.Default.Security),
    PERFORMANCE("Performance & DLs", Icons.Default.Speed),
    BACKUP_SYNC("Backup & Sync", Icons.Default.Backup),
    UPDATES("Updates & About", Icons.Default.SystemUpdate)
}

@Composable
fun SettingsVaultDialog(
    state: TabYouState,
    vaultManager: VaultSyncManager,
    appUpdater: AppUpdater,
    onExportSaf: (String) -> Unit,
    onImportSaf: (String) -> Unit,
    onPickDownloadFolder: () -> Unit = {},
    onDismiss: () -> Unit
) {
    val settings = state.settings
    var selectedCategory by remember { mutableStateOf(SettingsCategory.APPEARANCE) }
    var statusText by remember { mutableStateOf<String?>(null) }

    // Backup/Sync local form state
    var passphrase by remember { mutableStateOf("") }
    var syncModeWebDav by remember { mutableStateOf(true) }
    var webDavUrl by remember { mutableStateOf("") }
    var webDavUser by remember { mutableStateOf("") }
    var webDavPass by remember { mutableStateOf("") }
    var gitRepoUrl by remember { mutableStateOf("") }
    var gitPat by remember { mutableStateOf("") }
    var latestRelease by remember { mutableStateOf<ReleaseInfo?>(null) }
    val scope = rememberCoroutineScope()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = Color(0xFF12151E),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxSize(0.88f)
                .border(1.dp, Color(0xFF2B3142), RoundedCornerShape(16.dp))
        ) {
            Row(modifier = Modifier.fillMaxSize()) {
                // Left Category Rail
                Column(
                    modifier = Modifier
                        .width(230.dp)
                        .fillMaxHeight()
                        .background(Color(0xFF0D0F15))
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Settings",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    SettingsCategory.entries.forEach { cat ->
                        val active = selectedCategory == cat
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) Color(0xFF1C202E) else Color.Transparent)
                                .clickable { selectedCategory = cat }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = cat.icon,
                                contentDescription = null,
                                tint = if (active) Color(0xFF4C8DFF) else Color(0xFF94A3B8),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = cat.label,
                                color = if (active) Color.White else Color(0xFFCBD5E1),
                                fontSize = 13.sp,
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }
                    }
                }

                // Right Content Area
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(24.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = selectedCategory.label,
                            color = Color.White,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Close Settings", tint = Color(0xFF94A3B8))
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = Color(0xFF232838))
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
                                    SettingsCard("Theme Mode") {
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
                                    }
                                    SettingsCard("Workspace Layout") {
                                        ToggleRow(
                                            title = "Dock Sidebar on Right",
                                            subtitle = "Place the vertical tab rail on the right edge",
                                            checked = settings.sidebarOnRight
                                        ) {
                                            settings.sidebarOnRight = it
                                            settings.saveAndApply(state.runtime)
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        ToggleRow(
                                            title = "Show Home Button",
                                            subtitle = "Display quick Start Page button in the top bar",
                                            checked = settings.showHomeButton
                                        ) {
                                            settings.showHomeButton = it
                                            settings.saveAndApply(state.runtime)
                                        }
                                    }
                                    SettingsCard("Page Font Scale (${(settings.fontSizeFactor * 100).roundToInt()}%)") {
                                        Slider(
                                            value = settings.fontSizeFactor,
                                            onValueChange = {
                                                settings.fontSizeFactor = it
                                                settings.saveAndApply(state.runtime)
                                            },
                                            valueRange = 0.75f..1.6f
                                        )
                                    }
                                }
                            }

                            SettingsCategory.STARTUP -> {
                                if (settings != null) {
                                    SettingsCard("When TabYou Starts") {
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
                                                label = { Text("Startup URL") },
                                                singleLine = true,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }
                                }
                            }

                            SettingsCategory.SEARCH -> {
                                if (settings != null) {
                                    SettingsCard("Default Search Engine") {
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
                                                label = { Text("Custom Search URL (use %s for query)") },
                                                singleLine = true,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }
                                    SettingsCard("Built-In Keyword Bangs") {
                                        Text(
                                            "!ddg (DuckDuckGo) · !g (Google) · !yt (YouTube) · !gh (GitHub) · !w (Wikipedia) · !amo (Add-ons)",
                                            color = Color(0xFF94A3B8),
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                            }

                            SettingsCategory.PRIVACY -> {
                                if (settings != null) {
                                    SettingsCard("Enhanced Tracking Protection") {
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
                                            title = "Total Cookie Protection",
                                            subtitle = "Isolate cross-site cookies per site",
                                            checked = settings.isolateCrossSiteCookies
                                        ) {
                                            settings.isolateCrossSiteCookies = it
                                            settings.saveAndApply(state.runtime)
                                        }
                                    }
                                    SettingsCard("HTTPS-Only Mode") {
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
                                    SettingsCard("Secure DNS (DNS-over-HTTPS)") {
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
                                                label = { Text("Custom DoH Resolver URL") },
                                                singleLine = true,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }
                                    SettingsCard("Site Content & Data") {
                                        ToggleRow(
                                            title = "Enable JavaScript",
                                            subtitle = "Disable for maximum hardening (may break web apps)",
                                            checked = settings.javaScriptEnabled
                                        ) {
                                            settings.javaScriptEnabled = it
                                            settings.saveAndApply(state.runtime)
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
                                                Text("Clear History")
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
                                                Text("Clear Cookies & Cache")
                                            }
                                        }
                                    }
                                }
                            }

                            SettingsCategory.PERFORMANCE -> {
                                if (settings != null) {
                                    SettingsCard("Browsing & Memory") {
                                        ToggleRow(
                                            title = "Desktop User-Agent by Default",
                                            subtitle = "Request desktop sites on new tabs",
                                            checked = settings.desktopUserAgent
                                        ) {
                                            settings.desktopUserAgent = it
                                            settings.saveAndApply(state.runtime)
                                        }
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text("Auto-Sleep Background Tabs", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            listOf(0 to "Never", 15 to "15m", 30 to "30m", 60 to "1h").forEach { (mins, lbl) ->
                                                SelectableChip(
                                                    label = lbl,
                                                    selected = settings.autoSleepMinutes == mins,
                                                    onClick = {
                                                        settings.autoSleepMinutes = mins
                                                        settings.saveAndApply(state.runtime)
                                                    },
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                        }
                                    }
                                    SettingsCard("Downloads (SAF)") {
                                        val folder = state.downloadManager?.downloadFolderUri ?: "App-private Downloads (default)"
                                        Text("Destination: $folder", color = Color(0xFF94A3B8), fontSize = 12.sp)
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Button(
                                            onClick = onPickDownloadFolder,
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4C8DFF))
                                        ) {
                                            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Choose SAF Download Folder")
                                        }
                                    }
                                }
                            }

                            SettingsCategory.BACKUP_SYNC -> {
                                SettingsCard("Zero-Knowledge Local SAF Backup (Argon2id + AES-256-GCM)") {
                                    OutlinedTextField(
                                        value = passphrase,
                                        onValueChange = { passphrase = it },
                                        label = { Text("Encryption Passphrase") },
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
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4C8DFF)),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Export .tabyou.enc")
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
                                            Text("Import .tabyou.enc")
                                        }
                                    }
                                }

                                SettingsCard("Encrypted Remote Sync (WebDAV / Git)") {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        SelectableChip("WebDAV", syncModeWebDav, { syncModeWebDav = true }, Modifier.weight(1f))
                                        SelectableChip("Git Repo", !syncModeWebDav, { syncModeWebDav = false }, Modifier.weight(1f))
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    if (syncModeWebDav) {
                                        OutlinedTextField(
                                            value = webDavUrl,
                                            onValueChange = { webDavUrl = it },
                                            label = { Text("WebDAV Folder URL") },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        OutlinedTextField(
                                            value = webDavUser,
                                            onValueChange = { webDavUser = it },
                                            label = { Text("Username") },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        OutlinedTextField(
                                            value = webDavPass,
                                            onValueChange = { webDavPass = it },
                                            label = { Text("App Password") },
                                            visualTransformation = PasswordVisualTransformation(),
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    } else {
                                        OutlinedTextField(
                                            value = gitRepoUrl,
                                            onValueChange = { gitRepoUrl = it },
                                            label = { Text("Git HTTPS Repo URL") },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        OutlinedTextField(
                                            value = gitPat,
                                            onValueChange = { gitPat = it },
                                            label = { Text("Personal Access Token (PAT)") },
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
                                                statusText = res.fold(onSuccess = { it }, onFailure = { "Sync error: ${it.message}" })
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4C8DFF)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Sync Encrypted Vault Now")
                                    }
                                }
                            }

                            SettingsCategory.UPDATES -> {
                                SettingsCard("TabYou Browser") {
                                    Text("Installed Version: v${BuildConfig.VERSION_NAME}", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Repo: github.com/Mr-ALA/tabyou-android", color = Color(0xFF94A3B8), fontSize = 12.sp)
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
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4C8DFF))
                                        ) {
                                            Text("Check for Updates")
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
                                                Text("Install ${latestRelease!!.tagName}")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    statusText?.let { msg ->
                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = Color(0xFF232838))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(msg, color = Color(0xFF34D399), fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF171B26))
            .border(1.dp, Color(0xFF252B3D), RoundedCornerShape(12.dp))
            .padding(16.dp)
    ) {
        Text(title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(10.dp))
        content()
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, color = Color(0xFFF1F5F9), fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text(subtitle, color = Color(0xFF94A3B8), fontSize = 12.sp)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SelectableChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) Color(0xFF4C8DFF).copy(alpha = 0.2f) else Color(0xFF1F2433))
            .border(
                width = 1.dp,
                color = if (selected) Color(0xFF4C8DFF) else Color(0xFF2B3142),
                shape = RoundedCornerShape(8.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) Color.White else Color(0xFFCBD5E1),
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}
