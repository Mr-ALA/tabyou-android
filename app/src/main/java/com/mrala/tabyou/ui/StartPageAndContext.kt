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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import com.mrala.tabyou.ContextMenuData
import com.mrala.tabyou.FaviconCache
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
                text = if (tab.isPrivate) "TabYou Private" else "TabYou",
                color = c.textPrimary,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (tab.isPrivate) {
                    "Isolated private session · No history saved"
                } else {
                    "Type a URL, search, or bang (!yt, !gh, !amo, !w)"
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
                        Text("Search or enter address…", color = c.textMuted, fontSize = 15.sp)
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
                        Icon(Icons.Default.Add, contentDescription = "Add Shortcut", tint = c.accent, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Add Tile",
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
            title = { Text("Add Speed Dial Shortcut", color = c.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newTileTitle,
                        onValueChange = { newTileTitle = it },
                        label = { Text("Title (optional)") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = newTileUrl,
                        onValueChange = { newTileUrl = it },
                        label = { Text("URL (e.g. https://reddit.com)") },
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
                    Text("Add", color = c.accent)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddTileDialog = false }) {
                    Text("Cancel", color = c.textSecondary)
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
            title = { Text("Edit Shortcut", color = c.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = editTitle,
                        onValueChange = { editTitle = it },
                        label = { Text("Title") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = editUrl,
                        onValueChange = { editUrl = it },
                        label = { Text("URL") },
                        singleLine = true
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = {
                            speedDialMenuTile = null
                            state.openNewTab(tile.url, makePrimary = true)
                        }) {
                            Text("Open in New Tab", color = c.accent, fontSize = 12.sp)
                        }
                        TextButton(onClick = {
                            speedDialMenuTile = null
                            confirmDeleteTile = tile
                        }) {
                            Text("Delete…", color = Color(0xFFF87171), fontSize = 12.sp)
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
                    Text("Save", color = c.accent, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { speedDialMenuTile = null }) {
                    Text("Cancel", color = c.textSecondary)
                }
            }
        )
    }

    confirmDeleteTile?.let { tile ->
        AlertDialog(
            onDismissRequest = { confirmDeleteTile = null },
            containerColor = c.bgSidebar,
            title = { Text("Delete \"${tile.title}\"?", color = c.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold) },
            text = { Text("Remove this shortcut from your Start Page?", color = c.textSecondary, fontSize = 12.sp) },
            confirmButton = {
                TextButton(onClick = {
                    state.removeSpeedDialTile(tile.id)
                    confirmDeleteTile = null
                }) {
                    Text("Delete", color = Color(0xFFF87171), fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDeleteTile = null }) {
                    Text("Cancel", color = c.textSecondary)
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
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = Color(0xFF2B3142))
                Spacer(modifier = Modifier.height(6.dp))

                if (primaryUrl != null) {
                    ContextActionRow(Icons.Default.Visibility, "Open in Quick Peek") {
                        onOpenQuickPeek(primaryUrl)
                        onDismiss()
                    }
                    ContextActionRow(Icons.Default.Splitscreen, "Open in Split View") {
                        onOpenSplitView(primaryUrl)
                        onDismiss()
                    }
                    ContextActionRow(Icons.Default.Add, "Open in New Tab") {
                        onOpenNewTab(primaryUrl)
                        onDismiss()
                    }
                    ContextActionRow(Icons.Default.ContentCopy, "Copy URL") {
                        onCopyUrl(primaryUrl)
                        onDismiss()
                    }
                    if (data.srcUri != null && data.linkUri != null && data.srcUri != data.linkUri) {
                        ContextActionRow(Icons.Default.Public, "Open Media in New Tab") {
                            onOpenNewTab(data.srcUri)
                            onDismiss()
                        }
                    }
                    HorizontalDivider(color = Color(0xFF2B3142), modifier = Modifier.padding(vertical = 4.dp))
                }

                if (matchingLogins.isNotEmpty()) {
                    matchingLogins.take(2).forEach { login ->
                        ContextActionRow(Icons.Default.Key, "Autofill: ${login.username}") {
                            onFillLogin(login)
                            onDismiss()
                        }
                    }
                    HorizontalDivider(color = Color(0xFF2B3142), modifier = Modifier.padding(vertical = 4.dp))
                }

                ContextActionRow(
                    icon = if (isFocusMode) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                    label = if (isFocusMode) "Exit Focus Mode" else "Enter Focus Mode (F11)"
                ) {
                    onToggleFocusMode()
                    onDismiss()
                }
                ContextActionRow(Icons.Default.ArrowBack, "Back") {
                    onBack()
                    onDismiss()
                }
                ContextActionRow(Icons.Default.ArrowForward, "Forward") {
                    onForward()
                    onDismiss()
                }
                ContextActionRow(Icons.Default.Refresh, "Reload") {
                    onReload()
                    onDismiss()
                }
                ContextActionRow(Icons.Default.Terminal, "In-Page Console (Eruda)") {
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
                        Text("Open Tab", color = c.accent, fontSize = 12.sp)
                    }
                    TextButton(onClick = onPromoteSplit) {
                        Text("Split", color = c.textPrimary, fontSize = 12.sp)
                    }
                    TextButton(onClick = onDismiss) {
                        Text("Close", color = c.textSecondary, fontSize = 12.sp)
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
