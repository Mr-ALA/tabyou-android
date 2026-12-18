package com.mrala.tabyou

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.mozilla.geckoview.GeckoRuntime
import org.mozilla.geckoview.GeckoSession
import org.mozilla.geckoview.GeckoSessionSettings
import java.util.UUID

/**
 * Represents a single browser tab backed by an active [GeckoSession].
 */
class TabEntry(
    val id: String = UUID.randomUUID().toString(),
    val session: GeckoSession,
    initialUrl: String = UrlResolver.DEFAULT_HOME_URL
) {
    var title by mutableStateOf("New Tab")
    var url by mutableStateOf(initialUrl)
    var isLoading by mutableStateOf(false)
    var progress by mutableIntStateOf(0)
    var canGoBack by mutableStateOf(false)
    var canGoForward by mutableStateOf(false)
    var isSecure by mutableStateOf(initialUrl.startsWith("https://"))
}

/**
 * Coordinates open tabs, split-view pane assignment, and session lifecycle.
 */
class TabYouState(private val runtime: GeckoRuntime) {
    val tabs = mutableStateListOf<TabEntry>()

    var primaryTabId by mutableStateOf<String?>(null)
        private set

    var secondaryTabId by mutableStateOf<String?>(null)
        private set

    var isSplitViewEnabled by mutableStateOf(false)
        private set

    var splitRatio by mutableFloatStateOf(0.5f)

    var activePaneIndex by mutableIntStateOf(0)

    var isSidebarVisible by mutableStateOf(true)

    val primaryTab: TabEntry?
        get() = tabs.firstOrNull { it.id == primaryTabId }

    val secondaryTab: TabEntry?
        get() = tabs.firstOrNull { it.id == secondaryTabId }

    val focusedTab: TabEntry?
        get() = if (isSplitViewEnabled && activePaneIndex == 1) secondaryTab ?: primaryTab else primaryTab

    fun ensureInitialTab(initialUrl: String = UrlResolver.DEFAULT_HOME_URL) {
        if (tabs.isEmpty()) {
            openNewTab(initialUrl, makePrimary = true)
        }
    }

    fun openNewTab(url: String = UrlResolver.DEFAULT_HOME_URL, makePrimary: Boolean = true): TabEntry {
        val settings = GeckoSessionSettings.Builder()
            .userAgentMode(GeckoSessionSettings.USER_AGENT_MODE_DESKTOP)
            .viewportMode(GeckoSessionSettings.VIEWPORT_MODE_DESKTOP)
            .build()
        val session = GeckoSession(settings)
        val entry = TabEntry(session = session, initialUrl = url)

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
        }

        session.progressDelegate = object : GeckoSession.ProgressDelegate {
            override fun onPageStart(session: GeckoSession, url: String) {
                entry.isLoading = true
                entry.progress = 10
            }

            override fun onPageStop(session: GeckoSession, success: Boolean) {
                entry.isLoading = false
                entry.progress = 100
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
        }

        session.open(runtime)
        session.loadUri(url)
        tabs.add(entry)

        if (makePrimary || primaryTabId == null) {
            primaryTabId = entry.id
            activePaneIndex = 0
        }
        return entry
    }

    fun selectTab(tabId: String) {
        if (isSplitViewEnabled && activePaneIndex == 1 && tabId != primaryTabId) {
            secondaryTabId = tabId
        } else {
            primaryTabId = tabId
            activePaneIndex = 0
        }
    }

    fun toggleSplitView() {
        if (isSplitViewEnabled) {
            isSplitViewEnabled = false
            activePaneIndex = 0
        } else {
            if (tabs.size < 2) {
                val created = openNewTab(UrlResolver.DEFAULT_HOME_URL, makePrimary = false)
                secondaryTabId = created.id
            } else if (secondaryTabId == null || secondaryTabId == primaryTabId) {
                secondaryTabId = tabs.firstOrNull { it.id != primaryTabId }?.id
            }
            isSplitViewEnabled = secondaryTabId != null
        }
    }

    fun closeTab(tabId: String) {
        val index = tabs.indexOfFirst { it.id == tabId }
        if (index < 0) return

        val removed = tabs.removeAt(index)
        removed.session.close()

        if (tabs.isEmpty()) {
            openNewTab(UrlResolver.DEFAULT_HOME_URL, makePrimary = true)
            isSplitViewEnabled = false
            secondaryTabId = null
            return
        }

        if (primaryTabId == tabId) {
            primaryTabId = tabs.getOrNull(index.coerceAtMost(tabs.lastIndex))?.id
        }
        if (secondaryTabId == tabId) {
            secondaryTabId = tabs.firstOrNull { it.id != primaryTabId }?.id
            if (secondaryTabId == null) {
                isSplitViewEnabled = false
                activePaneIndex = 0
            }
        }
    }

    fun releaseAll() {
        tabs.forEach { it.session.close() }
        tabs.clear()
    }
}
