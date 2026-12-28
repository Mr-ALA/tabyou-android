package com.mrala.tabyou.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.InsertDriveFile
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.res.stringResource
import com.mrala.tabyou.R
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mrala.tabyou.DownloadManagerHelper
import com.mrala.tabyou.HistoryEntry
import com.mrala.tabyou.TabYouState
import com.mrala.tabyou.UrlResolver
import java.io.ByteArrayInputStream
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
internal fun BookmarksManagerPage(
    state: TabYouState,
    modifier: Modifier = Modifier
) {
    val c = LocalTabYouColors.current
    var query by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }
    var newTitle by remember { mutableStateOf("") }
    var newUrl by remember { mutableStateOf("") }
    var statusMsg by remember { mutableStateOf<String?>(null) }

    val q = query.trim().lowercase()
    val filtered = state.bookmarks.filter {
        q.isEmpty() || it.title.lowercase().contains(q) || it.url.lowercase().contains(q)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(c.bgSidebar)
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Bookmark, contentDescription = null, tint = c.accent, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.mgr_bookmarks_count, state.bookmarks.size), color = c.textPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = {
                    val html = state.exportBookmarksHtml()
                    val stream = ByteArrayInputStream(html.toByteArray(Charsets.UTF_8))
                    val fname = "tabyou_bookmarks_${System.currentTimeMillis() % 100000}.html"
                    state.downloadManager?.saveInputStream(fname, "text/html", UrlResolver.BOOKMARKS_URL, stream)
                    statusMsg = "Exported to Downloads as $fname"
                }) {
                    Text(stringResource(R.string.mgr_export_html), fontSize = 12.sp)
                }
                Button(
                    onClick = { showAddDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = c.accent)
                ) {
                    Text(stringResource(R.string.mgr_add_plus), fontSize = 12.sp)
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = c.textMuted) },
            label = { Text(stringResource(R.string.mgr_search_bookmarks)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        statusMsg?.let { msg ->
            Spacer(modifier = Modifier.height(8.dp))
            Text(msg, color = Color(0xFF34D399), fontSize = 12.sp)
        }
        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = c.divider)
        Spacer(modifier = Modifier.height(10.dp))
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (filtered.isEmpty()) {
                item {
                    ManagerEmptyState(
                        icon = Icons.Default.Bookmark,
                        title = stringResource(R.string.mgr_empty_bookmarks_title),
                        subtitle = stringResource(R.string.mgr_empty_bookmarks_sub)
                    )
                }
            } else {
                items(filtered, key = { it.id }) { bm ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(c.bgSurface)
                            .border(1.dp, c.divider, RoundedCornerShape(10.dp))
                            .clickable { state.openNewTab(bm.url, makePrimary = true) }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Bookmark, contentDescription = null, tint = c.accent, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(bm.title, color = c.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(bm.url, color = c.textMuted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, style = TextStyle(textDirection = TextDirection.Ltr))
                        }
                        IconButton(onClick = { state.removeBookmark(bm.id) }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = stringResource(R.string.action_delete), tint = Color(0xFFF87171), modifier = Modifier.size(17.dp))
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = c.bgSidebar,
            title = { Text(stringResource(R.string.mgr_add_bookmark_title), color = c.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = newTitle, onValueChange = { newTitle = it }, label = { Text(stringResource(R.string.start_title_label)) }, singleLine = true)
                    OutlinedTextField(value = newUrl, onValueChange = { newUrl = it }, label = { Text(stringResource(R.string.start_url_label)) }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val resolved = UrlResolver.resolveInputToUrl(newUrl)
                    if (newUrl.isNotBlank()) {
                        state.bookmarks.add(0, com.mrala.tabyou.BookmarkItem(title = newTitle.ifBlank { resolved }, url = resolved))
                        newTitle = ""
                        newUrl = ""
                        showAddDialog = false
                    }
                }) {
                    Text(stringResource(R.string.action_save), color = c.accent, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text(stringResource(R.string.action_cancel), color = c.textSecondary) }
            }
        )
    }
}

@Composable
internal fun HistoryManagerPage(
    state: TabYouState,
    modifier: Modifier = Modifier
) {
    val c = LocalTabYouColors.current
    var query by remember { mutableStateOf("") }
    val q = query.trim().lowercase()
    val filtered = state.history.filter {
        q.isEmpty() || it.title.lowercase().contains(q) || it.url.lowercase().contains(q)
    }

    val startOfToday = remember {
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
    val startOfYesterday = startOfToday - 86_400_000L
    val timeFmt = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }

    val grouped = remember(filtered, startOfToday, startOfYesterday) {
        linkedMapOf<String, List<HistoryEntry>>(
            "Today" to filtered.filter { it.visitedAt >= startOfToday },
            "Yesterday" to filtered.filter { it.visitedAt in startOfYesterday until startOfToday },
            "Earlier" to filtered.filter { it.visitedAt < startOfYesterday }
        ).filterValues { it.isNotEmpty() }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(c.bgSidebar)
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.History, contentDescription = null, tint = c.accent, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(R.string.mgr_history_count, state.history.size), color = c.textPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(onClick = { state.clearHistorySince(System.currentTimeMillis() - 3_600_000L) }) {
                Text(stringResource(R.string.mgr_clear_hour), fontSize = 12.sp)
            }
            OutlinedButton(onClick = { state.clearHistorySince(System.currentTimeMillis() - 86_400_000L) }) {
                Text(stringResource(R.string.mgr_clear_24h), fontSize = 12.sp)
            }
            OutlinedButton(onClick = { state.clearHistory() }) {
                Text(stringResource(R.string.mgr_clear_all), color = Color(0xFFF87171), fontSize = 12.sp)
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = c.textMuted) },
            label = { Text(stringResource(R.string.mgr_search_history)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = c.divider)
        Spacer(modifier = Modifier.height(10.dp))
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (grouped.isEmpty()) {
                item {
                    ManagerEmptyState(
                        icon = Icons.Default.History,
                        title = stringResource(R.string.mgr_empty_history_title),
                        subtitle = stringResource(R.string.mgr_empty_history_sub)
                    )
                }
            } else {
                grouped.forEach { (section, itemsInSection) ->
                    item(key = "hdr-$section") {
                        Text(
                            text = section,
                            color = c.accent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
                        )
                    }
                    items(itemsInSection, key = { it.id }) { entry ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(c.bgSurface)
                                .border(1.dp, c.divider, RoundedCornerShape(10.dp))
                                .clickable { state.openNewTab(entry.url, makePrimary = true) }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = timeFmt.format(Date(entry.visitedAt)),
                                color = c.textMuted,
                                fontSize = 11.sp,
                                modifier = Modifier.width(44.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(entry.title, color = c.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(entry.url, color = c.textMuted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, style = TextStyle(textDirection = TextDirection.Ltr))
                            }
                            IconButton(onClick = { state.removeHistoryEntry(entry.id) }, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = stringResource(R.string.action_delete), tint = Color(0xFFF87171), modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun DownloadsManagerPage(
    state: TabYouState,
    onPickDownloadFolder: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = LocalTabYouColors.current
    val dm = state.downloadManager
    var filter by remember { mutableStateOf("All") }
    var pendingDeleteDownload by remember { mutableStateOf<com.mrala.tabyou.DownloadEntry?>(null) }
    val all = dm?.downloads.orEmpty()

    pendingDeleteDownload?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDeleteDownload = null },
            containerColor = c.bgSidebar,
            title = { Text(stringResource(R.string.downloads_delete_title), color = c.textPrimary) },
            text = {
                Text(
                    stringResource(R.string.downloads_delete_message, target.fileName),
                    color = c.textSecondary,
                    style = TextStyle(textDirection = TextDirection.Ltr)
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    dm?.deleteDownload(target, deleteFile = true)
                    pendingDeleteDownload = null
                }) { Text(stringResource(R.string.action_delete), color = Color(0xFFF87171)) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteDownload = null }) {
                    Text(stringResource(R.string.action_cancel), color = c.textSecondary)
                }
            }
        )
    }
    val filtered = when (filter) {
        "Active" -> all.filter { it.status.startsWith("Downloading") }
        "Completed" -> all.filter { it.status == "Completed" }
        "Failed" -> all.filter { it.status.startsWith("Failed") }
        else -> all
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(c.bgSidebar)
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Download, contentDescription = null, tint = c.accent, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.mgr_downloads_count, all.size), color = c.textPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { state.downloadManager?.pruneMissingFiles() }) {
                    Text(stringResource(R.string.mgr_clean_missing), fontSize = 12.sp)
                }
                OutlinedButton(onClick = onPickDownloadFolder) {
                    Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.mgr_saf_folder), fontSize = 12.sp)
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("All", "Active", "Completed", "Failed").forEach { label ->
                val selected = filter == label
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selected) c.accent.copy(alpha = 0.2f) else c.bgSurface)
                        .border(1.dp, if (selected) c.accent else c.divider, RoundedCornerShape(8.dp))
                        .clickable { filter = label }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(label, color = if (selected) c.accent else c.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = c.divider)
        Spacer(modifier = Modifier.height(10.dp))
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (filtered.isEmpty()) {
                item {
                    ManagerEmptyState(
                        icon = Icons.Default.Download,
                        title = stringResource(R.string.mgr_empty_downloads_title),
                        subtitle = stringResource(R.string.mgr_empty_downloads_sub)
                    )
                }
            } else {
                items(filtered, key = { it.id }) { dl ->
                    val isCompleted = dl.status == "Completed"
                    val isFailed = dl.status.startsWith("Failed")
                    val sizeLabel = DownloadManagerHelper.formatSize(dl.bytesWritten)
                    val fileKind = DownloadManagerHelper.classifyFile(dl.fileName, dl.mimeType)
                    val (kindIcon, kindTint) = when (fileKind) {
                        DownloadManagerHelper.DownloadFileKind.IMAGE -> Icons.Default.Image to Color(0xFF38BDF8)
                        DownloadManagerHelper.DownloadFileKind.VIDEO -> Icons.Default.VideoFile to Color(0xFFA78BFA)
                        DownloadManagerHelper.DownloadFileKind.AUDIO -> Icons.Default.AudioFile to Color(0xFF34D399)
                        DownloadManagerHelper.DownloadFileKind.PDF -> Icons.Default.PictureAsPdf to Color(0xFFF87171)
                        DownloadManagerHelper.DownloadFileKind.ARCHIVE -> Icons.Default.FolderZip to Color(0xFFFBBF24)
                        DownloadManagerHelper.DownloadFileKind.APK -> Icons.Default.Android to Color(0xFF4ADE80)
                        DownloadManagerHelper.DownloadFileKind.DOCUMENT -> Icons.Default.Description to c.accent
                        DownloadManagerHelper.DownloadFileKind.FILE -> Icons.AutoMirrored.Filled.InsertDriveFile to c.textSecondary
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(c.bgSurface)
                            .border(1.dp, c.divider, RoundedCornerShape(10.dp))
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(kindTint.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(kindIcon, contentDescription = null, tint = kindTint, modifier = Modifier.size(18.dp))
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(dl.fileName, color = c.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, style = TextStyle(textDirection = TextDirection.Ltr))
                                Text(
                                    text = buildString {
                                        append(dl.destinationLabel)
                                        if (sizeLabel.isNotEmpty()) append(" · $sizeLabel")
                                        append(" · ${dl.status}")
                                    },
                                    color = c.textSecondary,
                                    fontSize = 11.sp
                                )
                            }
                            if (isCompleted && dl.localUri != null) {
                                TextButton(onClick = { dm?.openDownload(dl) }) {
                                    Text(stringResource(R.string.mgr_open), color = c.accent, fontSize = 12.sp)
                                }
                                TextButton(onClick = { dm?.shareDownload(dl) }) {
                                    Text(stringResource(R.string.mgr_share), color = c.textPrimary, fontSize = 12.sp)
                                }
                            } else if (isFailed) {
                                TextButton(onClick = { state.openNewTab(dl.url, makePrimary = true) }) {
                                    Text(stringResource(R.string.mgr_retry), color = c.accent, fontSize = 12.sp)
                                }
                            }
                            IconButton(onClick = { pendingDeleteDownload = dl }, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = stringResource(R.string.action_delete), tint = Color(0xFFF87171), modifier = Modifier.size(16.dp))
                            }
                        }
                        if (dl.status.startsWith("Downloading")) {
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth().height(2.dp), color = c.accent, trackColor = c.bgFrame)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ManagerEmptyState(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String
) {
    val c = LocalTabYouColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(TabYouTokens.RadiusLg))
                .background(c.bgSurface)
                .border(TabYouTokens.BorderHairline, c.divider, RoundedCornerShape(TabYouTokens.RadiusLg)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = c.accent, modifier = Modifier.size(26.dp))
        }
        Text(title, color = c.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        Text(subtitle, color = c.textMuted, fontSize = 12.sp)
    }
}
