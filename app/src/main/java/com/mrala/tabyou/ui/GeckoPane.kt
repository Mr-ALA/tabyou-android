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


@SuppressLint("ClickableViewAccessibility")
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun GeckoPane(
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
            UrlResolver.BOOKMARKS_URL -> {
                BookmarksManagerPage(state = state, modifier = Modifier.fillMaxSize())
            }
            UrlResolver.HISTORY_URL -> {
                HistoryManagerPage(state = state, modifier = Modifier.fillMaxSize())
            }
            UrlResolver.DOWNLOADS_URL -> {
                DownloadsManagerPage(
                    state = state,
                    onPickDownloadFolder = onPickDownloadFolder,
                    modifier = Modifier.fillMaxSize()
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

