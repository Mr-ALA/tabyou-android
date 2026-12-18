package com.mrala.tabyou

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.mozilla.geckoview.AllowOrDeny
import org.mozilla.geckoview.GeckoResult
import org.mozilla.geckoview.GeckoRuntime
import org.mozilla.geckoview.GeckoSession
import org.mozilla.geckoview.GeckoSessionSettings
import org.mozilla.geckoview.WebResponse
import java.util.UUID

enum class SidebarPanel {
    TABS,
    BOOKMARKS,
    HISTORY,
    DOWNLOADS
}

data class WorkspaceProfile(
    val id: String,
    val name: String,
    val contextId: String,
    val isPrivate: Boolean = false
)

data class ContextMenuData(
    val linkUri: String?,
    val srcUri: String?,
    val title: String?
)

class TabGroup(
    val id: String = UUID.randomUUID().toString(),
    name: String,
    isCollapsed: Boolean = false
) {
    var name by mutableStateOf(name)
    var isCollapsed by mutableStateOf(isCollapsed)
}

/**
 * Pure host-matching helper for Userscript / Custom CSS rules.
 */
object UserScriptMatcher {
    fun matchesHost(pattern: String, url: String): Boolean {
        val trimmed = pattern.trim().lowercase()
        if (trimmed.isEmpty()) return false
        if (trimmed == "*") return true
        val host = runCatching { Uri.parse(url).host?.lowercase() }.getOrNull()
            ?: url.substringAfter("://").substringBefore('/').substringBefore(':').lowercase()
        return host == trimmed || host.endsWith(".$trimmed")
    }
}

/**
 * Represents a single browser tab backed by an active or sleeping [GeckoSession].
 */
class TabEntry(
    val id: String = UUID.randomUUID().toString(),
    session: GeckoSession?,
    initialUrl: String = UrlResolver.DEFAULT_HOME_URL,
    val workspaceId: String = "default",
    val isPrivate: Boolean = false
) {
    var session by mutableStateOf(session)
    var title by mutableStateOf(if (isPrivate) "Private Tab" else "New Tab")
    var url by mutableStateOf(initialUrl)
    var isLoading by mutableStateOf(false)
    var progress by mutableIntStateOf(0)
    var canGoBack by mutableStateOf(false)
    var canGoForward by mutableStateOf(false)
    var isSecure by mutableStateOf(initialUrl.startsWith("https://"))
    var isPinned by mutableStateOf(false)
    var isSleeping by mutableStateOf(session == null)
    var groupId by mutableStateOf<String?>(null)
}

/**
 * Coordinates open tabs, 1-4 pane Split Grid, isolated workspaces, sleeping tabs, bookmarks, history, and userscripts.
 */
class TabYouState(
    val runtime: GeckoRuntime,
    private val storage: WorkspaceStorage? = null,
    val settings: BrowserSettingsState? = null,
    val extensionManager: ExtensionManager? = null,
    val downloadManager: DownloadManagerHelper? = null,
    val passwordVault: EncryptedPasswordVault? = null
) {
    val workspaces = mutableStateListOf(
        WorkspaceProfile(id = "default", name = "Default", contextId = "tabyou-default", isPrivate = false),
        WorkspaceProfile(id = "work", name = "Work", contextId = "tabyou-work", isPrivate = false),
        WorkspaceProfile(id = "private", name = "Private", contextId = "tabyou-private", isPrivate = true)
    )
    var activeWorkspaceId by mutableStateOf("default")

    val tabs = mutableStateListOf<TabEntry>()
    val groups = mutableStateListOf<TabGroup>()
    val bookmarks = mutableStateListOf<BookmarkItem>()
    val history = mutableStateListOf<HistoryEntry>()
    val userScripts = mutableStateListOf<UserScriptRule>()

    val paneTabIds = mutableStateListOf<String>()
    var paneCount by mutableIntStateOf(1)
        private set

    var splitRatio by mutableFloatStateOf(0.5f)
    var activePaneIndex by mutableIntStateOf(0)
    var isSidebarVisible by mutableStateOf(true)
    var activeSidebarPanel by mutableStateOf(SidebarPanel.TABS)
    var isCommandPaletteOpen by mutableStateOf(false)
    var isExtensionsDialogOpen by mutableStateOf(false)
    var isUserScriptsDialogOpen by mutableStateOf(false)
    var isSettingsDialogOpen by mutableStateOf(false)
    var pendingContextMenu by mutableStateOf<ContextMenuData?>(null)
    var isFullscreenVideo by mutableStateOf(false)
    var addressFocusTrigger by mutableIntStateOf(0)

    init {
        storage?.let {
            bookmarks.addAll(it.loadBookmarks())
            history.addAll(it.loadHistory())
            userScripts.addAll(it.loadUserScripts())
        }
    }

    val isSplitViewEnabled: Boolean
        get() = paneCount > 1

    val activeWorkspace: WorkspaceProfile
        get() = workspaces.firstOrNull { it.id == activeWorkspaceId } ?: workspaces.first()

    val focusedTab: TabEntry?
        get() {
            val targetId = paneTabIds.getOrNull(activePaneIndex) ?: paneTabIds.firstOrNull()
            return tabs.firstOrNull { it.id == targetId } ?: tabs.firstOrNull()
        }

    fun getPaneTab(index: Int): TabEntry? {
        val id = paneTabIds.getOrNull(index) ?: return null
        return tabs.firstOrNull { it.id == id }
    }

    fun ensureInitialTab(incomingUrl: String? = null) {
        if (tabs.isNotEmpty()) return
        if (!incomingUrl.isNullOrBlank()) {
            openNewTab(incomingUrl, makePrimary = true)
            return
        }
        val s = settings
        when (s?.startupBehavior) {
            StartupBehavior.CONTINUE_SESSION -> {
                val saved = s.loadLastSessionUrls()
                if (saved.isNotEmpty()) {
                    saved.forEachIndexed { idx, u -> openNewTab(u, makePrimary = idx == 0) }
                } else {
                    openNewTab(UrlResolver.DEFAULT_HOME_URL, makePrimary = true)
                }
            }
            StartupBehavior.CUSTOM_URL -> {
                val custom = s.startupCustomUrl.ifBlank { UrlResolver.DEFAULT_HOME_URL }
                openNewTab(UrlResolver.resolveInputToUrl(custom, s.activeSearchTemplate), makePrimary = true)
            }
            else -> openNewTab(UrlResolver.DEFAULT_HOME_URL, makePrimary = true)
        }
    }

    fun persistSessionUrls() {
        val urls = tabs.filter { !it.isPrivate }.map { it.url }
        settings?.saveLastSessionUrls(urls)
    }

    fun switchWorkspace(workspaceId: String) {
        activeWorkspaceId = workspaceId
        val firstInWorkspace = tabs.firstOrNull { it.workspaceId == workspaceId }
        if (firstInWorkspace != null) {
            selectTab(firstInWorkspace.id)
        } else {
            openNewTab(UrlResolver.DEFAULT_HOME_URL, makePrimary = true)
        }
    }

    /**
     * Opens an empty, un-navigated [GeckoSession] for WebExtension `TabDelegate.onNewTab`
     * so GeckoView itself performs the extension's requested navigation without racing.
     */
    fun openBlankSessionForExtension(initialUrl: String): GeckoSession {
        val ws = activeWorkspace
        val entry = TabEntry(
            session = null,
            initialUrl = initialUrl,
            workspaceId = ws.id,
            isPrivate = ws.isPrivate
        )
        val session = createAndOpenSession(entry, ws)
        entry.session = session
        entry.isSleeping = false
        tabs.add(entry)
        assignTabToPane(entry.id, activePaneIndex.coerceIn(0, paneCount - 1))
        return session
    }

    fun openNewTab(
        url: String = UrlResolver.DEFAULT_HOME_URL,
        makePrimary: Boolean = true,
        groupId: String? = null
    ): TabEntry {
        val ws = activeWorkspace
        val entry = TabEntry(
            session = null,
            initialUrl = url,
            workspaceId = ws.id,
            isPrivate = ws.isPrivate
        ).apply {
            this.groupId = groupId
        }
        val session = createAndOpenSession(entry, ws)
        entry.session = session
        entry.isSleeping = false
        if (url == UrlResolver.DEFAULT_HOME_URL) {
            entry.title = if (ws.isPrivate) "Private Start" else "Start Page"
            entry.url = url
        } else if (url == UrlResolver.SETTINGS_URL) {
            entry.title = "Settings"
            entry.url = url
        } else {
            session.loadUri(url)
        }
        tabs.add(entry)

        if (makePrimary || paneTabIds.isEmpty()) {
            assignTabToPane(entry.id, activePaneIndex.coerceIn(0, paneCount - 1))
        }
        return entry
    }

    private fun createAndOpenSession(entry: TabEntry, workspace: WorkspaceProfile): GeckoSession {
        val useDesktopUa = settings?.desktopUserAgent ?: true
        val geckoSettings = GeckoSessionSettings.Builder()
            .userAgentMode(
                if (useDesktopUa) GeckoSessionSettings.USER_AGENT_MODE_DESKTOP
                else GeckoSessionSettings.USER_AGENT_MODE_MOBILE
            )
            .viewportMode(
                if (useDesktopUa) GeckoSessionSettings.VIEWPORT_MODE_DESKTOP
                else GeckoSessionSettings.VIEWPORT_MODE_MOBILE
            )
            .useTrackingProtection((settings?.trackingLevel ?: TrackingLevel.STRICT) != TrackingLevel.OFF)
            .usePrivateMode(workspace.isPrivate)
            .contextId(workspace.contextId)
            .build()
        val session = GeckoSession(geckoSettings)

        session.navigationDelegate = object : GeckoSession.NavigationDelegate {
            override fun onLocationChange(
                session: GeckoSession,
                url: String?,
                perms: MutableList<GeckoSession.PermissionDelegate.ContentPermission>,
                hasUserGesture: Boolean
            ) {
                if (url != null) {
                    entry.url = url
                    entry.isSecure = url.startsWith("https://")
                }
            }

            override fun onCanGoBack(session: GeckoSession, canGoBack: Boolean) {
                entry.canGoBack = canGoBack
            }

            override fun onCanGoForward(session: GeckoSession, canGoForward: Boolean) {
                entry.canGoForward = canGoForward
            }

            override fun onLoadRequest(
                session: GeckoSession,
                request: GeckoSession.NavigationDelegate.LoadRequest
            ): GeckoResult<AllowOrDeny>? {
                if (extensionManager != null && ExtensionUrlHelper.isXpiUrl(request.uri)) {
                    extensionManager.installFromUri(request.uri)
                    return GeckoResult.fromValue(AllowOrDeny.DENY)
                }
                return null
            }
        }

        session.progressDelegate = object : GeckoSession.ProgressDelegate {
            override fun onPageStart(session: GeckoSession, url: String) {
                entry.isLoading = true
                entry.progress = 10
            }

            override fun onPageStop(session: GeckoSession, success: Boolean) {
                entry.isLoading = false
                entry.progress = 100
                if (success) {
                    if (!entry.isPrivate) {
                        recordHistory(entry.title, entry.url)
                    }
                    applyMatchingUserScripts(entry)
                }
            }

            override fun onProgressChange(session: GeckoSession, progress: Int) {
                entry.progress = progress
            }
        }

        session.contentDelegate = object : GeckoSession.ContentDelegate {
            override fun onTitleChange(session: GeckoSession, title: String?) {
                if (!title.isNullOrBlank()) {
                    entry.title = title
                }
            }

            override fun onFullScreen(session: GeckoSession, fullScreen: Boolean) {
                isFullscreenVideo = fullScreen
            }

            override fun onExternalResponse(session: GeckoSession, response: WebResponse) {
                downloadManager?.enqueueWebResponse(response)
            }

            override fun onContextMenu(
                session: GeckoSession,
                screenX: Int,
                screenY: Int,
                element: GeckoSession.ContentDelegate.ContextElement
            ) {
                if (!element.linkUri.isNullOrBlank() || !element.srcUri.isNullOrBlank()) {
                    pendingContextMenu = ContextMenuData(
                        linkUri = element.linkUri,
                        srcUri = element.srcUri,
                        title = element.title?.takeIf { it.isNotBlank() }
                            ?: element.altText?.takeIf { it.isNotBlank() }
                            ?: element.linkUri
                            ?: element.srcUri
                    )
                }
            }
        }

        extensionManager?.attachSessionConsole(session, entry.id)
        session.open(runtime)
        return session
    }

    private fun applyMatchingUserScripts(entry: TabEntry) {
        val matching = userScripts.filter { it.enabled && UserScriptMatcher.matchesHost(it.hostPattern, entry.url) }
        matching.forEach { rule ->
            extensionManager?.injectUserCodeForTab(entry.id, rule.css, rule.js)
        }
    }

    fun navigateTab(tab: TabEntry, rawUrl: String) {
        val template = settings?.activeSearchTemplate ?: UrlResolver.DEFAULT_SEARCH_TEMPLATE
        val resolved = UrlResolver.resolveInputToUrl(rawUrl, template)
        tab.url = resolved
        when (resolved) {
            UrlResolver.DEFAULT_HOME_URL -> {
                tab.title = if (tab.isPrivate) "Private Start" else "Start Page"
                tab.isLoading = false
            }
            UrlResolver.SETTINGS_URL -> {
                tab.title = "Settings"
                tab.isLoading = false
            }
            else -> tab.session?.loadUri(resolved)
        }
    }

    fun openSettingsTab() {
        val existing = tabs.firstOrNull { it.url == UrlResolver.SETTINGS_URL }
        if (existing != null) {
            selectTab(existing.id)
        } else {
            openNewTab(UrlResolver.SETTINGS_URL, makePrimary = true)
        }
    }

    fun openInSplitView(url: String) {
        if (paneCount < 2) {
            setSplitPaneCount(2)
        }
        val created = openNewTab(url, makePrimary = false)
        assignTabToPane(created.id, 1)
        activePaneIndex = 1
    }

    fun assignTabToPane(tabId: String, paneIndex: Int) {
        val target = tabs.firstOrNull { it.id == tabId } ?: return
        if (target.isSleeping || target.session == null) {
            wakeTab(target)
        }
        while (paneTabIds.size <= paneIndex) {
            paneTabIds.add(tabId)
        }
        paneTabIds[paneIndex] = tabId
        activePaneIndex = paneIndex
    }

    fun swapPanes(indexA: Int, indexB: Int) {
        if (indexA !in 0 until paneCount || indexB !in 0 until paneCount || indexA == indexB) return
        if (indexA >= paneTabIds.size || indexB >= paneTabIds.size) return
        val tmp = paneTabIds[indexA]
        paneTabIds[indexA] = paneTabIds[indexB]
        paneTabIds[indexB] = tmp
        activePaneIndex = indexB
    }

    fun removePane(paneIndex: Int) {
        if (paneCount <= 1 || paneIndex !in 0 until paneCount) return
        if (paneIndex < paneTabIds.size) {
            paneTabIds.removeAt(paneIndex)
        }
        paneCount = (paneCount - 1).coerceAtLeast(1)
        activePaneIndex = activePaneIndex.coerceIn(0, paneCount - 1)
    }

    fun setSplitPaneCount(count: Int) {
        val clamped = count.coerceIn(1, 4)
        paneCount = clamped
        while (paneTabIds.size < clamped) {
            val unused = tabs.firstOrNull { t -> t.id !in paneTabIds }
            val nextId = unused?.id ?: openNewTab(UrlResolver.DEFAULT_HOME_URL, makePrimary = false).id
            paneTabIds.add(nextId)
        }
        for (i in 0 until clamped) {
            getPaneTab(i)?.let { if (it.isSleeping) wakeTab(it) }
        }
        if (activePaneIndex >= clamped) {
            activePaneIndex = clamped - 1
        }
    }

    fun selectTab(tabId: String) {
        val target = tabs.firstOrNull { it.id == tabId } ?: return
        if (target.isSleeping || target.session == null) {
            wakeTab(target)
        }
        activeWorkspaceId = target.workspaceId

        val existingPane = paneTabIds.take(paneCount).indexOf(tabId)
        if (existingPane >= 0) {
            activePaneIndex = existingPane
        } else {
            assignTabToPane(tabId, activePaneIndex.coerceIn(0, paneCount - 1))
        }
    }

    fun sleepTab(tabId: String) {
        val target = tabs.firstOrNull { it.id == tabId } ?: return
        if (tabId in paneTabIds.take(paneCount)) return
        extensionManager?.detachSessionConsole(target.id)
        target.session?.close()
        target.session = null
        target.isSleeping = true
        target.isLoading = false
    }

    private fun wakeTab(tab: TabEntry) {
        val ws = workspaces.firstOrNull { it.id == tab.workspaceId } ?: activeWorkspace
        val session = createAndOpenSession(tab, ws)
        tab.session = session
        tab.isSleeping = false
        if (tab.url != UrlResolver.DEFAULT_HOME_URL && tab.url != UrlResolver.SETTINGS_URL) {
            session.loadUri(tab.url)
        }
    }

    fun togglePinTab(tabId: String) {
        val tab = tabs.firstOrNull { it.id == tabId } ?: return
        tab.isPinned = !tab.isPinned
        if (tab.isPinned) {
            tab.groupId = null
        }
    }

    fun createGroup(name: String = "Group ${groups.size + 1}"): TabGroup {
        val group = TabGroup(name = name)
        groups.add(group)
        focusedTab?.let { tab ->
            if (!tab.isPinned) {
                tab.groupId = group.id
            }
        }
        return group
    }

    fun toggleGroupCollapse(groupId: String) {
        groups.firstOrNull { it.id == groupId }?.let {
            it.isCollapsed = !it.isCollapsed
        }
    }

    fun isCurrentPageBookmarked(): Boolean {
        val currentUrl = focusedTab?.url ?: return false
        return bookmarks.any { it.url == currentUrl }
    }

    fun toggleBookmarkCurrent() {
        val tab = focusedTab ?: return
        val existing = bookmarks.firstOrNull { it.url == tab.url }
        if (existing != null) {
            bookmarks.remove(existing)
        } else {
            bookmarks.add(0, BookmarkItem(title = tab.title.ifBlank { tab.url }, url = tab.url))
        }
        storage?.saveBookmarks(bookmarks)
    }

    fun removeBookmark(id: String) {
        bookmarks.removeAll { it.id == id }
        storage?.saveBookmarks(bookmarks)
    }

    fun clearHistory() {
        history.clear()
        storage?.saveHistory(history)
    }

    fun addUserScript(hostPattern: String, css: String, js: String) {
        userScripts.add(0, UserScriptRule(hostPattern = hostPattern.ifBlank { "*" }, css = css, js = js))
        storage?.saveUserScripts(userScripts)
    }

    fun removeUserScript(id: String) {
        userScripts.removeAll { it.id == id }
        storage?.saveUserScripts(userScripts)
    }

    fun toggleConsoleCurrentTab() {
        val tab = focusedTab ?: return
        extensionManager?.toggleConsoleForTab(tab.id)
    }

    fun toggleReaderCurrentTab() {
        val tab = focusedTab ?: return
        extensionManager?.toggleReaderForTab(tab.id)
    }

    fun requestAddressFocus() {
        addressFocusTrigger++
    }

    private fun recordHistory(title: String, url: String) {
        if (url.isBlank() || url.startsWith("about:") || url.startsWith("tabyou://")) return
        val last = history.firstOrNull()
        if (last != null && last.url == url) return
        history.add(0, HistoryEntry(title = title.ifBlank { url }, url = url))
        if (history.size > 300) {
            history.removeRange(300, history.size)
        }
        storage?.saveHistory(history)
    }

    fun toggleSplitView() {
        if (paneCount > 1) {
            setSplitPaneCount(1)
        } else {
            setSplitPaneCount(2)
        }
    }

    fun closeTab(tabId: String) {
        val index = tabs.indexOfFirst { it.id == tabId }
        if (index < 0) return

        val removed = tabs.removeAt(index)
        extensionManager?.detachSessionConsole(tabId)
        removed.session?.close()

        if (tabs.isEmpty()) {
            paneTabIds.clear()
            paneCount = 1
            activePaneIndex = 0
            openNewTab(UrlResolver.DEFAULT_HOME_URL, makePrimary = true)
            return
        }

        for (i in paneTabIds.indices) {
            if (paneTabIds[i] == tabId) {
                val fallback = tabs.firstOrNull { it.id !in paneTabIds }
                    ?: tabs.getOrNull(index.coerceAtMost(tabs.lastIndex))
                if (fallback != null) {
                    if (fallback.isSleeping) wakeTab(fallback)
                    paneTabIds[i] = fallback.id
                }
            }
        }
        if (tabs.size < paneCount) {
            paneCount = tabs.size.coerceAtLeast(1)
            activePaneIndex = activePaneIndex.coerceAtMost(paneCount - 1)
        }
    }

    fun releaseAll() {
        tabs.forEach { it.session?.close() }
        tabs.clear()
    }
}
