package com.mrala.tabyou.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Splitscreen
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.mrala.tabyou.R
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.mrala.tabyou.FaviconCache
import com.mrala.tabyou.TabYouState
import java.net.URI

/**
 * Full-screen adaptive Visual Tab Switcher Grid with All / Private filters,
 * split-group badges, and Reopen Closed Tab support.
 */
@Composable
internal fun TabSwitcherDialog(
    state: TabYouState,
    onDismiss: () -> Unit
) {
    val c = LocalTabYouColors.current
    var showPrivateOnly by remember { mutableStateOf(false) }
    val visibleTabs = if (showPrivateOnly) state.tabs.filter { it.isPrivate } else state.tabs.toList()
    val focusedId = state.focusedTab?.id

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            shape = RoundedCornerShape(TabYouTokens.RadiusLg),
            color = c.bgFrame
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = pluralStringResource(R.plurals.tab_count, state.tabs.size, state.tabs.size),
                        color = c.textPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val dupeCount = remember(state.tabs.size, state.focusedTab?.id) { state.duplicateTabIds().size }
                        if (dupeCount > 0) {
                            OutlinedButton(onClick = {
                                state.closeDuplicateTabs()
                            }) {
                                Text(stringResource(R.string.switcher_close_dupes, dupeCount), fontSize = 11.sp)
                            }
                        }
                        if (state.closedTabUrls.isNotEmpty()) {
                            OutlinedButton(onClick = {
                                state.reopenLastClosedTab()
                                onDismiss()
                            }) {
                                Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(stringResource(R.string.switcher_reopen), fontSize = 12.sp)
                            }
                        }
                        Button(
                            onClick = {
                                if (showPrivateOnly) {
                                    val privWs = state.workspaces.firstOrNull { it.isPrivate }
                                    if (privWs != null) state.switchWorkspace(privWs.id)
                                }
                                state.openNewTab(makePrimary = true)
                                onDismiss()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = c.accent)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.switcher_new), fontSize = 12.sp)
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = stringResource(R.string.switcher_close_desc), tint = c.textSecondary)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(false to stringResource(R.string.switcher_all_count, state.tabs.size), true to stringResource(R.string.switcher_private_count, state.tabs.count { it.isPrivate })).forEach { (priv, label) ->
                        val selected = showPrivateOnly == priv
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(TabYouTokens.RadiusSm))
                                .background(if (selected) c.accent.copy(alpha = 0.2f) else c.bgSurface)
                                .border(TabYouTokens.BorderHairline, if (selected) c.accent else c.divider, RoundedCornerShape(TabYouTokens.RadiusSm))
                                .clickable { showPrivateOnly = priv }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(label, color = if (selected) c.accent else c.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = c.divider)
                Spacer(modifier = Modifier.height(12.dp))

                if (visibleTabs.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = stringResource(if (showPrivateOnly) R.string.switcher_empty_private else R.string.switcher_empty_all),
                            color = c.textMuted,
                            fontSize = 14.sp
                        )
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 150.dp),
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(visibleTabs, key = { it.id }) { tab ->
                            val isActive = tab.id == focusedId
                            val ownerSplit = state.findSplitUnitForTab(tab.id)
                            val host = runCatching { URI(tab.url).host }.getOrNull().orEmpty()
                            val favicon = if (!tab.isSleeping) FaviconCache.getOrFetch(tab.url) else null
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(112.dp)
                                    .clip(RoundedCornerShape(TabYouTokens.RadiusMd))
                                    .background(if (isActive) c.bgSurfaceHover else c.bgSurface)
                                    .border(
                                        width = if (isActive) 2.dp else 1.dp,
                                        color = if (isActive) c.accent else c.divider,
                                        shape = RoundedCornerShape(TabYouTokens.RadiusMd)
                                    )
                                    .clickable {
                                        state.selectTab(tab.id)
                                        onDismiss()
                                    }
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        if (favicon != null) {
                                            Image(
                                                bitmap = favicon,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp).clip(RoundedCornerShape(4.dp))
                                            )
                                        } else {
                                            Icon(
                                                imageVector = if (tab.isPrivate) Icons.Default.Lock else Icons.Default.Public,
                                                contentDescription = null,
                                                tint = if (tab.isPrivate) Color(0xFFA78BFA) else c.accent,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = tab.title.ifBlank { "New Tab" },
                                            color = c.textPrimary,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    IconButton(
                                        onClick = { state.closeTab(tab.id) },
                                        modifier = Modifier.size(22.dp)
                                    ) {
                                        Icon(Icons.Default.Close, contentDescription = stringResource(R.string.switcher_close_tab_desc), tint = c.textMuted, modifier = Modifier.size(14.dp))
                                    }
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = host.ifBlank { tab.url },
                                        color = c.textMuted,
                                        fontSize = 10.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        style = TextStyle(textDirection = TextDirection.Ltr)
                                    )
                                    if (ownerSplit != null) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Splitscreen, contentDescription = null, tint = c.accent, modifier = Modifier.size(11.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(stringResource(R.string.switcher_split_count, ownerSplit.tabIds.size), color = c.accent, fontSize = 10.sp, fontWeight = FontWeight.Medium)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
