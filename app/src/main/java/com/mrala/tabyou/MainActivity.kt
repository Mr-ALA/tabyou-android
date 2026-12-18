package com.mrala.tabyou

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.mrala.tabyou.ui.TabYouBrowserScreen
import com.mrala.tabyou.ui.TabletOnlyGuardScreen

class MainActivity : ComponentActivity() {

    private lateinit var tabState: TabYouState
    private var isDefaultBrowser by mutableStateOf(false)

    private val defaultBrowserLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        isDefaultBrowser = DefaultBrowserHelper.isDefaultBrowser(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val smallestWidthDp = resources.configuration.smallestScreenWidthDp
        if (!TabletGuard.isTabletScreen(smallestWidthDp)) {
            setContent {
                MaterialTheme(colorScheme = darkColorScheme()) {
                    TabletOnlyGuardScreen(smallestWidthDp = smallestWidthDp)
                }
            }
            return
        }

        val runtime = (application as TabYouApp).geckoRuntime
        val storage = WorkspaceStorage(applicationContext)
        lateinit var extManager: ExtensionManager
        extManager = ExtensionManager(runtime) { url ->
            tabState.openNewTab(url, makePrimary = true).session
        }
        tabState = TabYouState(runtime, storage, extManager)
        extManager.initialize()
        isDefaultBrowser = DefaultBrowserHelper.isDefaultBrowser(this)

        val incomingUrl = extractIncomingUrl(intent)
        tabState.ensureInitialTab(incomingUrl ?: UrlResolver.DEFAULT_HOME_URL)

        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                TabYouBrowserScreen(
                    state = tabState,
                    isDefaultBrowser = isDefaultBrowser,
                    onRequestDefaultBrowser = {
                        DefaultBrowserHelper.createRequestRoleIntent(this)?.let { roleIntent ->
                            defaultBrowserLauncher.launch(roleIntent)
                        }
                    }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (!::tabState.isInitialized) return
        val incomingUrl = extractIncomingUrl(intent) ?: return
        tabState.openNewTab(incomingUrl, makePrimary = true)
    }

    override fun onResume() {
        super.onResume()
        if (::tabState.isInitialized) {
            isDefaultBrowser = DefaultBrowserHelper.isDefaultBrowser(this)
        }
    }

    override fun onDestroy() {
        if (::tabState.isInitialized) {
            tabState.releaseAll()
        }
        super.onDestroy()
    }

    private fun extractIncomingUrl(intent: Intent?): String? {
        if (intent?.action != Intent.ACTION_VIEW) return null
        val data = intent.dataString?.trim() ?: return null
        return if (data.startsWith("http://") || data.startsWith("https://")) data else null
    }
}
