package com.mrala.tabyou.ui

import android.annotation.SuppressLint
import android.view.MotionEvent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.draganddrop.dragAndDropTarget
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.DragIndicator
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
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
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draganddrop.DragAndDropEvent
import androidx.compose.ui.draganddrop.DragAndDropTarget
import androidx.compose.ui.draganddrop.mimeTypes
import androidx.compose.ui.draganddrop.toAndroidDragEvent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.mrala.tabyou.AppThemeMode
import com.mrala.tabyou.AppUpdater
import com.mrala.tabyou.BuildConfig
import com.mrala.tabyou.ContextMenuData
import com.mrala.tabyou.DownloadManagerHelper
import com.mrala.tabyou.FaviconCache
import com.mrala.tabyou.SidebarCollapseMode
import com.mrala.tabyou.SidebarPanel
import com.mrala.tabyou.SplitLayoutMode
import com.mrala.tabyou.TabEntry
import com.mrala.tabyou.TabYouState
import com.mrala.tabyou.TabletGuard
import com.mrala.tabyou.ThemePalette
import com.mrala.tabyou.UrlResolver
import com.mrala.tabyou.VaultSyncManager
import com.mrala.tabyou.WebAppShortcutHelper
import org.mozilla.geckoview.GeckoView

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
    onImportBookmarksHtml: () -> Unit,
    onImportPasswordsCsv: () -> Unit,
    onEnterPip: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val palette = state.settings?.themePalette ?: ThemePalette.MIDNIGHT_COBALT
    val themeMode = state.settings?.themeMode ?: AppThemeMode.DARK
    val systemDark = isSystemInDarkTheme()
    val isDark = when (themeMode) {
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> systemDark
    }
    val colors = remember(palette, isDark) { paletteToColors(palette, isDark) }

    CompositionLocalProvider(LocalTabYouColors provides colors) {
        TabYouBrowserContent(
            state = state,
            vaultManager = vaultManager,
            appUpdater = appUpdater,
            isDefaultBrowser = isDefaultBrowser,
            onRequestDefaultBrowser = onRequestDefaultBrowser,
            onPickDownloadFolder = onPickDownloadFolder,
            onExportVaultSaf = onExportVaultSaf,
            onImportVaultSaf = onImportVaultSaf,
            onImportBookmarksHtml = onImportBookmarksHtml,
            onImportPasswordsCsv = onImportPasswordsCsv,
            onEnterPip = onEnterPip,
            modifier = modifier
        )
    }
}

@Composable
private fun TabYouBrowserContent(
    state: TabYouState,
    vaultManager: VaultSyncManager,
    appUpdater: AppUpdater,
    isDefaultBrowser: Boolean,
    onRequestDefaultBrowser: () -> Unit,
    onPickDownloadFolder: () -> Unit,
    onExportVaultSaf: (String) -> Unit,
    onImportVaultSaf: (String) -> Unit,
    onImportBookmarksHtml: () -> Unit,
    onImportPasswordsCsv: () -> Unit,
    onEnterPip: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val c = LocalTabYouColors.current
    val focusedTab = state.focusedTab
    val focusManager = LocalFocusManager.current
    val addressFocusRequester = remember { FocusRequester() }
    val findFocusRequester = remember { FocusRequester() }
    val ctx = androidx.compose.ui.platform.LocalContext.current
    var addressText by remember(focusedTab?.id, focusedTab?.url) {
        mutableStateOf(focusedTab?.url.orEmpty())
    }
    var isFindBarOpen by remember { mutableStateOf(false) }
    var findQuery by remember { mutableStateOf("") }
    var findStatus by remember { mutableStateOf("") }
    var isAddressFocused by remember { mutableStateOf(false) }

    fun runFind(query: String, flags: Int) {
        val session = focusedTab?.session ?: return
        if (query.isBlank()) {
            session.finder.clear()
            findStatus = ""
            return
        }
        session.finder.find(query, flags).accept({ res ->
            if (res != null) {
                findStatus = if (res.total > 0) "${res.current}/${res.total}" else "0/0"
            }
        }, {})
    }

    val paneBounds = remember { mutableStateMapOf<Int, Rect>() }
    var draggingFromPane by remember { mutableStateOf<Int?>(null) }
    var dragHoverPane by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(focusedTab?.url) {
        if (focusedTab != null) {
            addressText = focusedTab.url
        }
    }

    val autoSleepMins = state.settings?.autoSleepMinutes ?: 30
    LaunchedEffect(autoSleepMins) {
        if (autoSleepMins > 0) {
            while (true) {
                kotlinx.coroutines.delay(60_000L)
                state.sleepInactiveTabs(autoSleepMins)
            }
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
            title = extManager.activePopupTitle,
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
    if (state.isProfilesDialogOpen) {
        ProfilesManagerDialog(
            state = state,
            onDismiss = { state.isProfilesDialogOpen = false }
        )
    }
    if (state.isShieldInspectorOpen) {
        ShieldNetworkInspectorDialog(
            tab = focusedTab,
            onStartElementHider = {
                state.isShieldInspectorOpen = false
                state.startElementHiderCurrentTab()
            },
            onDismiss = { state.isShieldInspectorOpen = false }
        )
    }
    state.pendingUserScriptInstall?.let { pending ->
        AlertDialog(
            onDismissRequest = { state.pendingUserScriptInstall = null },
            containerColor = c.bgSidebar,
            title = {
                Text("Install Userscript?", color = c.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(pending.name, color = c.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    Text("Matches: ${pending.hostPattern}", color = c.accent, fontSize = 12.sp)
                    Text(
                        text = pending.scriptBody.take(260) + if (pending.scriptBody.length > 260) "…" else "",
                        color = c.textSecondary,
                        fontSize = 11.sp
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    state.addUserScript(pending.hostPattern, "", pending.scriptBody)
                    state.pendingUserScriptInstall = null
                }) {
                    Text("Install", color = c.accent, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { state.pendingUserScriptInstall = null }) {
                    Text("Cancel", color = c.textSecondary)
                }
            }
        )
    }

    val clipboard = LocalClipboardManager.current
    val curUrl = focusedTab?.url.orEmpty()
    val matchingLogins = remember(curUrl, state.passwordVault?.entries?.size) {
        if (curUrl.startsWith("http")) state.passwordVault?.findMatchingLogins(curUrl).orEmpty() else emptyList()
    }
    state.pendingContextMenu?.let { ctxData ->
        LinkContextMenuDialog(
            data = ctxData,
            pageUrl = curUrl,
            isFocusMode = state.isFocusMode,
            matchingLogins = matchingLogins,
            onOpenNewTab = { url -> state.openNewTab(url, makePrimary = true) },
            onOpenSplitView = { url -> state.openInSplitView(url) },
            onOpenQuickPeek = { url -> state.openQuickPeek(url) },
            onCopyUrl = { url -> clipboard.setText(AnnotatedString(url)) },
            onBack = { focusedTab?.session?.goBack() },
            onForward = { focusedTab?.session?.goForward() },
            onReload = { focusedTab?.session?.reload() },
            onToggleFocusMode = { state.isFocusMode = !state.isFocusMode },
            onToggleConsole = { state.toggleConsoleCurrentTab() },
            onFillLogin = { login -> state.fillLoginOnCurrentPage(login) },
            onDismiss = { state.pendingContextMenu = null }
        )
    }
    state.quickPeekSession?.let { qpSession ->
        QuickPeekDialog(
            session = qpSession,
            url = state.quickPeekUrl.orEmpty(),
            onPromoteTab = { state.promoteQuickPeek(toSplit = false) },
            onPromoteSplit = { state.promoteQuickPeek(toSplit = true) },
            onDismiss = { state.closeQuickPeek() }
        )
    }

    state.pendingLoginSelectPrompt?.let { loginPrompt ->
        AlertDialog(
            onDismissRequest = {
                state.pendingLoginSelectPrompt = null
                loginPrompt.result.complete(loginPrompt.prompt.dismiss())
            },
            containerColor = c.bgSidebar,
            title = { Text("Autofill Saved Login?", color = c.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Choose an account to fill on this page:", color = c.textSecondary, fontSize = 12.sp)
                    loginPrompt.options.forEach { opt ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(c.bgSurface)
                                .clickable {
                                    state.pendingLoginSelectPrompt = null
                                    loginPrompt.result.complete(loginPrompt.prompt.confirm(opt))
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = c.accent, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(opt.value.username.ifBlank { "(No username)" }, color = c.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                Text(opt.value.origin, color = c.textMuted, fontSize = 11.sp)
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = {
                    state.pendingLoginSelectPrompt = null
                    loginPrompt.result.complete(loginPrompt.prompt.dismiss())
                }) {
                    Text("Not Now", color = c.textSecondary)
                }
            }
        )
    }

    state.pendingLoginSavePrompt?.let { savePrompt ->
        val entry = savePrompt.options.firstOrNull()?.value
        var editableUser by remember(savePrompt) { mutableStateOf(entry?.username.orEmpty()) }
        AlertDialog(
            onDismissRequest = {
                state.pendingLoginSavePrompt = null
                savePrompt.result.complete(savePrompt.prompt.dismiss())
            },
            containerColor = c.bgSidebar,
            title = {
                Text(
                    text = if (savePrompt.isUpdate) "Update Saved Password in TabYou?" else "Save Login to TabYou Vault?",
                    color = c.textPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Site: ${entry?.origin.orEmpty()}", color = c.textSecondary, fontSize = 12.sp)
                    OutlinedTextField(
                        value = editableUser,
                        onValueChange = { editableUser = it },
                        label = { Text("Username / Email") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = if (savePrompt.isUpdate) {
                            "A different password is already saved for this account in TabYou's encrypted vault."
                        } else {
                            "Saved directly to TabYou's hardware-backed Keystore vault."
                        },
                        color = c.textMuted,
                        fontSize = 11.sp
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val opt = savePrompt.options.firstOrNull()
                    state.pendingLoginSavePrompt = null
                    if (opt != null && entry != null) {
                        val origin = entry.origin
                        val pass = entry.password
                        state.passwordVault?.addOrUpdateEntry(origin, editableUser.trim(), pass)
                        savePrompt.result.complete(savePrompt.prompt.confirm(opt))
                    } else {
                        savePrompt.result.complete(savePrompt.prompt.dismiss())
                    }
                }) {
                    Text(if (savePrompt.isUpdate) "Update" else "Save", color = c.accent, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    state.pendingLoginSavePrompt = null
                    savePrompt.result.complete(savePrompt.prompt.dismiss())
                }) {
                    Text("Not Now", color = c.textSecondary)
                }
            }
        )
    }

    val sidebarOnRight = state.settings?.sidebarOnRight == true
    val bottomAddressBar = state.settings?.bottomAddressBar == true
    val showHomeButton = state.settings?.showHomeButton != false

    val view = androidx.compose.ui.platform.LocalView.current
    LaunchedEffect(state.isFocusMode) {
        val act = view.context as? android.app.Activity ?: return@LaunchedEffect
        val controller = androidx.core.view.WindowCompat.getInsetsController(act.window, view)
        if (state.isFocusMode) {
            controller.systemBarsBehavior =
                androidx.core.view.WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(androidx.core.view.WindowInsetsCompat.Type.systemBars())
        } else {
            controller.show(androidx.core.view.WindowInsetsCompat.Type.systemBars())
        }
    }

    BackHandler(
        enabled = state.quickPeekSession != null ||
            state.pendingContextMenu != null ||
            state.isCommandPaletteOpen ||
            state.isFocusMode ||
            isFindBarOpen ||
            focusedTab?.canGoBack == true
    ) {
        when {
            state.quickPeekSession != null -> state.closeQuickPeek()
            state.pendingContextMenu != null -> state.pendingContextMenu = null
            state.isCommandPaletteOpen -> state.isCommandPaletteOpen = false
            state.isFocusMode -> state.isFocusMode = false
            isFindBarOpen -> {
                focusedTab?.session?.finder?.clear()
                isFindBarOpen = false
                findStatus = ""
            }
            focusedTab?.canGoBack == true -> focusedTab.session?.goBack()
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(c.bgFrame)
            .then(if (state.isFocusMode) Modifier else Modifier.systemBarsPadding())
    ) {
        val isCompact = maxWidth < 600.dp
        val dockBarBottom = if (isCompact) (state.settings?.phoneAddressBarAtBottom == true) else bottomAddressBar
        LaunchedEffect(isCompact) {
            state.isCompactViewport = isCompact
            if (isCompact) state.isSidebarVisible = false
        }

        Row(
            modifier = Modifier
                .fillMaxSize()
                .onPreviewKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown && event.isCtrlPressed) {
                    val pressedChar = when (event.key) {
                        Key.Backslash -> "\\"
                        else -> event.key.keyCode.toInt().let { code ->
                            android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN, code).unicodeChar
                                .takeIf { it > 0 }?.toChar()?.uppercase()
                        }
                    }
                    fun matchesAction(actionId: String): Boolean {
                        val expected = state.settings?.getShortcutKey(actionId)
                            ?: com.mrala.tabyou.BrowserSettingsState.DEFAULT_SHORTCUTS[actionId]
                        return pressedChar != null && pressedChar == expected
                    }
                    when {
                        event.isShiftPressed && event.key == Key.I -> {
                            state.toggleConsoleCurrentTab()
                            true
                        }
                        event.isShiftPressed && event.key == Key.T -> {
                            state.reopenLastClosedTab()
                            true
                        }
                        event.isShiftPressed && event.key == Key.F -> {
                            state.isFocusMode = !state.isFocusMode
                            true
                        }
                        matchesAction("new_tab") -> {
                            state.openNewTab()
                            true
                        }
                        event.key == Key.N -> {
                            WebAppShortcutHelper.openNewTabYouWindow(ctx)
                            true
                        }
                        matchesAction("close_tab") -> {
                            state.focusedTab?.let { state.closeTab(it.id) }
                            true
                        }
                        matchesAction("command_palette") -> {
                            state.isCommandPaletteOpen = !state.isCommandPaletteOpen
                            true
                        }
                        matchesAction("focus_address") -> {
                            state.requestAddressFocus()
                            true
                        }
                        matchesAction("toggle_sidebar") -> {
                            state.isSidebarVisible = !state.isSidebarVisible
                            true
                        }
                        matchesAction("toggle_split") -> {
                            state.toggleSplitView()
                            true
                        }
                        matchesAction("bookmark") -> {
                            state.toggleBookmarkCurrent()
                            true
                        }
                        matchesAction("find") -> {
                            isFindBarOpen = !isFindBarOpen
                            true
                        }
                        event.key == Key.R -> {
                            state.focusedTab?.session?.reload()
                            true
                        }
                        event.key == Key.Comma -> {
                            state.openSettingsTab()
                            true
                        }
                        else -> false
                    }
                } else if (event.type == KeyEventType.KeyDown && event.key == Key.F11) {
                    state.isFocusMode = !state.isFocusMode
                    true
                } else if (event.type == KeyEventType.KeyDown && event.key == Key.Escape && state.isFocusMode) {
                    state.isFocusMode = false
                    true
                } else if (event.type == KeyEventType.KeyDown && event.key == Key.Escape && isFindBarOpen) {
                    focusedTab?.session?.finder?.clear()
                    isFindBarOpen = false
                    findStatus = ""
                    true
                } else {
                    false
                }
            }
    ) {
        val showIconRail = !isCompact && !state.isFocusMode && !state.isSidebarVisible && state.settings?.sidebarCollapseMode == SidebarCollapseMode.ICON_RAIL
        if (!isCompact && !sidebarOnRight && !state.isFocusMode) {
            AnimatedVisibility(visible = state.isSidebarVisible) {
                VerticalTabSidebar(
                    state = state,
                    onPickDownloadFolder = onPickDownloadFolder,
                    onOpenExtensionsStore = { state.isExtensionsDialogOpen = true }
                )
            }
            AnimatedVisibility(visible = showIconRail) {
                IconRailSidebar(state = state)
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(
                    start = if (state.isFocusMode) 0.dp else if (!sidebarOnRight && state.isSidebarVisible) 4.dp else 8.dp,
                    end = if (state.isFocusMode) 0.dp else if (sidebarOnRight && state.isSidebarVisible) 4.dp else 8.dp,
                    bottom = if (state.isFocusMode) 0.dp else 8.dp
                )
        ) {
            val commandBarContent: @Composable () -> Unit = {
                TopCommandBar(
                    isCompact = isCompact,
                    focusedTab = focusedTab,
                    addressText = addressText,
                    isSidebarVisible = state.isSidebarVisible,
                    showHomeButton = showHomeButton,
                    paneCount = state.paneCount,
                    isBookmarked = state.isCurrentPageBookmarked(),
                    isDefaultBrowser = isDefaultBrowser,
                    blockedTrackersCount = focusedTab?.blockedTrackersCount ?: 0,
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
                    onAddressFocusChanged = { isAddressFocused = it },
                    onDropUrl = { dropped ->
                        val target = focusedTab
                        if (target != null) {
                            state.navigateTab(target, dropped)
                        } else {
                            state.openNewTab(dropped, makePrimary = true)
                        }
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
                    onOpenFindInPage = { isFindBarOpen = !isFindBarOpen },
                    onOpenNewWindow = { WebAppShortcutHelper.openNewTabYouWindow(ctx) },
                    onToggleFocusMode = { state.isFocusMode = !state.isFocusMode },
                    onToggleReader = { state.toggleReaderCurrentTab() },
                    onApplyReaderStyle = { theme, px -> state.applyReaderStyle(theme, px) },
                    onSaveAsPdf = { state.saveCurrentPageAsPdf() },
                    onCaptureScreenshot = { state.captureCurrentTabScreenshot() },
                    onSaveOffline = { state.saveCurrentTabToReadingList() },
                    onTranslatePage = { state.translateCurrentTab() },
                    onAddToHomeScreen = {
                        focusedTab?.let { t ->
                            WebAppShortcutHelper.pinSiteToHomeScreen(ctx, t.title, t.url)
                        }
                    },
                    onSetPlaybackSpeed = { spd -> focusedTab?.let { state.setTabPlaybackSpeed(it.id, spd) } },
                    onSetVolumeBoost = { pct -> focusedTab?.let { state.setTabVolumeBoost(it.id, pct) } },
                    onOpenUserScripts = { state.isUserScriptsDialogOpen = true },
                    onToggleConsole = { state.toggleConsoleCurrentTab() },
                    onSelectPaneCount = { count -> state.setSplitPaneCount(count) },
                    splitLayoutMode = state.splitLayoutMode,
                    onSelectSplitLayoutMode = { mode -> state.setSplitLayoutMode(mode) },
                    isCompareScrollSync = state.isCompareScrollSync,
                    onToggleCompareScrollSync = { state.isCompareScrollSync = !state.isCompareScrollSync },
                    onClickExtensionAction = { extId, fallbackAction ->
                        extManager?.triggerExtensionAction(extId, focusedTab?.session, fallbackAction)
                    },
                    onOpenExtensions = { state.isExtensionsDialogOpen = true },
                    onRequestDefaultBrowser = onRequestDefaultBrowser,
                    siteZoomPercent = focusedTab?.let { state.getSiteZoom(it.url) } ?: 100,
                    onAdjustZoom = { delta -> focusedTab?.let { state.adjustSiteZoom(it, delta) } },
                    onResetZoom = { focusedTab?.let { state.resetSiteZoom(it) } },
                    onToggleDesktopMode = { focusedTab?.let { state.toggleDesktopMode(it.id) } },
                    onToggleSiteTracking = { focusedTab?.let { state.toggleSiteTrackingProtection(it.id) } },
                    onToggleSiteJs = { focusedTab?.let { state.toggleSiteJavascript(it.id) } },
                    onOpenStorageInspector = { state.openSiteStorageInspectorCurrentTab() },
                    onOpenShieldInspector = { state.isShieldInspectorOpen = true },
                    onStartElementHider = { state.startElementHiderCurrentTab() },
                    onClearSiteData = { focusedTab?.let { state.clearCurrentSiteData(it) } },
                    onReopenClosedTab = { state.reopenLastClosedTab() },
                    onEnterPip = onEnterPip,
                    onOpenSettings = { state.openSettingsTab() }
                )
            }

            if (!state.isFocusMode && !dockBarBottom) {
                commandBarContent()
            }

            if (focusedTab?.isLoading == true) {
                LinearProgressIndicator(
                    progress = { (focusedTab.progress.coerceIn(0, 100)) / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .clip(RoundedCornerShape(1.dp)),
                    color = c.accent,
                    trackColor = c.bgFrame
                )
            } else {
                Spacer(modifier = Modifier.height(2.dp))
            }

            val suggestions = remember(isAddressFocused, addressText, focusedTab?.url) {
                if (isAddressFocused && addressText.isNotBlank() && addressText != focusedTab?.url) {
                    state.getOmniboxSuggestions(addressText)
                } else emptyList()
            }
            if (suggestions.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(c.bgSidebar)
                        .border(1.dp, c.divider, RoundedCornerShape(10.dp))
                        .padding(vertical = 4.dp)
                ) {
                    suggestions.forEach { sug ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (sug.switchTabId != null) {
                                        state.selectTab(sug.switchTabId)
                                    } else if (focusedTab != null) {
                                        state.navigateTab(focusedTab, sug.url)
                                    } else {
                                        state.openNewTab(sug.url, makePrimary = true)
                                    }
                                    focusManager.clearFocus()
                                }
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Search, contentDescription = null, tint = c.accent, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(sug.title, color = c.textPrimary, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(sug.subtitle, color = c.textMuted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(visible = isFindBarOpen) {
                LaunchedEffect(isFindBarOpen) {
                    if (isFindBarOpen) {
                        runCatching { findFocusRequester.requestFocus() }
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(c.bgSidebar)
                        .border(1.dp, c.divider, RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Search, contentDescription = null, tint = c.textMuted, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    BasicTextField(
                        value = findQuery,
                        onValueChange = {
                            findQuery = it
                            runFind(it, 0)
                        },
                        singleLine = true,
                        textStyle = TextStyle(color = c.textPrimary, fontSize = 13.sp),
                        cursorBrush = SolidColor(c.accent),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { runFind(findQuery, 0) }),
                        modifier = Modifier
                            .weight(1f)
                            .focusRequester(findFocusRequester)
                    )
                    if (findStatus.isNotEmpty()) {
                        Text(findStatus, color = c.textSecondary, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 8.dp))
                    }
                    TextButton(onClick = { runFind(findQuery, org.mozilla.geckoview.GeckoSession.FINDER_FIND_BACKWARDS) }) {
                        Text("Prev", color = c.textPrimary, fontSize = 12.sp)
                    }
                    TextButton(onClick = { runFind(findQuery, 0) }) {
                        Text("Next", color = c.accent, fontSize = 12.sp)
                    }
                    IconButton(
                        onClick = {
                            focusedTab?.session?.finder?.clear()
                            isFindBarOpen = false
                            findStatus = ""
                        },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close Find", tint = c.textMuted, modifier = Modifier.size(16.dp))
                    }
                }
            }

            BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
                val totalWidthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
                val totalHeightPx = constraints.maxHeight.toFloat().coerceAtLeast(1f)
                val p0 = state.getPaneTab(0)
                val p1 = state.getPaneTab(1)
                val p2 = state.getPaneTab(2)
                val p3 = state.getPaneTab(3)

                @Composable
                fun PaneHost(tab: TabEntry, idx: Int, paneModifier: Modifier, splitMode: Boolean) {
                    GeckoPane(
                        tab = tab,
                        paneIndex = idx,
                        state = state,
                        vaultManager = vaultManager,
                        appUpdater = appUpdater,
                        onExportVaultSaf = onExportVaultSaf,
                        onImportVaultSaf = onImportVaultSaf,
                        onPickDownloadFolder = onPickDownloadFolder,
                        onImportBookmarksHtml = onImportBookmarksHtml,
                        onImportPasswordsCsv = onImportPasswordsCsv,
                        isSplitMode = splitMode,
                        isFocused = state.activePaneIndex == idx,
                        isDragTarget = dragHoverPane == idx && draggingFromPane != null && draggingFromPane != idx,
                        onBoundsChanged = { rect -> paneBounds[idx] = rect },
                        onDragStart = { draggingFromPane = idx },
                        onDragPosition = { rootPos ->
                            val hovered = (0 until state.paneCount).firstOrNull { candidate ->
                                paneBounds[candidate]?.contains(rootPos) == true
                            }
                            dragHoverPane = hovered
                        },
                        onDragEnd = {
                            val target = dragHoverPane
                            if (target != null && target != idx) {
                                state.swapPanes(idx, target)
                            }
                            draggingFromPane = null
                            dragHoverPane = null
                        },
                        onFocus = { state.activePaneIndex = idx },
                        modifier = paneModifier
                    )
                }

                when {
                    state.paneCount == 2 && p0 != null && p1 != null -> {
                        Box(modifier = Modifier.fillMaxSize()) {
                            if (state.splitLayoutMode == SplitLayoutMode.TOP_BOTTOM) {
                                Column(modifier = Modifier.fillMaxSize()) {
                                    PaneHost(
                                        p0, 0,
                                        Modifier.weight(state.splitRatio.coerceIn(0.2f, 0.8f)).fillMaxWidth(),
                                        splitMode = true
                                    )
                                    VerticalSplitDivider(totalHeightPx) { delta ->
                                        state.splitRatio = (state.splitRatio + delta).coerceIn(0.2f, 0.8f)
                                    }
                                    PaneHost(
                                        p1, 1,
                                        Modifier.weight((1f - state.splitRatio).coerceIn(0.2f, 0.8f)).fillMaxWidth(),
                                        splitMode = true
                                    )
                                }
                            } else {
                                Row(modifier = Modifier.fillMaxSize()) {
                                    PaneHost(
                                        p0, 0,
                                        Modifier.weight(state.splitRatio.coerceIn(0.2f, 0.8f)).fillMaxHeight(),
                                        splitMode = true
                                    )
                                    SplitDivider(totalWidthPx) { delta ->
                                        state.splitRatio = (state.splitRatio + delta).coerceIn(0.2f, 0.8f)
                                    }
                                    PaneHost(
                                        p1, 1,
                                        Modifier.weight((1f - state.splitRatio).coerceIn(0.2f, 0.8f)).fillMaxHeight(),
                                        splitMode = true
                                    )
                                }
                            }
                            if (state.isCompareScrollSync) {
                                Row(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(bottom = 12.dp)
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(c.bgSidebar.copy(alpha = 0.94f))
                                        .border(1.dp, c.accent, RoundedCornerShape(20.dp))
                                        .padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text("Compare Sync", color = c.accent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                    TextButton(onClick = { state.scrollSplitCompare(-320) }) {
                                        Text("▲ Up", color = c.textPrimary, fontSize = 11.sp)
                                    }
                                    TextButton(onClick = { state.scrollSplitCompare(320) }) {
                                        Text("▼ Down", color = c.textPrimary, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }

                    state.paneCount == 3 && p0 != null && p1 != null && p2 != null -> {
                        Row(modifier = Modifier.fillMaxSize()) {
                            PaneHost(
                                p0, 0,
                                Modifier.weight(state.splitRatio.coerceIn(0.25f, 0.75f)).fillMaxHeight(),
                                splitMode = true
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
                                PaneHost(p1, 1, Modifier.weight(1f).fillMaxWidth(), splitMode = true)
                                PaneHost(p2, 2, Modifier.weight(1f).fillMaxWidth(), splitMode = true)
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
                                PaneHost(p0, 0, Modifier.weight(1f).fillMaxHeight(), splitMode = true)
                                PaneHost(p1, 1, Modifier.weight(1f).fillMaxHeight(), splitMode = true)
                            }
                            Row(
                                modifier = Modifier.weight(1f).fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                PaneHost(p2, 2, Modifier.weight(1f).fillMaxHeight(), splitMode = true)
                                PaneHost(p3, 3, Modifier.weight(1f).fillMaxHeight(), splitMode = true)
                            }
                        }
                    }

                    p0 != null -> {
                        PaneHost(p0, 0, Modifier.fillMaxSize(), splitMode = false)
                    }
                }
            }

            if (!state.isFocusMode && dockBarBottom) {
                commandBarContent()
            }
        }

        if (!isCompact && sidebarOnRight && !state.isFocusMode) {
            AnimatedVisibility(visible = showIconRail) {
                IconRailSidebar(state = state)
            }
            AnimatedVisibility(visible = state.isSidebarVisible) {
                VerticalTabSidebar(
                    state = state,
                    onPickDownloadFolder = onPickDownloadFolder,
                    onOpenExtensionsStore = { state.isExtensionsDialogOpen = true }
                )
            }
        }
        }

        if (isCompact && state.isSidebarVisible && !state.isFocusMode) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { state.isSidebarVisible = false }
            )
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .align(if (sidebarOnRight) Alignment.CenterEnd else Alignment.CenterStart)
            ) {
                VerticalTabSidebar(
                    state = state,
                    onPickDownloadFolder = onPickDownloadFolder,
                    onOpenExtensionsStore = {
                        state.isSidebarVisible = false
                        state.isExtensionsDialogOpen = true
                    }
                )
            }
        }
    }
}

@Composable
private fun IconRailSidebar(
    state: TabYouState
) {
    val c = LocalTabYouColors.current
    Column(
        modifier = Modifier
            .width(56.dp)
            .fillMaxHeight()
            .background(c.bgSidebar)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { state.isSidebarVisible = true }
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        IconButton(
            onClick = { state.openNewTab() },
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(c.bgSurface)
        ) {
            Icon(Icons.Default.Add, contentDescription = "New Tab", tint = c.accent, modifier = Modifier.size(18.dp))
        }
        HorizontalDivider(color = c.divider)
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            items(state.tabs, key = { "rail-${it.id}" }) { tab ->
                val active = state.focusedTab?.id == tab.id
                val favicon = if (!tab.isSleeping) FaviconCache.getOrFetch(tab.url) else null
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (active) c.bgSurfaceHover else Color.Transparent)
                        .border(
                            width = if (active) 1.dp else 0.dp,
                            color = if (active) c.accent else Color.Transparent,
                            shape = RoundedCornerShape(10.dp)
                        )
                        .clickable { state.selectTab(tab.id) },
                    contentAlignment = Alignment.Center
                ) {
                    if (favicon != null) {
                        Image(
                            bitmap = favicon,
                            contentDescription = tab.title,
                            modifier = Modifier.size(18.dp).clip(RoundedCornerShape(4.dp))
                        )
                    } else {
                        Icon(
                            imageVector = when {
                                tab.url == UrlResolver.SETTINGS_URL -> Icons.Default.Settings
                                tab.isSleeping -> Icons.Default.Bedtime
                                else -> Icons.Default.Public
                            },
                            contentDescription = tab.title,
                            tint = if (active) c.accent else c.textSecondary,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun VerticalTabSidebar(
    state: TabYouState,
    onPickDownloadFolder: () -> Unit,
    onOpenExtensionsStore: () -> Unit
) {
    val c = LocalTabYouColors.current
    val sidebarWidth = if (state.settings?.compactSidebar == true) 200.dp else 244.dp
    Column(
        modifier = Modifier
            .width(sidebarWidth)
            .fillMaxHeight()
            .background(c.bgSidebar)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "TabYou",
                    color = c.textPrimary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 17.sp
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "v${BuildConfig.VERSION_NAME}",
                    color = c.textMuted,
                    fontSize = 11.sp
                )
                state.profileManager?.activeProfile?.let { prof ->
                    Spacer(modifier = Modifier.width(8.dp))
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(c.bgSurface)
                            .border(1.dp, Color(prof.colorHex).copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                            .clickable { state.isProfilesDialogOpen = true }
                            .padding(horizontal = 7.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(Color(prof.colorHex))
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = prof.name,
                            color = c.textPrimary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            if (state.activeSidebarPanel == SidebarPanel.TABS) {
                IconButton(
                    onClick = { state.createGroup() },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        Icons.Default.CreateNewFolder,
                        contentDescription = "New Group",
                        tint = c.textSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(c.bgSurface)
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            SidebarIconChip(Icons.Default.Public, "Tabs", state.activeSidebarPanel == SidebarPanel.TABS, { state.activeSidebarPanel = SidebarPanel.TABS }, Modifier.weight(1f))
            SidebarIconChip(Icons.Default.Bookmark, "Marks", state.activeSidebarPanel == SidebarPanel.BOOKMARKS, { state.activeSidebarPanel = SidebarPanel.BOOKMARKS }, Modifier.weight(1f))
            SidebarIconChip(Icons.Default.History, "Hist", state.activeSidebarPanel == SidebarPanel.HISTORY, { state.activeSidebarPanel = SidebarPanel.HISTORY }, Modifier.weight(1f))
            SidebarIconChip(Icons.Default.Download, "DLs", state.activeSidebarPanel == SidebarPanel.DOWNLOADS, { state.activeSidebarPanel = SidebarPanel.DOWNLOADS }, Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(10.dp))

        when (state.activeSidebarPanel) {
            SidebarPanel.TABS -> {
                Surface(
                    color = c.bgSurface,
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
                        Icon(Icons.Default.Add, contentDescription = "New Tab", tint = c.accent, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("New Tab", color = c.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                var tabSearchQuery by remember { mutableStateOf("") }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(c.bgSurface)
                        .border(1.dp, c.divider, RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = c.textMuted,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (tabSearchQuery.isEmpty()) {
                            Text("Filter tabs…", color = c.textMuted, fontSize = 12.sp)
                        }
                        BasicTextField(
                            value = tabSearchQuery,
                            onValueChange = { tabSearchQuery = it },
                            singleLine = true,
                            textStyle = TextStyle(color = c.textPrimary, fontSize = 12.sp),
                            cursorBrush = SolidColor(c.accent),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (tabSearchQuery.isNotEmpty()) {
                        IconButton(onClick = { tabSearchQuery = "" }, modifier = Modifier.size(20.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Clear filter", tint = c.textMuted, modifier = Modifier.size(13.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                val qLower = tabSearchQuery.trim().lowercase()
                fun matchesTabQuery(t: TabEntry): Boolean =
                    qLower.isEmpty() || t.title.lowercase().contains(qLower) || t.url.lowercase().contains(qLower)

                val splitMemberIds = state.splitUnits.flatMap { it.tabIds }.toSet()
                val pinnedTabs = state.tabs.filter { it.isPinned && it.id !in splitMemberIds && matchesTabQuery(it) }
                val ungroupedTabs = state.tabs.filter { !it.isPinned && it.groupId == null && it.id !in splitMemberIds && matchesTabQuery(it) }

                val tabBounds = remember { mutableStateMapOf<String, Rect>() }
                val groupBounds = remember { mutableStateMapOf<String, Rect>() }
                var draggingTabId by remember { mutableStateOf<String?>(null) }
                var dragTargetTabId by remember { mutableStateOf<String?>(null) }
                var dragTargetGroupId by remember { mutableStateOf<String?>(null) }

                fun updateSidebarDrag(cursor: Offset) {
                    val src = draggingTabId ?: return
                    dragTargetGroupId = groupBounds.entries.firstOrNull { (_, r) -> r.contains(cursor) }?.key
                    dragTargetTabId = if (dragTargetGroupId == null) {
                        tabBounds.entries.firstOrNull { (id, r) -> id != src && r.contains(cursor) }?.key
                    } else null
                }

                fun finishSidebarDrag() {
                    val src = draggingTabId
                    val targetGrp = dragTargetGroupId
                    val targetTab = dragTargetTabId
                    if (src != null) {
                        if (targetGrp != null) {
                            state.moveTabToGroup(src, targetGrp)
                        } else if (targetTab != null) {
                            state.reorderTab(src, targetTab)
                        }
                    }
                    draggingTabId = null
                    dragTargetTabId = null
                    dragTargetGroupId = null
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (state.splitUnits.isNotEmpty()) {
                        items(state.splitUnits, key = { "split-${it.id}" }) { unit ->
                            val isUnitActive = state.activeSplitUnitId == unit.id
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isUnitActive) c.bgSurface else c.bgFrame)
                                    .border(
                                        width = 1.dp,
                                        color = if (isUnitActive) c.accent.copy(alpha = 0.7f) else c.divider,
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable { state.selectSplitUnit(unit.id) }
                                    .padding(6.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Splitscreen, contentDescription = null, tint = c.accent, modifier = Modifier.size(13.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Split Group (${unit.tabIds.size})",
                                            color = if (isUnitActive) c.accent else c.textSecondary,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                                unit.tabIds.forEach { tid ->
                                    val member = state.tabs.firstOrNull { it.id == tid }
                                    if (member != null) {
                                        SidebarTabRow(tab = member, state = state, indented = false)
                                    }
                                }
                            }
                        }
                    }

                    if (pinnedTabs.isNotEmpty()) {
                        item(key = "header-pinned") {
                            Text("PINNED", color = c.textMuted, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 4.dp))
                        }
                        items(pinnedTabs, key = { "pin-${it.id}" }) { tab ->
                            SidebarTabRow(tab = tab, state = state)
                        }
                        item(key = "div-pinned") {
                            HorizontalDivider(color = c.divider, modifier = Modifier.padding(vertical = 4.dp))
                        }
                    }

                    state.groups.forEach { group ->
                        val groupTabs = state.tabs.filter { !it.isPinned && it.groupId == group.id && it.id !in splitMemberIds && matchesTabQuery(it) }
                        item(key = "grp-${group.id}") {
                            var groupMenuExpanded by remember { mutableStateOf(false) }
                            var renameDialogOpen by remember { mutableStateOf(false) }
                            var renameInput by remember(group.name) { mutableStateOf(group.name) }

                            Box {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .onGloballyPositioned { coords ->
                                            groupBounds[group.id] = coords.boundsInRoot()
                                        }
                                        .clip(RoundedCornerShape(6.dp))
                                        .then(
                                            if (dragTargetGroupId == group.id) {
                                                Modifier.border(1.dp, c.accent, RoundedCornerShape(6.dp))
                                            } else Modifier
                                        )
                                        .combinedClickable(
                                            onClick = { state.toggleGroupCollapse(group.id) },
                                            onLongClick = { groupMenuExpanded = true }
                                        )
                                        .padding(horizontal = 4.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (group.isCollapsed) Icons.Default.ExpandMore else Icons.Default.ExpandLess,
                                        contentDescription = null,
                                        tint = c.textMuted,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "${group.name} (${groupTabs.size})",
                                        color = c.textSecondary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = { groupMenuExpanded = true },
                                        modifier = Modifier.size(20.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.MoreVert,
                                            contentDescription = "Group options",
                                            tint = c.textMuted,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                                DropdownMenu(
                                    expanded = groupMenuExpanded,
                                    onDismissRequest = { groupMenuExpanded = false },
                                    containerColor = c.bgSidebar
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Rename Group", color = c.textPrimary, fontSize = 13.sp) },
                                        onClick = {
                                            groupMenuExpanded = false
                                            renameInput = group.name
                                            renameDialogOpen = true
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("New Tab in Group", color = c.textPrimary, fontSize = 13.sp) },
                                        onClick = {
                                            groupMenuExpanded = false
                                            state.openNewTab(groupId = group.id, makePrimary = true)
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Ungroup Tabs", color = c.textSecondary, fontSize = 13.sp) },
                                        onClick = {
                                            groupMenuExpanded = false
                                            state.ungroupTabs(group.id)
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Delete Group (Close Tabs)", color = Color(0xFFF87171), fontSize = 13.sp) },
                                        onClick = {
                                            groupMenuExpanded = false
                                            state.deleteGroup(group.id)
                                        }
                                    )
                                }
                            }

                            if (renameDialogOpen) {
                                AlertDialog(
                                    onDismissRequest = { renameDialogOpen = false },
                                    containerColor = c.bgSidebar,
                                    title = { Text("Rename Group", color = c.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold) },
                                    text = {
                                        OutlinedTextField(
                                            value = renameInput,
                                            onValueChange = { renameInput = it },
                                            singleLine = true,
                                            label = { Text("Group name") }
                                        )
                                    },
                                    confirmButton = {
                                        TextButton(onClick = {
                                            state.renameGroup(group.id, renameInput)
                                            renameDialogOpen = false
                                        }) {
                                            Text("Save", color = c.accent)
                                        }
                                    },
                                    dismissButton = {
                                        TextButton(onClick = { renameDialogOpen = false }) {
                                            Text("Cancel", color = c.textSecondary)
                                        }
                                    }
                                )
                            }
                        }
                        if (!group.isCollapsed) {
                            items(groupTabs, key = { "gtab-${it.id}" }) { tab ->
                                SidebarTabRow(
                                    tab = tab,
                                    state = state,
                                    indented = true,
                                    isDragTarget = dragTargetTabId == tab.id,
                                    onBoundsChanged = { tabBounds[tab.id] = it },
                                    onDragStart = { draggingTabId = tab.id },
                                    onDragPosition = { updateSidebarDrag(it) },
                                    onDragEnd = { finishSidebarDrag() }
                                )
                            }
                        }
                    }

                    items(ungroupedTabs, key = { it.id }) { tab ->
                        SidebarTabRow(
                            tab = tab,
                            state = state,
                            isDragTarget = dragTargetTabId == tab.id,
                            onBoundsChanged = { tabBounds[tab.id] = it },
                            onDragStart = { draggingTabId = tab.id },
                            onDragPosition = { updateSidebarDrag(it) },
                            onDragEnd = { finishSidebarDrag() }
                        )
                    }
                }
            }

            SidebarPanel.BOOKMARKS -> {
                var showReadingList by remember { mutableStateOf(false) }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (!showReadingList) c.accent.copy(alpha = 0.2f) else c.bgSurface)
                            .clickable { showReadingList = false }
                            .padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Bookmarks", color = if (!showReadingList) c.accent else c.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (showReadingList) c.accent.copy(alpha = 0.2f) else c.bgSurface)
                            .clickable { showReadingList = true }
                            .padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Reading (${state.readingList.size})", color = if (showReadingList) c.accent else c.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (showReadingList) {
                        if (state.readingList.isEmpty()) {
                            item {
                                Text("No offline pages saved yet. Use ⋮ → Save for Offline Reading.", color = c.textMuted, fontSize = 12.sp)
                            }
                        } else {
                            items(state.readingList, key = { it.id }) { rl ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(c.bgSurface)
                                        .clickable { state.openReadingListItem(rl) }
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = c.accent, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(rl.title, color = c.textPrimary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("Offline · ${rl.url}", color = c.textMuted, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    IconButton(onClick = { state.removeReadingListItem(rl) }, modifier = Modifier.size(20.dp)) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = "Remove", tint = c.textSecondary, modifier = Modifier.size(14.dp))
                                    }
                                }
                            }
                        }
                    } else if (state.bookmarks.isEmpty()) {
                        item {
                            Text("No bookmarks yet. Tap the star or press Ctrl+D.", color = c.textMuted, fontSize = 12.sp)
                        }
                    } else {
                        items(state.bookmarks, key = { it.id }) { bm ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(c.bgSurface)
                                    .clickable { state.openNewTab(bm.url, makePrimary = true) }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Bookmark, contentDescription = null, tint = c.accent, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(bm.title, color = c.textPrimary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(bm.url, color = c.textMuted, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                IconButton(onClick = { state.removeBookmark(bm.id) }, modifier = Modifier.size(20.dp)) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Remove", tint = c.textSecondary, modifier = Modifier.size(14.dp))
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
                    Text("History", color = c.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    if (state.history.isNotEmpty()) {
                        Text(
                            "Clear",
                            color = c.accent,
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
                            Text("No history recorded yet.", color = c.textMuted, fontSize = 12.sp)
                        }
                    } else {
                        items(state.history, key = { it.id }) { entry ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(c.bgSurface)
                                    .clickable { state.openNewTab(entry.url, makePrimary = true) }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.History, contentDescription = null, tint = c.textSecondary, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(entry.title, color = c.textPrimary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(entry.url, color = c.textMuted, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
                    Text("Downloads", color = c.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (state.downloadManager?.downloads?.isNotEmpty() == true) {
                            Text(
                                text = "Clear",
                                color = c.textMuted,
                                fontSize = 11.sp,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { state.downloadManager.clearCompleted() }
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable(onClick = onPickDownloadFolder)
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.FolderOpen, contentDescription = null, tint = c.accent, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("SAF Folder", color = c.accent, fontSize = 11.sp)
                        }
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
                            Text("No downloads yet.", color = c.textMuted, fontSize = 12.sp)
                        }
                    } else {
                        items(downloads, key = { it.id }) { dl ->
                            val isCompleted = dl.status == "Completed"
                            val isFailed = dl.status.startsWith("Failed")
                            val sizeLabel = DownloadManagerHelper.formatSize(dl.bytesWritten)
                            val metaText = buildString {
                                append(dl.destinationLabel)
                                if (sizeLabel.isNotEmpty()) append(" · $sizeLabel")
                                append(" · ${dl.status}")
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(c.bgSurface)
                                    .then(
                                        if (isCompleted && dl.localUri != null) {
                                            Modifier.clickable { state.downloadManager?.openDownload(dl) }
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Download, contentDescription = null, tint = c.accent, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(dl.fileName, color = c.textPrimary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(metaText, color = c.textSecondary, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    if (isCompleted && dl.localUri != null) {
                                        Text(
                                            text = "Open",
                                            color = c.accent,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .clickable { state.downloadManager?.openDownload(dl) }
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    } else if (isFailed) {
                                        Text(
                                            text = "Retry",
                                            color = c.accent,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .clickable { state.openNewTab(dl.url, makePrimary = true) }
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                if (dl.status.startsWith("Downloading")) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    LinearProgressIndicator(
                                        modifier = Modifier.fillMaxWidth().height(2.dp),
                                        color = c.accent,
                                        trackColor = c.bgFrame
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        HorizontalDivider(color = c.divider)
        Spacer(modifier = Modifier.height(8.dp))

        var showNewWorkspaceDialog by remember { mutableStateOf(false) }
        var newWsName by remember { mutableStateOf("") }
        var newWsColor by remember { mutableStateOf(0xFF4C8DFFL) }
        var newWsPrivate by remember { mutableStateOf(false) }

        val pm = state.profileManager
        val ctx = androidx.compose.ui.platform.LocalContext.current
        var profileActionTarget by remember { mutableStateOf<com.mrala.tabyou.BrowserProfile?>(null) }
        var profileConfirmDelete by remember { mutableStateOf<com.mrala.tabyou.BrowserProfile?>(null) }

        fun switchProfileWithOptionalLock(prof: com.mrala.tabyou.BrowserProfile) {
            if (pm == null || prof.id == pm.activeProfileId) return
            val act = ctx as? androidx.fragment.app.FragmentActivity
            if (!prof.requireBiometric || act == null) {
                state.switchProfile(prof.id)
                return
            }
            val executor = androidx.core.content.ContextCompat.getMainExecutor(ctx)
            val prompt = androidx.biometric.BiometricPrompt(
                act,
                executor,
                object : androidx.biometric.BiometricPrompt.AuthenticationCallback() {
                    override fun onAuthenticationSucceeded(result: androidx.biometric.BiometricPrompt.AuthenticationResult) {
                        state.switchProfile(prof.id)
                    }
                }
            )
            val info = androidx.biometric.BiometricPrompt.PromptInfo.Builder()
                .setTitle("Unlock Profile: ${prof.name}")
                .setSubtitle("Verify your identity to switch to this profile")
                .setAllowedAuthenticators(
                    androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG or
                        androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
                )
                .build()
            prompt.authenticate(info)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                pm?.profiles?.forEach { prof ->
                    val selected = pm.activeProfileId == prof.id
                    val dotColor = Color(prof.colorHex)
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) c.bgSurfaceHover else Color.Transparent)
                            .combinedClickable(
                                onClick = { switchProfileWithOptionalLock(prof) },
                                onLongClick = { profileActionTarget = prof }
                            )
                            .padding(horizontal = 7.dp, vertical = 6.dp),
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
                            Text(prof.name, color = c.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.Medium, maxLines = 1)
                        }
                    }
                }
                IconButton(onClick = { state.isProfilesDialogOpen = true }, modifier = Modifier.size(26.dp)) {
                    Icon(Icons.Default.Add, contentDescription = "Manage Profiles", tint = c.textMuted, modifier = Modifier.size(15.dp))
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { state.burnWorkspace(state.activeWorkspaceId) }, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Default.Whatshot, contentDescription = "Burn Workspace", tint = Color(0xFFF87171), modifier = Modifier.size(16.dp))
                }
                IconButton(onClick = onOpenExtensionsStore, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Default.Extension, contentDescription = "Extensions", tint = c.textSecondary, modifier = Modifier.size(16.dp))
                }
            }
        }

        profileActionTarget?.let { target ->
            var editName by remember(target.id) { mutableStateOf(target.name) }
            var editColor by remember(target.id) { mutableStateOf(target.colorHex) }
            var editBio by remember(target.id) { mutableStateOf(target.requireBiometric) }
            AlertDialog(
                onDismissRequest = { profileActionTarget = null },
                containerColor = c.bgSidebar,
                title = { Text("Edit Profile: ${target.name}", color = c.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = editName,
                            onValueChange = { editName = it },
                            label = { Text("Profile Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            listOf(0xFF4C8DFFL, 0xFF34D399L, 0xFFA78BFAL, 0xFFF43F5EL, 0xFFF59E0BL).forEach { hex ->
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(Color(hex))
                                        .border(2.dp, if (editColor == hex) Color.White else Color.Transparent, CircleShape)
                                        .clickable { editColor = hex }
                                )
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            androidx.compose.material3.Switch(
                                checked = editBio,
                                onCheckedChange = { editBio = it }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Require Biometric / PIN Lock", color = c.textSecondary, fontSize = 12.sp)
                        }
                        if (target.id != "default") {
                            TextButton(onClick = {
                                profileActionTarget = null
                                profileConfirmDelete = target
                            }) {
                                Text("Delete Profile…", color = Color(0xFFF87171), fontSize = 12.sp)
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        pm?.updateProfile(target.id, editName, editColor, editBio)
                        profileActionTarget = null
                    }) {
                        Text("Save", color = c.accent, fontWeight = FontWeight.SemiBold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { profileActionTarget = null }) {
                        Text("Cancel", color = c.textSecondary)
                    }
                }
            )
        }

        profileConfirmDelete?.let { target ->
            AlertDialog(
                onDismissRequest = { profileConfirmDelete = null },
                containerColor = c.bgSidebar,
                title = { Text("Delete Profile \"${target.name}\"?", color = c.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold) },
                text = {
                    Text(
                        "This will permanently delete this profile's tabs, bookmarks, history, settings, and Keystore vault logins.",
                        color = c.textSecondary,
                        fontSize = 12.sp
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        val wasActive = pm?.activeProfileId == target.id
                        pm?.deleteProfile(target.id)
                        profileConfirmDelete = null
                        if (wasActive) state.onRequestProfileSwitch?.invoke("default")
                    }) {
                        Text("Delete", color = Color(0xFFF87171), fontWeight = FontWeight.SemiBold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { profileConfirmDelete = null }) {
                        Text("Cancel", color = c.textSecondary)
                    }
                }
            )
        }

        if (showNewWorkspaceDialog) {
            AlertDialog(
                onDismissRequest = { showNewWorkspaceDialog = false },
                containerColor = c.bgSidebar,
                title = { Text("New Workspace", color = c.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = newWsName,
                            onValueChange = { newWsName = it },
                            label = { Text("Workspace Name") },
                            singleLine = true
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(0xFF4C8DFFL, 0xFF34D399L, 0xFFA78BFAL, 0xFFF43F5EL, 0xFFF59E0BL).forEach { hex ->
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(Color(hex))
                                        .border(
                                            width = if (newWsColor == hex) 2.dp else 0.dp,
                                            color = Color.White,
                                            shape = CircleShape
                                        )
                                        .clickable { newWsColor = hex }
                                )
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Private (Ephemeral)", color = c.textSecondary, fontSize = 13.sp, modifier = Modifier.weight(1f))
                            TextButton(onClick = { newWsPrivate = !newWsPrivate }) {
                                Text(if (newWsPrivate) "ON" else "OFF", color = c.accent)
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        state.createWorkspace(newWsName, newWsColor, newWsPrivate)
                        newWsName = ""
                        newWsPrivate = false
                        showNewWorkspaceDialog = false
                    }) {
                        Text("Create", color = c.accent)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showNewWorkspaceDialog = false }) {
                        Text("Cancel", color = c.textSecondary)
                    }
                }
            )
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
    val c = LocalTabYouColors.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(7.dp))
            .background(if (selected) c.bgSurfaceHover else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) c.textPrimary else c.textMuted,
            modifier = Modifier.size(16.dp)
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SidebarTabRow(
    tab: TabEntry,
    state: TabYouState,
    indented: Boolean = false,
    isDragTarget: Boolean = false,
    onBoundsChanged: ((Rect) -> Unit)? = null,
    onDragStart: (() -> Unit)? = null,
    onDragPosition: ((Offset) -> Unit)? = null,
    onDragEnd: (() -> Unit)? = null
) {
    val c = LocalTabYouColors.current
    val ownerUnit = state.findSplitUnitForTab(tab.id)
    val activePaneIdx = if (ownerUnit != null && state.activeSplitUnitId == ownerUnit.id) {
        ownerUnit.tabIds.indexOf(tab.id)
    } else -1
    val active = if (ownerUnit != null) {
        state.activeSplitUnitId == ownerUnit.id && activePaneIdx >= 0
    } else {
        state.activeSplitUnitId == null && state.activeSingleTabId == tab.id
    }
    var menuExpanded by remember { mutableStateOf(false) }
    var rowBounds by remember { mutableStateOf(Rect.Zero) }

    Box {
        val isTreeChild = indented || (tab.parentTabId != null && state.settings?.treeStyleTabsEnabled != false)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = if (isTreeChild) 14.dp else 0.dp)
                .onGloballyPositioned { coords ->
                    val rect = coords.boundsInRoot()
                    rowBounds = rect
                    onBoundsChanged?.invoke(rect)
                }
                .clip(RoundedCornerShape(9.dp))
                .then(
                    if (isDragTarget) Modifier.border(1.dp, c.accent, RoundedCornerShape(9.dp)) else Modifier
                )
                .background(if (active) c.bgSurfaceHover else Color.Transparent)
                .combinedClickable(
                    onClick = { state.selectTab(tab.id) },
                    onLongClick = { menuExpanded = true }
                )
                .padding(horizontal = 9.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onDragStart != null && onDragPosition != null && onDragEnd != null) {
                var dragCursor by remember { mutableStateOf(Offset.Zero) }
                Icon(
                    imageVector = Icons.Default.DragIndicator,
                    contentDescription = "Drag to reorder",
                    tint = c.textMuted,
                    modifier = Modifier
                        .size(14.dp)
                        .pointerInput(tab.id) {
                            detectDragGestures(
                                onDragStart = { localOffset ->
                                    dragCursor = rowBounds.topLeft + localOffset
                                    onDragStart()
                                    onDragPosition(dragCursor)
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    dragCursor += dragAmount
                                    onDragPosition(dragCursor)
                                },
                                onDragEnd = { onDragEnd() },
                                onDragCancel = { onDragEnd() }
                            )
                        }
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            val favicon = if (!tab.isSleeping) FaviconCache.getOrFetch(tab.url) else null
            if (favicon != null) {
                Image(
                    bitmap = favicon,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp).clip(RoundedCornerShape(3.dp))
                )
            } else {
                Icon(
                    imageVector = when {
                        tab.url == UrlResolver.SETTINGS_URL -> Icons.Default.Settings
                        tab.isSleeping -> Icons.Default.Bedtime
                        else -> Icons.Default.Public
                    },
                    contentDescription = null,
                    tint = if (active) c.accent else if (tab.isSleeping) c.textMuted else c.textSecondary,
                    modifier = Modifier.size(14.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = tab.title,
                color = if (active) c.textPrimary else if (tab.isSleeping) c.textMuted else c.textSecondary,
                fontSize = 13.sp,
                fontWeight = if (active) FontWeight.Medium else FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (tab.isAudioPlaying) {
                IconButton(
                    onClick = { state.toggleMuteTab(tab.id) },
                    modifier = Modifier.size(20.dp)
                ) {
                    Icon(
                        imageVector = if (tab.isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = if (tab.isMuted) "Unmute Tab" else "Mute Tab",
                        tint = if (tab.isMuted) Color(0xFFF87171) else c.accent,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
            if (state.paneCount > 1 && active) {
                Surface(color = c.accent.copy(alpha = 0.2f), shape = RoundedCornerShape(4.dp)) {
                    Text(
                        text = "${activePaneIdx + 1}",
                        color = c.accent,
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
                        tint = if (tab.isPinned) c.accent else c.textMuted,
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
                        tint = c.textMuted,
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
                    tint = c.textMuted,
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false },
            containerColor = c.bgSidebar
        ) {
            DropdownMenuItem(
                text = { Text(if (tab.isPinned) "Unpin Tab" else "Pin Tab", color = c.textPrimary, fontSize = 13.sp) },
                onClick = {
                    menuExpanded = false
                    state.togglePinTab(tab.id)
                }
            )
            DropdownMenuItem(
                text = { Text(if (tab.isMuted) "Unmute Tab" else "Mute Tab", color = c.textPrimary, fontSize = 13.sp) },
                onClick = {
                    menuExpanded = false
                    state.toggleMuteTab(tab.id)
                }
            )
            DropdownMenuItem(
                text = { Text("Duplicate Tab", color = c.textPrimary, fontSize = 13.sp) },
                onClick = {
                    menuExpanded = false
                    state.duplicateTab(tab.id)
                }
            )
            val rowCtx = androidx.compose.ui.platform.LocalContext.current
            DropdownMenuItem(
                text = { Text("Open in New Window", color = c.textPrimary, fontSize = 13.sp) },
                onClick = {
                    menuExpanded = false
                    WebAppShortcutHelper.openNewTabYouWindow(rowCtx, tab.url)
                }
            )
            DropdownMenuItem(
                text = { Text("Close Other Tabs", color = c.textSecondary, fontSize = 13.sp) },
                onClick = {
                    menuExpanded = false
                    state.closeOtherTabs(tab.id)
                }
            )
            if (!active && !tab.isSleeping) {
                DropdownMenuItem(
                    text = { Text("Sleep Tab", color = c.textPrimary, fontSize = 13.sp) },
                    onClick = {
                        menuExpanded = false
                        state.sleepTab(tab.id)
                    }
                )
            }
            if (ownerUnit != null) {
                HorizontalDivider(color = c.divider)
                DropdownMenuItem(
                    text = { Text("Take out of Split", color = c.accent, fontSize = 13.sp) },
                    onClick = {
                        menuExpanded = false
                        state.detachTabFromSplit(tab.id, activateRemoved = true)
                    }
                )
            } else {
                HorizontalDivider(color = c.divider)
                DropdownMenuItem(
                    text = {
                        Text(
                            text = if (state.activeSplitUnit != null) "Add to Active Split" else "Merge into Split View",
                            color = c.accent,
                            fontSize = 13.sp
                        )
                    },
                    onClick = {
                        menuExpanded = false
                        state.addTabToActiveSplit(tab.id)
                    }
                )
            }
            if (!tab.isPinned && (state.groups.isNotEmpty() || tab.groupId != null)) {
                HorizontalDivider(color = c.divider)
                if (tab.groupId != null) {
                    DropdownMenuItem(
                        text = { Text("Remove from Group", color = c.textSecondary, fontSize = 13.sp) },
                        onClick = {
                            menuExpanded = false
                            state.moveTabToGroup(tab.id, null)
                        }
                    )
                }
                state.groups.filter { it.id != tab.groupId }.forEach { grp ->
                    DropdownMenuItem(
                        text = { Text("Move to \"${grp.name}\"", color = c.textPrimary, fontSize = 13.sp) },
                        onClick = {
                            menuExpanded = false
                            state.moveTabToGroup(tab.id, grp.id)
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TopCommandBar(
    isCompact: Boolean = false,
    focusedTab: TabEntry?,
    addressText: String,
    isSidebarVisible: Boolean,
    showHomeButton: Boolean,
    paneCount: Int,
    isBookmarked: Boolean,
    isDefaultBrowser: Boolean,
    blockedTrackersCount: Int,
    extensionActions: List<Map.Entry<String, org.mozilla.geckoview.WebExtension.Action>>,
    extensionIcons: Map<String, ImageBitmap>,
    addressFocusRequester: FocusRequester,
    onAddressChange: (String) -> Unit,
    onSubmitAddress: () -> Unit,
    onAddressFocusChanged: (Boolean) -> Unit,
    onDropUrl: (String) -> Unit = {},
    onToggleSidebar: () -> Unit,
    onBack: () -> Unit,
    onForward: () -> Unit,
    onReloadOrStop: () -> Unit,
    onHome: () -> Unit,
    onToggleBookmark: () -> Unit,
    onOpenCommandPalette: () -> Unit,
    onOpenFindInPage: () -> Unit,
    onOpenNewWindow: () -> Unit = {},
    onToggleFocusMode: () -> Unit,
    onToggleReader: () -> Unit,
    onApplyReaderStyle: (String, Int) -> Unit,
    onSaveAsPdf: () -> Unit,
    onCaptureScreenshot: () -> Unit,
    onSaveOffline: () -> Unit,
    onTranslatePage: () -> Unit,
    onAddToHomeScreen: () -> Unit,
    onSetPlaybackSpeed: (Float) -> Unit,
    onSetVolumeBoost: (Int) -> Unit,
    onOpenUserScripts: () -> Unit,
    onToggleConsole: () -> Unit,
    onSelectPaneCount: (Int) -> Unit,
    splitLayoutMode: SplitLayoutMode,
    onSelectSplitLayoutMode: (SplitLayoutMode) -> Unit,
    isCompareScrollSync: Boolean,
    onToggleCompareScrollSync: () -> Unit,
    onClickExtensionAction: (String, org.mozilla.geckoview.WebExtension.Action) -> Unit,
    onOpenExtensions: () -> Unit,
    onRequestDefaultBrowser: () -> Unit,
    siteZoomPercent: Int,
    onAdjustZoom: (Int) -> Unit,
    onResetZoom: () -> Unit,
    onToggleDesktopMode: () -> Unit,
    onToggleSiteTracking: () -> Unit,
    onToggleSiteJs: () -> Unit,
    onOpenStorageInspector: () -> Unit,
    onOpenShieldInspector: () -> Unit,
    onStartElementHider: () -> Unit,
    onClearSiteData: () -> Unit,
    onReopenClosedTab: () -> Unit,
    onEnterPip: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val c = LocalTabYouColors.current
    var moreMenuExpanded by remember { mutableStateOf(false) }
    var splitMenuExpanded by remember { mutableStateOf(false) }
    var shieldMenuExpanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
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
                tint = c.textSecondary,
                modifier = Modifier.size(20.dp)
            )
        }
        if (!isCompact) {
            IconButton(onClick = onBack, enabled = focusedTab?.canGoBack == true, modifier = Modifier.size(36.dp)) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = if (focusedTab?.canGoBack == true) c.textPrimary else c.textMuted.copy(alpha = 0.4f),
                    modifier = Modifier.size(19.dp)
                )
            }
            IconButton(onClick = onForward, enabled = focusedTab?.canGoForward == true, modifier = Modifier.size(36.dp)) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Forward",
                    tint = if (focusedTab?.canGoForward == true) c.textPrimary else c.textMuted.copy(alpha = 0.4f),
                    modifier = Modifier.size(19.dp)
                )
            }
            IconButton(onClick = onReloadOrStop, modifier = Modifier.size(36.dp)) {
                Icon(
                    imageVector = if (focusedTab?.isLoading == true) Icons.Default.Close else Icons.Default.Refresh,
                    contentDescription = "Reload",
                    tint = c.textSecondary,
                    modifier = Modifier.size(19.dp)
                )
            }
            if (showHomeButton) {
                IconButton(onClick = onHome, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.Default.Home,
                        contentDescription = "Home",
                        tint = c.textSecondary,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(6.dp))

        val dropCallback = remember(onDropUrl) {
            object : DragAndDropTarget {
                override fun onDrop(event: DragAndDropEvent): Boolean {
                    val clip = event.toAndroidDragEvent().clipData ?: return false
                    if (clip.itemCount <= 0) return false
                    val text = clip.getItemAt(0).text?.toString()?.trim() ?: return false
                    if (text.isBlank()) return false
                    onDropUrl(text)
                    return true
                }
            }
        }
        Row(
            modifier = Modifier
                .weight(1f)
                .height(36.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(c.bgSurface)
                .dragAndDropTarget(
                    shouldStartDragAndDrop = { event ->
                        event.mimeTypes().any { it == android.content.ClipDescription.MIMETYPE_TEXT_PLAIN || it == "text/uri-list" }
                    },
                    target = dropCallback
                )
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { shieldMenuExpanded = true }
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (focusedTab?.isSecure == true) Icons.Default.Lock else Icons.Default.Public,
                        contentDescription = "Site Shields",
                        tint = if (focusedTab?.isSecure == true) Color(0xFF34D399) else c.textMuted,
                        modifier = Modifier.size(14.dp)
                    )
                    if (blockedTrackersCount > 0) {
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "$blockedTrackersCount",
                            color = Color(0xFF34D399),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                DropdownMenu(
                    expanded = shieldMenuExpanded,
                    onDismissRequest = { shieldMenuExpanded = false },
                    containerColor = c.bgSidebar
                ) {
                    val hostLabel = runCatching { android.net.Uri.parse(focusedTab?.url.orEmpty()).host }.getOrNull().orEmpty().ifBlank { "Internal Page" }
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "$hostLabel · ${if (focusedTab?.isSecure == true) "Secure HTTPS" else "Not Secure"} · Blocked: $blockedTrackersCount",
                                color = if (focusedTab?.isSecure == true) Color(0xFF34D399) else c.textSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        },
                        onClick = {}
                    )
                    HorizontalDivider(color = c.divider)
                    DropdownMenuItem(
                        text = {
                            Text(
                                "Tracking Protection: ${if (focusedTab?.isTrackingProtectionEnabled != false) "ON" else "OFF"}",
                                color = c.textPrimary,
                                fontSize = 13.sp
                            )
                        },
                        onClick = {
                            shieldMenuExpanded = false
                            onToggleSiteTracking()
                        }
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                "JavaScript: ${if (focusedTab?.isJavascriptEnabled != false) "Allowed" else "Blocked"}",
                                color = c.textPrimary,
                                fontSize = 13.sp
                            )
                        },
                        onClick = {
                            shieldMenuExpanded = false
                            onToggleSiteJs()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Blocked Requests (${focusedTab?.blockedTrackersCount ?: 0})", color = c.accent, fontSize = 13.sp, fontWeight = FontWeight.Medium) },
                        onClick = {
                            shieldMenuExpanded = false
                            onOpenShieldInspector()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Hide Page Element (Visual Picker)", color = c.textPrimary, fontSize = 13.sp) },
                        onClick = {
                            shieldMenuExpanded = false
                            onStartElementHider()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Site Storage & Cookies Inspector", color = c.textPrimary, fontSize = 13.sp) },
                        onClick = {
                            shieldMenuExpanded = false
                            onOpenStorageInspector()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Clear Cookies & Data for Site", color = Color(0xFFF87171), fontSize = 13.sp) },
                        onClick = {
                            shieldMenuExpanded = false
                            onClearSiteData()
                        }
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            BasicTextField(
                value = addressText,
                onValueChange = onAddressChange,
                singleLine = true,
                textStyle = TextStyle(color = c.textPrimary, fontSize = 14.sp),
                cursorBrush = SolidColor(c.accent),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                keyboardActions = KeyboardActions(onGo = { onSubmitAddress() }),
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(addressFocusRequester)
                    .onFocusChanged { onAddressFocusChanged(it.isFocused) }
            )
            IconButton(onClick = onOpenCommandPalette, modifier = Modifier.size(24.dp)) {
                Icon(Icons.Default.Search, contentDescription = "Command Palette", tint = c.textMuted, modifier = Modifier.size(16.dp))
            }
            Spacer(modifier = Modifier.width(4.dp))
            IconButton(onClick = onToggleBookmark, modifier = Modifier.size(24.dp)) {
                Icon(
                    imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                    contentDescription = "Bookmark",
                    tint = if (isBookmarked) c.accent else c.textMuted,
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
                    tint = if (paneCount > 1) c.accent else c.textSecondary,
                    modifier = Modifier.size(19.dp)
                )
            }
            DropdownMenu(
                expanded = splitMenuExpanded,
                onDismissRequest = { splitMenuExpanded = false },
                containerColor = c.bgSidebar
            ) {
                DropdownMenuItem(
                    text = {
                        Text(
                            text = "Single Pane",
                            color = if (paneCount == 1) c.accent else c.textPrimary,
                            fontSize = 13.sp,
                            fontWeight = if (paneCount == 1) FontWeight.SemiBold else FontWeight.Normal
                        )
                    },
                    onClick = {
                        splitMenuExpanded = false
                        onSelectPaneCount(1)
                    }
                )
                DropdownMenuItem(
                    text = {
                        val selected = paneCount == 2 && splitLayoutMode == SplitLayoutMode.SIDE_BY_SIDE
                        Text(
                            text = "2 Panes (Side-by-Side)",
                            color = if (selected) c.accent else c.textPrimary,
                            fontSize = 13.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                        )
                    },
                    onClick = {
                        splitMenuExpanded = false
                        onSelectSplitLayoutMode(SplitLayoutMode.SIDE_BY_SIDE)
                        onSelectPaneCount(2)
                    }
                )
                DropdownMenuItem(
                    text = {
                        val selected = paneCount == 2 && splitLayoutMode == SplitLayoutMode.TOP_BOTTOM
                        Text(
                            text = "2 Panes (Top / Bottom)",
                            color = if (selected) c.accent else c.textPrimary,
                            fontSize = 13.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                        )
                    },
                    onClick = {
                        splitMenuExpanded = false
                        onSelectSplitLayoutMode(SplitLayoutMode.TOP_BOTTOM)
                        onSelectPaneCount(2)
                    }
                )
                listOf(
                    3 to "3 Panes (1 + 2 Grid)",
                    4 to "4 Panes (2×2 Grid)"
                ).forEach { (count, label) ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = label,
                                color = if (paneCount == count) c.accent else c.textPrimary,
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
                if (paneCount == 2) {
                    HorizontalDivider(color = c.divider)
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "Compare Scroll Sync: ${if (isCompareScrollSync) "ON" else "OFF"}",
                                color = if (isCompareScrollSync) c.accent else c.textPrimary,
                                fontSize = 13.sp,
                                fontWeight = if (isCompareScrollSync) FontWeight.SemiBold else FontWeight.Normal
                            )
                        },
                        onClick = {
                            splitMenuExpanded = false
                            onToggleCompareScrollSync()
                        }
                    )
                }
            }
        }

        extensionActions.forEach { (extId, action) ->
            val iconBmp = extensionIcons[extId]
            IconButton(onClick = { onClickExtensionAction(extId, action) }, modifier = Modifier.size(36.dp)) {
                if (iconBmp != null) {
                    Image(
                        bitmap = iconBmp,
                        contentDescription = action.title ?: "Extension",
                        modifier = Modifier.size(20.dp).clip(RoundedCornerShape(4.dp))
                    )
                } else {
                    Icon(Icons.Default.Extension, contentDescription = action.title ?: "Extension", tint = c.accent, modifier = Modifier.size(19.dp))
                }
            }
        }
        IconButton(onClick = onOpenExtensions, modifier = Modifier.size(36.dp)) {
            Icon(Icons.Default.Extension, contentDescription = "Extensions", tint = c.textSecondary, modifier = Modifier.size(19.dp))
        }

        Box {
            IconButton(onClick = { moreMenuExpanded = true }, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Default.MoreVert, contentDescription = "More Tools", tint = c.textSecondary, modifier = Modifier.size(19.dp))
            }
            DropdownMenu(
                expanded = moreMenuExpanded,
                onDismissRequest = { moreMenuExpanded = false },
                containerColor = c.bgSidebar
            ) {
                DropdownMenuItem(
                    text = { Text("Settings, Backup & Updates", color = c.accent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold) },
                    leadingIcon = { Icon(Icons.Default.Settings, contentDescription = null, tint = c.accent) },
                    onClick = {
                        moreMenuExpanded = false
                        onOpenSettings()
                    }
                )
                HorizontalDivider(color = c.divider)
                DropdownMenuItem(
                    text = { Text("Command Palette (Ctrl+K)", color = c.textPrimary, fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = c.accent) },
                    onClick = {
                        moreMenuExpanded = false
                        onOpenCommandPalette()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Focus Mode (F11)", color = c.textPrimary, fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Default.Fullscreen, contentDescription = null, tint = c.accent) },
                    onClick = {
                        moreMenuExpanded = false
                        onToggleFocusMode()
                    }
                )
                DropdownMenuItem(
                    text = { Text("New Window (Ctrl+N)", color = c.textPrimary, fontSize = 13.sp) },
                    onClick = {
                        moreMenuExpanded = false
                        onOpenNewWindow()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Find in Page (Ctrl+F)", color = c.textPrimary, fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = c.textSecondary) },
                    onClick = {
                        moreMenuExpanded = false
                        onOpenFindInPage()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Reader Mode", color = c.textPrimary, fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = c.textSecondary) },
                    onClick = {
                        moreMenuExpanded = false
                        onToggleReader()
                    }
                )
                DropdownMenuItem(
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Reader Style:", color = c.textSecondary, fontSize = 11.sp)
                            TextButton(onClick = { onApplyReaderStyle("dark", 18) }) { Text("Dark", fontSize = 11.sp) }
                            TextButton(onClick = { onApplyReaderStyle("sepia", 18) }) { Text("Sepia", fontSize = 11.sp) }
                            TextButton(onClick = { onApplyReaderStyle("light", 18) }) { Text("Light", fontSize = 11.sp) }
                        }
                    },
                    onClick = {}
                )
                DropdownMenuItem(
                    text = { Text("Save Page as PDF", color = c.textPrimary, fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Default.Download, contentDescription = null, tint = c.textSecondary) },
                    onClick = {
                        moreMenuExpanded = false
                        onSaveAsPdf()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Full-Page Screenshot (PNG)", color = c.textPrimary, fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Default.Download, contentDescription = null, tint = c.textSecondary) },
                    onClick = {
                        moreMenuExpanded = false
                        onCaptureScreenshot()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Save for Offline Reading", color = c.textPrimary, fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = c.textSecondary) },
                    onClick = {
                        moreMenuExpanded = false
                        onSaveOffline()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Translate Page (English)", color = c.textPrimary, fontSize = 13.sp) },
                    onClick = {
                        moreMenuExpanded = false
                        onTranslatePage()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Add to Home Screen (Web App)", color = c.textPrimary, fontSize = 13.sp) },
                    onClick = {
                        moreMenuExpanded = false
                        onAddToHomeScreen()
                    }
                )
                DropdownMenuItem(
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("Speed:", color = c.textSecondary, fontSize = 11.sp)
                            listOf(1.0f, 1.25f, 1.5f, 2.0f).forEach { spd ->
                                TextButton(onClick = { onSetPlaybackSpeed(spd) }) {
                                    Text("${spd}x", color = if (focusedTab?.playbackSpeed == spd) c.accent else c.textPrimary, fontSize = 11.sp)
                                }
                            }
                        }
                    },
                    onClick = {}
                )
                DropdownMenuItem(
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("Volume:", color = c.textSecondary, fontSize = 11.sp)
                            listOf(100, 150, 200).forEach { pct ->
                                TextButton(onClick = { onSetVolumeBoost(pct) }) {
                                    Text("$pct%", color = if (focusedTab?.volumeGainPercent == pct) c.accent else c.textPrimary, fontSize = 11.sp)
                                }
                            }
                        }
                    },
                    onClick = {}
                )
                DropdownMenuItem(
                    text = { Text("In-Page Console (Ctrl+Shift+I)", color = c.textPrimary, fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Default.Terminal, contentDescription = null, tint = c.textSecondary) },
                    onClick = {
                        moreMenuExpanded = false
                        onToggleConsole()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Userscripts & Custom CSS", color = c.textPrimary, fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Default.Code, contentDescription = null, tint = c.textSecondary) },
                    onClick = {
                        moreMenuExpanded = false
                        onOpenUserScripts()
                    }
                )
                DropdownMenuItem(
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Desktop site", color = c.textPrimary, fontSize = 13.sp)
                            androidx.compose.material3.Checkbox(
                                checked = focusedTab?.isDesktopMode == true,
                                onCheckedChange = {
                                    moreMenuExpanded = false
                                    onToggleDesktopMode()
                                },
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    },
                    onClick = {
                        moreMenuExpanded = false
                        onToggleDesktopMode()
                    }
                )
                DropdownMenuItem(
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Zoom ($siteZoomPercent%)", color = c.textPrimary, fontSize = 13.sp, modifier = Modifier.weight(1f))
                            TextButton(onClick = { onAdjustZoom(-15) }) { Text("−", color = c.textPrimary) }
                            TextButton(onClick = { onResetZoom() }) { Text("100%", color = c.textSecondary, fontSize = 11.sp) }
                            TextButton(onClick = { onAdjustZoom(15) }) { Text("+", color = c.accent) }
                        }
                    },
                    onClick = {}
                )
                DropdownMenuItem(
                    text = { Text("Reopen Closed Tab (Ctrl+Shift+T)", color = c.textPrimary, fontSize = 13.sp) },
                    onClick = {
                        moreMenuExpanded = false
                        onReopenClosedTab()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Picture-in-Picture", color = c.textPrimary, fontSize = 13.sp) },
                    onClick = {
                        moreMenuExpanded = false
                        onEnterPip()
                    }
                )
                if (!isDefaultBrowser) {
                    DropdownMenuItem(
                        text = { Text("Set as Default Browser", color = c.accent, fontSize = 13.sp) },
                        leadingIcon = { Icon(Icons.Default.Public, contentDescription = null, tint = c.accent) },
                        onClick = {
                            moreMenuExpanded = false
                            onRequestDefaultBrowser()
                        }
                    )
                }
            }
        }
    }
    if (isCompact) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            IconButton(onClick = onBack, enabled = focusedTab?.canGoBack == true, modifier = Modifier.size(32.dp)) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = if (focusedTab?.canGoBack == true) c.textPrimary else c.textMuted.copy(alpha = 0.4f),
                    modifier = Modifier.size(18.dp)
                )
            }
            IconButton(onClick = onForward, enabled = focusedTab?.canGoForward == true, modifier = Modifier.size(32.dp)) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Forward",
                    tint = if (focusedTab?.canGoForward == true) c.textPrimary else c.textMuted.copy(alpha = 0.4f),
                    modifier = Modifier.size(18.dp)
                )
            }
            IconButton(onClick = onReloadOrStop, modifier = Modifier.size(32.dp)) {
                Icon(
                    imageVector = if (focusedTab?.isLoading == true) Icons.Default.Close else Icons.Default.Refresh,
                    contentDescription = "Reload",
                    tint = c.textSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
            if (showHomeButton) {
                IconButton(onClick = onHome, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = Icons.Default.Home,
                        contentDescription = "Home",
                        tint = c.textSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            IconButton(onClick = onOpenSettings, modifier = Modifier.size(32.dp)) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Settings",
                    tint = c.textSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
    }
}

@Composable
private fun SplitDivider(
    totalWidthPx: Float,
    onDragDelta: (Float) -> Unit
) {
    val c = LocalTabYouColors.current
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
                .background(c.divider)
        )
    }
}

@Composable
private fun VerticalSplitDivider(
    totalHeightPx: Float,
    onDragDelta: (Float) -> Unit
) {
    val c = LocalTabYouColors.current
    Box(
        modifier = Modifier
            .height(8.dp)
            .fillMaxWidth()
            .pointerInput(totalHeightPx) {
                detectVerticalDragGestures { _, dragAmount ->
                    if (totalHeightPx > 0f) onDragDelta(dragAmount / totalHeightPx)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .height(3.dp)
                .width(40.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(c.divider)
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@SuppressLint("ClickableViewAccessibility")
@Composable
private fun GeckoPane(
    tab: TabEntry,
    paneIndex: Int,
    state: TabYouState,
    vaultManager: VaultSyncManager,
    appUpdater: AppUpdater,
    onExportVaultSaf: (String) -> Unit,
    onImportVaultSaf: (String) -> Unit,
    onPickDownloadFolder: () -> Unit,
    onImportBookmarksHtml: () -> Unit,
    onImportPasswordsCsv: () -> Unit,
    isSplitMode: Boolean,
    isFocused: Boolean,
    isDragTarget: Boolean,
    onBoundsChanged: (Rect) -> Unit,
    onDragStart: () -> Unit,
    onDragPosition: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onFocus: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalTabYouColors.current
    val session = tab.session
    val currentOnFocus by rememberUpdatedState(onFocus)
    var myBounds by remember { mutableStateOf(Rect.Zero) }

    Column(
        modifier = modifier
            .onGloballyPositioned { coords ->
                val rect = coords.boundsInRoot()
                myBounds = rect
                onBoundsChanged(rect)
            }
            .clip(RoundedCornerShape(12.dp))
            .then(
                if (isDragTarget) {
                    Modifier.border(2.dp, c.accent, RoundedCornerShape(12.dp))
                } else {
                    Modifier
                }
            )
            .background(if (c.isLight) Color.White else Color.Black)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { currentOnFocus() }
    ) {
        if (isSplitMode) {
            var dragCursorRoot by remember { mutableStateOf(Offset.Zero) }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp)
                    .background(if (isFocused) c.bgSurfaceHover else c.bgSidebar)
                    .pointerInput(paneIndex, state.paneCount) {
                        detectDragGestures(
                            onDragStart = { localOffset ->
                                currentOnFocus()
                                dragCursorRoot = myBounds.topLeft + localOffset
                                onDragStart()
                                onDragPosition(dragCursorRoot)
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                dragCursorRoot += dragAmount
                                onDragPosition(dragCursorRoot)
                            },
                            onDragEnd = { onDragEnd() },
                            onDragCancel = { onDragEnd() }
                        )
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { currentOnFocus() }
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.DragIndicator,
                    contentDescription = "Drag to reorder",
                    tint = c.textMuted,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Surface(
                    color = if (isFocused) c.accent else c.bgSurface,
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = "${paneIndex + 1}",
                        color = if (isFocused) Color.White else c.textSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = tab.title,
                    color = if (isFocused) c.textPrimary else c.textSecondary,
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
                            tint = c.textSecondary,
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
                            tint = c.textSecondary,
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
                        tint = c.textMuted,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(if (isFocused) c.accent else Color.Transparent)
            )
        }
        when (tab.url) {
            UrlResolver.DEFAULT_HOME_URL -> {
                TabYouStartPage(
                    tab = tab,
                    state = state,
                    modifier = Modifier
                        .fillMaxSize()
                        .combinedClickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { currentOnFocus() },
                            onLongClick = {
                                currentOnFocus()
                                state.pendingContextMenu = ContextMenuData(null, null, tab.title)
                            }
                        )
                )
            }
            UrlResolver.SETTINGS_URL -> {
                TabYouSettingsPage(
                    state = state,
                    vaultManager = vaultManager,
                    appUpdater = appUpdater,
                    onExportSaf = onExportVaultSaf,
                    onImportSaf = onImportVaultSaf,
                    onPickDownloadFolder = onPickDownloadFolder,
                    onImportBookmarksHtml = onImportBookmarksHtml,
                    onImportPasswordsCsv = onImportPasswordsCsv,
                    modifier = Modifier
                        .fillMaxSize()
                        .combinedClickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { currentOnFocus() },
                            onLongClick = {
                                currentOnFocus()
                                state.pendingContextMenu = ContextMenuData(null, null, tab.title)
                            }
                        )
                )
            }
            else -> if (session != null) {
                AndroidView(
                    factory = { context ->
                        GeckoView(context).apply {
                            importantForAutofill = android.view.View.IMPORTANT_FOR_AUTOFILL_YES
                            setSession(session)
                            val gestureDetector = android.view.GestureDetector(
                                context,
                                object : android.view.GestureDetector.SimpleOnGestureListener() {
                                    override fun onLongPress(e: MotionEvent) {
                                        currentOnFocus()
                                        postDelayed({
                                            if (state.pendingContextMenu == null) {
                                                state.pendingContextMenu = ContextMenuData(null, null, tab.title)
                                            }
                                        }, 120L)
                                    }
                                }
                            )
                            setOnGenericMotionListener { _, event ->
                                if (event.actionMasked == MotionEvent.ACTION_BUTTON_PRESS &&
                                    event.isButtonPressed(MotionEvent.BUTTON_SECONDARY)
                                ) {
                                    currentOnFocus()
                                    if (state.pendingContextMenu == null) {
                                        state.pendingContextMenu = ContextMenuData(null, null, tab.title)
                                    }
                                    true
                                } else {
                                    false
                                }
                            }
                            setOnTouchListener { _, event ->
                                if (event.actionMasked == MotionEvent.ACTION_DOWN) {
                                    currentOnFocus()
                                    if (event.isButtonPressed(MotionEvent.BUTTON_SECONDARY)) {
                                        if (state.pendingContextMenu == null) {
                                            state.pendingContextMenu = ContextMenuData(null, null, tab.title)
                                        }
                                        return@setOnTouchListener true
                                    }
                                }
                                gestureDetector.onTouchEvent(event)
                                false
                            }
                        }
                    },
                    update = { geckoView ->
                        if (geckoView.session !== session) {
                            geckoView.setSession(session)
                        }
                        state.screenshotCapturers[tab.id] = { cb ->
                            geckoView.capturePixels().accept(
                                { bmp -> cb(bmp) },
                                { _ -> cb(null) }
                            )
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
private fun ProfilesManagerDialog(
    state: TabYouState,
    onDismiss: () -> Unit
) {
    val c = LocalTabYouColors.current
    val pm = state.profileManager ?: return
    val ctx = androidx.compose.ui.platform.LocalContext.current
    var newProfileName by remember { mutableStateOf("") }
    var selectedColor by remember { mutableStateOf(0xFF34D399L) }
    val paletteColors = listOf(0xFF4C8DFFL, 0xFF34D399L, 0xFFA78BFAL, 0xFFF59E0BL, 0xFFEC4899L)

    fun switchWithOptionalBiometric(profile: com.mrala.tabyou.BrowserProfile) {
        if (profile.id == pm.activeProfileId) {
            onDismiss()
            return
        }
        val act = ctx as? androidx.fragment.app.FragmentActivity
        if (!profile.requireBiometric || act == null) {
            onDismiss()
            state.switchProfile(profile.id)
            return
        }
        val executor = androidx.core.content.ContextCompat.getMainExecutor(ctx)
        val prompt = androidx.biometric.BiometricPrompt(
            act,
            executor,
            object : androidx.biometric.BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: androidx.biometric.BiometricPrompt.AuthenticationResult) {
                    onDismiss()
                    state.switchProfile(profile.id)
                }
            }
        )
        val info = androidx.biometric.BiometricPrompt.PromptInfo.Builder()
            .setTitle("Unlock Profile: ${profile.name}")
            .setSubtitle("Verify your identity to switch to this profile")
            .setAllowedAuthenticators(
                androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG or
                    androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
            )
            .build()
        prompt.authenticate(info)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = c.bgSidebar,
        title = { Text("Browser Profiles", color = c.textPrimary, fontSize = 17.sp, fontWeight = FontWeight.SemiBold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Each profile has isolated cookies, bookmarks, history, settings, and Keystore passwords.",
                    color = c.textSecondary,
                    fontSize = 12.sp
                )
                pm.profiles.forEach { prof ->
                    val isActive = prof.id == pm.activeProfileId
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isActive) c.accent.copy(alpha = 0.16f) else c.bgSurface)
                            .border(1.dp, if (isActive) c.accent else c.divider, RoundedCornerShape(10.dp))
                            .clickable { switchWithOptionalBiometric(prof) }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(Color(prof.colorHex))
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(prof.name, color = c.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text(
                                text = if (isActive) "Active" else if (prof.requireBiometric) "Locked · Tap to unlock" else "Tap to switch",
                                color = if (isActive) c.accent else c.textMuted,
                                fontSize = 11.sp
                            )
                        }
                        IconButton(
                            onClick = { pm.setProfileBiometric(prof.id, !prof.requireBiometric) },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Toggle Biometric Lock",
                                tint = if (prof.requireBiometric) c.accent else c.textMuted,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        if (prof.id != "default") {
                            IconButton(
                                onClick = { pm.deleteProfile(prof.id) },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DeleteOutline,
                                    contentDescription = "Delete Profile",
                                    tint = Color(0xFFF87171),
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                }
                HorizontalDivider(color = c.divider)
                OutlinedTextField(
                    value = newProfileName,
                    onValueChange = { newProfileName = it },
                    label = { Text("New Profile Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    paletteColors.forEach { col ->
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(Color(col))
                                .border(2.dp, if (selectedColor == col) Color.White else Color.Transparent, CircleShape)
                                .clickable { selectedColor = col }
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    TextButton(onClick = {
                        if (newProfileName.isNotBlank()) {
                            val created = pm.createProfile(newProfileName, selectedColor)
                            newProfileName = ""
                            onDismiss()
                            state.switchProfile(created.id)
                        }
                    }) {
                        Text("+ Create & Switch", color = c.accent, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = c.textSecondary)
            }
        }
    )
}

@Composable
private fun ShieldNetworkInspectorDialog(
    tab: TabEntry?,
    onStartElementHider: () -> Unit,
    onDismiss: () -> Unit
) {
    val c = LocalTabYouColors.current
    val blocked = tab?.blockedUrls.orEmpty()
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = c.bgSidebar,
        title = {
            Text(
                text = "Shield Network Inspector (${tab?.blockedTrackersCount ?: 0} blocked)",
                color = c.textPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Trackers and third-party scripts blocked on this tab:",
                    color = c.textSecondary,
                    fontSize = 12.sp
                )
                if (blocked.isEmpty()) {
                    Text(
                        text = "No blocked requests recorded on this tab yet.",
                        color = c.textMuted,
                        fontSize = 12.sp
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.height(220.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(blocked) { url ->
                            Text(
                                text = url,
                                color = c.textPrimary,
                                fontSize = 11.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(c.bgSurface)
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onStartElementHider) {
                Text("Hide Page Element", color = c.accent, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = c.textSecondary)
            }
        }
    )
}

@Composable
fun TabletOnlyGuardScreen(smallestWidthDp: Int) {
    val c = LocalTabYouColors.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bgFrame)
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "TabYou is Tablet-Only",
                style = MaterialTheme.typography.headlineMedium,
                color = c.textPrimary,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "TabYou requires a tablet-sized screen (smallestWidth >= ${TabletGuard.MIN_TABLET_SMALLEST_WIDTH_DP}dp). " +
                    "Detected smallestScreenWidthDp = ${smallestWidthDp}dp.",
                color = c.textSecondary,
                fontSize = 14.sp
            )
        }
    }
}
