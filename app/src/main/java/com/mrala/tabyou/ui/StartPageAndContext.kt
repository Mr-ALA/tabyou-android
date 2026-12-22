package com.mrala.tabyou.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Splitscreen
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import com.mrala.tabyou.ContextMenuData
import com.mrala.tabyou.FaviconCache
import com.mrala.tabyou.R
import com.mrala.tabyou.SavedLoginEntry
import com.mrala.tabyou.TabEntry
import com.mrala.tabyou.TabYouState
import com.mrala.tabyou.UrlResolver
import org.mozilla.geckoview.GeckoSession
import org.mozilla.geckoview.GeckoView

private data class QuickTile(val title: String, val url: String)

private val DEFAULT_QUICK_TILES = listOf(
    QuickTile("DuckDuckGo", "https://start.duckduckgo.com/"),
    QuickTile("GitHub", "https://github.com/"),
    QuickTile("Extensions (AMO)", UrlResolver.AMO_EXTENSIONS_URL),
    QuickTile("Wikipedia", "https://en.wikipedia.org/")
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TabYouStartPage(
    tab: TabEntry,
    state: TabYouState,
    modifier: Modifier = Modifier
) {
    val c = LocalTabYouColors.current
    var query by remember { mutableStateOf("") }
    var showAddTileDialog by remember { mutableStateOf(false) }
    var newTileTitle by remember { mutableStateOf("") }
    var newTileUrl by remember { mutableStateOf("") }
    var speedDialMenuTile by remember { mutableStateOf<com.mrala.tabyou.SpeedDialTile?>(null) }
    var confirmDeleteTile by remember { mutableStateOf<com.mrala.tabyou.SpeedDialTile?>(null) }

    val tiles = state.speedDialTiles

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(c.bgSidebar)
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.widthIn(max = 680.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (tab.isPrivate) stringResource(R.string.start_private_title) else stringResource(R.string.app_name),
                color = c.textPrimary,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (tab.isPrivate) {
                    stringResource(R.string.start_private_subtitle)
                } else {
                    stringResource(R.string.start_subtitle)
                },
                color = c.textSecondary,
                fontSize = 13.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(c.bgSurface)
                    .border(1.dp, c.divider, RoundedCornerShape(14.dp))
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Search, contentDescription = null, tint = c.accent, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (query.isEmpty()) {
                        Text(stringResource(R.string.start_search_placeholder), color = c.textMuted, fontSize = 15.sp)
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        textStyle = TextStyle(color = c.textPrimary, fontSize = 15.sp),
                        cursorBrush = SolidColor(c.accent),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                        keyboardActions = KeyboardActions(onGo = {
                            if (query.isNotBlank()) {
                                state.navigateTab(tab, query)
                            }
                        }),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 96.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(tiles, key = { it.id }) { tile ->
                    val favicon = FaviconCache.getOrFetch(tile.url)
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(c.bgSurface)
                            .border(1.dp, c.divider, RoundedCornerShape(12.dp))
                            .combinedClickable(
                                onClick = { state.navigateTab(tab, tile.url) },
                                onLongClick = { speedDialMenuTile = tile }
                            )
                            .padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (favicon != null) {
                            Image(
                                bitmap = favicon,
                                contentDescription = null,
                                modifier = Modifier.size(24.dp).clip(RoundedCornerShape(6.dp))
                            )
                        } else {
                            Icon(Icons.Default.Public, contentDescription = null, tint = c.accent, modifier = Modifier.size(24.dp))
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = tile.title,
                            color = c.textPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                item(key = "add-speed-dial") {
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(c.bgSurface)
                            .border(1.dp, c.divider, RoundedCornerShape(12.dp))
                            .clickable { showAddTileDialog = true }
                            .padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.Add, contentDescription = stringResource(R.string.start_add_tile), tint = c.accent, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.start_add_tile),
                            color = c.textSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }

    if (showAddTileDialog) {
        AlertDialog(
            onDismissRequest = { showAddTileDialog = false },
            containerColor = c.bgSidebar,
            title = { Text(stringResource(R.string.start_add_shortcut_title), color = c.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newTileTitle,
                        onValueChange = { newTileTitle = it },
                        label = { Text(stringResource(R.string.start_title_optional)) },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = newTileUrl,
                        onValueChange = { newTileUrl = it },
                        label = { Text(stringResource(R.string.start_url_hint)) },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (newTileUrl.isNotBlank()) {
                        state.addSpeedDialTile(newTileTitle, newTileUrl)
                        newTileTitle = ""
                        newTileUrl = ""
                        showAddTileDialog = false
                    }
                }) {
                    Text(stringResource(R.string.start_add_button), color = c.accent)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddTileDialog = false }) {
                    Text(stringResource(R.string.action_cancel), color = c.textSecondary)
                }
            }
        )
    }

    speedDialMenuTile?.let { tile ->
        var editTitle by remember(tile.id) { mutableStateOf(tile.title) }
        var editUrl by remember(tile.id) { mutableStateOf(tile.url) }
        AlertDialog(
            onDismissRequest = { speedDialMenuTile = null },
            containerColor = c.bgSidebar,
            title = { Text(stringResource(R.string.start_edit_shortcut_title), color = c.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = editTitle,
                        onValueChange = { editTitle = it },
                        label = { Text(stringResource(R.string.start_title_label)) },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = editUrl,
                        onValueChange = { editUrl = it },
                        label = { Text(stringResource(R.string.start_url_label)) },
                        singleLine = true
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = {
                            speedDialMenuTile = null
                            state.openNewTab(tile.url, makePrimary = true)
                        }) {
                            Text(stringResource(R.string.context_open_new_tab), color = c.accent, fontSize = 12.sp)
                        }
                        TextButton(onClick = {
                            speedDialMenuTile = null
                            confirmDeleteTile = tile
                        }) {
                            Text(stringResource(R.string.start_delete_ellipsis), color = Color(0xFFF87171), fontSize = 12.sp)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (editUrl.isNotBlank()) {
                        state.updateSpeedDialTile(tile.id, editTitle, editUrl)
                    }
                    speedDialMenuTile = null
                }) {
                    Text(stringResource(R.string.action_save), color = c.accent, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { speedDialMenuTile = null }) {
                    Text(stringResource(R.string.action_cancel), color = c.textSecondary)
                }
            }
        )
    }

    confirmDeleteTile?.let { tile ->
        AlertDialog(
            onDismissRequest = { confirmDeleteTile = null },
            containerColor = c.bgSidebar,
            title = { Text(stringResource(R.string.start_delete_confirm_title, tile.title), color = c.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold) },
            text = { Text(stringResource(R.string.start_delete_confirm_body), color = c.textSecondary, fontSize = 12.sp) },
            confirmButton = {
                TextButton(onClick = {
                    state.removeSpeedDialTile(tile.id)
                    confirmDeleteTile = null
                }) {
                    Text(stringResource(R.string.action_delete), color = Color(0xFFF87171), fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDeleteTile = null }) {
                    Text(stringResource(R.string.action_cancel), color = c.textSecondary)
                }
            }
        )
    }
}

@Composable
fun LinkContextMenuDialog(
    data: ContextMenuData,
    pageUrl: String,
    isFocusMode: Boolean,
    matchingLogins: List<SavedLoginEntry> = emptyList(),
    onOpenNewTab: (String) -> Unit,
    onOpenSplitView: (String) -> Unit,
    onOpenQuickPeek: (String) -> Unit = {},
    onCopyUrl: (String) -> Unit,
    onBack: () -> Unit = {},
    onForward: () -> Unit = {},
    onReload: () -> Unit = {},
    onToggleFocusMode: () -> Unit = {},
    onToggleConsole: () -> Unit = {},
    onFillLogin: (SavedLoginEntry) -> Unit = {},
    onDismiss: () -> Unit
) {
    val primaryUrl = data.linkUri ?: data.srcUri
    val displayTitle = data.title?.takeIf { it.isNotBlank() } ?: primaryUrl ?: pageUrl

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = Color(0xFF161922),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .widthIn(max = 380.dp)
                .fillMaxWidth()
                .border(1.dp, Color(0xFF2B3142), RoundedCornerShape(14.dp))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = displayTitle,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = primaryUrl ?: pageUrl,
                    color = Color(0xFF64748B),
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = TextStyle(textDirection = TextDirection.Ltr)
                )
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = Color(0xFF2B3142))
                Spacer(modifier = Modifier.height(6.dp))

                if (primaryUrl != null) {
                    ContextActionRow(Icons.Default.Visibility, stringResource(R.string.context_open_quick_peek)) {
                        onOpenQuickPeek(primaryUrl)
                        onDismiss()
                    }
                    ContextActionRow(Icons.Default.Splitscreen, stringResource(R.string.context_open_split_view)) {
                        onOpenSplitView(primaryUrl)
                        onDismiss()
                    }
                    ContextActionRow(Icons.Default.Add, stringResource(R.string.context_open_new_tab)) {
                        onOpenNewTab(primaryUrl)
                        onDismiss()
                    }
                    ContextActionRow(Icons.Default.ContentCopy, stringResource(R.string.context_copy_url)) {
                        onCopyUrl(primaryUrl)
                        onDismiss()
                    }
                    if (data.srcUri != null && data.linkUri != null && data.srcUri != data.linkUri) {
                        ContextActionRow(Icons.Default.Public, stringResource(R.string.context_open_media_new_tab)) {
                            onOpenNewTab(data.srcUri)
                            onDismiss()
                        }
                    }
                    HorizontalDivider(color = Color(0xFF2B3142), modifier = Modifier.padding(vertical = 4.dp))
                }

                if (matchingLogins.isNotEmpty()) {
                    matchingLogins.take(2).forEach { login ->
                        ContextActionRow(Icons.Default.Key, stringResource(R.string.context_autofill_login, login.username)) {
                            onFillLogin(login)
                            onDismiss()
                        }
                    }
                    HorizontalDivider(color = Color(0xFF2B3142), modifier = Modifier.padding(vertical = 4.dp))
                }

                ContextActionRow(
                    icon = if (isFocusMode) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                    label = stringResource(if (isFocusMode) R.string.context_exit_focus else R.string.context_enter_focus)
                ) {
                    onToggleFocusMode()
                    onDismiss()
                }
                ContextActionRow(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.action_back)) {
                    onBack()
                    onDismiss()
                }
                ContextActionRow(Icons.AutoMirrored.Filled.ArrowForward, stringResource(R.string.nav_forward)) {
                    onForward()
                    onDismiss()
                }
                ContextActionRow(Icons.Default.Refresh, stringResource(R.string.nav_reload)) {
                    onReload()
                    onDismiss()
                }
                ContextActionRow(Icons.Default.Terminal, stringResource(R.string.context_console)) {
                    onToggleConsole()
                    onDismiss()
                }
            }
        }
    }
}

@Composable
private fun ContextActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = Color(0xFF4C8DFF), modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Text(label, color = Color(0xFFF1F5F9), fontSize = 14.sp)
    }
}

@Composable
fun QuickPeekDialog(
    session: GeckoSession,
    url: String,
    onPromoteTab: () -> Unit,
    onPromoteSplit: () -> Unit,
    onDismiss: () -> Unit
) {
    val c = LocalTabYouColors.current
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = c.bgFrame,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .height(580.dp)
                .border(1.dp, c.divider, RoundedCornerShape(16.dp))
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(c.bgSidebar)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Visibility, contentDescription = null, tint = c.accent, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = url,
                        color = c.textPrimary,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = onPromoteTab) {
                        Text(stringResource(R.string.peek_open_tab), color = c.accent, fontSize = 12.sp)
                    }
                    TextButton(onClick = onPromoteSplit) {
                        Text(stringResource(R.string.peek_split), color = c.textPrimary, fontSize = 12.sp)
                    }
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(R.string.action_close), color = c.textSecondary, fontSize = 12.sp)
                    }
                }
                AndroidView(
                    factory = { context -> GeckoView(context).apply { setSession(session) } },
                    update = { view -> if (view.session !== session) view.setSession(session) },
                    modifier = Modifier.weight(1f).fillMaxWidth()
                )
            }
        }
    }
}
