package com.mrala.tabyou

import android.app.PictureInPictureParams
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.mrala.tabyou.ui.LinkContextMenuDialog
import com.mrala.tabyou.ui.LocalTabYouColors
import com.mrala.tabyou.ui.paletteToColors
import org.mozilla.geckoview.GeckoView

/**
 * Standalone chromeless Web App (PWA) window launched from pinned launcher shortcuts.
 * Runs in its own Android Recents task while sharing TabYou's GeckoRuntime, extensions, and vault.
 */
class WebAppActivity : ComponentActivity() {
    private lateinit var tabState: TabYouState
    private lateinit var settingsState: BrowserSettingsState

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)

        val runtime = (application as TabYouApp).geckoRuntime
        val storage = WorkspaceStorage(applicationContext)
        settingsState = BrowserSettingsState(applicationContext).also { it.applyToRuntime(runtime) }
        val passwordVault = EncryptedPasswordVault(applicationContext)
        runtime.autocompleteStorageDelegate = passwordVault
        val downloadManager = DownloadManagerHelper(applicationContext, storage)
        val extManager = ExtensionManager(runtime, storage) { url ->
            tabState.openBlankSessionForExtension(url)
        }
        tabState = TabYouState(runtime, storage, settingsState, extManager, downloadManager, passwordVault)
        extManager.initialize()

        val targetUrl = intent?.dataString?.takeIf { it.startsWith("http://") || it.startsWith("https://") }
            ?: UrlResolver.DEFAULT_HOME_URL
        tabState.openNewTab(targetUrl, makePrimary = true)
        tabState.isFocusMode = true

        setContent {
            val colors = remember(settingsState.themePalette) { paletteToColors(settingsState.themePalette, isDark = true) }
            MaterialTheme(colorScheme = darkColorScheme()) {
                androidx.compose.runtime.CompositionLocalProvider(LocalTabYouColors provides colors) {
                    val view = LocalView.current
                    val clipboard = LocalClipboardManager.current
                    val focusedTab = tabState.focusedTab
                    val session = focusedTab?.session

                    LaunchedEffect(tabState.isFocusMode) {
                        val controller = WindowCompat.getInsetsController(window, view)
                        if (tabState.isFocusMode) {
                            controller.systemBarsBehavior =
                                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                            controller.hide(WindowInsetsCompat.Type.systemBars())
                        } else {
                            controller.show(WindowInsetsCompat.Type.systemBars())
                        }
                    }

                    BackHandler(enabled = tabState.pendingContextMenu != null || focusedTab?.canGoBack == true) {
                        if (tabState.pendingContextMenu != null) {
                            tabState.pendingContextMenu = null
                        } else if (focusedTab?.canGoBack == true) {
                            focusedTab.session?.goBack()
                        }
                    }

                    tabState.pendingContextMenu?.let { ctxData ->
                        val curUrl = focusedTab?.url.orEmpty()
                        val matching = passwordVault.findMatchingLogins(curUrl)
                        LinkContextMenuDialog(
                            data = ctxData,
                            pageUrl = curUrl,
                            isFocusMode = tabState.isFocusMode,
                            matchingLogins = matching,
                            onOpenNewTab = { url ->
                                WebAppShortcutHelper.openInMainBrowser(this@WebAppActivity, url)
                            },
                            onOpenSplitView = { url ->
                                WebAppShortcutHelper.openInMainBrowser(this@WebAppActivity, url)
                            },
                            onCopyUrl = { url -> clipboard.setText(AnnotatedString(url)) },
                            onBack = { focusedTab?.session?.goBack() },
                            onForward = { focusedTab?.session?.goForward() },
                            onReload = { focusedTab?.session?.reload() },
                            onToggleFocusMode = { tabState.isFocusMode = !tabState.isFocusMode },
                            onToggleConsole = { tabState.toggleConsoleCurrentTab() },
                            onFillLogin = { login -> tabState.fillLoginOnCurrentPage(login) },
                            onDismiss = { tabState.pendingContextMenu = null }
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black)
                    ) {
                        if (session != null) {
                            AndroidView(
                                factory = { ctx ->
                                    GeckoView(ctx).apply {
                                        importantForAutofill = View.IMPORTANT_FOR_AUTOFILL_YES
                                        setSession(session)
                                        val detector = android.view.GestureDetector(
                                            ctx,
                                            object : android.view.GestureDetector.SimpleOnGestureListener() {
                                                override fun onLongPress(e: MotionEvent) {
                                                    postDelayed({
                                                        if (tabState.pendingContextMenu == null) {
                                                            tabState.pendingContextMenu = ContextMenuData(null, null, focusedTab?.title)
                                                        }
                                                    }, 120L)
                                                }
                                            }
                                        )
                                        setOnTouchListener { _, event ->
                                            if (event.actionMasked == MotionEvent.ACTION_DOWN &&
                                                event.isButtonPressed(MotionEvent.BUTTON_SECONDARY)
                                            ) {
                                                if (tabState.pendingContextMenu == null) {
                                                    tabState.pendingContextMenu = ContextMenuData(null, null, focusedTab?.title)
                                                }
                                                return@setOnTouchListener true
                                            }
                                            detector.onTouchEvent(event)
                                            false
                                        }
                                    }
                                },
                                update = { gv ->
                                    if (gv.session !== session) gv.setSession(session)
                                },
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        if (::tabState.isInitialized && (tabState.isFullscreenVideo || tabState.tabs.any { it.isAudioPlaying })) {
            enterPictureInPictureMode(PictureInPictureParams.Builder().build())
        }
    }

    override fun onDestroy() {
        if (::tabState.isInitialized) {
            tabState.releaseAll()
        }
        super.onDestroy()
    }
}
