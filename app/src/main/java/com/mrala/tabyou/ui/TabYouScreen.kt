package com.mrala.tabyou.ui

import android.annotation.SuppressLint
import android.view.MotionEvent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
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
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Splitscreen
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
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
import com.mrala.tabyou.FaviconCache
import com.mrala.tabyou.SidebarPanel
import com.mrala.tabyou.TabEntry
import com.mrala.tabyou.TabYouState
import com.mrala.tabyou.TabletGuard
import com.mrala.tabyou.UrlResolver
import com.mrala.tabyou.VaultSyncManager
import org.mozilla.geckoview.GeckoView

private val BgFrame = Color(0xFF0D0F15)
private val BgSidebar = Color(0xFF12151E)
private val BgSurface = Color(0xFF1C202E)
private val BgSurfaceHover = Color(0xFF252B3D)
private val AccentBlue = Color(0xFF4C8DFF)
private val DividerSubtle = Color(0xFF232838)
private val TextPrimary = Color(0xFFF1F5F9)
private val TextSecondary = Color(0xFF94A3B8)
private val TextMuted = Color(0xFF64748B)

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
            onPickDownloadFolder = onPickDownloadFolder,
            onDismiss = { state.isSettingsDialogOpen = false }
        )
    }
    val clipboard = LocalClipboardManager.current
    state.pendingContextMenu?.let { ctxData ->
        LinkContextMenuDialog(
            data = ctxData,
            onOpenNewTab = { url -> state.openNewTab(url, makePrimary = true) },
            onOpenSplitView = { url -> state.openInSplitView(url) },
            onCopyUrl = { url -> clipboard.setText(AnnotatedString(url)) },
            onDismiss = { state.pendingContextMenu = null }
        )
    }

    val sidebarOnRight = state.settings?.sidebarOnRight == true
    val showHomeButton = state.settings?.showHomeButton != false

    Row(
        modifier = modifier
            .fillMaxSize()
            .background(BgFrame)
            .systemBarsPadding()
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
        if (!sidebarOnRight) {
            AnimatedVisibility(visible = state.isSidebarVisible) {
                VerticalTabSidebar(
                    state = state,
                    onPickDownloadFolder = onPickDownloadFolder,
                    onOpenExtensionsStore = { state.isExtensionsDialogOpen = true }
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(
                    start = if (!sidebarOnRight && state.isSidebarVisible) 4.dp else 8.dp,
                    end = if (sidebarOnRight && state.isSidebarVisible) 4.dp else 8.dp,
                    bottom = 8.dp
                )
        ) {
            TopCommandBar(
                focusedTab = focusedTab,
                addressText = addressText,
                isSidebarVisible = state.isSidebarVisible,
                showHomeButton = showHomeButton,
                paneCount = state.paneCount,
                isBookmarked = state.isCurrentPageBookmarked(),
                isDefaultBrowser = isDefaultBrowser,
                extensionActions = extManager?.extensionActions?.entries?.toList().orEmpty(),
                extensionIcons = extManager?.extensionIcons.orEmpty(),
                addressFocusRequester = addressFocusRequester,
                onAddressChange = { addressText = it },
                onSubmitAddress = {
                    if (focusedTab != null) {
                        state.navigateTab(focusedTab, addressText)
                    }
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
                onHome = {
                    focusedTab?.let { state.navigateTab(it, UrlResolver.DEFAULT_HOME_URL) }
                },
                onToggleBookmark = { state.toggleBookmarkCurrent() },
                onOpenCommandPalette = { state.isCommandPaletteOpen = true },
                onToggleReader = { state.toggleReaderCurrentTab() },
                onOpenUserScripts = { state.isUserScriptsDialogOpen = true },
                onToggleConsole = { state.toggleConsoleCurrentTab() },
                onSelectPaneCount = { count -> state.setSplitPaneCount(count) },
                onOpenExtensions = { state.isExtensionsDialogOpen = true },
                onRequestDefaultBrowser = onRequestDefaultBrowser,
                onOpenSettings = { state.isSettingsDialogOpen = true }
            )

            if (focusedTab?.isLoading == true) {
                LinearProgressIndicator(
                    progress = { (focusedTab.progress.coerceIn(0, 100)) / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .clip(RoundedCornerShape(1.dp)),
                    color = AccentBlue,
                    trackColor = BgFrame
                )
            } else {
                Spacer(modifier = Modifier.height(2.dp))
            }

            BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
                val totalWidthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
                val p0 = state.getPaneTab(0)
                val p1 = state.getPaneTab(1)
                val p2 = state.getPaneTab(2)
                val p3 = state.getPaneTab(3)

                when {
                    state.paneCount == 2 && p0 != null && p1 != null -> {
                        Row(modifier = Modifier.fillMaxSize()) {
                            GeckoPane(
                                tab = p0,
                                paneIndex = 0,
                                state = state,
                                isSplitMode = true,
                                isFocused = state.activePaneIndex == 0,
                                onFocus = { state.activePaneIndex = 0 },
                                modifier = Modifier
                                    .weight(state.splitRatio.coerceIn(0.2f, 0.8f))
                                    .fillMaxHeight()
                            )
                            SplitDivider(totalWidthPx) { delta ->
                                state.splitRatio = (state.splitRatio + delta).coerceIn(0.2f, 0.8f)
                            }
                            GeckoPane(
                                tab = p1,
                                paneIndex = 1,
                                state = state,
                                isSplitMode = true,
                                isFocused = state.activePaneIndex == 1,
                                onFocus = { state.activePaneIndex = 1 },
                                modifier = Modifier
                                    .weight((1f - state.splitRatio).coerceIn(0.2f, 0.8f))
                                    .fillMaxHeight()
                            )
                        }
                    }

                    state.paneCount == 3 && p0 != null && p1 != null && p2 != null -> {
                        Row(modifier = Modifier.fillMaxSize()) {
                            GeckoPane(
                                tab = p0,
                                paneIndex = 0,
                                state = state,
                                isSplitMode = true,
                                isFocused = state.activePaneIndex == 0,
                                onFocus = { state.activePaneIndex = 0 },
                                modifier = Modifier
                                    .weight(state.splitRatio.coerceIn(0.25f, 0.75f))
                                    .fillMaxHeight()
                            )
                            SplitDivider(totalWidthPx) { delta ->
                                state.splitRatio = (state.splitRatio + delta).coerceIn(0.25f, 0.75f)
                            }
                            Column(
                                modifier = Modifier
                                    .weight((1f - state.splitRatio).coerceIn(0.25f, 0.75f))
                                    .fillMaxHeight(),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                GeckoPane(
                                    tab = p1,
                                    paneIndex = 1,
                                    state = state,
                                    isSplitMode = true,
                                    isFocused = state.activePaneIndex == 1,
                                    onFocus = { state.activePaneIndex = 1 },
                                    modifier = Modifier.weight(1f).fillMaxWidth()
                                )
                                GeckoPane(
                                    tab = p2,
                                    paneIndex = 2,
                                    state = state,
                                    isSplitMode = true,
                                    isFocused = state.activePaneIndex == 2,
                                    onFocus = { state.activePaneIndex = 2 },
                                    modifier = Modifier.weight(1f).fillMaxWidth()
                                )
                            }
                        }
                    }

                    state.paneCount >= 4 && p0 != null && p1 != null && p2 != null && p3 != null -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.weight(1f).fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                GeckoPane(
                                    tab = p0,
                                    paneIndex = 0,
                                    state = state,
                                    isSplitMode = true,
                                    isFocused = state.activePaneIndex == 0,
                                    onFocus = { state.activePaneIndex = 0 },
                                    modifier = Modifier.weight(1f).fillMaxHeight()
                                )
                                GeckoPane(
                                    tab = p1,
                                    paneIndex = 1,
                                    state = state,
                                    isSplitMode = true,
                                    isFocused = state.activePaneIndex == 1,
                                    onFocus = { state.activePaneIndex = 1 },
                                    modifier = Modifier.weight(1f).fillMaxHeight()
                                )
                            }
                            Row(
                                modifier = Modifier.weight(1f).fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                GeckoPane(
                                    tab = p2,
                                    paneIndex = 2,
                                    state = state,
                                    isSplitMode = true,
                                    isFocused = state.activePaneIndex == 2,
                                    onFocus = { state.activePaneIndex = 2 },
                                    modifier = Modifier.weight(1f).fillMaxHeight()
                                )
                                GeckoPane(
                                    tab = p3,
                                    paneIndex = 3,
                                    state = state,
                                    isSplitMode = true,
                                    isFocused = state.activePaneIndex == 3,
                                    onFocus = { state.activePaneIndex = 3 },
                                    modifier = Modifier.weight(1f).fillMaxHeight()
                                )
                            }
                        }
                    }

                    p0 != null -> {
                        GeckoPane(
                            tab = p0,
                            paneIndex = 0,
                            state = state,
                            isSplitMode = false,
                            isFocused = true,
                            onFocus = { state.activePaneIndex = 0 },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }

        if (sidebarOnRight) {
            AnimatedVisibility(visible = state.isSidebarVisible) {
                VerticalTabSidebar(
                    state = state,
                    onPickDownloadFolder = onPickDownloadFolder,
                    onOpenExtensionsStore = { state.isExtensionsDialogOpen = true }
                )
            }
        }
    }
}

@Composable
private fun VerticalTabSidebar(
    state: TabYouState,
    onPickDownloadFolder: () -> Unit,
    onOpenExtensionsStore: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(244.dp)
            .fillMaxHeight()
            .background(BgSidebar)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        // Minimal header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "TabYou",
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 17.sp
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "v${BuildConfig.VERSION_NAME}",
                    color = TextMuted,
                    fontSize = 11.sp
                )
            }
            if (state.activeSidebarPanel == SidebarPanel.TABS) {
                IconButton(
                    onClick = { state.createGroup() },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        Icons.Default.CreateNewFolder,
                        contentDescription = "New Group",
                        tint = TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Single clean icon strip: Tabs | Marks | History | Downloads
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(BgSurface)
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            SidebarIconChip(
                icon = Icons.Default.Public,
                label = "Tabs",
                selected = state.activeSidebarPanel == SidebarPanel.TABS,
                onClick = { state.activeSidebarPanel = SidebarPanel.TABS },
                modifier = Modifier.weight(1f)
            )
            SidebarIconChip(
                icon = Icons.Default.Bookmark,
                label = "Marks",
                selected = state.activeSidebarPanel == SidebarPanel.BOOKMARKS,
                onClick = { state.activeSidebarPanel = SidebarPanel.BOOKMARKS },
                modifier = Modifier.weight(1f)
            )
            SidebarIconChip(
                icon = Icons.Default.History,
                label = "Hist",
                selected = state.activeSidebarPanel == SidebarPanel.HISTORY,
                onClick = { state.activeSidebarPanel = SidebarPanel.HISTORY },
                modifier = Modifier.weight(1f)
            )
            SidebarIconChip(
                icon = Icons.Default.Download,
                label = "DLs",
                selected = state.activeSidebarPanel == SidebarPanel.DOWNLOADS,
                onClick = { state.activeSidebarPanel = SidebarPanel.DOWNLOADS },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        when (state.activeSidebarPanel) {
            SidebarPanel.TABS -> {
                Surface(
                    color = BgSurface,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { state.openNewTab() }
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 9.dp, horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "New Tab", tint = AccentBlue, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("New Tab", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                val pinnedTabs = state.tabs.filter { it.isPinned }
                val ungroupedTabs = state.tabs.filter { !it.isPinned && it.groupId == null }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (pinnedTabs.isNotEmpty()) {
                        item(key = "header-pinned") {
                            Text("PINNED", color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 4.dp))
                        }
                        items(pinnedTabs, key = { "pin-${it.id}" }) { tab ->
                            SidebarTabRow(tab = tab, state = state)
                        }
                        item(key = "div-pinned") {
                            HorizontalDivider(color = DividerSubtle, modifier = Modifier.padding(vertical = 4.dp))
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
                                    .padding(horizontal = 4.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (group.isCollapsed) Icons.Default.ExpandMore else Icons.Default.ExpandLess,
                                    contentDescription = null,
                                    tint = TextMuted,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${group.name} (${groupTabs.size})",
                                    color = TextSecondary,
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
                            Text("No bookmarks yet. Tap the star or press Ctrl+D.", color = TextMuted, fontSize = 12.sp)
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
                                Icon(Icons.Default.Bookmark, contentDescription = null, tint = AccentBlue, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(bm.title, color = TextPrimary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(bm.url, color = TextMuted, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                IconButton(onClick = { state.removeBookmark(bm.id) }, modifier = Modifier.size(20.dp)) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Remove", tint = TextSecondary, modifier = Modifier.size(14.dp))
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
                    Text("History", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    if (state.history.isNotEmpty()) {
                        Text(
                            "Clear",
                            color = AccentBlue,
                            fontSize = 12.sp,
                            modifier = Modifier.clickable { state.clearHistory() }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (state.history.isEmpty()) {
                        item {
                            Text("No history recorded yet.", color = TextMuted, fontSize = 12.sp)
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
                                Icon(Icons.Default.History, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(entry.title, color = TextPrimary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(entry.url, color = TextMuted, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
                    Text("Downloads", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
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
                Spacer(modifier = Modifier.height(6.dp))
                val downloads = state.downloadManager?.downloads.orEmpty()
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (downloads.isEmpty()) {
                        item {
                            Text("No downloads yet.", color = TextMuted, fontSize = 12.sp)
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
                                Icon(Icons.Default.Download, contentDescription = null, tint = AccentBlue, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(dl.fileName, color = TextPrimary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${dl.destinationLabel} · ${dl.status}", color = TextSecondary, fontSize = 10.sp, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        HorizontalDivider(color = DividerSubtle)
        Spacer(modifier = Modifier.height(8.dp))

        // Arc-style bottom Workspace dot switcher + Extensions button
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                state.workspaces.forEach { ws ->
                    val selected = state.activeWorkspaceId == ws.id
                    val dotColor = when (ws.id) {
                        "work" -> Color(0xFF34D399)
                        "private" -> Color(0xFFA78BFA)
                        else -> AccentBlue
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) BgSurfaceHover else Color.Transparent)
                            .clickable { state.switchWorkspace(ws.id) }
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(dotColor)
                        )
                        if (selected) {
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(ws.name, color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
            IconButton(onClick = onOpenExtensionsStore, modifier = Modifier.size(30.dp)) {
                Icon(Icons.Default.Extension, contentDescription = "Extensions", tint = TextSecondary, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun SidebarIconChip(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(7.dp))
            .background(if (selected) BgSurfaceHover else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) TextPrimary else TextMuted,
            modifier = Modifier.size(16.dp)
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SidebarTabRow(
    tab: TabEntry,
    state: TabYouState,
    indented: Boolean = false
) {
    val activePaneIdx = state.paneTabIds.take(state.paneCount).indexOf(tab.id)
    val active = activePaneIdx >= 0
    var menuExpanded by remember { mutableStateOf(false) }

    Box {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = if (indented) 10.dp else 0.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(if (active) BgSurfaceHover else Color.Transparent)
                .combinedClickable(
                    onClick = { state.selectTab(tab.id) },
                    onLongClick = { menuExpanded = true }
                )
                .padding(horizontal = 9.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val favicon = if (!tab.isSleeping) FaviconCache.getOrFetch(tab.url) else null
            if (favicon != null) {
                Image(
                    bitmap = favicon,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp).clip(RoundedCornerShape(3.dp))
                )
            } else {
                Icon(
                    imageVector = if (tab.isSleeping) Icons.Default.Bedtime else Icons.Default.Public,
                    contentDescription = null,
                    tint = if (active) AccentBlue else if (tab.isSleeping) TextMuted else TextSecondary,
                    modifier = Modifier.size(14.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = tab.title,
                color = if (active) TextPrimary else if (tab.isSleeping) TextMuted else TextSecondary,
                fontSize = 13.sp,
                fontWeight = if (active) FontWeight.Medium else FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (state.paneCount > 1 && active) {
                Surface(color = AccentBlue.copy(alpha = 0.2f), shape = RoundedCornerShape(4.dp)) {
                    Text(
                        text = "${activePaneIdx + 1}",
                        color = AccentBlue,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
            }
            if (active) {
                IconButton(
                    onClick = { state.togglePinTab(tab.id) },
                    modifier = Modifier.size(20.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PushPin,
                        contentDescription = "Pin Tab",
                        tint = if (tab.isPinned) AccentBlue else TextMuted,
                        modifier = Modifier.size(13.dp)
                    )
                }
            } else if (!tab.isSleeping) {
                IconButton(
                    onClick = { state.sleepTab(tab.id) },
                    modifier = Modifier.size(20.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Bedtime,
                        contentDescription = "Sleep Tab",
                        tint = TextMuted,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
            IconButton(
                onClick = { state.closeTab(tab.id) },
                modifier = Modifier.size(20.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close Tab",
                    tint = TextMuted,
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false },
            containerColor = BgSidebar
        ) {
            DropdownMenuItem(
                text = { Text(if (tab.isPinned) "Unpin Tab" else "Pin Tab", color = TextPrimary, fontSize = 13.sp) },
                onClick = {
                    menuExpanded = false
                    state.togglePinTab(tab.id)
                }
            )
            if (!active && !tab.isSleeping) {
                DropdownMenuItem(
                    text = { Text("Sleep Tab", color = TextPrimary, fontSize = 13.sp) },
                    onClick = {
                        menuExpanded = false
                        state.sleepTab(tab.id)
                    }
                )
            }
            if (state.paneCount > 1) {
                HorizontalDivider(color = DividerSubtle)
                for (i in 0 until state.paneCount) {
                    DropdownMenuItem(
                        text = { Text("Send to Pane ${i + 1}", color = AccentBlue, fontSize = 13.sp) },
                        onClick = {
                            menuExpanded = false
                            state.assignTabToPane(tab.id, i)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun TopCommandBar(
    focusedTab: TabEntry?,
    addressText: String,
    isSidebarVisible: Boolean,
    showHomeButton: Boolean,
    paneCount: Int,
    isBookmarked: Boolean,
    isDefaultBrowser: Boolean,
    extensionActions: List<Map.Entry<String, org.mozilla.geckoview.WebExtension.Action>>,
    extensionIcons: Map<String, ImageBitmap>,
    addressFocusRequester: FocusRequester,
    onAddressChange: (String) -> Unit,
    onSubmitAddress: () -> Unit,
    onToggleSidebar: () -> Unit,
    onBack: () -> Unit,
    onForward: () -> Unit,
    onReloadOrStop: () -> Unit,
    onHome: () -> Unit,
    onToggleBookmark: () -> Unit,
    onOpenCommandPalette: () -> Unit,
    onToggleReader: () -> Unit,
    onOpenUserScripts: () -> Unit,
    onToggleConsole: () -> Unit,
    onSelectPaneCount: (Int) -> Unit,
    onOpenExtensions: () -> Unit,
    onRequestDefaultBrowser: () -> Unit,
    onOpenSettings: () -> Unit
) {
    var moreMenuExpanded by remember { mutableStateOf(false) }
    var splitMenuExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onToggleSidebar, modifier = Modifier.size(36.dp)) {
            Icon(
                imageVector = if (isSidebarVisible) Icons.AutoMirrored.Filled.MenuOpen else Icons.Default.Menu,
                contentDescription = "Toggle Sidebar",
                tint = TextSecondary,
                modifier = Modifier.size(20.dp)
            )
        }
        IconButton(onClick = onBack, enabled = focusedTab?.canGoBack == true, modifier = Modifier.size(36.dp)) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = if (focusedTab?.canGoBack == true) TextPrimary else TextMuted.copy(alpha = 0.4f),
                modifier = Modifier.size(19.dp)
            )
        }
        IconButton(onClick = onForward, enabled = focusedTab?.canGoForward == true, modifier = Modifier.size(36.dp)) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Forward",
                tint = if (focusedTab?.canGoForward == true) TextPrimary else TextMuted.copy(alpha = 0.4f),
                modifier = Modifier.size(19.dp)
            )
        }
        IconButton(onClick = onReloadOrStop, modifier = Modifier.size(36.dp)) {
            Icon(
                imageVector = if (focusedTab?.isLoading == true) Icons.Default.Close else Icons.Default.Refresh,
                contentDescription = "Reload",
                tint = TextSecondary,
                modifier = Modifier.size(19.dp)
            )
        }
        if (showHomeButton) {
            IconButton(onClick = onHome, modifier = Modifier.size(36.dp)) {
                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = "Home",
                    tint = TextSecondary,
                    modifier = Modifier.size(19.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(6.dp))

        // Clean wider URL pill
        Row(
            modifier = Modifier
                .weight(1f)
                .height(36.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(BgSurface)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (focusedTab?.isSecure == true) Icons.Default.Lock else Icons.Default.Public,
                contentDescription = null,
                tint = if (focusedTab?.isSecure == true) Color(0xFF34D399) else TextMuted,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            BasicTextField(
                value = addressText,
                onValueChange = onAddressChange,
                singleLine = true,
                textStyle = TextStyle(color = TextPrimary, fontSize = 14.sp),
                cursorBrush = SolidColor(AccentBlue),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                keyboardActions = KeyboardActions(onGo = { onSubmitAddress() }),
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(addressFocusRequester)
            )
            IconButton(onClick = onOpenCommandPalette, modifier = Modifier.size(24.dp)) {
                Icon(Icons.Default.Search, contentDescription = "Command Palette", tint = TextMuted, modifier = Modifier.size(16.dp))
            }
            Spacer(modifier = Modifier.width(4.dp))
            IconButton(onClick = onToggleBookmark, modifier = Modifier.size(24.dp)) {
                Icon(
                    imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                    contentDescription = "Bookmark",
                    tint = if (isBookmarked) AccentBlue else TextMuted,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(6.dp))

        Box {
            IconButton(onClick = { splitMenuExpanded = true }, modifier = Modifier.size(36.dp)) {
                Icon(
                    Icons.Default.Splitscreen,
                    contentDescription = "Split Layout",
                    tint = if (paneCount > 1) AccentBlue else TextSecondary,
                    modifier = Modifier.size(19.dp)
                )
            }
            DropdownMenu(
                expanded = splitMenuExpanded,
                onDismissRequest = { splitMenuExpanded = false },
                containerColor = BgSidebar
            ) {
                listOf(
                    1 to "Single Pane",
                    2 to "2 Panes (Side-by-Side)",
                    3 to "3 Panes (1 + 2 Grid)",
                    4 to "4 Panes (2×2 Grid)"
                ).forEach { (count, label) ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = label,
                                color = if (paneCount == count) AccentBlue else TextPrimary,
                                fontSize = 13.sp,
                                fontWeight = if (paneCount == count) FontWeight.SemiBold else FontWeight.Normal
                            )
                        },
                        onClick = {
                            splitMenuExpanded = false
                            onSelectPaneCount(count)
                        }
                    )
                }
            }
        }
        extensionActions.forEach { (extId, action) ->
            val iconBmp = extensionIcons[extId]
            IconButton(onClick = { action.click() }, modifier = Modifier.size(36.dp)) {
                if (iconBmp != null) {
                    Image(
                        bitmap = iconBmp,
                        contentDescription = action.title ?: "Extension",
                        modifier = Modifier.size(20.dp).clip(RoundedCornerShape(4.dp))
                    )
                } else {
                    Icon(Icons.Default.Extension, contentDescription = action.title ?: "Extension", tint = AccentBlue, modifier = Modifier.size(19.dp))
                }
            }
        }
        IconButton(onClick = onOpenExtensions, modifier = Modifier.size(36.dp)) {
            Icon(Icons.Default.Extension, contentDescription = "Extensions", tint = TextSecondary, modifier = Modifier.size(19.dp))
        }

        Box {
            IconButton(onClick = { moreMenuExpanded = true }, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Default.MoreVert, contentDescription = "More Tools", tint = TextSecondary, modifier = Modifier.size(19.dp))
            }
            DropdownMenu(
                expanded = moreMenuExpanded,
                onDismissRequest = { moreMenuExpanded = false },
                containerColor = BgSidebar
            ) {
                DropdownMenuItem(
                    text = { Text("Command Palette (Ctrl+K)", color = TextPrimary, fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = AccentBlue) },
                    onClick = {
                        moreMenuExpanded = false
                        onOpenCommandPalette()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Reader Mode", color = TextPrimary, fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = TextSecondary) },
                    onClick = {
                        moreMenuExpanded = false
                        onToggleReader()
                    }
                )
                DropdownMenuItem(
                    text = { Text("In-Page Console (Ctrl+Shift+I)", color = TextPrimary, fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Default.Terminal, contentDescription = null, tint = TextSecondary) },
                    onClick = {
                        moreMenuExpanded = false
                        onToggleConsole()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Userscripts & Custom CSS", color = TextPrimary, fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Default.Code, contentDescription = null, tint = TextSecondary) },
                    onClick = {
                        moreMenuExpanded = false
                        onOpenUserScripts()
                    }
                )
                if (!isDefaultBrowser) {
                    DropdownMenuItem(
                        text = { Text("Set as Default Browser", color = AccentBlue, fontSize = 13.sp) },
                        leadingIcon = { Icon(Icons.Default.Public, contentDescription = null, tint = AccentBlue) },
                        onClick = {
                            moreMenuExpanded = false
                            onRequestDefaultBrowser()
                        }
                    )
                }
                HorizontalDivider(color = DividerSubtle)
                DropdownMenuItem(
                    text = { Text("Settings, Backup & Updates", color = TextPrimary, fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Default.Settings, contentDescription = null, tint = TextSecondary) },
                    onClick = {
                        moreMenuExpanded = false
                        onOpenSettings()
                    }
                )
            }
        }
    }
}

@Composable
private fun SplitDivider(
    totalWidthPx: Float,
    onDragDelta: (Float) -> Unit
) {
    Box(
        modifier = Modifier
            .width(8.dp)
            .fillMaxHeight()
            .pointerInput(totalWidthPx) {
                detectHorizontalDragGestures { _, dragAmount ->
                    onDragDelta(dragAmount / totalWidthPx)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(40.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(DividerSubtle)
        )
    }
}

@SuppressLint("ClickableViewAccessibility")
@Composable
private fun GeckoPane(
    tab: TabEntry,
    paneIndex: Int,
    state: TabYouState,
    isSplitMode: Boolean,
    isFocused: Boolean,
    onFocus: () -> Unit,
    modifier: Modifier = Modifier
) {
    val session = tab.session
    val currentOnFocus by rememberUpdatedState(onFocus)

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Black)
            .clickable { currentOnFocus() }
    ) {
        if (isSplitMode) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp)
                    .background(if (isFocused) BgSurfaceHover else BgSidebar)
                    .clickable { currentOnFocus() }
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = if (isFocused) AccentBlue else BgSurface,
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = "${paneIndex + 1}",
                        color = if (isFocused) Color.White else TextSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = tab.title,
                    color = if (isFocused) TextPrimary else TextSecondary,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (paneIndex > 0) {
                    IconButton(
                        onClick = { state.swapPanes(paneIndex, paneIndex - 1) },
                        modifier = Modifier.size(22.dp)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "Move Pane Left",
                            tint = TextSecondary,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
                if (paneIndex < state.paneCount - 1) {
                    IconButton(
                        onClick = { state.swapPanes(paneIndex, paneIndex + 1) },
                        modifier = Modifier.size(22.dp)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Move Pane Right",
                            tint = TextSecondary,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
                IconButton(
                    onClick = { state.removePane(paneIndex) },
                    modifier = Modifier.size(22.dp)
                ) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Close Pane",
                        tint = TextMuted,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(if (isFocused) AccentBlue else Color.Transparent)
            )
        }
        if (tab.url == UrlResolver.DEFAULT_HOME_URL) {
            TabYouStartPage(
                tab = tab,
                state = state,
                modifier = Modifier
                    .fillMaxSize()
                    .clickable { currentOnFocus() }
            )
        } else if (session != null) {
            AndroidView(
                factory = { context ->
                    GeckoView(context).apply {
                        setSession(session)
                        setOnTouchListener { _, event ->
                            if (event.actionMasked == MotionEvent.ACTION_DOWN) {
                                currentOnFocus()
                            }
                            false
                        }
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
            .background(BgFrame)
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
                color = TextSecondary,
                fontSize = 14.sp
            )
        }
    }
}
