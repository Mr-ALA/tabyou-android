package com.mrala.tabyou

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.mozilla.geckoview.AllowOrDeny
import org.mozilla.geckoview.Autocomplete
import org.mozilla.geckoview.ContentBlocking
import org.mozilla.geckoview.GeckoResult
import org.mozilla.geckoview.GeckoRuntime
import org.mozilla.geckoview.GeckoSession
import org.mozilla.geckoview.GeckoSessionSettings
import org.mozilla.geckoview.MediaSession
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
    val isPrivate: Boolean = false,
    val colorHex: Long = 0xFF4C8DFF
)

data class ContextMenuData(
    val linkUri: String?,
    val srcUri: String?,
    val title: String?
)

data class PendingLoginSelectPrompt(
    val options: List<Autocomplete.LoginSelectOption>,
    val prompt: GeckoSession.PromptDelegate.AutocompleteRequest<Autocomplete.LoginSelectOption>,
    val result: GeckoResult<GeckoSession.PromptDelegate.PromptResponse>
)

data class PendingLoginSavePrompt(
    val options: List<Autocomplete.LoginSaveOption>,
    val prompt: GeckoSession.PromptDelegate.AutocompleteRequest<Autocomplete.LoginSaveOption>,
    val result: GeckoResult<GeckoSession.PromptDelegate.PromptResponse>,
    val isUpdate: Boolean = false
)

data class OmniboxSuggestion(
    val title: String,
    val subtitle: String,
    val url: String,
    val switchTabId: String? = null
)

class TabGroup(
    val id: String = UUID.randomUUID().toString(),
    name: String,
    isCollapsed: Boolean = false
) {
    var name by mutableStateOf(name)
    var isCollapsed by mutableStateOf(isCollapsed)
}

enum class SplitLayoutMode(val label: String) {
    SIDE_BY_SIDE("Side-by-Side"),
    TOP_BOTTOM("Top / Bottom")
}

/**
 * A merged multi-pane Split View unit (2-4 tabs) that behaves as a single switchable workspace item.
 */
class SplitUnit(
    val id: String = UUID.randomUUID().toString(),
    initialTabIds: List<String>
) {
    val tabIds = mutableStateListOf<String>().apply { addAll(initialTabIds) }
    var splitRatio by mutableFloatStateOf(0.5f)
    var layoutMode by mutableStateOf(SplitLayoutMode.SIDE_BY_SIDE)
}

data class PendingUserScriptInstall(
    val url: String,
    val name: String,
    val hostPattern: String,
    val scriptBody: String
)

object UserScriptMetadataParser {
    fun isUserScriptUrl(url: String): Boolean {
        val clean = url.substringBefore('?').substringBefore('#').lowercase()
        return clean.endsWith(".user.js")
    }

    fun parse(url: String, scriptBody: String): PendingUserScriptInstall {
        val name = Regex("""//\s*@name\s+(.+)""")
            .find(scriptBody)?.groupValues?.getOrNull(1)?.trim()
            ?.takeIf { it.isNotBlank() }
            ?: url.substringBefore('?').substringAfterLast('/').removeSuffix(".user.js").ifBlank { "Userscript" }
        val rawMatch = Regex("""//\s*@(?:match|include)\s+(.+)""")
            .find(scriptBody)?.groupValues?.getOrNull(1)?.trim()
        val hostPattern = extractHostPattern(rawMatch)
        return PendingUserScriptInstall(
            url = url,
            name = name,
            hostPattern = hostPattern,
            scriptBody = scriptBody
        )
    }

    private fun extractHostPattern(matchRule: String?): String {
        if (matchRule.isNullOrBlank() || matchRule == "*" || matchRule == "*://*/*") return "*"
        val withoutScheme = matchRule.substringAfter("://", matchRule)
        val host = withoutScheme.substringBefore('/').substringBefore(':').trim()
        return host.ifBlank { "*" }
    }
}

object NeverSleepMatcher {
    fun isNeverSleepUrl(url: String, domainsCsv: String): Boolean {
        if (domainsCsv.isBlank()) return false
        val host = runCatching { java.net.URI(url).host?.lowercase() }.getOrNull().orEmpty()
            .removePrefix("www.")
        if (host.isBlank()) return false
        return domainsCsv.split(',', ';', '\n')
            .map { it.trim().lowercase().removePrefix("www.") }
            .filter { it.isNotBlank() }
            .any { d -> host == d || host.endsWith(".$d") }
    }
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
    workspaceId: String = "default",
    val isPrivate: Boolean = false
) {
    var workspaceId by mutableStateOf(workspaceId)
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
    var parentTabId by mutableStateOf<String?>(null)
    var isBranchCollapsed by mutableStateOf(false)
    var isDesktopMode by mutableStateOf(true)
    var isAudioPlaying by mutableStateOf(false)
    var isMuted by mutableStateOf(false)
    var isTrackingProtectionEnabled by mutableStateOf(true)
    var isJavascriptEnabled by mutableStateOf(true)
    var lastActiveAt by mutableLongStateOf(System.currentTimeMillis())
    var blockedTrackersCount by mutableIntStateOf(0)
    val blockedUrls = mutableStateListOf<String>()
    var playbackSpeed by mutableFloatStateOf(1.0f)
    var volumeGainPercent by mutableIntStateOf(100)
}

/** Computes wrapped adjacent tab index for safe address-bar swipe switching. */
fun adjacentTabIndex(currentIndex: Int, size: Int, delta: Int): Int? {
    if (size <= 1 || currentIndex !in 0 until size) return null
    val raw = (currentIndex + delta) % size
    return if (raw < 0) raw + size else raw
}

/**
 * Returns true if any ancestor of [tab] in [allTabs] has [TabEntry.isBranchCollapsed] set.
 * Uses a visited set to remain safe against cyclic parent pointers.
 */
fun isHiddenByCollapsedParent(tab: TabEntry, allTabs: List<TabEntry>): Boolean {
    val byId = allTabs.associateBy { it.id }
    val visited = mutableSetOf(tab.id)
    var curParentId = tab.parentTabId
    while (curParentId != null && visited.add(curParentId)) {
        val parent = byId[curParentId] ?: return false
        if (parent.isBranchCollapsed) return true
        curParentId = parent.parentTabId
    }
    return false
}

/**
 * Coordinates open tabs, merged Split Units (2-4 panes), isolated workspaces, sleeping tabs,
 * bookmarks, history, and userscripts.
 */
class TabYouState(
    val runtime: GeckoRuntime,
    private val storage: WorkspaceStorage? = null,
    val settings: BrowserSettingsState? = null,
    val extensionManager: ExtensionManager? = null,
    val downloadManager: DownloadManagerHelper? = null,
    val passwordVault: EncryptedPasswordVault? = null,
    val profileManager: ProfileManager? = null,
    val onRequestProfileSwitch: ((String) -> Unit)? = null
) {
    val workspaces = mutableStateListOf<WorkspaceProfile>().apply {
        add(WorkspaceProfile("default", "Default", "tabyou-default", false, 0xFF4C8DFF))
        add(WorkspaceProfile("work", "Work", "tabyou-work", false, 0xFF34D399))
        add(WorkspaceProfile("private", "Private", "tabyou-private", true, 0xFFA78BFA))
    }
    var activeWorkspaceId by mutableStateOf("default")

    val tabs = mutableStateListOf<TabEntry>()
    val groups = mutableStateListOf<TabGroup>()
    val splitUnits = mutableStateListOf<SplitUnit>()
    val bookmarks = mutableStateListOf<BookmarkItem>()
    val history = mutableStateListOf<HistoryEntry>()
    val userScripts = mutableStateListOf<UserScriptRule>()
    val speedDialTiles = mutableStateListOf<SpeedDialTile>()
    val burnedAshes = mutableStateListOf<BurnedAshesRecord>()
    val readingList = mutableStateListOf<ReadingListItem>()
    val closedTabUrls = mutableStateListOf<String>()
    val siteZoomLevels = mutableStateMapOf<String, Int>()

    var activeSingleTabId by mutableStateOf<String?>(null)
        private set

    var activeSplitUnitId by mutableStateOf<String?>(null)
        private set

    var activePaneIndex by mutableIntStateOf(0)
    var isSidebarVisible by mutableStateOf(true)
    var activeSidebarPanel by mutableStateOf(SidebarPanel.TABS)
    var isCommandPaletteOpen by mutableStateOf(false)
    var isTabSwitcherOpen by mutableStateOf(false)
    var isExtensionsDialogOpen by mutableStateOf(false)
    var isUserScriptsDialogOpen by mutableStateOf(false)
    var isProfilesDialogOpen by mutableStateOf(false)
    var isShieldInspectorOpen by mutableStateOf(false)
    var pendingUserScriptInstall by mutableStateOf<PendingUserScriptInstall?>(null)
    var isSettingsDialogOpen by mutableStateOf(false)
    var pendingContextMenu by mutableStateOf<ContextMenuData?>(null)
    var pendingLoginSelectPrompt by mutableStateOf<PendingLoginSelectPrompt?>(null)
    var pendingLoginSavePrompt by mutableStateOf<PendingLoginSavePrompt?>(null)
    var isFullscreenVideo by mutableStateOf(false)
    var isFocusMode by mutableStateOf(false)
    var isCompareScrollSync by mutableStateOf(false)
    var isCompactViewport by mutableStateOf(false)
    var maximizedSplitPaneIndex by mutableStateOf<Int?>(null)
    var quickPeekUrl by mutableStateOf<String?>(null)
    var quickPeekSession by mutableStateOf<GeckoSession?>(null)
    var addressFocusTrigger by mutableIntStateOf(0)

    init {
        storage?.let {
            bookmarks.addAll(it.loadBookmarks())
            history.addAll(it.loadHistory())
            userScripts.addAll(it.loadUserScripts())
            closedTabUrls.addAll(it.loadClosedTabUrls())
            val customWs = it.loadCustomWorkspaces()
            if (customWs.isNotEmpty()) {
                workspaces.addAll(customWs)
            }
            speedDialTiles.addAll(it.loadSpeedDialTiles())
            burnedAshes.addAll(it.loadBurnedAshes())
            readingList.addAll(it.loadReadingList())
        }
    }

    val activeSplitUnit: SplitUnit?
        get() = splitUnits.firstOrNull { it.id == activeSplitUnitId }

    val paneCount: Int
        get() = activeSplitUnit?.tabIds?.size?.coerceIn(1, 4) ?: 1

    val isSplitViewEnabled: Boolean
        get() = paneCount > 1

    var splitRatio: Float
        get() = activeSplitUnit?.splitRatio ?: 0.5f
        set(value) {
            activeSplitUnit?.splitRatio = value
        }

    val splitLayoutMode: SplitLayoutMode
        get() = activeSplitUnit?.layoutMode ?: SplitLayoutMode.SIDE_BY_SIDE

    val activeWorkspace: WorkspaceProfile
        get() = workspaces.firstOrNull { it.id == activeWorkspaceId } ?: workspaces.first()

    val focusedTab: TabEntry?
        get() {
            val unit = activeSplitUnit
            if (unit != null && unit.tabIds.isNotEmpty()) {
                val id = unit.tabIds.getOrNull(activePaneIndex) ?: unit.tabIds.first()
                return tabs.firstOrNull { it.id == id } ?: tabs.firstOrNull()
            }
            return tabs.firstOrNull { it.id == activeSingleTabId } ?: tabs.firstOrNull()
        }

    fun getPaneTab(index: Int): TabEntry? {
        val unit = activeSplitUnit
        val id = if (unit != null) {
            unit.tabIds.getOrNull(index)
        } else {
            if (index == 0) activeSingleTabId else null
        } ?: return null
        return tabs.firstOrNull { it.id == id }
    }

    fun findSplitUnitForTab(tabId: String): SplitUnit? {
        return splitUnits.firstOrNull { tabId in it.tabIds }
    }

    fun childCountOf(parentId: String): Int =
        tabs.count { it.parentTabId == parentId }

    fun togglePlayPauseTab(tabId: String) {
        val tab = tabs.firstOrNull { it.id == tabId } ?: return
        extensionManager?.injectUserCodeForTab(
            tab.id,
            "",
            "(function(){var m=document.querySelector('video,audio');if(m){if(m.paused){m.play();}else{m.pause();}}})();"
        )
    }

    fun triggerVideoDownloadHelper(tabId: String) {
        val tab = tabs.firstOrNull { it.id == tabId } ?: return
        extensionManager?.injectUserCodeForTab(
            tab.id,
            "",
            """
            (function(){
              try {
                var els = Array.from(document.querySelectorAll('video,audio'));
                var src = els.map(function(e){ return e.currentSrc || e.src || (e.querySelector('source') && e.querySelector('source').src) || ''; }).filter(Boolean)[0];
                if (src) {
                  prompt('Direct media URL (copy to download or cast):', src);
                } else {
                  alert('No direct HTML5 video/audio stream found on this page. Use Share / Cast Link for external apps.');
                }
              } catch (_) {}
            })();
            """.trimIndent()
        )
    }

    fun saveCurrentSessionAsTemplate(name: String): Boolean {
        val clean = name.trim()
        val urls = tabs.map { it.url }.filter { it.isNotBlank() && !it.startsWith("tabyou://settings") }
        if (clean.isBlank() || urls.isEmpty()) return false
        settings?.saveSessionTemplate(clean, urls) ?: return false
        return true
    }

    fun saveSplitGroupAsTemplate(unitId: String, name: String): Boolean {
        val unit = splitUnits.firstOrNull { it.id == unitId } ?: return false
        val urls = unit.tabIds.mapNotNull { tid -> tabs.firstOrNull { it.id == tid }?.url }.filter { it.isNotBlank() }
        val clean = name.trim().ifBlank { "Split (${urls.size} tabs)" }
        if (urls.isEmpty()) return false
        settings?.saveSessionTemplate(clean, urls) ?: return false
        return true
    }

    fun openSessionTemplate(template: SessionTemplate) {
        if (template.urls.isEmpty()) return
        template.urls.forEachIndexed { idx, url ->
            openNewTab(url = url, makePrimary = idx == 0)
        }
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
                val snap = storage?.loadSessionSnapshot()
                if (snap != null && snap.tabs.isNotEmpty()) {
                    restoreSessionSnapshot(snap)
                } else {
                    val saved = s.loadLastSessionUrls()
                    if (saved.isNotEmpty()) {
                        saved.forEachIndexed { idx, u -> openNewTab(u, makePrimary = idx == 0) }
                    } else {
                        openNewTab(UrlResolver.DEFAULT_HOME_URL, makePrimary = true)
                    }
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
        val nonPrivate = tabs.filter { !it.isPrivate }
        val urls = nonPrivate.filter { !it.url.startsWith("tabyou://") }.map { it.url }
        settings?.saveLastSessionUrls(urls)

        val validIds = nonPrivate.map { it.id }.toSet()
        val snap = SessionSnapshot(
            tabs = nonPrivate.map { t ->
                SavedTabRecord(
                    id = t.id,
                    title = t.title,
                    url = t.url,
                    workspaceId = t.workspaceId,
                    isPinned = t.isPinned,
                    groupId = t.groupId
                )
            },
            groups = groups.map { g ->
                SavedGroupRecord(id = g.id, name = g.name, isCollapsed = g.isCollapsed)
            },
            splitUnits = splitUnits.mapNotNull { u ->
                val filtered = u.tabIds.filter { it in validIds }
                if (filtered.size >= 2) SavedSplitUnitRecord(u.id, filtered, u.splitRatio) else null
            },
            activeSingleTabId = activeSingleTabId?.takeIf { it in validIds },
            activeSplitUnitId = activeSplitUnitId
        )
        storage?.saveSessionSnapshot(snap)
    }

    private fun restoreSessionSnapshot(snap: SessionSnapshot) {
        snap.groups.forEach { g ->
            groups.add(TabGroup(id = g.id, name = g.name, isCollapsed = g.isCollapsed))
        }
        val activeIds = buildSet {
            snap.activeSingleTabId?.let { add(it) }
            snap.splitUnits.firstOrNull { it.id == snap.activeSplitUnitId }?.tabIds?.forEach { add(it) }
        }
        snap.tabs.forEachIndexed { idx, saved ->
            val ws = workspaces.firstOrNull { it.id == saved.workspaceId } ?: activeWorkspace
            val entry = TabEntry(
                id = saved.id,
                session = null,
                initialUrl = saved.url,
                workspaceId = ws.id,
                isPrivate = false
            ).apply {
                title = saved.title
                isPinned = saved.isPinned
                groupId = saved.groupId
            }
            val shouldWake = entry.id in activeIds || (activeIds.isEmpty() && idx == 0)
            if (shouldWake) {
                val session = createAndOpenSession(entry, ws)
                entry.session = session
                entry.isSleeping = false
                if (!saved.url.startsWith("tabyou://")) {
                    session.loadUri(saved.url)
                }
            }
            tabs.add(entry)
        }
        snap.splitUnits.forEach { su ->
            val unit = SplitUnit(id = su.id, initialTabIds = su.tabIds).apply {
                splitRatio = su.splitRatio
            }
            splitUnits.add(unit)
        }
        val restoredSplit = snap.activeSplitUnitId?.let { id -> splitUnits.firstOrNull { it.id == id } }
        if (restoredSplit != null) {
            activeSplitUnitId = restoredSplit.id
            activeSingleTabId = null
            activePaneIndex = 0
        } else {
            activeSplitUnitId = null
            activeSingleTabId = snap.activeSingleTabId ?: tabs.firstOrNull()?.id
            activePaneIndex = 0
        }
    }

    fun reorderTab(fromTabId: String, toTabId: String) {
        if (fromTabId == toTabId) return
        val fromIdx = tabs.indexOfFirst { it.id == fromTabId }
        val toIdx = tabs.indexOfFirst { it.id == toTabId }
        if (fromIdx < 0 || toIdx < 0) return
        val moved = tabs.removeAt(fromIdx)
        val target = tabs.getOrNull(if (fromIdx < toIdx) toIdx - 1 else toIdx)
        if (target != null && !moved.isPinned && !target.isPinned) {
            moved.groupId = target.groupId
        }
        tabs.add(toIdx.coerceIn(0, tabs.size), moved)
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
        activeSplitUnitId = null
        activeSingleTabId = entry.id
        activePaneIndex = 0
        return session
    }

    fun openNewTab(
        url: String = UrlResolver.DEFAULT_HOME_URL,
        makePrimary: Boolean = true,
        groupId: String? = null,
        parentTabId: String? = null
    ): TabEntry {
        val ws = activeWorkspace
        val entry = TabEntry(
            session = null,
            initialUrl = url,
            workspaceId = ws.id,
            isPrivate = ws.isPrivate
        ).apply {
            this.groupId = groupId
            this.parentTabId = parentTabId
        }
        val session = createAndOpenSession(entry, ws)
        entry.session = session
        entry.isSleeping = false
        when (url) {
            UrlResolver.DEFAULT_HOME_URL -> {
                entry.title = if (ws.isPrivate) "Private Start" else "Start Page"
                entry.url = url
            }
            UrlResolver.SETTINGS_URL -> {
                entry.title = "Settings"
                entry.url = url
            }
            UrlResolver.BOOKMARKS_URL -> {
                entry.title = "Bookmarks"
                entry.url = url
            }
            UrlResolver.HISTORY_URL -> {
                entry.title = "History"
                entry.url = url
            }
            UrlResolver.DOWNLOADS_URL -> {
                entry.title = "Downloads"
                entry.url = url
            }
            else -> session.loadUri(url)
        }
        if (parentTabId != null && settings?.treeStyleTabsEnabled != false) {
            val parentIdx = tabs.indexOfFirst { it.id == parentTabId }
            if (parentIdx >= 0) {
                var insertIdx = parentIdx + 1
                while (insertIdx < tabs.size && tabs[insertIdx].parentTabId == parentTabId) {
                    insertIdx++
                }
                tabs.add(insertIdx, entry)
            } else {
                tabs.add(entry)
            }
        } else {
            tabs.add(entry)
        }

        if (makePrimary || (activeSingleTabId == null && activeSplitUnitId == null)) {
            activeSplitUnitId = null
            activeSingleTabId = entry.id
            activePaneIndex = 0
        }
        return entry
    }

    private fun createAndOpenSession(entry: TabEntry, workspace: WorkspaceProfile): GeckoSession {
        val useDesktopUa = if (isCompactViewport) false else (settings?.desktopUserAgent ?: true)
        entry.isDesktopMode = useDesktopUa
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
            .contextId(
                (profileManager?.activeProfileId ?: "default").let { pid ->
                    if (pid == "default") workspace.contextId else "p_${pid}_${workspace.contextId}"
                }
            )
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
                    // Never let GeckoView's initial about:blank overwrite internal tabyou:// pages
                    if (url == "about:blank" && entry.url.startsWith("tabyou://")) {
                        return
                    }
                    entry.url = url
                    entry.isSecure = url.startsWith("https://")
                    val host = hostOf(url)
                    if (host.isNotBlank()) {
                        val up = settings?.isShieldsUpForHost(host) != false
                        entry.isTrackingProtectionEnabled = up
                        session.settings.useTrackingProtection = up
                    }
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
                if (UserScriptMetadataParser.isUserScriptUrl(request.uri)) {
                    fetchAndPromptUserScript(request.uri)
                    return GeckoResult.fromValue(AllowOrDeny.DENY)
                }
                return null
            }
        }

        session.permissionDelegate = object : GeckoSession.PermissionDelegate {
            override fun onContentPermissionRequest(
                session: GeckoSession,
                perm: GeckoSession.PermissionDelegate.ContentPermission
            ): GeckoResult<Int> {
                val host = hostOf(perm.uri)
                val type = when (perm.permission) {
                    GeckoSession.PermissionDelegate.PERMISSION_GEOLOCATION -> SitePermissionType.LOCATION
                    GeckoSession.PermissionDelegate.PERMISSION_DESKTOP_NOTIFICATION -> SitePermissionType.NOTIFICATIONS
                    else -> null
                }
                val mode = if (type != null && host.isNotBlank()) {
                    settings?.getSitePermission(host, type) ?: SitePermissionMode.ASK
                } else {
                    SitePermissionMode.ASK
                }
                return when (mode) {
                    SitePermissionMode.ALLOW -> GeckoResult.fromValue(GeckoSession.PermissionDelegate.ContentPermission.VALUE_ALLOW)
                    SitePermissionMode.DENY -> GeckoResult.fromValue(GeckoSession.PermissionDelegate.ContentPermission.VALUE_DENY)
                    SitePermissionMode.ASK -> GeckoResult.fromValue(GeckoSession.PermissionDelegate.ContentPermission.VALUE_PROMPT)
                }
            }

            override fun onMediaPermissionRequest(
                session: GeckoSession,
                uri: String,
                video: Array<out GeckoSession.PermissionDelegate.MediaSource>?,
                audio: Array<out GeckoSession.PermissionDelegate.MediaSource>?,
                callback: GeckoSession.PermissionDelegate.MediaCallback
            ) {
                val host = hostOf(uri)
                val camMode = if (video != null && video.isNotEmpty()) {
                    settings?.getSitePermission(host, SitePermissionType.CAMERA) ?: SitePermissionMode.ASK
                } else null
                val micMode = if (audio != null && audio.isNotEmpty()) {
                    settings?.getSitePermission(host, SitePermissionType.MICROPHONE) ?: SitePermissionMode.ASK
                } else null
                if (camMode == SitePermissionMode.DENY && micMode == SitePermissionMode.DENY) {
                    callback.reject()
                    return
                }
                val selectedVideo = if (camMode == SitePermissionMode.DENY) null else video?.firstOrNull()
                val selectedAudio = if (micMode == SitePermissionMode.DENY) null else audio?.firstOrNull()
                if (camMode == SitePermissionMode.ALLOW || micMode == SitePermissionMode.ALLOW) {
                    callback.grant(selectedVideo, selectedAudio)
                } else if (camMode == SitePermissionMode.DENY || micMode == SitePermissionMode.DENY) {
                    if (selectedVideo == null && selectedAudio == null) callback.reject()
                    else callback.grant(selectedVideo, selectedAudio)
                } else {
                    callback.reject()
                }
            }
        }

        session.progressDelegate = object : GeckoSession.ProgressDelegate {
            override fun onPageStart(session: GeckoSession, url: String) {
                if (entry.url.startsWith("tabyou://") && url == "about:blank") return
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
                if (entry.url.startsWith("tabyou://")) return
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
                pendingContextMenu = ContextMenuData(
                    linkUri = element.linkUri?.takeIf { it.isNotBlank() },
                    srcUri = element.srcUri?.takeIf { it.isNotBlank() },
                    title = element.title?.takeIf { it.isNotBlank() }
                        ?: element.altText?.takeIf { it.isNotBlank() }
                        ?: element.linkUri?.takeIf { it.isNotBlank() }
                        ?: element.srcUri?.takeIf { it.isNotBlank() }
                        ?: entry.title
                )
            }
        }

        session.promptDelegate = object : GeckoSession.PromptDelegate {
            override fun onLoginSelect(
                session: GeckoSession,
                prompt: GeckoSession.PromptDelegate.AutocompleteRequest<Autocomplete.LoginSelectOption>
            ): GeckoResult<GeckoSession.PromptDelegate.PromptResponse> {
                val opts = prompt.options.filter { opt ->
                    opt.value.origin.isNotBlank() && opt.value.password.isNotBlank()
                }
                if (opts.isEmpty()) return GeckoResult.fromValue(prompt.dismiss())
                val res = GeckoResult<GeckoSession.PromptDelegate.PromptResponse>()
                pendingLoginSelectPrompt = PendingLoginSelectPrompt(opts, prompt, res)
                return res
            }

            override fun onLoginSave(
                session: GeckoSession,
                prompt: GeckoSession.PromptDelegate.AutocompleteRequest<Autocomplete.LoginSaveOption>
            ): GeckoResult<GeckoSession.PromptDelegate.PromptResponse> {
                val opts = prompt.options.toList()
                val first = opts.firstOrNull()?.value ?: return GeckoResult.fromValue(prompt.dismiss())
                val action = passwordVault?.classifyLoginSave(first.origin, first.username, first.password)
                    ?: LoginSaveAction.SAVE_NEW
                if (action == LoginSaveAction.ALREADY_SAVED) {
                    return GeckoResult.fromValue(prompt.dismiss())
                }
                val res = GeckoResult<GeckoSession.PromptDelegate.PromptResponse>()
                pendingLoginSavePrompt = PendingLoginSavePrompt(
                    options = opts,
                    prompt = prompt,
                    result = res,
                    isUpdate = (action == LoginSaveAction.UPDATE_EXISTING)
                )
                return res
            }
        }

        session.contentBlockingDelegate = object : ContentBlocking.Delegate {
            override fun onContentBlocked(session: GeckoSession, event: ContentBlocking.BlockEvent) {
                entry.blockedTrackersCount++
                settings?.recordTrackerBlocked()
                val u = event.uri
                if (u.isNotBlank() && entry.blockedUrls.size < 100 && u !in entry.blockedUrls) {
                    entry.blockedUrls.add(0, u)
                }
            }
        }

        session.mediaSessionDelegate = object : MediaSession.Delegate {
            override fun onActivated(session: GeckoSession, mediaSession: MediaSession) {
                entry.isAudioPlaying = true
            }

            override fun onDeactivated(session: GeckoSession, mediaSession: MediaSession) {
                entry.isAudioPlaying = false
            }

            override fun onPlay(session: GeckoSession, mediaSession: MediaSession) {
                entry.isAudioPlaying = true
            }

            override fun onPause(session: GeckoSession, mediaSession: MediaSession) {
                entry.isAudioPlaying = false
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
        val zoom = getSiteZoom(entry.url)
        if (zoom != 100) {
            extensionManager?.injectUserCodeForTab(
                entry.id,
                "",
                "document.documentElement.style.zoom = '$zoom%';"
            )
        }
        if (entry.isMuted) {
            extensionManager?.injectUserCodeForTab(
                entry.id,
                "",
                "document.querySelectorAll('video,audio').forEach(function(m){m.muted=true;});"
            )
        }
        val host = hostOf(entry.url)
        if (settings?.isCookieBannerAutoDismissForHost(host) == true &&
            (entry.url.startsWith("http://") || entry.url.startsWith("https://"))
        ) {
            extensionManager?.injectUserCodeForTab(
                entry.id,
                "",
                COOKIE_BANNER_DISMISS_JS
            )
        }
    }

    private val COOKIE_BANNER_DISMISS_JS = """
        (function(){
          try {
            var selectors = [
              '#onetrust-reject-all-handler',
              '#CybotCookiebotDialogBodyButtonDecline',
              '#didomi-notice-disagree-button',
              'button[data-testid*="reject" i]',
              'button[aria-label*="reject all" i]',
              'button[aria-label*="decline all" i]',
              'button.fc-cta-do-not-consent'
            ];
            for (var i = 0; i < selectors.length; i++) {
              var el = document.querySelector(selectors[i]);
              if (el && el.offsetParent !== null) { el.click(); return; }
            }
          } catch (_) {}
        })();
    """.trimIndent()

    private fun hostOf(url: String): String {
        return runCatching { Uri.parse(url).host?.lowercase() }.getOrNull().orEmpty()
    }

    fun getSiteZoom(url: String): Int {
        val host = hostOf(url)
        if (host.isBlank()) return 100
        return siteZoomLevels[host] ?: 100
    }

    fun adjustSiteZoom(tab: TabEntry, delta: Int) {
        val host = hostOf(tab.url)
        if (host.isBlank()) return
        val next = (getSiteZoom(tab.url) + delta).coerceIn(50, 200)
        siteZoomLevels[host] = next
        extensionManager?.injectUserCodeForTab(
            tab.id,
            "",
            "document.documentElement.style.zoom = '$next%';"
        )
    }

    fun resetSiteZoom(tab: TabEntry) {
        val host = hostOf(tab.url)
        if (host.isBlank()) return
        siteZoomLevels.remove(host)
        extensionManager?.injectUserCodeForTab(
            tab.id,
            "",
            "document.documentElement.style.zoom = '100%';"
        )
    }

    fun toggleDesktopMode(tabId: String) {
        val tab = tabs.firstOrNull { it.id == tabId } ?: return
        tab.isDesktopMode = !tab.isDesktopMode
        tab.session?.settings?.userAgentMode = if (tab.isDesktopMode) {
            GeckoSessionSettings.USER_AGENT_MODE_DESKTOP
        } else {
            GeckoSessionSettings.USER_AGENT_MODE_MOBILE
        }
        tab.session?.settings?.viewportMode = if (tab.isDesktopMode) {
            GeckoSessionSettings.VIEWPORT_MODE_DESKTOP
        } else {
            GeckoSessionSettings.VIEWPORT_MODE_MOBILE
        }
        tab.session?.reload()
    }

    fun toggleSiteTrackingProtection(tabId: String) {
        val tab = tabs.firstOrNull { it.id == tabId } ?: return
        tab.isTrackingProtectionEnabled = !tab.isTrackingProtectionEnabled
        val host = hostOf(tab.url)
        if (host.isNotBlank()) {
            settings?.setShieldsUpForHost(host, tab.isTrackingProtectionEnabled)
        }
        tab.session?.settings?.useTrackingProtection = tab.isTrackingProtectionEnabled
        tab.session?.reload()
    }

    fun toggleSiteCookieBanner(tabId: String) {
        val tab = tabs.firstOrNull { it.id == tabId } ?: return
        val host = hostOf(tab.url)
        if (host.isBlank()) return
        val current = settings?.isCookieBannerAutoDismissForHost(host) == true
        settings?.setCookieBannerAutoDismissForHost(host, !current)
        tab.session?.reload()
    }

    fun toggleSiteJavascript(tabId: String) {
        val tab = tabs.firstOrNull { it.id == tabId } ?: return
        tab.isJavascriptEnabled = !tab.isJavascriptEnabled
        tab.session?.settings?.allowJavascript = tab.isJavascriptEnabled
        tab.session?.reload()
    }

    fun clearCurrentSiteData(tab: TabEntry, onComplete: () -> Unit = {}) {
        val host = hostOf(tab.url)
        if (host.isBlank()) {
            onComplete()
            return
        }
        settings?.clearDataForHost(runtime, host) {
            tab.session?.reload()
            onComplete()
        }
    }

    fun toggleMuteTab(tabId: String) {
        val tab = tabs.firstOrNull { it.id == tabId } ?: return
        tab.isMuted = !tab.isMuted
        val mutedVal = if (tab.isMuted) "true" else "false"
        extensionManager?.injectUserCodeForTab(
            tab.id,
            "",
            "document.querySelectorAll('video,audio').forEach(function(m){m.muted=$mutedVal;});"
        )
    }

    fun duplicateTab(tabId: String) {
        val tab = tabs.firstOrNull { it.id == tabId } ?: return
        openNewTab(url = tab.url, makePrimary = true, groupId = tab.groupId)
    }

    fun closeOtherTabs(tabId: String) {
        val toClose = tabs.filter { it.id != tabId && !it.isPinned }.map { it.id }
        toClose.forEach { closeTab(it) }
    }

    fun reopenLastClosedTab() {
        val url = closedTabUrls.removeLastOrNull() ?: return
        storage?.saveClosedTabUrls(closedTabUrls.toList())
        openNewTab(url = url, makePrimary = true)
    }

    fun switchAdjacentTab(delta: Int) {
        val curId = focusedTab?.id ?: return
        val nextIdx = adjacentTabIndex(tabs.indexOfFirst { it.id == curId }, tabs.size, delta) ?: return
        selectTab(tabs[nextIdx].id)
    }

    fun navigateTab(tab: TabEntry, rawUrl: String) {
        tab.lastActiveAt = System.currentTimeMillis()
        if (settings?.autoCollapseSidebar == true) {
            isSidebarVisible = false
        }
        val template = settings?.activeSearchTemplate ?: UrlResolver.DEFAULT_SEARCH_TEMPLATE
        val resolvedRaw = UrlResolver.resolveInputToUrl(rawUrl, template, settings?.getCustomBangsMap().orEmpty())
        val resolved = if (settings?.stripTrackingParams != false) {
            UrlResolver.stripTrackingParameters(resolvedRaw).also {
                if (it != resolvedRaw) settings?.recordTrackingParamStripped()
            }
        } else {
            resolvedRaw
        }
        val routedWorkspaceName = WorkspaceRouter.matchWorkspaceName(
            hostOf(resolved),
            settings?.workspaceRoutingRules.orEmpty()
        )
        if (!routedWorkspaceName.isNullOrBlank()) {
            val targetWs = workspaces.firstOrNull { it.name.equals(routedWorkspaceName, ignoreCase = true) }
            if (targetWs != null && targetWs.id != tab.workspaceId) {
                tab.workspaceId = targetWs.id
                if (focusedTab?.id == tab.id) {
                    activeWorkspaceId = targetWs.id
                }
            }
        }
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

    fun switchProfile(profileId: String) {
        val pm = profileManager ?: return
        if (pm.activeProfileId == profileId) return
        persistSessionUrls()
        pm.setActiveProfile(profileId)
        onRequestProfileSwitch?.invoke(profileId)
    }

    fun openSettingsTab() {
        openInternalPageTab(UrlResolver.SETTINGS_URL)
    }

    fun openBookmarksTab() {
        openInternalPageTab(UrlResolver.BOOKMARKS_URL)
    }

    fun openHistoryTab() {
        openInternalPageTab(UrlResolver.HISTORY_URL)
    }

    fun openDownloadsTab() {
        openInternalPageTab(UrlResolver.DOWNLOADS_URL)
    }

    private fun openInternalPageTab(url: String) {
        if (settings?.autoCollapseSidebar == true) {
            isSidebarVisible = false
        }
        val existing = tabs.firstOrNull { it.url == url }
        if (existing != null) {
            selectTab(existing.id)
        } else {
            openNewTab(url, makePrimary = true)
        }
    }

    fun openInSplitView(url: String) {
        val current = focusedTab
        val created = openNewTab(url, makePrimary = false)
        val unit = activeSplitUnit
        if (unit != null && unit.tabIds.size < 4) {
            unit.tabIds.add(created.id)
            activePaneIndex = unit.tabIds.lastIndex
        } else if (current != null && findSplitUnitForTab(current.id) == null) {
            val newUnit = SplitUnit(initialTabIds = listOf(current.id, created.id))
            splitUnits.add(newUnit)
            activeSplitUnitId = newUnit.id
            activeSingleTabId = null
            activePaneIndex = 1
        } else {
            setSplitPaneCount(2)
            activeSplitUnit?.let { u ->
                if (u.tabIds.size >= 2) {
                    u.tabIds[1] = created.id
                    activePaneIndex = 1
                }
            }
        }
    }

    fun addTabToActiveSplit(tabId: String) {
        val tab = tabs.firstOrNull { it.id == tabId } ?: return
        if (tab.isSleeping || tab.session == null) wakeTab(tab)
        // Remove from any previous split unit first
        detachTabFromSplit(tabId, activateRemoved = false)

        val unit = activeSplitUnit
        if (unit != null) {
            if (unit.tabIds.size < 4 && tabId !in unit.tabIds) {
                unit.tabIds.add(tabId)
                activePaneIndex = unit.tabIds.lastIndex
            }
        } else {
            val currentId = activeSingleTabId
            if (currentId != null && currentId != tabId) {
                val newUnit = SplitUnit(initialTabIds = listOf(currentId, tabId))
                splitUnits.add(newUnit)
                activeSplitUnitId = newUnit.id
                activeSingleTabId = null
                activePaneIndex = 1
            }
        }
    }

    fun detachTabFromSplit(tabId: String, activateRemoved: Boolean = true) {
        val unit = findSplitUnitForTab(tabId) ?: return
        unit.tabIds.remove(tabId)
        if (unit.tabIds.size < 2) {
            val remainingId = unit.tabIds.firstOrNull()
            splitUnits.remove(unit)
            if (activeSplitUnitId == unit.id) {
                activeSplitUnitId = null
                activeSingleTabId = if (activateRemoved) tabId else remainingId
                activePaneIndex = 0
            }
        } else if (activateRemoved) {
            activeSplitUnitId = null
            activeSingleTabId = tabId
            activePaneIndex = 0
        } else if (activeSplitUnitId == unit.id) {
            activePaneIndex = activePaneIndex.coerceIn(0, unit.tabIds.lastIndex)
        }
    }

    fun selectSplitUnit(unitId: String, paneIndex: Int = 0) {
        val unit = splitUnits.firstOrNull { it.id == unitId } ?: return
        unit.tabIds.forEach { tid ->
            tabs.firstOrNull { it.id == tid }?.let { t ->
                if (t.isSleeping || t.session == null) wakeTab(t)
            }
        }
        activeSplitUnitId = unit.id
        activeSingleTabId = null
        activePaneIndex = paneIndex.coerceIn(0, (unit.tabIds.size - 1).coerceAtLeast(0))
    }

    fun swapPanes(indexA: Int, indexB: Int) {
        val unit = activeSplitUnit ?: return
        if (indexA !in unit.tabIds.indices || indexB !in unit.tabIds.indices || indexA == indexB) return
        val tmp = unit.tabIds[indexA]
        unit.tabIds[indexA] = unit.tabIds[indexB]
        unit.tabIds[indexB] = tmp
        activePaneIndex = indexB
    }

    fun removePane(paneIndex: Int) {
        val unit = activeSplitUnit ?: return
        val tabId = unit.tabIds.getOrNull(paneIndex) ?: return
        detachTabFromSplit(tabId, activateRemoved = false)
    }

    fun setSplitPaneCount(count: Int) {
        val clamped = count.coerceIn(1, 4)
        if (clamped == 1) {
            val keepId = focusedTab?.id
            activeSplitUnitId = null
            activeSingleTabId = keepId
            activePaneIndex = 0
            return
        }

        val unit = activeSplitUnit ?: run {
            val baseId = activeSingleTabId ?: tabs.firstOrNull()?.id ?: openNewTab(UrlResolver.DEFAULT_HOME_URL, makePrimary = false).id
            val createdUnit = SplitUnit(initialTabIds = listOf(baseId))
            splitUnits.add(createdUnit)
            activeSplitUnitId = createdUnit.id
            activeSingleTabId = null
            createdUnit
        }

        while (unit.tabIds.size < clamped) {
            val unused = tabs.firstOrNull { t -> findSplitUnitForTab(t.id) == null }
            val nextId = unused?.id ?: openNewTab(UrlResolver.DEFAULT_HOME_URL, makePrimary = false).id
            unit.tabIds.add(nextId)
        }
        while (unit.tabIds.size > clamped) {
            unit.tabIds.removeAt(unit.tabIds.lastIndex)
        }
        unit.tabIds.forEach { tid ->
            tabs.firstOrNull { it.id == tid }?.let { if (it.isSleeping) wakeTab(it) }
        }
        activePaneIndex = activePaneIndex.coerceIn(0, clamped - 1)
    }

    fun selectTab(tabId: String, collapseSidebar: Boolean = true) {
        val target = tabs.firstOrNull { it.id == tabId } ?: return
        target.lastActiveAt = System.currentTimeMillis()
        if (collapseSidebar && settings?.autoCollapseSidebar == true) {
            isSidebarVisible = false
        }
        if (target.isSleeping || target.session == null) {
            wakeTab(target)
        }
        activeWorkspaceId = target.workspaceId

        val ownerUnit = findSplitUnitForTab(tabId)
        if (ownerUnit != null) {
            val idx = ownerUnit.tabIds.indexOf(tabId).coerceAtLeast(0)
            selectSplitUnit(ownerUnit.id, idx)
        } else {
            activeSplitUnitId = null
            activeSingleTabId = tabId
            activePaneIndex = 0
        }
    }

    fun sleepTab(tabId: String) {
        val target = tabs.firstOrNull { it.id == tabId } ?: return
        if (tabId == activeSingleTabId) return
        val unit = activeSplitUnit
        if (unit != null && tabId in unit.tabIds) return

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

    fun renameGroup(groupId: String, newName: String) {
        val trimmed = newName.trim()
        if (trimmed.isEmpty()) return
        groups.firstOrNull { it.id == groupId }?.let {
            it.name = trimmed
        }
    }

    fun ungroupTabs(groupId: String) {
        tabs.filter { it.groupId == groupId }.forEach { it.groupId = null }
        groups.removeAll { it.id == groupId }
    }

    fun deleteGroup(groupId: String) {
        val groupTabs = tabs.filter { it.groupId == groupId }.toList()
        groupTabs.forEach { closeTab(it.id) }
        groups.removeAll { it.id == groupId }
    }

    fun moveTabToGroup(tabId: String, groupId: String?) {
        val tab = tabs.firstOrNull { it.id == tabId } ?: return
        if (tab.isPinned && groupId != null) {
            tab.isPinned = false
        }
        tab.groupId = groupId
    }

    fun moveTabToWorkspace(tabId: String, workspaceId: String) {
        val tab = tabs.firstOrNull { it.id == tabId } ?: return
        val target = workspaces.firstOrNull { it.id == workspaceId } ?: return
        tab.workspaceId = target.id
        if (focusedTab?.id == tabId) {
            activeWorkspaceId = target.id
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

    fun removeHistoryEntry(id: String) {
        if (history.removeAll { it.id == id }) {
            storage?.saveHistory(history)
        }
    }

    fun clearHistorySince(cutoffMillis: Long) {
        if (history.removeAll { it.visitedAt >= cutoffMillis }) {
            storage?.saveHistory(history)
        }
    }

    fun exportBookmarksHtml(): String {
        val sb = StringBuilder()
        sb.appendLine("<!DOCTYPE NETSCAPE-Bookmark-file-1>")
        sb.appendLine("<META HTTP-EQUIV=\"Content-Type\" CONTENT=\"text/html; charset=UTF-8\">")
        sb.appendLine("<TITLE>TabYou Bookmarks</TITLE>")
        sb.appendLine("<H1>Bookmarks</H1>")
        sb.appendLine("<DL><p>")
        bookmarks.forEach { bm ->
            val safeTitle = bm.title.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
            val safeUrl = bm.url.replace("\"", "&quot;")
            sb.appendLine("    <DT><A HREF=\"$safeUrl\">$safeTitle</A>")
        }
        sb.appendLine("</DL><p>")
        return sb.toString()
    }

    private fun fetchAndPromptUserScript(url: String) {
        Thread {
            val body = runCatching {
                val conn = java.net.URL(url).openConnection() as java.net.HttpURLConnection
                conn.connectTimeout = 10_000
                conn.readTimeout = 10_000
                conn.setRequestProperty("User-Agent", "TabYou-Browser/0.2")
                conn.inputStream.bufferedReader().use { it.readText() }
            }.getOrNull()
            if (!body.isNullOrBlank()) {
                val parsed = UserScriptMetadataParser.parse(url, body)
                android.os.Handler(android.os.Looper.getMainLooper()).post {
                    pendingUserScriptInstall = parsed
                }
            }
        }.start()
    }

    fun saveCurrentTabToReadingList() {
        val tab = focusedTab ?: return
        if (!tab.url.startsWith("http")) return
        val title = tab.title.ifBlank { tab.url }
        val url = tab.url
        Thread {
            val html = runCatching {
                val conn = java.net.URL(url).openConnection() as java.net.HttpURLConnection
                conn.connectTimeout = 10_000
                conn.readTimeout = 10_000
                conn.setRequestProperty("User-Agent", "TabYou-Browser/0.3")
                conn.inputStream.bufferedReader().use { it.readText() }
            }.getOrNull() ?: return@Thread
            val fileName = "offline_${System.currentTimeMillis()}.html"
            storage?.writeOfflineHtml(fileName, html)
            val item = ReadingListItem(title = title, url = url, htmlFileName = fileName)
            android.os.Handler(android.os.Looper.getMainLooper()).post {
                readingList.add(0, item)
                storage?.saveReadingList(readingList)
                activeSidebarPanel = SidebarPanel.BOOKMARKS
                isSidebarVisible = true
            }
        }.start()
    }

    fun openReadingListItem(item: ReadingListItem) {
        val html = storage?.readOfflineHtml(item.htmlFileName)
        if (!html.isNullOrBlank()) {
            val b64 = android.util.Base64.encodeToString(html.toByteArray(Charsets.UTF_8), android.util.Base64.NO_WRAP)
            openNewTab("data:text/html;charset=utf-8;base64,$b64", makePrimary = true).apply {
                title = "${item.title} (Offline)"
            }
        } else if (item.url.isNotBlank()) {
            openNewTab(item.url, makePrimary = true)
        }
    }

    fun removeReadingListItem(item: ReadingListItem) {
        readingList.removeAll { it.id == item.id }
        storage?.deleteOfflineHtml(item.htmlFileName)
        storage?.saveReadingList(readingList)
    }

    fun translateCurrentTab(targetLang: String = "en") {
        val tab = focusedTab ?: return
        if (!tab.url.startsWith("http")) return
        val encoded = android.net.Uri.encode(tab.url)
        val translateUrl = "https://translate.google.com/translate?sl=auto&tl=$targetLang&u=$encoded"
        openNewTab(translateUrl, makePrimary = true, parentTabId = tab.id)
    }

    fun scrollSplitCompare(deltaY: Int) {
        val unit = activeSplitUnit ?: return
        unit.tabIds.forEach { tid ->
            val t = tabs.firstOrNull { it.id == tid }
            t?.session?.loadUri("javascript:window.scrollBy({top:$deltaY,behavior:'smooth'});")
        }
    }

    fun startElementHiderCurrentTab() {
        val tab = focusedTab ?: return
        val js = """
            javascript:(function(){
              if(window.__tabyouHider){return;}
              window.__tabyouHider=true;
              var banner=document.createElement('div');
              banner.id='tabyou-hider-banner';
              banner.textContent='TabYou Element Hider: Tap any element to hide it (tap here to cancel)';
              banner.style.cssText='position:fixed;top:12px;left:50%;transform:translateX(-50%);z-index:2147483647;background:#4c8dff;color:#fff;padding:8px 14px;border-radius:10px;font-family:system-ui,sans-serif;font-size:12px;font-weight:600;box-shadow:0 8px 24px rgba(0,0,0,0.4);cursor:pointer;';
              function cleanup(){
                window.__tabyouHider=false;
                banner.remove();
                document.removeEventListener('click',onTap,true);
              }
              banner.onclick=function(e){e.stopPropagation();cleanup();};
              function onTap(e){
                if(e.target===banner)return;
                e.preventDefault();
                e.stopPropagation();
                e.target.style.setProperty('display','none','important');
                cleanup();
              }
              document.body.appendChild(banner);
              document.addEventListener('click',onTap,true);
            })();
        """.trimIndent().replace("\n", " ")
        tab.session?.loadUri(js)
    }

    fun openSiteStorageInspectorCurrentTab() {
        val tab = focusedTab ?: return
        val js = """
            javascript:(function(){
              var existing=document.getElementById('tabyou-storage-inspector');
              if(existing){existing.remove();return;}
              var box=document.createElement('div');
              box.id='tabyou-storage-inspector';
              box.style.cssText='position:fixed;top:24px;right:24px;width:440px;max-width:92vw;max-height:78vh;z-index:2147483647;background:#12151e;color:#f1f5f9;border:1px solid #2b3142;border-radius:14px;padding:14px;font-family:system-ui,sans-serif;font-size:12px;display:flex;flex-direction:column;box-shadow:0 16px 40px rgba(0,0,0,0.55);';
              var hdr=document.createElement('div');
              hdr.style.cssText='display:flex;justify-content:space-between;align-items:center;margin-bottom:10px;';
              hdr.innerHTML='<b style="font-size:14px;">Site Storage &amp; Cookies</b>';
              var closeBtn=document.createElement('button');
              closeBtn.textContent='Close';
              closeBtn.style.cssText='background:#252b3d;color:#fff;border:0;border-radius:6px;padding:4px 10px;cursor:pointer;';
              closeBtn.onclick=function(){box.remove();};
              hdr.appendChild(closeBtn);
              box.appendChild(hdr);
              var body=document.createElement('div');
              body.style.cssText='overflow:auto;flex:1;display:flex;flex-direction:column;gap:8px;';
              box.appendChild(body);
              function render(){
                body.innerHTML='';
                function addSec(title,entries,onDel,onAdd){
                  var s=document.createElement('div');
                  s.style.cssText='background:#181c28;border-radius:10px;padding:8px;';
                  var sh=document.createElement('div');
                  sh.style.cssText='display:flex;justify-content:space-between;align-items:center;margin-bottom:6px;color:#94a3b8;font-weight:600;';
                  sh.textContent=title+' ('+entries.length+')';
                  var ab=document.createElement('button');
                  ab.textContent='+ Add';
                  ab.style.cssText='background:#4c8dff;color:#fff;border:0;border-radius:5px;padding:2px 8px;font-size:11px;cursor:pointer;';
                  ab.onclick=onAdd;
                  sh.appendChild(ab);
                  s.appendChild(sh);
                  entries.forEach(function(kv){
                    var r=document.createElement('div');
                    r.style.cssText='display:flex;gap:6px;align-items:center;padding:3px 0;border-top:1px solid #242938;';
                    var t=document.createElement('span');
                    t.style.cssText='flex:1;overflow:hidden;text-overflow:ellipsis;white-space:nowrap;font-family:monospace;';
                    t.textContent=kv[0]+' = '+kv[1];
                    var db=document.createElement('button');
                    db.textContent='Del';
                    db.style.cssText='background:#3b1d24;color:#f87171;border:0;border-radius:4px;padding:2px 6px;font-size:10px;cursor:pointer;';
                    db.onclick=function(){onDel(kv[0]);render();};
                    r.appendChild(t);r.appendChild(db);s.appendChild(r);
                  });
                  body.appendChild(s);
                }
                var ck=document.cookie?document.cookie.split('; ').map(function(c){var i=c.indexOf('=');return i>0?[c.slice(0,i),c.slice(i+1)]:[c,''];}):[];
                addSec('Cookies',ck,function(k){document.cookie=k+'=;expires=Thu, 01 Jan 1970 00:00:00 GMT;path=/';},function(){var k=prompt('Cookie name');if(k){var v=prompt('Cookie value')||'';document.cookie=k+'='+v+';path=/';render();}});
                var ls=Object.keys(localStorage).map(function(k){return[k,localStorage.getItem(k)];});
                addSec('localStorage',ls,function(k){localStorage.removeItem(k);},function(){var k=prompt('Key');if(k){localStorage.setItem(k,prompt('Value')||'');render();}});
                var ss=Object.keys(sessionStorage).map(function(k){return[k,sessionStorage.getItem(k)];});
                addSec('sessionStorage',ss,function(k){sessionStorage.removeItem(k);},function(){var k=prompt('Key');if(k){sessionStorage.setItem(k,prompt('Value')||'');render();}});
              }
              render();
              document.body.appendChild(box);
            })();
        """.trimIndent().replace("\n", " ")
        tab.session?.loadUri(js)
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
        val sent = extensionManager?.toggleConsoleForTab(tab.id) == true
        if (!sent) {
            val js = """
                javascript:(function(){
                  var p=document.getElementById('tabyou-fallback-console');
                  if(p){p.remove();return;}
                  if(window.eruda){window.eruda.init();window.eruda.show();return;}
                  var d=document.createElement('div');
                  d.id='tabyou-fallback-console';
                  d.style.cssText='position:fixed;left:12px;right:12px;bottom:12px;height:220px;z-index:2147483647;background:#12151e;color:#f1f5f9;border:1px solid #2b3142;border-radius:12px;padding:10px;font-family:monospace;font-size:12px;display:flex;flex-direction:column;';
                  var h=document.createElement('div');
                  h.style.cssText='display:flex;justify-content:space-between;margin-bottom:6px;';
                  h.innerHTML='<b>TabYou Console</b>';
                  var cb=document.createElement('button');
                  cb.textContent='Close';
                  cb.style.cssText='background:#252b3d;color:#fff;border:0;border-radius:6px;padding:4px 8px;';
                  cb.onclick=function(){d.remove();};
                  h.appendChild(cb);
                  var out=document.createElement('pre');
                  out.style.cssText='flex:1;overflow:auto;margin:0;white-space:pre-wrap;';
                  var row=document.createElement('div');
                  row.style.cssText='display:flex;gap:6px;margin-top:6px;';
                  var inp=document.createElement('input');
                  inp.placeholder='JS...';
                  inp.style.cssText='flex:1;background:#0d0f15;color:#fff;border:1px solid #2b3142;padding:6px;';
                  var rb=document.createElement('button');
                  rb.textContent='Run';
                  rb.style.cssText='background:#4c8dff;color:#fff;border:0;border-radius:6px;padding:6px 12px;';
                  rb.onclick=function(){
                    if(!inp.value)return;
                    out.textContent+='> '+inp.value+'\n';
                    try{out.textContent+=String(eval(inp.value))+'\n';}catch(e){out.textContent+='Err: '+e.message+'\n';}
                    inp.value='';
                  };
                  row.appendChild(inp);row.appendChild(rb);
                  d.appendChild(h);d.appendChild(out);d.appendChild(row);
                  document.body.appendChild(d);
                })();
            """.trimIndent().replace("\n", " ")
            tab.session?.loadUri(js)
        }
    }

    var isReaderBarOpen by mutableStateOf(false)
    var readAloudRate by mutableFloatStateOf(1.0f)

    fun toggleReaderCurrentTab() {
        val tab = focusedTab ?: return
        extensionManager?.toggleReaderForTab(tab.id)
        isReaderBarOpen = true
        applyCurrentReaderPreferences()
    }

    fun applyCurrentReaderPreferences() {
        val s = settings ?: return
        applyReaderStyle(
            theme = s.readerTheme,
            fontSizePx = s.readerFontSizePx,
            fontFamily = s.readerFontFamily,
            lineHeight = s.readerLineHeight,
            maxWidthCh = s.readerMaxWidthCh
        )
    }

    fun applyReaderStyle(
        theme: String,
        fontSizePx: Int,
        fontFamily: String = settings?.readerFontFamily ?: "sans-serif",
        lineHeight: Float = settings?.readerLineHeight ?: 1.65f,
        maxWidthCh: Int = settings?.readerMaxWidthCh ?: 68
    ) {
        val tab = focusedTab ?: return
        settings?.let {
            it.readerTheme = theme
            it.readerFontFamily = fontFamily
            it.readerFontSizePx = fontSizePx.coerceIn(13, 30)
            it.readerLineHeight = lineHeight.coerceIn(1.2f, 2.4f)
            it.readerMaxWidthCh = maxWidthCh.coerceIn(45, 95)
            it.saveReaderPreferences()
        }
        val (bg, fg) = when (theme) {
            "oled" -> "#000000" to "#E5E7EB"
            "sepia" -> "#F4ECD8" to "#433422"
            "light" -> "#FFFFFF" to "#111827"
            else -> "#12151E" to "#E2E8F0"
        }
        val safeFont = when (fontFamily.lowercase()) {
            "serif" -> "Georgia, serif"
            "mono", "monospace" -> "monospace"
            else -> "system-ui, -apple-system, sans-serif"
        }
        val size = fontSizePx.coerceIn(13, 30)
        val lh = lineHeight.coerceIn(1.2f, 2.4f)
        val width = maxWidthCh.coerceIn(45, 95)
        val css = """
            body {
                background: $bg !important;
                color: $fg !important;
                font-family: $safeFont !important;
                font-size: ${size}px !important;
                line-height: $lh !important;
                max-width: ${width}ch !important;
                margin: 24px auto !important;
                padding: 0 20px !important;
            }
            a { color: #4C8DFF !important; }
        """.trimIndent()
        val js = ReaderTools.buildReaderStyleJs(fontFamily, size, lh, width)
        extensionManager?.injectUserCodeForTab(tab.id, css, js)
    }

    val screenshotCapturers = mutableMapOf<String, ((android.graphics.Bitmap?) -> Unit) -> Unit>()

    fun captureCurrentTabScreenshot() {
        val tab = focusedTab ?: return
        val session = tab.session ?: return
        val capturer = screenshotCapturers[tab.id] ?: return
        val safeTitle = tab.title.replace(Regex("[^a-zA-Z0-9._-]+"), "_").trim('_').ifBlank { "tabyou" }
        val fileName = "${safeTitle.take(40)}_full_${System.currentTimeMillis() % 100000}.png"
        val handler = android.os.Handler(android.os.Looper.getMainLooper())
        val chunks = mutableListOf<android.graphics.Bitmap>()
        val maxPages = 12
        val hideStickyJs = "(function(){try{document.querySelectorAll('*').forEach(function(el){var p=getComputedStyle(el).position;if(p==='fixed'||p==='sticky'){el.setAttribute('data-ty-vis',el.style.visibility||'');el.setAttribute('data-ty-sticky','1');el.style.visibility='hidden';}});}catch(_){}})();"
        val restoreStickyJs = "(function(){try{document.querySelectorAll('[data-ty-sticky]').forEach(function(el){el.style.visibility=el.getAttribute('data-ty-vis')||'';el.removeAttribute('data-ty-vis');el.removeAttribute('data-ty-sticky');});}catch(_){}})();"

        fun finishAndSave() {
            session.loadUri("javascript:$restoreStickyJs")
            session.loadUri("javascript:window.scrollTo(0,0);")
            if (chunks.isEmpty()) return
            Thread {
                val width = chunks.maxOf { it.width }
                val totalHeight = chunks.sumOf { it.height }
                val stitched = android.graphics.Bitmap.createBitmap(
                    width,
                    totalHeight,
                    android.graphics.Bitmap.Config.ARGB_8888
                )
                val canvas = android.graphics.Canvas(stitched)
                var y = 0f
                for (bmp in chunks) {
                    canvas.drawBitmap(bmp, 0f, y, null)
                    y += bmp.height
                }
                val baos = java.io.ByteArrayOutputStream()
                stitched.compress(android.graphics.Bitmap.CompressFormat.PNG, 95, baos)
                stitched.recycle()
                chunks.forEach { it.recycle() }
                val bais = java.io.ByteArrayInputStream(baos.toByteArray())
                handler.post {
                    downloadManager?.saveInputStream(fileName, "image/png", tab.url, bais)
                    activeSidebarPanel = SidebarPanel.DOWNLOADS
                    isSidebarVisible = true
                }
            }.start()
        }

        fun captureStep(step: Int) {
            capturer { bitmap ->
                if (bitmap == null) {
                    finishAndSave()
                    return@capturer
                }
                val prev = chunks.lastOrNull()
                if (prev != null && bitmap.sameAs(prev)) {
                    bitmap.recycle()
                    finishAndSave()
                    return@capturer
                }
                chunks.add(bitmap)
                if (step + 1 >= maxPages) {
                    finishAndSave()
                    return@capturer
                }
                if (step == 0) {
                    session.loadUri("javascript:$hideStickyJs")
                }
                session.loadUri("javascript:window.scrollBy(0,window.innerHeight);")
                handler.postDelayed({ captureStep(step + 1) }, 260L)
            }
        }

        session.loadUri("javascript:window.scrollTo(0,0);")
        handler.postDelayed({ captureStep(0) }, 260L)
    }

    fun saveCurrentPageAsPdf() {
        val tab = focusedTab ?: return
        val session = tab.session ?: return
        val safeTitle = tab.title.replace(Regex("[^a-zA-Z0-9._-]+"), "_").trim('_').ifBlank { "page" }
        val fileName = "${safeTitle.take(48)}.pdf"
        session.saveAsPdf().accept({ stream ->
            if (stream != null) {
                downloadManager?.saveInputStream(fileName, "application/pdf", tab.url, stream)
                activeSidebarPanel = SidebarPanel.DOWNLOADS
                isSidebarVisible = true
            }
        }, {})
    }

    fun getOmniboxSuggestions(query: String): List<OmniboxSuggestion> {
        val q = query.trim().lowercase()
        if (q.isBlank()) return emptyList()
        val results = mutableListOf<OmniboxSuggestion>()
        val seenUrls = mutableSetOf<String>()

        OmniboxCalculator.tryEvaluate(query)?.let { calcResult ->
            results.add(
                OmniboxSuggestion(
                    title = calcResult,
                    subtitle = "Instant Answer · $query",
                    url = query
                )
            )
        }

        tabs.filter {
            !it.url.startsWith("tabyou://") &&
                (it.title.lowercase().contains(q) || it.url.lowercase().contains(q))
        }.take(3).forEach { t ->
            if (seenUrls.add(t.url)) {
                results.add(OmniboxSuggestion(t.title, "Switch to Tab · ${t.url}", t.url, switchTabId = t.id))
            }
        }

        bookmarks.filter {
            it.title.lowercase().contains(q) || it.url.lowercase().contains(q)
        }.take(3).forEach { b ->
            if (seenUrls.add(b.url)) {
                results.add(OmniboxSuggestion(b.title, "Bookmark · ${b.url}", b.url))
            }
        }

        history.filter {
            it.title.lowercase().contains(q) || it.url.lowercase().contains(q)
        }.take(4).forEach { h ->
            if (seenUrls.add(h.url)) {
                results.add(OmniboxSuggestion(h.title, "History · ${h.url}", h.url))
            }
        }
        return results.take(8)
    }

    fun requestAddressFocus() {
        addressFocusTrigger++
    }

    fun duplicateTabIds(): List<String> {
        val seen = mutableSetOf<String>()
        val focusedId = focusedTab?.id
        val dupes = mutableListOf<String>()
        // Prioritize keeping the focused tab and pinned tabs when deduplicating
        val ordered = tabs.sortedWith(
            compareByDescending<TabEntry> { it.isPinned }
                .thenByDescending { it.id == focusedId }
        )
        ordered.forEach { tab ->
            if (tab.url == UrlResolver.DEFAULT_HOME_URL || tab.url.isBlank()) return@forEach
            val key = tab.url.trim().trimEnd('/').lowercase()
            if (!seen.add(key) && !tab.isPinned) {
                dupes.add(tab.id)
            }
        }
        return dupes
    }

    fun closeDuplicateTabs(): Int {
        val ids = duplicateTabIds()
        ids.forEach { closeTab(it) }
        return ids.size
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

    fun setTabPlaybackSpeed(tabId: String, speed: Float) {
        val tab = tabs.firstOrNull { it.id == tabId } ?: return
        tab.playbackSpeed = speed.coerceIn(0.5f, 3.0f)
        extensionManager?.injectUserCodeForTab(
            tab.id,
            "",
            "document.querySelectorAll('video,audio').forEach(function(m){m.playbackRate=${tab.playbackSpeed};});"
        )
    }

    fun setTabVolumeBoost(tabId: String, percent: Int) {
        val tab = tabs.firstOrNull { it.id == tabId } ?: return
        tab.volumeGainPercent = percent.coerceIn(0, 200)
        val gain = tab.volumeGainPercent / 100.0
        val js = """
            (function(){
              document.querySelectorAll('video,audio').forEach(function(m){
                if($gain <= 1.0){ m.volume = $gain; }
                else {
                  m.volume = 1.0;
                  if(!m._tyGain){
                    try{
                      var ac = new (window.AudioContext || window.webkitAudioContext)();
                      var src = ac.createMediaElementSource(m);
                      var g = ac.createGain();
                      src.connect(g); g.connect(ac.destination);
                      m._tyGain = g;
                    }catch(e){}
                  }
                  if(m._tyGain){ m._tyGain.gain.value = $gain; }
                }
              });
            })();
        """.trimIndent()
        extensionManager?.injectUserCodeForTab(tab.id, "", js)
    }

    fun openQuickPeek(url: String) {
        quickPeekSession?.close()
        quickPeekUrl = url
        val s = GeckoSession(
            GeckoSessionSettings.Builder()
                .usePrivateMode(activeWorkspace.isPrivate)
                .userAgentMode(GeckoSessionSettings.USER_AGENT_MODE_DESKTOP)
                .build()
        )
        s.navigationDelegate = object : GeckoSession.NavigationDelegate {
            override fun onLocationChange(session: GeckoSession, url: String?, perms: List<GeckoSession.PermissionDelegate.ContentPermission>, hasUserGesture: Boolean) {
                if (!url.isNullOrBlank()) quickPeekUrl = url
            }
        }
        s.open(runtime)
        s.loadUri(url)
        quickPeekSession = s
    }

    fun promoteQuickPeek(toSplit: Boolean = false) {
        val url = quickPeekUrl ?: return
        closeQuickPeek()
        val tab = openNewTab(url = url, makePrimary = !toSplit)
        if (toSplit) {
            addTabToActiveSplit(tab.id)
        }
    }

    fun closeQuickPeek() {
        quickPeekSession?.close()
        quickPeekSession = null
        quickPeekUrl = null
    }

    fun createWorkspace(name: String, colorHex: Long, isPrivate: Boolean = false) {
        val clean = name.trim().ifBlank { "Space ${workspaces.size + 1}" }
        val ws = WorkspaceProfile(
            id = "ws-${UUID.randomUUID().toString().take(8)}",
            name = clean,
            contextId = "tabyou-${UUID.randomUUID().toString().take(8)}",
            isPrivate = isPrivate,
            colorHex = colorHex
        )
        workspaces.add(ws)
        storage?.saveCustomWorkspaces(workspaces.filter { it.id !in setOf("default", "work", "private") })
        switchWorkspace(ws.id)
    }

    fun renameWorkspace(id: String, newName: String, colorHex: Long) {
        val idx = workspaces.indexOfFirst { it.id == id }
        if (idx < 0) return
        val clean = newName.trim().ifBlank { return }
        workspaces[idx] = workspaces[idx].copy(name = clean, colorHex = colorHex)
        storage?.saveCustomWorkspaces(workspaces.filter { it.id !in setOf("default", "work", "private") })
    }

    fun deleteWorkspace(id: String) {
        if (id in setOf("default", "work", "private")) return
        tabs.filter { it.workspaceId == id }.map { it.id }.forEach { closeTab(it) }
        workspaces.removeAll { it.id == id }
        storage?.saveCustomWorkspaces(workspaces.filter { it.id !in setOf("default", "work", "private") })
        if (activeWorkspaceId == id) {
            switchWorkspace("default")
        }
    }

    fun fillLoginOnCurrentPage(entry: SavedLoginEntry) {
        val tab = focusedTab ?: return
        val uEsc = org.json.JSONObject.quote(entry.username)
        val pEsc = org.json.JSONObject.quote(entry.password)
        val js = """
            (function(){
              var u=$uEsc, p=$pEsc;
              function setVal(el, v){
                if(!el) return;
                var setter = Object.getOwnPropertyDescriptor(window.HTMLInputElement.prototype, 'value').set;
                if(setter) setter.call(el, v); else el.value = v;
                el.dispatchEvent(new Event('input', {bubbles:true}));
                el.dispatchEvent(new Event('change', {bubbles:true}));
              }
              var pw = document.querySelector('input[type="password"]');
              if(pw){
                setVal(pw, p);
                var form = pw.form || document;
                var inputs = Array.from(form.querySelectorAll('input[type="text"],input[type="email"],input[type="tel"],input:not([type])'));
                var userEl = inputs.reverse().find(function(i){ return i !== pw && !i.disabled && i.offsetParent !== null; });
                if(userEl) setVal(userEl, u);
              }
            })();
        """.trimIndent()
        extensionManager?.injectUserCodeForTab(tab.id, "", js)
    }

    fun burnWorkspace(workspaceId: String = activeWorkspaceId) {
        val wsName = workspaces.firstOrNull { it.id == workspaceId }?.name ?: "Burned"
        val matchingTabs = tabs.filter { it.workspaceId == workspaceId }
        val savable = matchingTabs
            .filter { !it.url.startsWith("tabyou://") && it.url.isNotBlank() }
            .map { t ->
                SavedTabRecord(
                    id = t.id,
                    title = t.title,
                    url = t.url,
                    workspaceId = t.workspaceId,
                    isPinned = t.isPinned,
                    groupId = t.groupId
                )
            }
        if (savable.isNotEmpty()) {
            burnedAshes.add(0, BurnedAshesRecord(workspaceName = wsName, tabs = savable))
            storage?.saveBurnedAshes(burnedAshes)
        }
        matchingTabs.map { it.id }.forEach { closeTab(it) }
        settings?.clearBrowsingData(
            runtime,
            clearCookies = true,
            clearCache = true,
            clearSiteData = true
        ) {}
        if (workspaceId == activeWorkspaceId && tabs.none { it.workspaceId == workspaceId }) {
            openNewTab(UrlResolver.DEFAULT_HOME_URL, makePrimary = true)
        }
    }

    fun restoreBurnedAshes(ashesId: String) {
        val rec = burnedAshes.firstOrNull { it.id == ashesId } ?: return
        rec.tabs.forEachIndexed { idx, t ->
            openNewTab(t.url, makePrimary = idx == 0)
        }
        burnedAshes.removeAll { it.id == ashesId }
        storage?.saveBurnedAshes(burnedAshes)
    }

    fun shredBurnedAshes(ashesId: String) {
        if (burnedAshes.removeAll { it.id == ashesId }) {
            storage?.saveBurnedAshes(burnedAshes)
        }
    }

    fun addSpeedDialTile(title: String, url: String) {
        val resolved = UrlResolver.resolveInputToUrl(url, settings?.activeSearchTemplate ?: UrlResolver.DEFAULT_SEARCH_TEMPLATE)
        val cleanTitle = title.trim().ifBlank { hostOf(resolved).ifBlank { resolved } }
        speedDialTiles.add(SpeedDialTile(title = cleanTitle, url = resolved))
        storage?.saveSpeedDialTiles(speedDialTiles)
    }

    fun removeSpeedDialTile(id: String) {
        if (speedDialTiles.removeAll { it.id == id }) {
            storage?.saveSpeedDialTiles(speedDialTiles)
        }
    }

    fun updateSpeedDialTile(id: String, newTitle: String, newUrl: String) {
        val idx = speedDialTiles.indexOfFirst { it.id == id }
        if (idx >= 0) {
            val resolved = UrlResolver.resolveInputToUrl(
                newUrl,
                settings?.activeSearchTemplate ?: UrlResolver.DEFAULT_SEARCH_TEMPLATE
            )
            val cleanTitle = newTitle.trim().ifBlank { hostOf(resolved).ifBlank { resolved } }
            speedDialTiles[idx] = speedDialTiles[idx].copy(title = cleanTitle, url = resolved)
            storage?.saveSpeedDialTiles(speedDialTiles)
        }
    }

    fun toggleSplitView() {
        if (paneCount > 1) {
            setSplitPaneCount(1)
        } else {
            setSplitPaneCount(2)
        }
    }

    fun setSplitLayoutMode(mode: SplitLayoutMode) {
        activeSplitUnit?.layoutMode = mode
    }

    fun sleepInactiveTabs(timeoutMinutes: Int) {
        if (timeoutMinutes <= 0) return
        val cutoff = System.currentTimeMillis() - (timeoutMinutes * 60_000L)
        val activeIds = buildSet {
            activeSingleTabId?.let { add(it) }
            activeSplitUnit?.tabIds?.forEach { add(it) }
        }
        val neverSleepCsv = settings?.neverSleepDomains.orEmpty()
        tabs.filter { t ->
            !t.isPinned &&
                !t.isSleeping &&
                !t.isAudioPlaying &&
                !t.url.startsWith("tabyou://") &&
                !NeverSleepMatcher.isNeverSleepUrl(t.url, neverSleepCsv) &&
                t.id !in activeIds &&
                t.lastActiveAt < cutoff
        }.forEach { sleepTab(it.id) }
    }

    fun closeTab(tabId: String) {
        val index = tabs.indexOfFirst { it.id == tabId }
        if (index < 0) return

        detachTabFromSplit(tabId, activateRemoved = false)

        val removed = tabs.removeAt(index)
        if (!removed.isPrivate && !removed.url.startsWith("tabyou://") && removed.url.isNotBlank()) {
            closedTabUrls.add(removed.url)
            if (closedTabUrls.size > 25) closedTabUrls.removeAt(0)
            storage?.saveClosedTabUrls(closedTabUrls.toList())
        }
        extensionManager?.detachSessionConsole(tabId)
        removed.session?.close()

        if (tabs.isEmpty()) {
            activeSplitUnitId = null
            activeSingleTabId = null
            activePaneIndex = 0
            openNewTab(UrlResolver.DEFAULT_HOME_URL, makePrimary = true)
            return
        }

        if (activeSingleTabId == tabId && activeSplitUnitId == null) {
            val next = tabs.getOrNull(index.coerceAtMost(tabs.lastIndex))
            if (next != null) {
                selectTab(next.id, collapseSidebar = false)
            }
        }
    }

    fun releaseAll() {
        tabs.forEach { it.session?.close() }
        tabs.clear()
    }
}
