package com.mrala.tabyou.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Splitscreen
import androidx.compose.material.icons.filled.ViewSidebar
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.mrala.tabyou.BuildConfig
import com.mrala.tabyou.TabEntry
import com.mrala.tabyou.TabYouState
import com.mrala.tabyou.UrlResolver
import org.mozilla.geckoview.GeckoView

private val BgCanvas = Color(0xFF0F1117)
private val BgSidebar = Color(0xFF161922)
private val BgBar = Color(0xFF1B1F2B)
private val BgSurface = Color(0xFF232838)
private val AccentBlue = Color(0xFF4C8DFF)
private val BorderSubtle = Color(0xFF2B3142)

@Composable
fun TabYouBrowserScreen(
    state: TabYouState,
    isDefaultBrowser: Boolean,
    onRequestDefaultBrowser: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusedTab = state.focusedTab
    val focusManager = LocalFocusManager.current
    var addressText by remember(focusedTab?.id, focusedTab?.url) {
        mutableStateOf(focusedTab?.url.orEmpty())
    }

    LaunchedEffect(focusedTab?.url) {
        if (focusedTab != null) {
            addressText = focusedTab.url
        }
    }

    Row(
        modifier = modifier
            .fillMaxSize()
            .background(BgCanvas)
    ) {
        AnimatedVisibility(visible = state.isSidebarVisible) {
            VerticalTabSidebar(
                state = state,
                isDefaultBrowser = isDefaultBrowser,
                onRequestDefaultBrowser = onRequestDefaultBrowser,
                onOpenExtensionsStore = {
                    state.openNewTab(UrlResolver.AMO_EXTENSIONS_URL, makePrimary = true)
                }
            )
        }

        Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
            TopCommandBar(
                focusedTab = focusedTab,
                addressText = addressText,
                isSplitView = state.isSplitViewEnabled,
                onAddressChange = { addressText = it },
                onSubmitAddress = {
                    val target = UrlResolver.resolveInputToUrl(addressText)
                    focusedTab?.session?.loadUri(target)
                    focusManager.clearFocus()
                },
                onToggleSidebar = { state.isSidebarVisible = !state.isSidebarVisible },
                onBack = { focusedTab?.session?.goBack() },
                onForward = { focusedTab?.session?.goForward() },
                onReloadOrStop = {
                    if (focusedTab?.isLoading == true) {
                        focusedTab.session.stop()
                    } else {
                        focusedTab?.session?.reload()
                    }
                },
                onToggleSplit = { state.toggleSplitView() },
                onOpenExtensions = {
                    state.openNewTab(UrlResolver.AMO_EXTENSIONS_URL, makePrimary = true)
                }
            )

            if (focusedTab?.isLoading == true) {
                LinearProgressIndicator(
                    progress = { (focusedTab.progress.coerceIn(0, 100)) / 100f },
                    modifier = Modifier.fillMaxWidth().height(2.dp),
                    color = AccentBlue,
                    trackColor = BgBar
                )
            }

            BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
                val totalWidthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
                val primary = state.primaryTab
                val secondary = state.secondaryTab

                if (state.isSplitViewEnabled && primary != null && secondary != null) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        GeckoPane(
                            tab = primary,
                            isFocused = state.activePaneIndex == 0,
                            onFocus = { state.activePaneIndex = 0 },
                            modifier = Modifier
                                .weight(state.splitRatio.coerceIn(0.2f, 0.8f))
                                .fillMaxHeight()
                        )

                        Box(
                            modifier = Modifier
                                .width(6.dp)
                                .fillMaxHeight()
                                .background(BorderSubtle)
                                .pointerInput(totalWidthPx) {
                                    detectHorizontalDragGestures { _, dragAmount ->
                                        state.splitRatio = (state.splitRatio + dragAmount / totalWidthPx)
                                            .coerceIn(0.2f, 0.8f)
                                    }
                                }
                        )

                        GeckoPane(
                            tab = secondary,
                            isFocused = state.activePaneIndex == 1,
                            onFocus = { state.activePaneIndex = 1 },
                            modifier = Modifier
                                .weight((1f - state.splitRatio).coerceIn(0.2f, 0.8f))
                                .fillMaxHeight()
                        )
                    }
                } else if (primary != null) {
                    GeckoPane(
                        tab = primary,
                        isFocused = true,
                        onFocus = { state.activePaneIndex = 0 },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

@Composable
private fun VerticalTabSidebar(
    state: TabYouState,
    isDefaultBrowser: Boolean,
    onRequestDefaultBrowser: () -> Unit,
    onOpenExtensionsStore: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(248.dp)
            .fillMaxHeight()
            .background(BgSidebar)
            .border(width = 1.dp, color = BorderSubtle)
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "TabYou",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            Surface(
                color = BgSurface,
                shape = RoundedCornerShape(6.dp)
            ) {
                Text(
                    text = "v${BuildConfig.VERSION_NAME}",
                    color = AccentBlue,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (!isDefaultBrowser) {
            Surface(
                color = BgSurface,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onRequestDefaultBrowser)
            ) {
                Text(
                    text = "Set TabYou as Default Browser",
                    color = AccentBlue,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                color = AccentBlue,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { state.openNewTab() }
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Default.Add, contentDescription = "New Tab", tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("New Tab", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = BorderSubtle)
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(state.tabs, key = { it.id }) { tab ->
                val isPrimary = tab.id == state.primaryTabId
                val isSecondary = state.isSplitViewEnabled && tab.id == state.secondaryTabId
                val active = isPrimary || isSecondary

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (active) BgSurface else Color.Transparent)
                        .border(
                            width = if (active) 1.dp else 0.dp,
                            color = if (active) AccentBlue.copy(alpha = 0.5f) else Color.Transparent,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable { state.selectTab(tab.id) }
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Public,
                        contentDescription = null,
                        tint = if (active) AccentBlue else Color(0xFF94A3B8),
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = tab.title,
                        color = if (active) Color.White else Color(0xFFCBD5E1),
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = { state.closeTab(tab.id) },
                        modifier = Modifier.size(20.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close Tab",
                            tint = Color(0xFF94A3B8),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = BorderSubtle)
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onOpenExtensionsStore)
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Extension, contentDescription = null, tint = AccentBlue, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Extensions Store (AMO)", color = Color(0xFFE2E8F0), fontSize = 13.sp)
        }
    }
}

@Composable
private fun TopCommandBar(
    focusedTab: TabEntry?,
    addressText: String,
    isSplitView: Boolean,
    onAddressChange: (String) -> Unit,
    onSubmitAddress: () -> Unit,
    onToggleSidebar: () -> Unit,
    onBack: () -> Unit,
    onForward: () -> Unit,
    onReloadOrStop: () -> Unit,
    onToggleSplit: () -> Unit,
    onOpenExtensions: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .background(BgBar)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onToggleSidebar) {
            Icon(Icons.Default.ViewSidebar, contentDescription = "Toggle Sidebar", tint = Color(0xFFCBD5E1))
        }
        IconButton(onClick = onBack, enabled = focusedTab?.canGoBack == true) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = if (focusedTab?.canGoBack == true) Color.White else Color(0xFF475569)
            )
        }
        IconButton(onClick = onForward, enabled = focusedTab?.canGoForward == true) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Forward",
                tint = if (focusedTab?.canGoForward == true) Color.White else Color(0xFF475569)
            )
        }
        IconButton(onClick = onReloadOrStop) {
            Icon(
                imageVector = if (focusedTab?.isLoading == true) Icons.Default.Close else Icons.Default.Refresh,
                contentDescription = "Reload",
                tint = Color(0xFFCBD5E1)
            )
        }

        Row(
            modifier = Modifier
                .weight(1f)
                .height(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(BgSurface)
                .border(1.dp, BorderSubtle, RoundedCornerShape(10.dp))
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (focusedTab?.isSecure == true) Icons.Default.Lock else Icons.Default.Public,
                contentDescription = null,
                tint = if (focusedTab?.isSecure == true) Color(0xFF34D399) else Color(0xFF94A3B8),
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            BasicTextField(
                value = addressText,
                onValueChange = onAddressChange,
                singleLine = true,
                textStyle = TextStyle(color = Color.White, fontSize = 14.sp),
                cursorBrush = SolidColor(AccentBlue),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                keyboardActions = KeyboardActions(onGo = { onSubmitAddress() }),
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.width(6.dp))

        IconButton(onClick = onToggleSplit) {
            Icon(
                Icons.Default.Splitscreen,
                contentDescription = "Split View",
                tint = if (isSplitView) AccentBlue else Color(0xFFCBD5E1)
            )
        }
        IconButton(onClick = onOpenExtensions) {
            Icon(
                Icons.Default.Extension,
                contentDescription = "Extensions",
                tint = Color(0xFFCBD5E1)
            )
        }
    }
}

@Composable
private fun GeckoPane(
    tab: TabEntry,
    isFocused: Boolean,
    onFocus: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .border(
                width = if (isFocused) 2.dp else 1.dp,
                color = if (isFocused) AccentBlue.copy(alpha = 0.7f) else BorderSubtle
            )
            .clickable(onClick = onFocus)
    ) {
        AndroidView(
            factory = { context ->
                GeckoView(context).apply {
                    setSession(tab.session)
                }
            },
            update = { geckoView ->
                if (geckoView.session !== tab.session) {
                    geckoView.setSession(tab.session)
                }
            },
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun TabletOnlyGuardScreen(smallestWidthDp: Int) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgCanvas)
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "TabYou is Tablet-Only",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "TabYou requires a tablet-sized screen (smallestWidth >= ${com.mrala.tabyou.TabletGuard.MIN_TABLET_SMALLEST_WIDTH_DP}dp). " +
                    "Detected smallestScreenWidthDp = ${smallestWidthDp}dp.",
                color = Color(0xFF94A3B8),
                fontSize = 14.sp
            )
        }
    }
}
