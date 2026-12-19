package com.mrala.tabyou

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import org.json.JSONObject
import org.mozilla.geckoview.GeckoResult
import org.mozilla.geckoview.GeckoRuntime
import org.mozilla.geckoview.GeckoSession
import org.mozilla.geckoview.WebExtension
import org.mozilla.geckoview.WebExtensionController

data class PendingExtensionInstall(
    val extension: WebExtension,
    val permissions: List<String>,
    val origins: List<String>,
    val result: GeckoResult<WebExtension.PermissionPromptResponse>
)

/**
 * Pure URL helper to detect Firefox .xpi package downloads from AMO or external sites.
 */
object ExtensionUrlHelper {
    fun isXpiUrl(url: String?): Boolean {
        if (url.isNullOrBlank()) return false
        val path = runCatching { Uri.parse(url).path }.getOrNull()
            ?: url.substringBefore('?').substringBefore('#')
        return path.lowercase().endsWith(".xpi")
    }
}

/**
 * Coordinates built-in Eruda console messaging, AMO .xpi installation, and extension toolbar popups.
 */
class ExtensionManager(
    private val runtime: GeckoRuntime,
    private val storage: WorkspaceStorage? = null,
    private val onOpenExtensionTab: (String) -> GeckoSession
) {
    companion object {
        const val CONSOLE_EXT_ID = "console@tabyou.mrala.com"
        const val CONSOLE_EXT_URI = "resource://android/assets/web_extensions/tabyou_console/"
        const val CONSOLE_PORT_NAME = "tabyou_console"
    }

    val installedExtensions = mutableStateListOf<WebExtension>()
    val extensionActions = mutableStateMapOf<String, WebExtension.Action>()
    val sessionActions = mutableStateMapOf<GeckoSession, Map<String, WebExtension.Action>>()
    val extensionIcons = mutableStateMapOf<String, ImageBitmap>()

    var consoleExtension by mutableStateOf<WebExtension?>(null)
        private set

    var pendingInstallPrompt by mutableStateOf<PendingExtensionInstall?>(null)
    var activePopupSession by mutableStateOf<GeckoSession?>(null)
    var activePopupTitle by mutableStateOf("Extension")
    var statusMessage by mutableStateOf<String?>(null)

    private val consolePorts = mutableMapOf<String, WebExtension.Port>()
    private val activeSessions = mutableMapOf<String, GeckoSession>()

    fun initialize() {
        val controller = runtime.webExtensionController

        controller.setPromptDelegate(object : WebExtensionController.PromptDelegate {
            override fun onInstallPromptRequest(
                extension: WebExtension,
                permissions: Array<out String>,
                origins: Array<out String>
            ): GeckoResult<WebExtension.PermissionPromptResponse> {
                val result = GeckoResult<WebExtension.PermissionPromptResponse>()
                pendingInstallPrompt = PendingExtensionInstall(
                    extension = extension,
                    permissions = permissions.toList(),
                    origins = origins.toList(),
                    result = result
                )
                return result
            }
        })

        controller.ensureBuiltIn(CONSOLE_EXT_URI, CONSOLE_EXT_ID).accept({ ext ->
            consoleExtension = ext
            if (ext != null) {
                activeSessions.forEach { (tabId, session) ->
                    attachConsoleToSession(ext, session, tabId)
                }
            }
        }, { err ->
            statusMessage = "Console init failed: ${err?.message ?: "unknown"}"
        })

        refreshExtensionsList()
    }

    fun refreshExtensionsList() {
        runtime.webExtensionController.list().accept({ list ->
            installedExtensions.clear()
            list?.filter { it.id != CONSOLE_EXT_ID }?.forEach { ext ->
                attachDelegates(ext)
                installedExtensions.add(ext)
            }
            activeSessions.values.forEach { session ->
                attachExtensionsToSession(session)
            }
        }, {})
    }

    fun installFromUri(uri: String) {
        statusMessage = "Downloading extension…"
        runtime.webExtensionController.install(uri).accept({ ext ->
            if (ext != null) {
                attachDelegates(ext)
                refreshExtensionsList()
                statusMessage = "Installed ${ext.metaData.name ?: ext.id}"
            }
        }, { err ->
            statusMessage = "Install failed: ${err?.message ?: "unknown"}"
        })
    }

    fun resolveInstallPrompt(allow: Boolean) {
        val pending = pendingInstallPrompt ?: return
        pendingInstallPrompt = null
        pending.result.complete(WebExtension.PermissionPromptResponse(allow, allow))
    }

    fun setExtensionEnabled(ext: WebExtension, enabled: Boolean) {
        val op = if (enabled) {
            runtime.webExtensionController.enable(ext, WebExtensionController.EnableSource.USER)
        } else {
            runtime.webExtensionController.disable(ext, WebExtensionController.EnableSource.USER)
        }
        op.accept({ refreshExtensionsList() }, {})
    }

    fun uninstallExtension(ext: WebExtension) {
        runtime.webExtensionController.uninstall(ext).accept({
            extensionActions.remove(ext.id)
            refreshExtensionsList()
        }, {})
    }

    fun closePopup() {
        activePopupSession?.close()
        activePopupSession = null
    }

    fun getActionForSession(extId: String, session: GeckoSession?): WebExtension.Action? {
        return session?.let { sessionActions[it]?.get(extId) } ?: extensionActions[extId]
    }

    fun openOptionsPage(ext: WebExtension): Boolean {
        val optionsUrl = ext.metaData.optionsPageUrl ?: return false
        val session = onOpenExtensionTab(optionsUrl)
        session.loadUri(optionsUrl)
        return true
    }

    fun triggerExtensionAction(
        extId: String,
        session: GeckoSession?,
        fallbackAction: WebExtension.Action
    ) {
        val action = getActionForSession(extId, session) ?: fallbackAction
        action.click()
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            if (activePopupSession == null) {
                installedExtensions.firstOrNull { it.id == extId }?.let { ext ->
                    openOptionsPage(ext)
                }
            }
        }, 300L)
    }

    fun attachSessionConsole(session: GeckoSession, tabId: String) {
        activeSessions[tabId] = session
        attachExtensionsToSession(session)
        val ext = consoleExtension ?: return
        attachConsoleToSession(ext, session, tabId)
    }

    private fun attachConsoleToSession(ext: WebExtension, session: GeckoSession, tabId: String) {
        session.webExtensionController.setMessageDelegate(
            ext,
            object : WebExtension.MessageDelegate {
                override fun onConnect(port: WebExtension.Port) {
                    consolePorts[tabId] = port
                    port.setDelegate(object : WebExtension.PortDelegate {
                        override fun onDisconnect(port: WebExtension.Port) {
                            if (consolePorts[tabId] === port) {
                                consolePorts.remove(tabId)
                            }
                        }
                    })
                }
            },
            CONSOLE_PORT_NAME
        )
    }

    fun detachSessionConsole(tabId: String) {
        consolePorts.remove(tabId)
        val removed = activeSessions.remove(tabId)
        if (removed != null) {
            sessionActions.remove(removed)
        }
    }

    private fun attachExtensionsToSession(session: GeckoSession) {
        installedExtensions.forEach { ext ->
            session.webExtensionController.setActionDelegate(ext, makeActionDelegate(session))
        }
    }

    fun toggleConsoleForTab(tabId: String): Boolean {
        val port = consolePorts[tabId] ?: return false
        port.postMessage(JSONObject().put("action", "toggle"))
        return true
    }

    fun toggleReaderForTab(tabId: String): Boolean {
        val port = consolePorts[tabId] ?: return false
        port.postMessage(JSONObject().put("action", "reader_toggle"))
        return true
    }

    fun injectUserCodeForTab(tabId: String, css: String, js: String): Boolean {
        if (css.isBlank() && js.isBlank()) return false
        val port = consolePorts[tabId] ?: return false
        port.postMessage(
            JSONObject()
                .put("action", "inject_user_code")
                .put("css", css)
                .put("js", js)
        )
        return true
    }

    private fun makeActionDelegate(targetSession: GeckoSession?): WebExtension.ActionDelegate {
        return object : WebExtension.ActionDelegate {
            override fun onBrowserAction(
                extension: WebExtension,
                session: GeckoSession?,
                action: WebExtension.Action
            ) {
                if (targetSession != null) {
                    val map = sessionActions[targetSession]?.toMutableMap() ?: mutableMapOf()
                    map[extension.id] = action
                    sessionActions[targetSession] = map
                }
                extensionActions[extension.id] = action
                action.icon?.getBitmap(48)?.accept({ bmp ->
                    if (bmp != null) extensionIcons[extension.id] = bmp.asImageBitmap()
                }, {})
            }

            override fun onPageAction(
                extension: WebExtension,
                session: GeckoSession?,
                action: WebExtension.Action
            ) {
                if (targetSession != null) {
                    val map = sessionActions[targetSession]?.toMutableMap() ?: mutableMapOf()
                    map[extension.id] = action
                    sessionActions[targetSession] = map
                }
                extensionActions[extension.id] = action
                action.icon?.getBitmap(48)?.accept({ bmp ->
                    if (bmp != null) extensionIcons[extension.id] = bmp.asImageBitmap()
                }, {})
            }

            override fun onTogglePopup(
                extension: WebExtension,
                action: WebExtension.Action
            ): GeckoResult<GeckoSession> {
                return openPopupSession(extension.metaData.name ?: "Extension")
            }

            override fun onOpenPopup(
                extension: WebExtension,
                action: WebExtension.Action
            ): GeckoResult<GeckoSession> {
                return openPopupSession(extension.metaData.name ?: "Extension")
            }
        }
    }

    private fun attachDelegates(ext: WebExtension) {
        ext.setActionDelegate(makeActionDelegate(null))

        ext.setTabDelegate(object : WebExtension.TabDelegate {
            override fun onNewTab(
                source: WebExtension,
                createDetails: WebExtension.CreateTabDetails
            ): GeckoResult<GeckoSession> {
                val targetUrl = createDetails.url
                if (!targetUrl.isNullOrBlank() && targetUrl.startsWith("moz-extension://")) {
                    val key = "${source.id}:${targetUrl.substringAfter("://").substringAfter('/')}"
                    if (storage?.hasOpenedExtensionPage(key) == true) {
                        return GeckoResult.fromValue(null)
                    }
                    storage?.markOpenedExtensionPage(key)
                }
                val session = onOpenExtensionTab(targetUrl ?: UrlResolver.DEFAULT_HOME_URL)
                return GeckoResult.fromValue(session)
            }
        })
    }

    private fun openPopupSession(title: String = "Extension"): GeckoResult<GeckoSession> {
        activePopupSession?.close()
        activePopupTitle = title
        val popupSession = GeckoSession()
        popupSession.navigationDelegate = object : GeckoSession.NavigationDelegate {
            override fun onNewSession(session: GeckoSession, uri: String): GeckoResult<GeckoSession> {
                closePopup()
                return GeckoResult.fromValue(onOpenExtensionTab(uri))
            }
        }
        popupSession.open(runtime)
        activePopupSession = popupSession
        return GeckoResult.fromValue(popupSession)
    }
}
