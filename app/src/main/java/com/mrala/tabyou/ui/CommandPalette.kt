package com.mrala.tabyou.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Splitscreen
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.mrala.tabyou.R
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.mrala.tabyou.TabYouState
import com.mrala.tabyou.UrlResolver

data class PaletteEntry(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String,
    val icon: ImageVector,
    val onSelect: () -> Unit
)

/**
 * Pure filter helper so Command Palette matching is unit-testable.
 */
object CommandPaletteFilter {
    fun matches(query: String, title: String, subtitle: String): Boolean {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return true
        return title.lowercase().contains(q) || subtitle.lowercase().contains(q)
    }
}

@Composable
fun CommandPaletteDialog(
    state: TabYouState,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    val entries = remember(query, state.tabs.size, state.bookmarks.size, state.history.size) {
        buildList {
            if (query.isNotBlank()) {
                val resolved = UrlResolver.resolveInputToUrl(query)
                add(
                    PaletteEntry(
                        id = "go-$query",
                        title = "Open \"$query\"",
                        subtitle = resolved,
                        badge = "Go",
                        icon = Icons.Default.Search,
                        onSelect = {
                            state.focusedTab?.let { state.navigateTab(it, query) }
                            onDismiss()
                        }
                    )
                )
            }

            state.tabs.forEach { tab ->
                if (CommandPaletteFilter.matches(query, tab.title, tab.url)) {
                    add(
                        PaletteEntry(
                            id = "tab-${tab.id}",
                            title = tab.title,
                            subtitle = tab.url,
                            badge = "Tab",
                            icon = Icons.Default.Public,
                            onSelect = {
                                state.selectTab(tab.id)
                                onDismiss()
                            }
                        )
                    )
                }
            }

            state.bookmarks.forEach { bm ->
                if (CommandPaletteFilter.matches(query, bm.title, bm.url)) {
                    add(
                        PaletteEntry(
                            id = "bm-${bm.id}",
                            title = bm.title,
                            subtitle = bm.url,
                            badge = "Bookmark",
                            icon = Icons.Default.Bookmark,
                            onSelect = {
                                state.openNewTab(bm.url, makePrimary = true)
                                onDismiss()
                            }
                        )
                    )
                }
            }

            state.history.take(30).forEach { h ->
                if (CommandPaletteFilter.matches(query, h.title, h.url)) {
                    add(
                        PaletteEntry(
                            id = "hist-${h.id}",
                            title = h.title,
                            subtitle = h.url,
                            badge = "History",
                            icon = Icons.Default.History,
                            onSelect = {
                                state.openNewTab(h.url, makePrimary = true)
                                onDismiss()
                            }
                        )
                    )
                }
            }

            val actions = listOf(
                PaletteEntry("act-new-tab", "New Tab", "Open a new desktop tab (Ctrl+T)", "Action", Icons.Default.Add) {
                    state.openNewTab()
                    onDismiss()
                },
                PaletteEntry("act-split", "Toggle Split View", "Side-by-side 2-pane workspace (Ctrl+\\)", "Action", Icons.Default.Splitscreen) {
                    state.toggleSplitView()
                    onDismiss()
                },
                PaletteEntry("act-focus", "Toggle Focus Mode", "Real full-screen mode (F11)", "Action", Icons.Default.Public) {
                    state.isFocusMode = !state.isFocusMode
                    onDismiss()
                },
                PaletteEntry("act-console", "In-Page Console (Eruda)", "Toggle DevTools console (Ctrl+Shift+I)", "Action", Icons.Default.Public) {
                    state.toggleConsoleCurrentTab()
                    onDismiss()
                },
                PaletteEntry("act-storage", "Inspect Site Storage & Cookies", "View/edit cookies, localStorage, and sessionStorage", "Action", Icons.Default.Public) {
                    state.openSiteStorageInspectorCurrentTab()
                    onDismiss()
                },
                PaletteEntry("act-pdf", "Save Page as PDF", "Export active page to Downloads", "Action", Icons.Default.Public) {
                    state.saveCurrentPageAsPdf()
                    onDismiss()
                },
                PaletteEntry("act-screenshot", "Full-Page Screenshot (PNG)", "Scroll & stitch whole page into PNG", "Action", Icons.Default.Public) {
                    state.captureCurrentTabScreenshot()
                    onDismiss()
                },
                PaletteEntry("act-reading-save", "Save Page for Offline Reading", "Archive HTML snapshot to Reading List", "Action", Icons.Default.Bookmark) {
                    state.saveCurrentTabToReadingList()
                    onDismiss()
                },
                PaletteEntry("act-translate", "Translate Current Page", "Translate page via Google Translate", "Action", Icons.Default.Public) {
                    state.translateCurrentTab()
                    onDismiss()
                },
                PaletteEntry("act-bookmark", "Bookmark Current Page", "Save or remove bookmark (Ctrl+D)", "Action", Icons.Default.Bookmark) {
                    state.toggleBookmarkCurrent()
                    onDismiss()
                },
                PaletteEntry("act-bm-mgr", "Open Bookmarks Manager", "Full-page bookmarks manager (tabyou://bookmarks)", "Action", Icons.Default.Bookmark) {
                    state.openBookmarksTab()
                    onDismiss()
                },
                PaletteEntry("act-hist-mgr", "Open History Manager", "Full-page history grouped by date (tabyou://history)", "Action", Icons.Default.History) {
                    state.openHistoryTab()
                    onDismiss()
                },
                PaletteEntry("act-dl-mgr", "Open Downloads Manager", "Full-page downloads manager (tabyou://downloads)", "Action", Icons.Default.Public) {
                    state.openDownloadsTab()
                    onDismiss()
                },
                PaletteEntry("act-amo", "Open Extensions Store (AMO)", "Browse Firefox .xpi extensions", "Action", Icons.Default.Extension) {
                    state.openNewTab(UrlResolver.AMO_EXTENSIONS_URL, makePrimary = true)
                    onDismiss()
                }
            )
            state.extensionManager?.installedExtensions?.forEach { ext ->
                if (ext.metaData.optionsPageUrl != null &&
                    CommandPaletteFilter.matches(query, ext.metaData.name ?: ext.id, "Extension Options")
                ) {
                    add(
                        PaletteEntry(
                            id = "ext-${ext.id}",
                            title = "${ext.metaData.name ?: ext.id} Options",
                            subtitle = "Open extension settings page",
                            badge = "Ext",
                            icon = Icons.Default.Extension,
                            onSelect = {
                                state.extensionManager.openOptionsPage(ext)
                                onDismiss()
                            }
                        )
                    )
                }
            }
            actions.filter { CommandPaletteFilter.matches(query, it.title, it.subtitle) }.forEach { add(it) }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = Color(0xFF161922),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0xFF2B3142), RoundedCornerShape(14.dp))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF232838))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF4C8DFF), modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (query.isEmpty()) {
                            Text(
                                stringResource(R.string.palette_placeholder),
                                color = Color(0xFF64748B),
                                fontSize = 14.sp
                            )
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = { query = it },
                            singleLine = true,
                            textStyle = TextStyle(color = Color.White, fontSize = 14.sp),
                            cursorBrush = SolidColor(Color(0xFF4C8DFF)),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                            keyboardActions = KeyboardActions(onGo = {
                                entries.firstOrNull()?.onSelect?.invoke()
                            }),
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequester)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = Color(0xFF2B3142))
                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(entries, key = { it.id }) { entry ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = entry.onSelect)
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(entry.icon, contentDescription = null, tint = Color(0xFF94A3B8), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(entry.title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(entry.subtitle, color = Color(0xFF64748B), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Surface(color = Color(0xFF232838), shape = RoundedCornerShape(6.dp)) {
                                Text(
                                    text = entry.badge,
                                    color = Color(0xFF4C8DFF),
                                    fontSize = 10.sp,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
