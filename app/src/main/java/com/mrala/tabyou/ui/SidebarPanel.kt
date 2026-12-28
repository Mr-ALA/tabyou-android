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
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.material.icons.filled.Cast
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
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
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
import androidx.compose.ui.res.stringResource
import com.mrala.tabyou.R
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
import androidx.compose.ui.focus.focusProperties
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
import com.mrala.tabyou.isHiddenByCollapsedParent
import com.mrala.tabyou.VaultSyncManager
import com.mrala.tabyou.WebAppShortcutHelper
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.input.pointer.pointerInput
import org.mozilla.geckoview.GeckoView


@Composable
internal fun IconRailSidebar(
    state: TabYouState
) {
    val c = LocalTabYouColors.current
    Column(
        modifier = Modifier
            .width(56.dp)
            .fillMaxHeight()
            .background(c.bgSidebar)
            .pointerInput(Unit) {
                detectTapGestures { state.isSidebarVisible = true }
            }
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
                .focusProperties { canFocus = false }
        ) {
            Icon(Icons.Default.Add, contentDescription = stringResource(R.string.sidebar_new_tab), tint = c.accent, modifier = Modifier.size(18.dp))
        }
        HorizontalDivider(color = c.divider)
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            items(state.tabs, key = { "rail-${it.id}" }) { tab ->
                val active = state.focusedTab?.id == tab.id
                val childCount = if (state.settings?.treeStyleTabsEnabled != false) state.childCountOf(tab.id) else 0
            if (childCount > 0) {
                IconButton(
                    onClick = { tab.isBranchCollapsed = !tab.isBranchCollapsed },
                    modifier = Modifier.size(18.dp)
                ) {
                    Icon(
                        imageVector = if (tab.isBranchCollapsed) Icons.AutoMirrored.Filled.KeyboardArrowRight else Icons.Default.ExpandMore,
                        contentDescription = if (tab.isBranchCollapsed) "Expand branch" else "Collapse branch",
                        tint = c.textMuted,
                        modifier = Modifier.size(14.dp)
                    )
                }
                Spacer(modifier = Modifier.width(2.dp))
            }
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
internal fun VerticalTabSidebar(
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
                        contentDescription = stringResource(R.string.sidebar_new_group),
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
                        Icon(Icons.Default.Add, contentDescription = stringResource(R.string.sidebar_new_tab), tint = c.accent, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.sidebar_new_tab), color = c.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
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
                            Text(stringResource(R.string.sidebar_filter_tabs), color = c.textMuted, fontSize = 12.sp)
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
                            Icon(Icons.Default.Close, contentDescription = stringResource(R.string.sidebar_clear_filter), tint = c.textMuted, modifier = Modifier.size(13.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                val qLower = tabSearchQuery.trim().lowercase()
                fun matchesTabQuery(t: TabEntry): Boolean =
                    qLower.isEmpty() || t.title.lowercase().contains(qLower) || t.url.lowercase().contains(qLower)

                val treeEnabled = state.settings?.treeStyleTabsEnabled != false
                fun isVisibleInTree(t: TabEntry): Boolean =
                    qLower.isNotEmpty() || !treeEnabled || !isHiddenByCollapsedParent(t, state.tabs)

                val splitMemberIds = state.splitUnits.flatMap { it.tabIds }.toSet()
                val pinnedTabs = state.tabs.filter { it.isPinned && it.id !in splitMemberIds && matchesTabQuery(it) }
                val ungroupedTabs = state.tabs.filter { !it.isPinned && it.groupId == null && it.id !in splitMemberIds && matchesTabQuery(it) && isVisibleInTree(it) }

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
                                    val splitCtx = androidx.compose.ui.platform.LocalContext.current
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = {
                                                state.saveSplitGroupAsTemplate(unit.id, "Split (${unit.tabIds.size} tabs)")
                                                android.widget.Toast.makeText(splitCtx, "Saved as session template", android.widget.Toast.LENGTH_SHORT).show()
                                            },
                                            modifier = Modifier.size(22.dp)
                                        ) {
                                            Icon(Icons.Default.BookmarkBorder, contentDescription = "Save split as template", tint = c.textMuted, modifier = Modifier.size(13.dp))
                                        }
                                        IconButton(
                                            onClick = {
                                                val urls = unit.tabIds.mapNotNull { tid -> state.tabs.firstOrNull { it.id == tid }?.url }
                                                val shareText = com.mrala.tabyou.SessionTemplateCodec.formatSplitGroupShareText(
                                                    title = "TabYou Split Group",
                                                    layoutLabel = unit.layoutMode.label,
                                                    urls = urls
                                                )
                                                val sendIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                                    type = "text/plain"
                                                    putExtra(android.content.Intent.EXTRA_TEXT, shareText)
                                                }
                                                splitCtx.startActivity(android.content.Intent.createChooser(sendIntent, "Share Split Group"))
                                            },
                                            modifier = Modifier.size(22.dp)
                                        ) {
                                            Icon(Icons.Default.Share, contentDescription = "Share split group", tint = c.textMuted, modifier = Modifier.size(13.dp))
                                        }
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
                            Text(stringResource(R.string.sidebar_pinned), color = c.textMuted, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 4.dp))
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
                                            contentDescription = stringResource(R.string.sidebar_group_options),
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
                                        text = { Text(stringResource(R.string.sidebar_rename_group), color = c.textPrimary, fontSize = 13.sp) },
                                        onClick = {
                                            groupMenuExpanded = false
                                            renameInput = group.name
                                            renameDialogOpen = true
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.sidebar_new_tab_in_group), color = c.textPrimary, fontSize = 13.sp) },
                                        onClick = {
                                            groupMenuExpanded = false
                                            state.openNewTab(groupId = group.id, makePrimary = true)
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.sidebar_ungroup_tabs), color = c.textSecondary, fontSize = 13.sp) },
                                        onClick = {
                                            groupMenuExpanded = false
                                            state.ungroupTabs(group.id)
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.sidebar_delete_group), color = Color(0xFFF87171), fontSize = 13.sp) },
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
                                    title = { Text(stringResource(R.string.sidebar_rename_group), color = c.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold) },
                                    text = {
                                        OutlinedTextField(
                                            value = renameInput,
                                            onValueChange = { renameInput = it },
                                            singleLine = true,
                                            label = { Text(stringResource(R.string.sidebar_group_name_label)) }
                                        )
                                    },
                                    confirmButton = {
                                        TextButton(onClick = {
                                            state.renameGroup(group.id, renameInput)
                                            renameDialogOpen = false
                                        }) {
                                            Text(stringResource(R.string.action_save), color = c.accent)
                                        }
                                    },
                                    dismissButton = {
                                        TextButton(onClick = { renameDialogOpen = false }) {
                                            Text(stringResource(R.string.action_cancel), color = c.textSecondary)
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
                        Box(modifier = Modifier.animateItem()) {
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
            }

            SidebarPanel.BOOKMARKS -> {
                var showReadingList by remember { mutableStateOf(false) }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(stringResource(R.string.menu_bookmarks), color = c.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        text = "Full Page ↗",
                        color = c.accent,
                        fontSize = 11.sp,
                        modifier = Modifier.clickable { state.openBookmarksTab() }
                    )
                }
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
                        Text(stringResource(R.string.menu_bookmarks), color = if (!showReadingList) c.accent else c.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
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
                        Text(stringResource(R.string.sidebar_reading_count, state.readingList.size), color = if (showReadingList) c.accent else c.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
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
                                Text(stringResource(R.string.sidebar_no_offline), color = c.textMuted, fontSize = 12.sp)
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
                                        Text(stringResource(R.string.sidebar_offline_url, rl.url), color = c.textMuted, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    IconButton(onClick = { state.removeReadingListItem(rl) }, modifier = Modifier.size(20.dp)) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = "Remove", tint = c.textSecondary, modifier = Modifier.size(14.dp))
                                    }
                                }
                            }
                        }
                    } else if (state.bookmarks.isEmpty()) {
                        item {
                            Text(stringResource(R.string.sidebar_no_bookmarks), color = c.textMuted, fontSize = 12.sp)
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
                    Text(stringResource(R.string.menu_history), color = c.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Full ↗",
                            color = c.accent,
                            fontSize = 11.sp,
                            modifier = Modifier.clickable { state.openHistoryTab() }
                        )
                        if (state.history.isNotEmpty()) {
                            Text(
                                "Clear",
                                color = c.textMuted,
                                fontSize = 11.sp,
                                modifier = Modifier.clickable { state.clearHistory() }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (state.history.isEmpty()) {
                        item {
                            Text(stringResource(R.string.sidebar_no_history), color = c.textMuted, fontSize = 12.sp)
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
                    Text(stringResource(R.string.menu_downloads), color = c.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Full ↗",
                            color = c.accent,
                            fontSize = 11.sp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { state.openDownloadsTab() }
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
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
                            Text(stringResource(R.string.mgr_saf_folder), color = c.accent, fontSize = 11.sp)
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
                            Text(stringResource(R.string.sidebar_no_downloads), color = c.textMuted, fontSize = 12.sp)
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

        val activeMediaTab = state.tabs.firstOrNull { it.isAudioPlaying }
        if (activeMediaTab != null) {
            val mediaCtx = androidx.compose.ui.platform.LocalContext.current
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(c.bgSurface)
                    .border(1.dp, c.accent.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                    .clickable { state.selectTab(activeMediaTab.id) }
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.GraphicEq,
                    contentDescription = null,
                    tint = c.accent,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = activeMediaTab.title.ifBlank { "Playing Media" },
                    color = c.textPrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = { state.togglePlayPauseTab(activeMediaTab.id) },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = stringResource(R.string.sidebar_play_pause), tint = c.textPrimary, modifier = Modifier.size(15.dp))
                }
                IconButton(
                    onClick = { state.toggleMuteTab(activeMediaTab.id) },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        if (activeMediaTab.isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = if (activeMediaTab.isMuted) "Unmute" else "Mute",
                        tint = if (activeMediaTab.isMuted) Color(0xFFF87171) else c.textSecondary,
                        modifier = Modifier.size(14.dp)
                    )
                }
                IconButton(
                    onClick = {
                        val sendIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(android.content.Intent.EXTRA_SUBJECT, activeMediaTab.title)
                            putExtra(android.content.Intent.EXTRA_TEXT, activeMediaTab.url)
                        }
                        mediaCtx.startActivity(android.content.Intent.createChooser(sendIntent, "Cast / Share Media Link"))
                    },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(Icons.Default.Cast, contentDescription = stringResource(R.string.sidebar_cast_share), tint = c.textSecondary, modifier = Modifier.size(14.dp))
                }
                IconButton(
                    onClick = { state.triggerVideoDownloadHelper(activeMediaTab.id) },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(Icons.Default.Download, contentDescription = stringResource(R.string.sidebar_detect_media), tint = c.textSecondary, modifier = Modifier.size(14.dp))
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
            horizontalArrangement = Arrangement.End
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { state.burnWorkspace(state.activeWorkspaceId) }, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Default.Whatshot, contentDescription = stringResource(R.string.sidebar_burn_workspace), tint = Color(0xFFF87171), modifier = Modifier.size(16.dp))
                }
                IconButton(onClick = onOpenExtensionsStore, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Default.Extension, contentDescription = stringResource(R.string.nav_extensions), tint = c.textSecondary, modifier = Modifier.size(16.dp))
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
                title = { Text(stringResource(R.string.sidebar_edit_profile_title, target.name), color = c.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = editName,
                            onValueChange = { editName = it },
                            label = { Text(stringResource(R.string.sidebar_profile_name_label)) },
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
                            Text(stringResource(R.string.sidebar_require_bio_lock), color = c.textSecondary, fontSize = 12.sp)
                        }
                        if (target.id != "default") {
                            TextButton(onClick = {
                                profileActionTarget = null
                                profileConfirmDelete = target
                            }) {
                                Text(stringResource(R.string.sidebar_delete_profile_ellipsis), color = Color(0xFFF87171), fontSize = 12.sp)
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        pm?.updateProfile(target.id, editName, editColor, editBio)
                        profileActionTarget = null
                    }) {
                        Text(stringResource(R.string.action_save), color = c.accent, fontWeight = FontWeight.SemiBold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { profileActionTarget = null }) {
                        Text(stringResource(R.string.action_cancel), color = c.textSecondary)
                    }
                }
            )
        }

        profileConfirmDelete?.let { target ->
            AlertDialog(
                onDismissRequest = { profileConfirmDelete = null },
                containerColor = c.bgSidebar,
                title = { Text(stringResource(R.string.profiles_delete_confirm_title, target.name), color = c.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold) },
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
                        Text(stringResource(R.string.action_delete), color = Color(0xFFF87171), fontWeight = FontWeight.SemiBold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { profileConfirmDelete = null }) {
                        Text(stringResource(R.string.action_cancel), color = c.textSecondary)
                    }
                }
            )
        }

        if (showNewWorkspaceDialog) {
            AlertDialog(
                onDismissRequest = { showNewWorkspaceDialog = false },
                containerColor = c.bgSidebar,
                title = { Text(stringResource(R.string.sidebar_new_workspace), color = c.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = newWsName,
                            onValueChange = { newWsName = it },
                            label = { Text(stringResource(R.string.sidebar_workspace_name_label)) },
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
                            Text(stringResource(R.string.sidebar_private_ephemeral), color = c.textSecondary, fontSize = 13.sp, modifier = Modifier.weight(1f))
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
                        Text(stringResource(R.string.sidebar_create), color = c.accent)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showNewWorkspaceDialog = false }) {
                        Text(stringResource(R.string.action_cancel), color = c.textSecondary)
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
                    contentDescription = stringResource(R.string.sidebar_drag_reorder),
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
            val childCount = if (state.settings?.treeStyleTabsEnabled != false) state.childCountOf(tab.id) else 0
            if (childCount > 0) {
                IconButton(
                    onClick = { tab.isBranchCollapsed = !tab.isBranchCollapsed },
                    modifier = Modifier.size(18.dp)
                ) {
                    Icon(
                        imageVector = if (tab.isBranchCollapsed) Icons.AutoMirrored.Filled.KeyboardArrowRight else Icons.Default.ExpandMore,
                        contentDescription = if (tab.isBranchCollapsed) "Expand branch" else "Collapse branch",
                        tint = c.textMuted,
                        modifier = Modifier.size(14.dp)
                    )
                }
                Spacer(modifier = Modifier.width(2.dp))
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
            if (tab.isBranchCollapsed && childCount > 0) {
                Text(
                    text = "+$childCount",
                    color = c.accent,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(c.accent.copy(alpha = 0.14f))
                        .padding(horizontal = 4.dp, vertical = 1.dp)
                )
            }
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
                        contentDescription = stringResource(R.string.sidebar_pin_tab),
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
                        contentDescription = stringResource(R.string.sidebar_sleep_tab),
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
                    contentDescription = stringResource(R.string.switcher_close_tab_desc),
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
                text = { Text(stringResource(R.string.sidebar_duplicate_tab), color = c.textPrimary, fontSize = 13.sp) },
                onClick = {
                    menuExpanded = false
                    state.duplicateTab(tab.id)
                }
            )
            val rowCtx = androidx.compose.ui.platform.LocalContext.current
            DropdownMenuItem(
                text = { Text(stringResource(R.string.sidebar_open_new_window), color = c.textPrimary, fontSize = 13.sp) },
                onClick = {
                    menuExpanded = false
                    WebAppShortcutHelper.openNewTabYouWindow(rowCtx, tab.url)
                }
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.sidebar_close_other_tabs), color = c.textSecondary, fontSize = 13.sp) },
                onClick = {
                    menuExpanded = false
                    state.closeOtherTabs(tab.id)
                }
            )
            if (!active && !tab.isSleeping) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.sidebar_sleep_tab), color = c.textPrimary, fontSize = 13.sp) },
                    onClick = {
                        menuExpanded = false
                        state.sleepTab(tab.id)
                    }
                )
            }
            if (ownerUnit != null) {
                HorizontalDivider(color = c.divider)
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.sidebar_take_out_split), color = c.accent, fontSize = 13.sp) },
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
                        text = { Text(stringResource(R.string.sidebar_remove_from_group), color = c.textSecondary, fontSize = 13.sp) },
                        onClick = {
                            menuExpanded = false
                            state.moveTabToGroup(tab.id, null)
                        }
                    )
                }
                state.groups.filter { it.id != tab.groupId }.forEach { grp ->
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.sidebar_move_to_group, grp.name), color = c.textPrimary, fontSize = 13.sp) },
                        onClick = {
                            menuExpanded = false
                            state.moveTabToGroup(tab.id, grp.id)
                        }
                    )
                }
            }
            val otherWorkspaces = state.workspaces.filter { it.id != tab.workspaceId }
            if (otherWorkspaces.isNotEmpty()) {
                HorizontalDivider(color = c.divider)
                otherWorkspaces.forEach { ws ->
                    DropdownMenuItem(
                        leadingIcon = {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(Color(ws.colorHex))
                            )
                        },
                        text = {
                            Text(
                                text = stringResource(R.string.sidebar_move_to_workspace, ws.name),
                                color = c.textPrimary,
                                fontSize = 13.sp
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            state.moveTabToWorkspace(tab.id, ws.id)
                        }
                    )
                }
            }
        }
    }
}
