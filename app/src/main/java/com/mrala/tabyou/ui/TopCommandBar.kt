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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import com.mrala.tabyou.R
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
import androidx.compose.ui.res.stringResource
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
import androidx.compose.ui.text.style.TextDirection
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

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
internal fun TopCommandBar(
    isCompact: Boolean = false,
    focusedTab: TabEntry?,
    addressText: String,
    addressPlaceholder: String = "",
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
    tabCount: Int = 1,
    addressBarGesturesEnabled: Boolean = false,
    onOpenTabSwitcher: () -> Unit = {},
    onSwitchAdjacentTab: (Int) -> Unit = {},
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
    isSiteCookieBannerAutoDismiss: Boolean = false,
    onToggleSiteCookieBanner: () -> Unit = {},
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
                contentDescription = stringResource(R.string.nav_toggle_sidebar),
                tint = c.textSecondary,
                modifier = Modifier.size(20.dp)
            )
        }
        if (!isCompact) {
            IconButton(onClick = onBack, enabled = focusedTab?.canGoBack == true, modifier = Modifier.size(36.dp)) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.action_back),
                    tint = if (focusedTab?.canGoBack == true) c.textPrimary else c.textMuted.copy(alpha = 0.4f),
                    modifier = Modifier.size(19.dp)
                )
            }
            IconButton(onClick = onForward, enabled = focusedTab?.canGoForward == true, modifier = Modifier.size(36.dp)) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = stringResource(R.string.nav_forward),
                    tint = if (focusedTab?.canGoForward == true) c.textPrimary else c.textMuted.copy(alpha = 0.4f),
                    modifier = Modifier.size(19.dp)
                )
            }
            IconButton(onClick = onReloadOrStop, modifier = Modifier.size(36.dp)) {
                Icon(
                    imageVector = if (focusedTab?.isLoading == true) Icons.Default.Close else Icons.Default.Refresh,
                    contentDescription = stringResource(R.string.nav_reload),
                    tint = c.textSecondary,
                    modifier = Modifier.size(19.dp)
                )
            }
            if (showHomeButton) {
                IconButton(onClick = onHome, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.Default.Home,
                        contentDescription = stringResource(R.string.nav_home),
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
        Box(
            modifier = Modifier
                .weight(1f)
                .height(36.dp)
                .clip(RoundedCornerShape(TabYouTokens.RadiusMd))
                .background(c.bgSurface)
                .then(
                    if (addressBarGesturesEnabled) {
                        Modifier
                            .pointerInput(Unit) {
                                var dragX = 0f
                                detectHorizontalDragGestures(
                                    onDragStart = { dragX = 0f },
                                    onDragEnd = {
                                        if (dragX > 70f) onSwitchAdjacentTab(-1)
                                        else if (dragX < -70f) onSwitchAdjacentTab(1)
                                        dragX = 0f
                                    },
                                    onHorizontalDrag = { _, delta -> dragX += delta }
                                )
                            }
                            .pointerInput(Unit) {
                                var dragY = 0f
                                detectVerticalDragGestures(
                                    onDragStart = { dragY = 0f },
                                    onDragEnd = {
                                        if (dragY > 60f) onOpenTabSwitcher()
                                        dragY = 0f
                                    },
                                    onVerticalDrag = { _, delta -> dragY += delta }
                                )
                            }
                    } else Modifier
                )
                .dragAndDropTarget(
                    shouldStartDragAndDrop = { event ->
                        event.mimeTypes().any { it == android.content.ClipDescription.MIMETYPE_TEXT_PLAIN || it == "text/uri-list" }
                    },
                    target = dropCallback
                )
        ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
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
                        contentDescription = stringResource(R.string.nav_site_shields),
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
                    val hostLabel = runCatching { android.net.Uri.parse(focusedTab?.url.orEmpty()).host }.getOrNull().orEmpty().ifBlank { "tabyou://" }
                    val shieldsUp = focusedTab?.isTrackingProtectionEnabled != false
                    val isSecure = focusedTab?.isSecure == true
                    Column(
                        modifier = Modifier
                            .width(268.dp)
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = hostLabel,
                            color = c.textPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = TextStyle(textDirection = TextDirection.Ltr)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isSecure) Color(0xFF34D399).copy(alpha = 0.16f) else Color(0xFFF59E0B).copy(alpha = 0.16f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = stringResource(if (isSecure) R.string.shields_secure_https else R.string.shields_not_secure),
                                    color = if (isSecure) Color(0xFF34D399) else Color(0xFFF59E0B),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = stringResource(R.string.shields_blocked_badge, blockedTrackersCount),
                                color = c.textSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }
                    HorizontalDivider(color = c.divider)
                    DropdownMenuItem(
                        text = {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.shields_site_label),
                                    color = c.textPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (shieldsUp) Color(0xFF34D399).copy(alpha = 0.2f) else c.textMuted.copy(alpha = 0.2f))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = stringResource(if (shieldsUp) R.string.shields_up else R.string.shields_down),
                                        color = if (shieldsUp) Color(0xFF34D399) else c.textMuted,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        },
                        onClick = {
                            shieldMenuExpanded = false
                            onToggleSiteTracking()
                        }
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "${stringResource(R.string.shields_js_label)}: ${stringResource(if (focusedTab?.isJavascriptEnabled != false) R.string.shields_allowed else R.string.shields_blocked)}",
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
                        text = {
                            Text(
                                text = "${stringResource(R.string.shields_cookie_banner_label)}: ${stringResource(if (isSiteCookieBannerAutoDismiss) R.string.shields_auto_hide else R.string.shields_show)}",
                                color = c.textPrimary,
                                fontSize = 13.sp
                            )
                        },
                        onClick = {
                            shieldMenuExpanded = false
                            onToggleSiteCookieBanner()
                        }
                    )
                    HorizontalDivider(color = c.divider)
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.shields_blocked_requests, focusedTab?.blockedTrackersCount ?: 0), color = c.accent, fontSize = 13.sp, fontWeight = FontWeight.Medium) },
                        onClick = {
                            shieldMenuExpanded = false
                            onOpenShieldInspector()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.shields_hide_element), color = c.textPrimary, fontSize = 13.sp) },
                        onClick = {
                            shieldMenuExpanded = false
                            onStartElementHider()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.shields_storage_inspector), color = c.textPrimary, fontSize = 13.sp) },
                        onClick = {
                            shieldMenuExpanded = false
                            onOpenStorageInspector()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.shields_clear_site_data), color = Color(0xFFF87171), fontSize = 13.sp) },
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
                textStyle = TextStyle(color = c.textPrimary, fontSize = 14.sp, textDirection = TextDirection.Ltr),
                cursorBrush = SolidColor(c.accent),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                keyboardActions = KeyboardActions(onGo = { onSubmitAddress() }),
                decorationBox = { innerTextField ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (addressText.isEmpty() && addressPlaceholder.isNotEmpty()) {
                            Text(
                                text = addressPlaceholder,
                                color = c.textMuted,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = TextStyle(textDirection = TextDirection.Ltr)
                            )
                        }
                        innerTextField()
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(addressFocusRequester)
                    .onPreviewKeyEvent { ev ->
                        if (ev.key == Key.Enter || ev.key == Key.NumPadEnter) {
                            if (ev.type == KeyEventType.KeyDown) {
                                onSubmitAddress()
                            }
                            true
                        } else {
                            false
                        }
                    }
                    .onFocusChanged { onAddressFocusChanged(it.isFocused) }
            )
            if (siteZoomPercent != 100) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(c.accent.copy(alpha = 0.2f))
                        .clickable(onClick = onResetZoom)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "$siteZoomPercent%",
                        color = c.accent,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
            }
            IconButton(onClick = onOpenCommandPalette, modifier = Modifier.size(24.dp)) {
                Icon(Icons.Default.Search, contentDescription = stringResource(R.string.nav_command_palette), tint = c.textMuted, modifier = Modifier.size(16.dp))
            }
            Spacer(modifier = Modifier.width(4.dp))
            IconButton(onClick = onToggleBookmark, modifier = Modifier.size(24.dp)) {
                Icon(
                    imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                    contentDescription = stringResource(R.string.nav_bookmark),
                    tint = if (isBookmarked) c.accent else c.textMuted,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
            if (focusedTab?.isLoading == true) {
                LinearProgressIndicator(
                    progress = { (focusedTab.progress / 100f).coerceIn(0.08f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .align(Alignment.BottomCenter),
                    color = c.accent,
                    trackColor = Color.Transparent
                )
            }
        }

        Spacer(modifier = Modifier.width(6.dp))

        // Tab-count badge opening the Visual Tab Switcher Grid
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(TabYouTokens.RadiusSm))
                .border(1.5.dp, c.textSecondary, RoundedCornerShape(TabYouTokens.RadiusSm))
                .clickable { onOpenTabSwitcher() },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (tabCount > 99) "∞" else "$tabCount",
                color = c.textPrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Box {
            IconButton(onClick = { splitMenuExpanded = true }, modifier = Modifier.size(36.dp)) {
                Icon(
                    Icons.Default.Splitscreen,
                    contentDescription = stringResource(R.string.nav_split_layout),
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
            Icon(Icons.Default.Extension, contentDescription = stringResource(R.string.nav_extensions), tint = c.textSecondary, modifier = Modifier.size(19.dp))
        }

        Box {
            IconButton(onClick = { moreMenuExpanded = true }, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Default.MoreVert, contentDescription = stringResource(R.string.nav_more_tools), tint = c.textSecondary, modifier = Modifier.size(19.dp))
            }
            if (!isCompact) DropdownMenu(
                expanded = moreMenuExpanded,
                onDismissRequest = { moreMenuExpanded = false },
                containerColor = c.bgSidebar
            ) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.menu_settings_backup_updates), color = c.accent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold) },
                    leadingIcon = { Icon(Icons.Default.Settings, contentDescription = null, tint = c.accent) },
                    onClick = {
                        moreMenuExpanded = false
                        onOpenSettings()
                    }
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.menu_downloads), color = c.textPrimary, fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Default.Download, contentDescription = null, tint = c.accent) },
                    onClick = {
                        moreMenuExpanded = false
                        onDropUrl(UrlResolver.DOWNLOADS_URL)
                    }
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.menu_bookmarks), color = c.textPrimary, fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Default.BookmarkBorder, contentDescription = null, tint = c.textSecondary) },
                    onClick = {
                        moreMenuExpanded = false
                        onDropUrl(UrlResolver.BOOKMARKS_URL)
                    }
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.menu_history), color = c.textPrimary, fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Default.History, contentDescription = null, tint = c.textSecondary) },
                    onClick = {
                        moreMenuExpanded = false
                        onDropUrl(UrlResolver.HISTORY_URL)
                    }
                )
                HorizontalDivider(color = c.divider)
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.menu_command_palette_shortcut), color = c.textPrimary, fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = c.accent) },
                    onClick = {
                        moreMenuExpanded = false
                        onOpenCommandPalette()
                    }
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.menu_focus_mode_shortcut), color = c.textPrimary, fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Default.Fullscreen, contentDescription = null, tint = c.accent) },
                    onClick = {
                        moreMenuExpanded = false
                        onToggleFocusMode()
                    }
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.menu_new_window_shortcut), color = c.textPrimary, fontSize = 13.sp) },
                    onClick = {
                        moreMenuExpanded = false
                        onOpenNewWindow()
                    }
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.menu_find_in_page_shortcut), color = c.textPrimary, fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = c.textSecondary) },
                    onClick = {
                        moreMenuExpanded = false
                        onOpenFindInPage()
                    }
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.menu_reader_mode), color = c.textPrimary, fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = c.textSecondary) },
                    onClick = {
                        moreMenuExpanded = false
                        onToggleReader()
                    }
                )
                DropdownMenuItem(
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(stringResource(R.string.menu_reader_style), color = c.textSecondary, fontSize = 11.sp)
                            TextButton(onClick = { onApplyReaderStyle("dark", 18) }) { Text(stringResource(R.string.menu_reader_dark), fontSize = 11.sp) }
                            TextButton(onClick = { onApplyReaderStyle("oled", 18) }) { Text(stringResource(R.string.reader_theme_oled), fontSize = 11.sp) }
                            TextButton(onClick = { onApplyReaderStyle("sepia", 18) }) { Text(stringResource(R.string.menu_reader_sepia), fontSize = 11.sp) }
                            TextButton(onClick = { onApplyReaderStyle("light", 18) }) { Text(stringResource(R.string.menu_reader_light), fontSize = 11.sp) }
                        }
                    },
                    onClick = {}
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.menu_save_pdf), color = c.textPrimary, fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Default.Download, contentDescription = null, tint = c.textSecondary) },
                    onClick = {
                        moreMenuExpanded = false
                        onSaveAsPdf()
                    }
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.menu_screenshot_full), color = c.textPrimary, fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Default.Download, contentDescription = null, tint = c.textSecondary) },
                    onClick = {
                        moreMenuExpanded = false
                        onCaptureScreenshot()
                    }
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.menu_save_offline), color = c.textPrimary, fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = c.textSecondary) },
                    onClick = {
                        moreMenuExpanded = false
                        onSaveOffline()
                    }
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.menu_translate_page), color = c.textPrimary, fontSize = 13.sp) },
                    onClick = {
                        moreMenuExpanded = false
                        onTranslatePage()
                    }
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.menu_add_home_screen), color = c.textPrimary, fontSize = 13.sp) },
                    onClick = {
                        moreMenuExpanded = false
                        onAddToHomeScreen()
                    }
                )
                DropdownMenuItem(
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(stringResource(R.string.menu_speed), color = c.textSecondary, fontSize = 11.sp)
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
                            Text(stringResource(R.string.menu_volume), color = c.textSecondary, fontSize = 11.sp)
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
                    text = { Text(stringResource(R.string.menu_console_shortcut), color = c.textPrimary, fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Default.Terminal, contentDescription = null, tint = c.textSecondary) },
                    onClick = {
                        moreMenuExpanded = false
                        onToggleConsole()
                    }
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.menu_userscripts_css), color = c.textPrimary, fontSize = 13.sp) },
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
                            Text(stringResource(R.string.menu_desktop_site), color = c.textPrimary, fontSize = 13.sp)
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
                            Text(stringResource(R.string.menu_zoom_percent, siteZoomPercent), color = c.textPrimary, fontSize = 13.sp, modifier = Modifier.weight(1f))
                            TextButton(onClick = { onAdjustZoom(-15) }) { Text("−", color = c.textPrimary) }
                            TextButton(onClick = { onResetZoom() }) { Text("100%", color = c.textSecondary, fontSize = 11.sp) }
                            TextButton(onClick = { onAdjustZoom(15) }) { Text("+", color = c.accent) }
                        }
                    },
                    onClick = {}
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.menu_reopen_closed_shortcut), color = c.textPrimary, fontSize = 13.sp) },
                    onClick = {
                        moreMenuExpanded = false
                        onReopenClosedTab()
                    }
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.menu_pip), color = c.textPrimary, fontSize = 13.sp) },
                    onClick = {
                        moreMenuExpanded = false
                        onEnterPip()
                    }
                )
                if (!isDefaultBrowser) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.menu_set_default_browser), color = c.accent, fontSize = 13.sp) },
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
                    contentDescription = stringResource(R.string.action_back),
                    tint = if (focusedTab?.canGoBack == true) c.textPrimary else c.textMuted.copy(alpha = 0.4f),
                    modifier = Modifier.size(18.dp)
                )
            }
            IconButton(onClick = onForward, enabled = focusedTab?.canGoForward == true, modifier = Modifier.size(32.dp)) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = stringResource(R.string.nav_forward),
                    tint = if (focusedTab?.canGoForward == true) c.textPrimary else c.textMuted.copy(alpha = 0.4f),
                    modifier = Modifier.size(18.dp)
                )
            }
            IconButton(onClick = onReloadOrStop, modifier = Modifier.size(32.dp)) {
                Icon(
                    imageVector = if (focusedTab?.isLoading == true) Icons.Default.Close else Icons.Default.Refresh,
                    contentDescription = stringResource(R.string.nav_reload),
                    tint = c.textSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
            if (showHomeButton) {
                IconButton(onClick = onHome, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = Icons.Default.Home,
                        contentDescription = stringResource(R.string.nav_home),
                        tint = c.textSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            IconButton(onClick = onOpenSettings, modifier = Modifier.size(32.dp)) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = stringResource(R.string.settings_title),
                    tint = c.textSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
    if (isCompact && moreMenuExpanded) {
        ModalBottomSheet(
            onDismissRequest = { moreMenuExpanded = false },
            containerColor = c.bgSidebar,
            shape = RoundedCornerShape(topStart = TabYouTokens.RadiusSheet, topEnd = TabYouTokens.RadiusSheet)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SheetQuickTile(Icons.Default.Download, stringResource(R.string.menu_downloads), c.accent, Modifier.weight(1f)) {
                        moreMenuExpanded = false; onDropUrl(UrlResolver.DOWNLOADS_URL)
                    }
                    SheetQuickTile(Icons.Default.BookmarkBorder, stringResource(R.string.menu_bookmarks), c.textPrimary, Modifier.weight(1f)) {
                        moreMenuExpanded = false; onDropUrl(UrlResolver.BOOKMARKS_URL)
                    }
                    SheetQuickTile(Icons.Default.History, stringResource(R.string.menu_history), c.textPrimary, Modifier.weight(1f)) {
                        moreMenuExpanded = false; onDropUrl(UrlResolver.HISTORY_URL)
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SheetQuickTile(Icons.Default.Fullscreen, stringResource(R.string.menu_focus_short), c.textPrimary, Modifier.weight(1f)) {
                        moreMenuExpanded = false; onToggleFocusMode()
                    }
                    SheetQuickTile(Icons.Default.Search, stringResource(R.string.menu_find_short), c.textPrimary, Modifier.weight(1f)) {
                        moreMenuExpanded = false; onOpenFindInPage()
                    }
                    SheetQuickTile(Icons.Default.Settings, stringResource(R.string.settings_title), c.accent, Modifier.weight(1f)) {
                        moreMenuExpanded = false; onOpenSettings()
                    }
                }
                HorizontalDivider(color = c.divider)
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.nav_command_palette), color = c.textPrimary, fontSize = 14.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = c.accent) },
                    onClick = { moreMenuExpanded = false; onOpenCommandPalette() }
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.menu_reader_mode), color = c.textPrimary, fontSize = 14.sp) },
                    leadingIcon = { Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = c.textSecondary) },
                    onClick = { moreMenuExpanded = false; onToggleReader() }
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.menu_save_pdf), color = c.textPrimary, fontSize = 14.sp) },
                    leadingIcon = { Icon(Icons.Default.Download, contentDescription = null, tint = c.textSecondary) },
                    onClick = { moreMenuExpanded = false; onSaveAsPdf() }
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.menu_screenshot_full), color = c.textPrimary, fontSize = 14.sp) },
                    leadingIcon = { Icon(Icons.Default.Download, contentDescription = null, tint = c.textSecondary) },
                    onClick = { moreMenuExpanded = false; onCaptureScreenshot() }
                )
                DropdownMenuItem(
                    text = { Text(stringResource(if (focusedTab?.isDesktopMode != false) R.string.menu_desktop_site_checked else R.string.menu_desktop_site), color = c.textPrimary, fontSize = 14.sp) },
                    leadingIcon = { Icon(Icons.Default.Public, contentDescription = null, tint = c.textSecondary) },
                    onClick = { moreMenuExpanded = false; onToggleDesktopMode() }
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.menu_extensions_store), color = c.textPrimary, fontSize = 14.sp) },
                    leadingIcon = { Icon(Icons.Default.Extension, contentDescription = null, tint = c.textSecondary) },
                    onClick = { moreMenuExpanded = false; onOpenExtensions() }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
    }
}

@Composable
private fun SheetQuickTile(
    icon: ImageVector,
    label: String,
    tint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val c = LocalTabYouColors.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(TabYouTokens.RadiusMd))
            .background(c.bgSurface)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(20.dp))
        Text(label, color = c.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.Medium, maxLines = 1)
    }
}
