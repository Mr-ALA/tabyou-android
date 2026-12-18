package com.mrala.tabyou.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.MenuOpen
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Splitscreen
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.mrala.tabyou.AppUpdater
import com.mrala.tabyou.BuildConfig
import com.mrala.tabyou.SidebarPanel
import com.mrala.tabyou.TabEntry
import com.mrala.tabyou.TabYouState
import com.mrala.tabyou.TabletGuard
import com.mrala.tabyou.UrlResolver
import com.mrala.tabyou.VaultSyncManager
import org.mozilla.geckoview.GeckoView

private val BgCanvas = Color(0xFF0F1117)
private val BgSidebar = Color(0xFF161922)
private val BgBar = Color(0xFF1B1F2B)
private val BgSurface = Color(0xFF232838)
private val AccentBlue = Color(0xFF4C8DFF)
private val BorderSubtle = Color(0xFF2B3142)

@Composable
fun TabYouBrowserScreen(
    state: TabYouState,
    vaultManager: VaultSyncManager,
    appUpdater: AppUpdater,
    isDefaultBrowser: Boolean,
    onRequestDefaultBrowser: () -> Unit,
    onPickDownloadFolder: () -> Unit,
    onExportVaultSaf: (String) -> Unit,
    onImportVaultSaf: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val focusedTab = state.focusedTab
    val focusManager = LocalFocusManager.current
    val addressFocusRequester = remember { FocusRequester() }
    var addressText by remember(focusedTab?.id, focusedTab?.url) {
        mutableStateOf(focusedTab?.url.orEmpty())
    }

    LaunchedEffect(focusedTab?.url) {
        if (focusedTab != null) {
            addressText = focusedTab.url
        }
    }

    LaunchedEffect(state.addressFocusTrigger) {
        if (state.addressFocusTrigger > 0) {
            addressFocusRequester.requestFocus()
        }
    }

    if (state.isCommandPaletteOpen) {
        CommandPaletteDialog(
            state = state,
            onDismiss = { state.isCommandPaletteOpen = false }
        )
    }

    val extManager = state.extensionManager
    extManager?.pendingInstallPrompt?.let { pending ->
        InstallExtensionDialog(
            pending = pending,
            onDecision = { allow -> extManager.resolveInstallPrompt(allow) }
        )
    }
    extManager?.activePopupSession?.let { popupSession ->
        ExtensionPopupDialog(
            session = popupSession,
            onDismiss = { extManager.closePopup() }
        )
    }
    if (state.isExtensionsDialogOpen && extManager != null) {
        ExtensionsManagerDialog(
            extensionManager = extManager,
            onOpenAmoStore = {
                state.openNewTab(UrlResolver.AMO_EXTENSIONS_URL, makePrimary = true)
            },
            onDismiss = { state.isExtensionsDialogOpen = false }
        )
    }
    if (state.isUserScriptsDialogOpen) {
        UserScriptsDialog(
            state = state,
            onDismiss = { state.isUserScriptsDialogOpen = false }
        )
    }
    if (state.isSettingsDialogOpen) {
        SettingsVaultDialog(
            state = state,
            vaultManager = vaultManager,
            appUpdater = appUpdater,
            onExportSaf = onExportVaultSaf,
            onImportSaf = onImportVaultSaf,
            onDismiss = { state.isSettingsDialogOpen = false }
        )
    }

    Row(
        modifier = modifier
            .fillMaxSize()
            .background(BgCanvas)
            .onPreviewKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown && event.isCtrlPressed) {
                    when {
                        event.isShiftPressed && event.key == Key.I -> {
                            state.toggleConsoleCurrentTab()
                            true
                        }
                        event.key == Key.T -> {
                            state.openNewTab()
                            true
                        }
                        event.key == Key.W -> {
                            state.focusedTab?.let { state.closeTab(it.id) }
                            true
                        }
                        event.key == Key.K -> {
                            state.isCommandPaletteOpen = !state.isCommandPaletteOpen
                            true
                        }
                        event.key == Key.L -> {
                            state.requestAddressFocus()
                            true
                        }
                        event.key == Key.B -> {
                            state.isSidebarVisible = !state.isSidebarVisible
                            true
                        }
                        event.key == Key.Backslash -> {
                            state.toggleSplitView()
                            true
                        }
                        event.key == Key.D -> {
                            state.toggleBookmarkCurrent()
                            true
                        }
                        else -> false
                    }
                } else {
                    false
                }
            }
    ) {
        AnimatedVisibility(visible = state.isSidebarVisible) {
            VerticalTabSidebar(
                state = state,
                isDefaultBrowser = isDefaultBrowser,
                onRequestDefaultBrowser = onRequestDefaultBrowser,
                onPickDownloadFolder = onPickDownloadFolder,
                onOpenExtensionsStore = {
                    state.isExtensionsDialogOpen = true
                }
            )
        }

        Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
            TopCommandBar(
                focusedTab = focusedTab,
                addressText = addressText,
                isSidebarVisible = state.isSidebarVisible,
                isSplitView = state.isSplitViewEnabled,
                isBookmarked = state.isCurrentPageBookmarked(),
                extensionActions = extManager?.extensionActions?.entries?.toList().orEmpty(),
                addressFocusRequester = addressFocusRequester,
                onAddressChange = { addressText = it },
                onSubmitAddress = {
                    val target = UrlResolver.resolveInputToUrl(addressText)
                    focusedTab?.session?.loadUri(target)
                    focusManager.clearFocus()
                },
                onToggleSidebar = { state.isSidebarVisible = !state.isSidebarVisible },
                onBack = { focusedTab?.session?.goBack() },
                onForward = { focusedTab?.session?.goForward() },
                onReloadOrStop = {
                    if (focusedTab?.isLoading == true) {
                        focusedTab.session?.stop()
                    } else {
                        focusedTab?.session?.reload()
                    }
                },
                onToggleBookmark = { state.toggleBookmarkCurrent() },
                onOpenCommandPalette = { state.isCommandPaletteOpen = true },
                onToggleReader = { state.toggleReaderCurrentTab() },
                onOpenUserScripts = { state.isUserScriptsDialogOpen = true },
                onToggleConsole = { state.toggleConsoleCurrentTab() },
                onToggleSplit = { state.toggleSplitView() },
                onOpenExtensions = { state.isExtensionsDialogOpen = true },
                onOpenSettings = { state.isSettingsDialogOpen = true }
            )

            if (focusedTab?.isLoading == true) {
                LinearProgressIndicator(
                    progress = { (focusedTab.progress.coerceIn(0, 100)) / 100f },
                    modifier = Modifier.fillMaxWidth().height(2.dp),
                    color = AccentBlue,
                    trackColor = BgBar
                )
            }

            BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
                val totalWidthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
                val primary = state.primaryTab
                val secondary = state.secondaryTab

                if (state.isSplitViewEnabled && primary != null && secondary != null) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        GeckoPane(
                            tab = primary,
                            isFocused = state.activePaneIndex == 0,
                            onFocus = { state.activePaneIndex = 0 },
                            modifier = Modifier
                                .weight(state.splitRatio.coerceIn(0.2f, 0.8f))
                                .fillMaxHeight()
                        )

                        Box(
                            modifier = Modifier
                                .width(6.dp)
                                .fillMaxHeight()
                                .background(BorderSubtle)
                                .pointerInput(totalWidthPx) {
                                    detectHorizontalDragGestures { _, dragAmount ->
                                        state.splitRatio = (state.splitRatio + dragAmount / totalWidthPx)
                                            .coerceIn(0.2f, 0.8f)
                                    }
                                }
                        )

                        GeckoPane(
                            tab = secondary,
                            isFocused = state.activePaneIndex == 1,
                            onFocus = { state.activePaneIndex = 1 },
                            modifier = Modifier
                                .weight((1f - state.splitRatio).coerceIn(0.2f, 0.8f))
                                .fillMaxHeight()
                        )
                    }
                } else if (primary != null) {
                    GeckoPane(
                        tab = primary,
                        isFocused = true,
                        onFocus = { state.activePaneIndex = 0 },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

@Composable
private fun VerticalTabSidebar(
    state: TabYouState,
    isDefaultBrowser: Boolean,
    onRequestDefaultBrowser: () -> Unit,
    onPickDownloadFolder: () -> Unit,
    onOpenExtensionsStore: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(264.dp)
            .fillMaxHeight()
            .background(BgSidebar)
            .border(width = 1.dp, color = BorderSubtle)
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "TabYou",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            Surface(color = BgSurface, shape = RoundedCornerShape(6.dp)) {
                Text(
                    text = "v${BuildConfig.VERSION_NAME}",
                    color = AccentBlue,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (!isDefaultBrowser) {
            Surface(
                color = BgSurface,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onRequestDefaultBrowser)
            ) {
                Text(
                    text = "Set TabYou as Default Browser",
                    color = AccentBlue,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        // Workspace selector (Default | Work | Private)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(BgBar)
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            state.workspaces.forEach { ws ->
                SidebarPanelChip(
                    label = ws.name,
                    selected = state.activeWorkspaceId == ws.id,
                    onClick = { state.switchWorkspace(ws.id) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Sidebar panel switcher: Tabs | Marks | History | DLs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(BgBar)
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            SidebarPanelChip(
                label = "Tabs",
                selected = state.activeSidebarPanel == SidebarPanel.TABS,
                onClick = { state.activeSidebarPanel = SidebarPanel.TABS },
                modifier = Modifier.weight(1f)
            )
            SidebarPanelChip(
                label = "Marks",
                selected = state.activeSidebarPanel == SidebarPanel.BOOKMARKS,
                onClick = { state.activeSidebarPanel = SidebarPanel.BOOKMARKS },
                modifier = Modifier.weight(1f)
            )
            SidebarPanelChip(
                label = "Hist",
                selected = state.activeSidebarPanel == SidebarPanel.HISTORY,
                onClick = { state.activeSidebarPanel = SidebarPanel.HISTORY },
                modifier = Modifier.weight(1f)
            )
            SidebarPanelChip(
                label = "DLs",
                selected = state.activeSidebarPanel == SidebarPanel.DOWNLOADS,
                onClick = { state.activeSidebarPanel = SidebarPanel.DOWNLOADS },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        when (state.activeSidebarPanel) {
            SidebarPanel.TABS -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = AccentBlue,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { state.openNewTab() }
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "New Tab", tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("New Tab", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Surface(
                        color = BgSurface,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { state.createGroup() }
                    ) {
                        Icon(
                            Icons.Default.CreateNewFolder,
                            contentDescription = "New Group",
                            tint = Color(0xFFCBD5E1),
                            modifier = Modifier.padding(8.dp).size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = BorderSubtle)
                Spacer(modifier = Modifier.height(8.dp))

                val pinnedTabs = state.tabs.filter { it.isPinned }
                val ungroupedTabs = state.tabs.filter { !it.isPinned && it.groupId == null }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (pinnedTabs.isNotEmpty()) {
                        item(key = "header-pinned") {
                            Text("PINNED", color = Color(0xFF64748B), fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                        }
                        items(pinnedTabs, key = { "pin-${it.id}" }) { tab ->
                            SidebarTabRow(tab = tab, state = state)
                        }
                        item(key = "div-pinned") {
                            HorizontalDivider(color = BorderSubtle, modifier = Modifier.padding(vertical = 4.dp))
                        }
                    }

                    state.groups.forEach { group ->
                        val groupTabs = state.tabs.filter { !it.isPinned && it.groupId == group.id }
                        item(key = "grp-${group.id}") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { state.toggleGroupCollapse(group.id) }
                                    .padding(horizontal = 6.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (group.isCollapsed) Icons.Default.ExpandMore else Icons.Default.ExpandLess,
                                    contentDescription = null,
                                    tint = Color(0xFF94A3B8),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${group.name} (${groupTabs.size})",
                                    color = Color(0xFF94A3B8),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        if (!group.isCollapsed) {
                            items(groupTabs, key = { "gtab-${it.id}" }) { tab ->
                                SidebarTabRow(tab = tab, state = state, indented = true)
                            }
                        }
                    }

                    items(ungroupedTabs, key = { it.id }) { tab ->
                        SidebarTabRow(tab = tab, state = state)
                    }
                }
            }

            SidebarPanel.BOOKMARKS -> {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (state.bookmarks.isEmpty()) {
                        item {
                            Text("No bookmarks yet. Tap the star icon or press Ctrl+D.", color = Color(0xFF64748B), fontSize = 12.sp)
                        }
                    } else {
                        items(state.bookmarks, key = { it.id }) { bm ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(BgSurface)
                                    .clickable { state.openNewTab(bm.url, makePrimary = true) }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Bookmark, contentDescription = null, tint = AccentBlue, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(bm.title, color = Color.White, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(bm.url, color = Color(0xFF64748B), fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                IconButton(onClick = { state.removeBookmark(bm.id) }, modifier = Modifier.size(20.dp)) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Remove", tint = Color(0xFF94A3B8), modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                    }
                }
            }

            SidebarPanel.HISTORY -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Recent History", color = Color(0xFF94A3B8), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    if (state.history.isNotEmpty()) {
                        Text(
                            "Clear",
                            color = AccentBlue,
                            fontSize = 12.sp,
                            modifier = Modifier.clickable { state.clearHistory() }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (state.history.isEmpty()) {
                        item {
                            Text("No history recorded yet.", color = Color(0xFF64748B), fontSize = 12.sp)
                        }
                    } else {
                        items(state.history, key = { it.id }) { entry ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(BgSurface)
                                    .clickable { state.openNewTab(entry.url, makePrimary = true) }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.History, contentDescription = null, tint = Color(0xFF94A3B8), modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(entry.title, color = Color.White, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(entry.url, color = Color(0xFF64748B), fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }
            SidebarPanel.DOWNLOADS -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Downloads", color = Color(0xFF94A3B8), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClick = onPickDownloadFolder)
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.FolderOpen, contentDescription = null, tint = AccentBlue, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("SAF Folder", color = AccentBlue, fontSize = 11.sp)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                val downloads = state.downloadManager?.downloads.orEmpty()
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (downloads.isEmpty()) {
                        item {
                            Text("No downloads yet. Pick a SAF folder or start downloading.", color = Color(0xFF64748B), fontSize = 12.sp)
                        }
                    } else {
                        items(downloads, key = { it.id }) { dl ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(BgSurface)
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Download, contentDescription = null, tint = AccentBlue, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(dl.fileName, color = Color.White, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${dl.destinationLabel} · ${dl.status}", color = Color(0xFF94A3B8), fontSize = 10.sp, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = BorderSubtle)
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onOpenExtensionsStore)
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Extension, contentDescription = null, tint = AccentBlue, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Extensions Store (AMO)", color = Color(0xFFE2E8F0), fontSize = 13.sp)
        }
    }
}

@Composable
private fun SidebarPanelChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (selected) BgSurface else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) Color.White else Color(0xFF94A3B8),
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

@Composable
private fun SidebarTabRow(
    tab: TabEntry,
    state: TabYouState,
    indented: Boolean = false
) {
    val isPrimary = tab.id == state.primaryTabId
    val isSecondary = state.isSplitViewEnabled && tab.id == state.secondaryTabId
    val active = isPrimary || isSecondary

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = if (indented) 10.dp else 0.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (active) BgSurface else Color.Transparent)
            .border(
                width = if (active) 1.dp else 0.dp,
                color = if (active) AccentBlue.copy(alpha = 0.5f) else Color.Transparent,
                shape = RoundedCornerShape(8.dp)
            )
            .clickable { state.selectTab(tab.id) }
            .padding(horizontal = 8.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Public,
            contentDescription = null,
            tint = if (active) AccentBlue else Color(0xFF94A3B8),
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = if (tab.isSleeping) "💤 ${tab.title}" else tab.title,
            color = if (active) Color.White else if (tab.isSleeping) Color(0xFF64748B) else Color(0xFFCBD5E1),
            fontSize = 13.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (!active && !tab.isSleeping) {
            IconButton(
                onClick = { state.sleepTab(tab.id) },
                modifier = Modifier.size(20.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Bedtime,
                    contentDescription = "Sleep Tab",
                    tint = Color(0xFF64748B),
                    modifier = Modifier.size(13.dp)
                )
            }
        }
        IconButton(
            onClick = { state.togglePinTab(tab.id) },
            modifier = Modifier.size(20.dp)
        ) {
            Icon(
                imageVector = Icons.Default.PushPin,
                contentDescription = "Pin Tab",
                tint = if (tab.isPinned) AccentBlue else Color(0xFF64748B),
                modifier = Modifier.size(13.dp)
            )
        }
        IconButton(
            onClick = { state.closeTab(tab.id) },
            modifier = Modifier.size(20.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Close Tab",
                tint = Color(0xFF94A3B8),
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
private fun TopCommandBar(
    focusedTab: TabEntry?,
    addressText: String,
    isSidebarVisible: Boolean,
    isSplitView: Boolean,
    isBookmarked: Boolean,
    extensionActions: List<Map.Entry<String, org.mozilla.geckoview.WebExtension.Action>>,
    addressFocusRequester: FocusRequester,
    onAddressChange: (String) -> Unit,
    onSubmitAddress: () -> Unit,
    onToggleSidebar: () -> Unit,
    onBack: () -> Unit,
    onForward: () -> Unit,
    onReloadOrStop: () -> Unit,
    onToggleBookmark: () -> Unit,
    onOpenCommandPalette: () -> Unit,
    onToggleReader: () -> Unit,
    onOpenUserScripts: () -> Unit,
    onToggleConsole: () -> Unit,
    onToggleSplit: () -> Unit,
    onOpenExtensions: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .background(BgBar)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onToggleSidebar) {
            Icon(
                imageVector = if (isSidebarVisible) Icons.AutoMirrored.Filled.MenuOpen else Icons.Default.Menu,
                contentDescription = "Toggle Sidebar",
                tint = Color(0xFFCBD5E1)
            )
        }
        IconButton(onClick = onBack, enabled = focusedTab?.canGoBack == true) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = if (focusedTab?.canGoBack == true) Color.White else Color(0xFF475569)
            )
        }
        IconButton(onClick = onForward, enabled = focusedTab?.canGoForward == true) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Forward",
                tint = if (focusedTab?.canGoForward == true) Color.White else Color(0xFF475569)
            )
        }
        IconButton(onClick = onReloadOrStop) {
            Icon(
                imageVector = if (focusedTab?.isLoading == true) Icons.Default.Close else Icons.Default.Refresh,
                contentDescription = "Reload",
                tint = Color(0xFFCBD5E1)
            )
        }

        Row(
            modifier = Modifier
                .weight(1f)
                .height(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(BgSurface)
                .border(1.dp, BorderSubtle, RoundedCornerShape(10.dp))
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (focusedTab?.isSecure == true) Icons.Default.Lock else Icons.Default.Public,
                contentDescription = null,
                tint = if (focusedTab?.isSecure == true) Color(0xFF34D399) else Color(0xFF94A3B8),
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            BasicTextField(
                value = addressText,
                onValueChange = onAddressChange,
                singleLine = true,
                textStyle = TextStyle(color = Color.White, fontSize = 14.sp),
                cursorBrush = SolidColor(AccentBlue),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                keyboardActions = KeyboardActions(onGo = { onSubmitAddress() }),
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(addressFocusRequester)
            )
            IconButton(onClick = onToggleBookmark, modifier = Modifier.size(24.dp)) {
                Icon(
                    imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                    contentDescription = "Bookmark",
                    tint = if (isBookmarked) AccentBlue else Color(0xFF94A3B8),
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(6.dp))

        IconButton(onClick = onOpenCommandPalette) {
            Icon(Icons.Default.Search, contentDescription = "Command Palette (Ctrl+K)", tint = Color(0xFFCBD5E1))
        }
        IconButton(onClick = onToggleReader) {
            Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = "Reader Mode", tint = Color(0xFFCBD5E1))
        }
        IconButton(onClick = onOpenUserScripts) {
            Icon(Icons.Default.Code, contentDescription = "Userscripts & CSS", tint = Color(0xFFCBD5E1))
        }
        IconButton(onClick = onToggleConsole) {
            Icon(Icons.Default.Terminal, contentDescription = "In-Page Console (Ctrl+Shift+I)", tint = Color(0xFFCBD5E1))
        }
        IconButton(onClick = onToggleSplit) {
            Icon(
                Icons.Default.Splitscreen,
                contentDescription = "Split View (Ctrl+\\)",
                tint = if (isSplitView) AccentBlue else Color(0xFFCBD5E1)
            )
        }
        extensionActions.forEach { (_, action) ->
            IconButton(onClick = { action.click() }) {
                Icon(Icons.Default.Extension, contentDescription = action.title ?: "Extension", tint = AccentBlue)
            }
        }
        IconButton(onClick = onOpenExtensions) {
            Icon(Icons.Default.Extension, contentDescription = "Extensions Manager", tint = Color(0xFFCBD5E1))
        }
        IconButton(onClick = onOpenSettings) {
            Icon(Icons.Default.Settings, contentDescription = "Settings, Vault & Updates", tint = Color(0xFFCBD5E1))
        }
    }
}

@Composable
private fun GeckoPane(
    tab: TabEntry,
    isFocused: Boolean,
    onFocus: () -> Unit,
    modifier: Modifier = Modifier
) {
    val session = tab.session
    Box(
        modifier = modifier
            .border(
                width = if (isFocused) 2.dp else 1.dp,
                color = if (isFocused) AccentBlue.copy(alpha = 0.7f) else BorderSubtle
            )
            .clickable(onClick = onFocus)
    ) {
        if (session != null) {
            AndroidView(
                factory = { context ->
                    GeckoView(context).apply {
                        setSession(session)
                    }
                },
                update = { geckoView ->
                    if (geckoView.session !== session) {
                        geckoView.setSession(session)
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
fun TabletOnlyGuardScreen(smallestWidthDp: Int) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgCanvas)
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "TabYou is Tablet-Only",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "TabYou requires a tablet-sized screen (smallestWidth >= ${TabletGuard.MIN_TABLET_SMALLEST_WIDTH_DP}dp). " +
                    "Detected smallestScreenWidthDp = ${smallestWidthDp}dp.",
                color = Color(0xFF94A3B8),
                fontSize = 14.sp
            )
        }
    }
}
