package com.mrala.tabyou

import android.app.PictureInPictureParams
import android.content.Context
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Bundle
import android.provider.DocumentsContract
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.FragmentActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.window.layout.FoldingFeature
import androidx.window.layout.WindowInfoTracker
import kotlinx.coroutines.launch
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.documentfile.provider.DocumentFile
import androidx.lifecycle.lifecycleScope
import com.mrala.tabyou.ui.TabYouBrowserScreen
import com.mrala.tabyou.ui.TabletOnlyGuardScreen
import kotlinx.coroutines.launch

open class MainActivity : FragmentActivity() {

    private lateinit var tabState: TabYouState
    private lateinit var settingsState: BrowserSettingsState
    private lateinit var storage: WorkspaceStorage
    private lateinit var profileManager: ProfileManager
    private lateinit var passwordVault: EncryptedPasswordVault
    private lateinit var downloadManager: DownloadManagerHelper
    private lateinit var vaultManager: VaultSyncManager
    private lateinit var appUpdater: AppUpdater
    private var isDefaultBrowser by mutableStateOf(false)
    private var pendingVaultPassphrase: String? = null

    private val defaultBrowserLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        isDefaultBrowser = DefaultBrowserHelper.isDefaultBrowser(this)
    }

    private val safFolderPickerLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { treeUri ->
        if (treeUri != null) {
            val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            runCatching { contentResolver.takePersistableUriPermission(treeUri, flags) }
            downloadManager.setSafFolder(treeUri)
        }
    }

    private val exportVaultLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri ->
        val pass = pendingVaultPassphrase
        pendingVaultPassphrase = null
        if (uri != null && !pass.isNullOrBlank()) {
            lifecycleScope.launch {
                val msg = vaultManager.exportToSaf(uri, pass, tabState)
                    .fold(onSuccess = { it }, onFailure = { "Export failed: ${it.message}" })
                Toast.makeText(this@MainActivity, msg, Toast.LENGTH_LONG).show()
            }
        }
    }

    private val importVaultLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        val pass = pendingVaultPassphrase
        pendingVaultPassphrase = null
        if (uri != null && !pass.isNullOrBlank()) {
            lifecycleScope.launch {
                val msg = vaultManager.importFromSaf(uri, pass, tabState)
                    .fold(onSuccess = { it }, onFailure = { "Import failed: ${it.message}" })
                Toast.makeText(this@MainActivity, msg, Toast.LENGTH_LONG).show()
            }
        }
    }

    private val importBookmarksHtmlLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                val html = contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }.orEmpty()
                val parsed = BookmarkImporter.parseNetscapeBookmarksHtml(html)
                val existing = tabState.bookmarks.map { it.url }.toMutableSet()
                var added = 0
                parsed.forEach { bm ->
                    if (existing.add(bm.url)) {
                        tabState.bookmarks.add(bm)
                        added++
                    }
                }
                storage.saveBookmarks(tabState.bookmarks)
                Toast.makeText(this, "Imported $added bookmarks from HTML", Toast.LENGTH_LONG).show()
            }.onFailure { err ->
                Toast.makeText(this, "Import failed: ${err.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private val importPasswordsCsvLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                val csv = contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }.orEmpty()
                val parsed = PasswordCsvImporter.parseCsv(csv)
                if (parsed.isEmpty()) {
                    Toast.makeText(this, "No valid passwords found in CSV", Toast.LENGTH_LONG).show()
                    return@registerForActivityResult
                }
                val added = passwordVault.importEntries(parsed)
                val deleted = runCatching {
                    DocumentsContract.deleteDocument(contentResolver, uri)
                }.getOrElse { false } || (DocumentFile.fromSingleUri(this, uri)?.delete() == true)

                val msg = if (deleted) {
                    "Imported $added passwords (CSV deleted for security)"
                } else {
                    "Imported $added passwords — please delete the CSV file manually"
                }
                Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
            }.onFailure { err ->
                Toast.makeText(this, "Password import failed: ${err.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.wrapContextIfNeeded(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)

        val runtime = (application as TabYouApp).geckoRuntime
        profileManager = ProfileManager(applicationContext)
        val activePid = profileManager.activeProfileId
        storage = WorkspaceStorage(applicationContext, activePid)
        settingsState = BrowserSettingsState(applicationContext, activePid).also { it.applyToRuntime(runtime) }
        passwordVault = EncryptedPasswordVault(applicationContext, activePid)
        runtime.autocompleteStorageDelegate = passwordVault
        downloadManager = DownloadManagerHelper(applicationContext, storage, activePid)
        vaultManager = VaultSyncManager(applicationContext, storage)
        appUpdater = AppUpdater(applicationContext)

        lateinit var extManager: ExtensionManager
        extManager = ExtensionManager(runtime, storage) { url ->
            tabState.openBlankSessionForExtension(url)
        }
        tabState = TabYouState(
            runtime = runtime,
            storage = storage,
            settings = settingsState,
            extensionManager = extManager,
            downloadManager = downloadManager,
            passwordVault = passwordVault,
            profileManager = profileManager,
            onRequestProfileSwitch = { recreate() }
        )
        extManager.initialize()
        isDefaultBrowser = DefaultBrowserHelper.isDefaultBrowser(this)

        val incomingUrl = extractIncomingUrl(intent)
        tabState.ensureInitialTab(incomingUrl)
        if (intent?.getBooleanExtra(WebAppShortcutHelper.EXTRA_WEBAPP_MODE, false) == true) {
            tabState.isFocusMode = true
        }

        // Foldable hinge awareness: align 2-pane split view along the physical crease when half-opened
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                WindowInfoTracker.getOrCreate(this@MainActivity)
                    .windowLayoutInfo(this@MainActivity)
                    .collect { layoutInfo ->
                        val fold = layoutInfo.displayFeatures
                            .filterIsInstance<FoldingFeature>()
                            .firstOrNull { it.state == FoldingFeature.State.HALF_OPENED }
                            ?: return@collect
                        if (tabState.paneCount == 2) {
                            val metrics = resources.displayMetrics
                            val targetMode = if (fold.orientation == FoldingFeature.Orientation.HORIZONTAL) {
                                SplitLayoutMode.TOP_BOTTOM
                            } else {
                                SplitLayoutMode.SIDE_BY_SIDE
                            }
                            tabState.setSplitLayoutMode(targetMode)
                            val hingeRatio = if (targetMode == SplitLayoutMode.TOP_BOTTOM) {
                                (fold.bounds.centerY().toFloat() / metrics.heightPixels.coerceAtLeast(1))
                            } else {
                                (fold.bounds.centerX().toFloat() / metrics.widthPixels.coerceAtLeast(1))
                            }.coerceIn(0.3f, 0.7f)
                            tabState.splitRatio = hingeRatio
                        }
                    }
            }
        }

        setContent {
            val isLight = settingsState.themePalette == ThemePalette.DAYLIGHT_PAPER
            val appLayoutDirection = LocaleHelper.resolveLayoutDirection(this)
            CompositionLocalProvider(LocalLayoutDirection provides appLayoutDirection) {
                MaterialTheme(colorScheme = if (isLight) lightColorScheme() else darkColorScheme()) {
                    TabYouBrowserScreen(
                        state = tabState,
                        vaultManager = vaultManager,
                        appUpdater = appUpdater,
                        isDefaultBrowser = isDefaultBrowser,
                        onRequestDefaultBrowser = {
                            runCatching {
                                defaultBrowserLauncher.launch(DefaultBrowserHelper.createRequestRoleIntent(this))
                            }.onFailure {
                                startActivity(android.content.Intent(android.provider.Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS))
                            }
                        },
                        onPickDownloadFolder = {
                            safFolderPickerLauncher.launch(null)
                        },
                        onExportVaultSaf = { passphrase ->
                            pendingVaultPassphrase = passphrase
                            exportVaultLauncher.launch("backup.tabyou.enc")
                        },
                        onImportVaultSaf = { passphrase ->
                            pendingVaultPassphrase = passphrase
                            importVaultLauncher.launch(arrayOf("*/*"))
                        },
                        onImportBookmarksHtml = {
                            importBookmarksHtmlLauncher.launch(arrayOf("text/html", "*/*"))
                        },
                        onImportPasswordsCsv = {
                            importPasswordsCsvLauncher.launch(arrayOf("text/csv", "text/comma-separated-values", "*/*"))
                        },
                        onEnterPip = {
                            enterPictureInPictureMode(PictureInPictureParams.Builder().build())
                        }
                    )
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

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (!::tabState.isInitialized) return
        val incomingUrl = extractIncomingUrl(intent) ?: return
        tabState.openNewTab(incomingUrl, makePrimary = true)
        if (intent.getBooleanExtra(WebAppShortcutHelper.EXTRA_WEBAPP_MODE, false)) {
            tabState.isFocusMode = true
        }
    }

    override fun onResume() {
        super.onResume()
        if (::tabState.isInitialized) {
            isDefaultBrowser = DefaultBrowserHelper.isDefaultBrowser(this)
        }
    }

    override fun onPause() {
        super.onPause()
        if (::tabState.isInitialized) {
            tabState.persistSessionUrls()
        }
    }

    override fun onDestroy() {
        if (::tabState.isInitialized) {
            if (::settingsState.isInitialized && settingsState.clearHistoryOnExit) {
                tabState.clearHistory()
            }
            if (::settingsState.isInitialized && settingsState.clearSiteDataOnExit) {
                settingsState.clearBrowsingData(
                    tabState.runtime,
                    clearCookies = true,
                    clearCache = true,
                    clearSiteData = true
                ) {}
            }
            tabState.releaseAll()
        }
        super.onDestroy()
    }

    private fun extractIncomingUrl(intent: Intent?): String? {
        if (intent == null) return null
        if (intent.action == Intent.ACTION_SEND) {
            val shared = intent.getStringExtra(Intent.EXTRA_TEXT)?.trim() ?: return null
            return Regex("""https?://\S+""").find(shared)?.value
        }
        if (intent.action != Intent.ACTION_VIEW) return null
        val data = intent.dataString?.trim() ?: return null
        return if (data.startsWith("http://") || data.startsWith("https://")) data else null
    }
}
