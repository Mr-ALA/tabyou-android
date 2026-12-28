package com.mrala.tabyou.ui

import androidx.compose.ui.res.stringResource
import com.mrala.tabyou.R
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
    val useDynamic = state.settings?.dynamicColorEnabled == true && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S
    val useAmoled = isDark && state.settings?.amoledTrueBlack == true
    val themeCtx = androidx.compose.ui.platform.LocalContext.current
    val colors = remember(palette, isDark, useDynamic, useAmoled) {
        val base = if (useDynamic) {
            val scheme = if (isDark) {
                androidx.compose.material3.dynamicDarkColorScheme(themeCtx)
            } else {
                androidx.compose.material3.dynamicLightColorScheme(themeCtx)
            }
            dynamicSchemeToTabYouColors(scheme, isDark)
        } else {
            paletteToColors(palette, isDark)
        }
        if (useAmoled) applyAmoledTrueBlack(base) else base
    }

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
    val mediaCtx = androidx.compose.ui.platform.LocalContext.current
    val mediaNotifier = remember(mediaCtx) { com.mrala.tabyou.MediaNotificationHelper(mediaCtx.applicationContext) }
    val readAloudHelper = remember(mediaCtx) { com.mrala.tabyou.ReadAloudHelper(mediaCtx.applicationContext) }
    androidx.compose.runtime.DisposableEffect(readAloudHelper) {
        onDispose { readAloudHelper.shutdown() }
    }
    val playingMediaTab = state.tabs.firstOrNull { it.isAudioPlaying }
    LaunchedEffect(playingMediaTab?.id, playingMediaTab?.title, playingMediaTab?.url) {
        if (playingMediaTab != null) {
            val host = runCatching { java.net.URI(playingMediaTab.url).host }.getOrNull().orEmpty()
            mediaNotifier.showPlaying(playingMediaTab.title, host)
        } else {
            mediaNotifier.clear()
        }
    }
    val focusedTab = state.focusedTab
    val focusManager = LocalFocusManager.current
    val keyboardController = androidx.compose.ui.platform.LocalSoftwareKeyboardController.current
    var suppressNextEnterKeyUp by remember { mutableStateOf(false) }
    LaunchedEffect(suppressNextEnterKeyUp) {
        if (suppressNextEnterKeyUp) {
            kotlinx.coroutines.delay(800L)
            suppressNextEnterKeyUp = false
        }
    }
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

    LaunchedEffect(focusedTab?.url, isAddressFocused) {
        if (focusedTab != null && !isAddressFocused) {
            addressText = focusedTab.url
        }
    }

    LaunchedEffect(Unit) {
        if (state.settings?.autoCollapseSidebar == true) {
            state.isSidebarVisible = false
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

    if (state.isTabSwitcherOpen) {
        TabSwitcherDialog(
            state = state,
            onDismiss = { state.isTabSwitcherOpen = false }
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
            onOpenStorageInspector = {
                state.isShieldInspectorOpen = false
                state.openSiteStorageInspectorCurrentTab()
            },
            onOpenUserScripts = {
                state.isShieldInspectorOpen = false
                state.isUserScriptsDialogOpen = true
            },
            onClearSiteData = {
                focusedTab?.let { state.clearCurrentSiteData(it) }
                state.isShieldInspectorOpen = false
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
            state.isProfilesDialogOpen ||
            state.isShieldInspectorOpen ||
            state.isTabSwitcherOpen ||
            state.isCommandPaletteOpen ||
            state.isFocusMode ||
            isFindBarOpen ||
            focusedTab?.canGoBack == true
    ) {
        when {
            state.quickPeekSession != null -> state.closeQuickPeek()
            state.pendingContextMenu != null -> state.pendingContextMenu = null
            state.isProfilesDialogOpen -> state.isProfilesDialogOpen = false
            state.isShieldInspectorOpen -> state.isShieldInspectorOpen = false
            state.isTabSwitcherOpen -> state.isTabSwitcherOpen = false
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
                if ((event.key == Key.Enter || event.key == Key.NumPadEnter) && event.type == KeyEventType.KeyUp && suppressNextEnterKeyUp) {
                    suppressNextEnterKeyUp = false
                    return@onPreviewKeyEvent true
                }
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
                .then(
                    if (!isCompact && state.isSidebarVisible && state.settings?.autoCollapseSidebar == true) {
                        Modifier.pointerInput(Unit) {
                            awaitPointerEventScope {
                                while (true) {
                                    val event = awaitPointerEvent(androidx.compose.ui.input.pointer.PointerEventPass.Initial)
                                    if (event.changes.any { it.pressed && !it.previousPressed }) {
                                        state.isSidebarVisible = false
                                    }
                                }
                            }
                        }
                    } else Modifier
                )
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
                    addressPlaceholder = if (UrlResolver.isInternalUrl(focusedTab?.url)) focusedTab?.url.orEmpty() else "",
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
                        val submitted = addressText.trim()
                        if (submitted.isNotEmpty() && focusedTab != null) {
                            state.navigateTab(focusedTab, submitted)
                        } else if (focusedTab != null) {
                            addressText = focusedTab.url
                        }
                        suppressNextEnterKeyUp = true
                        keyboardController?.hide()
                        focusManager.clearFocus(force = true)
                        if (isCompact || state.settings?.autoCollapseSidebar == true) {
                            state.isSidebarVisible = false
                        }
                    },
                    onAddressFocusChanged = { focused ->
                        isAddressFocused = focused
                        if (focused && UrlResolver.isInternalUrl(focusedTab?.url)) {
                            addressText = ""
                        } else if (!focused && focusedTab != null) {
                            addressText = focusedTab.url
                        }
                    },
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
                    isSiteCookieBannerAutoDismiss = focusedTab?.let { tab ->
                        val host = runCatching { java.net.URI(tab.url).host }.getOrNull().orEmpty()
                        state.settings?.isCookieBannerAutoDismissForHost(host) == true
                    } ?: false,
                    onToggleSiteCookieBanner = { focusedTab?.let { state.toggleSiteCookieBanner(it.id) } },
                    onOpenStorageInspector = { state.openSiteStorageInspectorCurrentTab() },
                    onOpenShieldInspector = { state.isShieldInspectorOpen = true },
                    onStartElementHider = { state.startElementHiderCurrentTab() },
                    onClearSiteData = { focusedTab?.let { state.clearCurrentSiteData(it) } },
                    onReopenClosedTab = { state.reopenLastClosedTab() },
                    onEnterPip = onEnterPip,
                    tabCount = state.tabs.size,
                    addressBarGesturesEnabled = state.settings?.addressBarGesturesEnabled == true,
                    onOpenTabSwitcher = { state.isTabSwitcherOpen = true },
                    onSwitchAdjacentTab = { delta -> state.switchAdjacentTab(delta) },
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
                            if (sug.switchTabId != null) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = androidx.compose.ui.res.stringResource(com.mrala.tabyou.R.string.omnibox_switch_to_tab),
                                    color = c.accent,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(c.accent.copy(alpha = 0.14f))
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                )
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

            AnimatedVisibility(visible = state.isReaderBarOpen && !state.isFocusMode) {
                val rs = state.settings
                Surface(
                    color = c.bgSidebar,
                    shape = RoundedCornerShape(12.dp),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 4.dp)
                        .border(1.dp, c.divider, RoundedCornerShape(12.dp))
                ) {
                    androidx.compose.foundation.lazy.LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        item {
                            TextButton(onClick = {
                                if (readAloudHelper.isSpeaking) {
                                    readAloudHelper.stop()
                                } else {
                                    val t = focusedTab
                                    val textToRead = if (t != null) "${t.title}. ${t.url}" else ""
                                    readAloudHelper.speak(textToRead, state.readAloudRate)
                                }
                            }) {
                                Text(
                                    text = stringResource(if (readAloudHelper.isSpeaking) R.string.reader_stop_aloud else R.string.reader_read_aloud),
                                    color = if (readAloudHelper.isSpeaking) Color(0xFFF87171) else c.accent,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        item {
                            TextButton(onClick = {
                                state.readAloudRate = com.mrala.tabyou.ReaderTools.nextReadAloudRate(state.readAloudRate)
                            }) {
                                Text("${state.readAloudRate}x", fontSize = 11.sp, color = c.textSecondary)
                            }
                        }
                        item {
                            listOf(
                                "dark" to R.string.menu_reader_dark,
                                "oled" to R.string.reader_theme_oled,
                                "sepia" to R.string.menu_reader_sepia,
                                "light" to R.string.menu_reader_light
                            ).forEach { (id, labelRes) ->
                                val sel = (rs?.readerTheme ?: "dark") == id
                                TextButton(onClick = {
                                    state.applyReaderStyle(id, rs?.readerFontSizePx ?: 18)
                                }) {
                                    Text(
                                        stringResource(labelRes),
                                        fontSize = 11.sp,
                                        color = if (sel) c.accent else c.textSecondary,
                                        fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                        item {
                            listOf(
                                "sans-serif" to R.string.reader_font_sans,
                                "serif" to R.string.reader_font_serif,
                                "mono" to R.string.reader_font_mono
                            ).forEach { (fam, labelRes) ->
                                val sel = (rs?.readerFontFamily ?: "sans-serif") == fam
                                TextButton(onClick = {
                                    state.applyReaderStyle(rs?.readerTheme ?: "dark", rs?.readerFontSizePx ?: 18, fontFamily = fam)
                                }) {
                                    Text(
                                        stringResource(labelRes),
                                        fontSize = 11.sp,
                                        color = if (sel) c.accent else c.textSecondary,
                                        fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                        item {
                            TextButton(onClick = {
                                val nextSize = ((rs?.readerFontSizePx ?: 18) - 2).coerceAtLeast(13)
                                state.applyReaderStyle(rs?.readerTheme ?: "dark", nextSize)
                            }) { Text("A−", fontSize = 11.sp, color = c.textPrimary) }
                        }
                        item {
                            TextButton(onClick = {
                                val nextSize = ((rs?.readerFontSizePx ?: 18) + 2).coerceAtMost(30)
                                state.applyReaderStyle(rs?.readerTheme ?: "dark", nextSize)
                            }) { Text("A+", fontSize = 11.sp, color = c.textPrimary) }
                        }
                        item {
                            TextButton(onClick = {
                                val nextLh = com.mrala.tabyou.ReaderTools.nextLineHeight(rs?.readerLineHeight ?: 1.65f)
                                state.applyReaderStyle(rs?.readerTheme ?: "dark", rs?.readerFontSizePx ?: 18, lineHeight = nextLh)
                            }) { Text(stringResource(R.string.reader_line_height, rs?.readerLineHeight ?: 1.65f), fontSize = 11.sp, color = c.textSecondary) }
                        }
                        item {
                            TextButton(onClick = {
                                val nextW = com.mrala.tabyou.ReaderTools.nextColumnWidth(rs?.readerMaxWidthCh ?: 68)
                                state.applyReaderStyle(rs?.readerTheme ?: "dark", rs?.readerFontSizePx ?: 18, maxWidthCh = nextW)
                            }) { Text(stringResource(R.string.reader_width, rs?.readerMaxWidthCh ?: 68), fontSize = 11.sp, color = c.textSecondary) }
                        }
                        item {
                            IconButton(
                                onClick = {
                                    readAloudHelper.stop()
                                    state.isReaderBarOpen = false
                                },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = stringResource(R.string.action_close), tint = c.textMuted, modifier = Modifier.size(16.dp))
                            }
                        }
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
