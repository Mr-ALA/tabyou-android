package com.mrala.tabyou

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

data class BookmarkItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val url: String,
    val createdAt: Long = System.currentTimeMillis()
)

data class HistoryEntry(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val url: String,
    val visitedAt: Long = System.currentTimeMillis()
)

data class UserScriptRule(
    val id: String = UUID.randomUUID().toString(),
    val hostPattern: String,
    val css: String = "",
    val js: String = "",
    val enabled: Boolean = true
)

data class SavedTabRecord(
    val id: String,
    val title: String,
    val url: String,
    val workspaceId: String,
    val isPinned: Boolean,
    val groupId: String?
)

data class SavedGroupRecord(
    val id: String,
    val name: String,
    val isCollapsed: Boolean
)

data class SavedSplitUnitRecord(
    val id: String,
    val tabIds: List<String>,
    val splitRatio: Float
)

data class SpeedDialTile(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val url: String
)

data class BurnedAshesRecord(
    val id: String = UUID.randomUUID().toString(),
    val workspaceName: String,
    val burnedAt: Long = System.currentTimeMillis(),
    val tabs: List<SavedTabRecord>
)

data class ReadingListItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val url: String,
    val savedAt: Long = System.currentTimeMillis(),
    val htmlFileName: String
)

data class SessionSnapshot(
    val tabs: List<SavedTabRecord>,
    val groups: List<SavedGroupRecord>,
    val splitUnits: List<SavedSplitUnitRecord>,
    val activeSingleTabId: String?,
    val activeSplitUnitId: String?
)

/**
 * Lightweight JSON persistence for bookmarks and browsing history inside app-private storage.
 */
class WorkspaceStorage(context: Context, val profileId: String = "default") {
    private val baseDir: File = if (profileId == "default") {
        context.filesDir
    } else {
        File(context.filesDir, "profiles/$profileId").apply { mkdirs() }
    }
    private val bookmarksFile = File(baseDir, "bookmarks.json")
    private val historyFile = File(baseDir, "history.json")
    private val scriptsFile = File(baseDir, "userscripts.json")
    private val sessionFile = File(baseDir, "session_snapshot.json")
    private val workspacesFile = File(baseDir, "workspaces.json")
    private val speedDialFile = File(baseDir, "speed_dial.json")
    private val ashesFile = File(baseDir, "burned_ashes.json")
    private val readingListFile = File(baseDir, "reading_list.json")
    private val offlinePagesDir = File(baseDir, "offline_pages").apply { mkdirs() }
    private val prefs = context.getSharedPreferences(
        if (profileId == "default") "tabyou_prefs" else "tabyou_prefs_$profileId",
        Context.MODE_PRIVATE
    )

    fun loadDownloadFolderUri(): String? = prefs.getString("download_folder_uri", null)

    fun saveDownloadFolderUri(uri: String) {
        prefs.edit().putString("download_folder_uri", uri).apply()
    }

    fun loadDownloadsHistory(): String = prefs.getString("downloads_history_v1", "") ?: ""

    fun saveDownloadsHistory(encoded: String) {
        prefs.edit().putString("downloads_history_v1", encoded).apply()
    }

    fun loadClosedTabUrls(): List<String> {
        val raw = prefs.getString("closed_tabs_v1", "") ?: ""
        if (raw.isBlank()) return emptyList()
        return raw.lineSequence().map { it.trim() }.filter { it.isNotBlank() }.toList()
    }

    fun saveClosedTabUrls(urls: List<String>) {
        val payload = urls.takeLast(25).joinToString("\n")
        prefs.edit().putString("closed_tabs_v1", payload).apply()
    }

    fun hasOpenedExtensionPage(url: String): Boolean {
        val set = prefs.getStringSet("opened_ext_pages", emptySet()) ?: emptySet()
        return url in set
    }

    fun markOpenedExtensionPage(url: String) {
        val set = (prefs.getStringSet("opened_ext_pages", emptySet()) ?: emptySet()).toMutableSet()
        set.add(url)
        prefs.edit().putStringSet("opened_ext_pages", set).apply()
    }

    fun loadUserScripts(): List<UserScriptRule> {
        if (!scriptsFile.exists()) return emptyList()
        return runCatching {
            val arr = JSONArray(scriptsFile.readText())
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        UserScriptRule(
                            id = obj.optString("id", UUID.randomUUID().toString()),
                            hostPattern = obj.optString("hostPattern", "*"),
                            css = obj.optString("css", ""),
                            js = obj.optString("js", ""),
                            enabled = obj.optBoolean("enabled", true)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveUserScripts(rules: List<UserScriptRule>) {
        val arr = JSONArray()
        rules.forEach { rule ->
            arr.put(
                JSONObject()
                    .put("id", rule.id)
                    .put("hostPattern", rule.hostPattern)
                    .put("css", rule.css)
                    .put("js", rule.js)
                    .put("enabled", rule.enabled)
            )
        }
        scriptsFile.writeText(arr.toString())
    }

    fun loadBookmarks(): List<BookmarkItem> {
        if (!bookmarksFile.exists()) return emptyList()
        return runCatching {
            val arr = JSONArray(bookmarksFile.readText())
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        BookmarkItem(
                            id = obj.optString("id", UUID.randomUUID().toString()),
                            title = obj.optString("title", "Untitled"),
                            url = obj.optString("url", ""),
                            createdAt = obj.optLong("createdAt", 0L)
                        )
                    )
                }
            }.filter { it.url.isNotBlank() }
        }.getOrDefault(emptyList())
    }

    fun saveBookmarks(items: List<BookmarkItem>) {
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(
                JSONObject()
                    .put("id", item.id)
                    .put("title", item.title)
                    .put("url", item.url)
                    .put("createdAt", item.createdAt)
            )
        }
        bookmarksFile.writeText(arr.toString())
    }

    fun loadHistory(): List<HistoryEntry> {
        if (!historyFile.exists()) return emptyList()
        return runCatching {
            val arr = JSONArray(historyFile.readText())
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        HistoryEntry(
                            id = obj.optString("id", UUID.randomUUID().toString()),
                            title = obj.optString("title", "Untitled"),
                            url = obj.optString("url", ""),
                            visitedAt = obj.optLong("visitedAt", 0L)
                        )
                    )
                }
            }.filter { it.url.isNotBlank() }
        }.getOrDefault(emptyList())
    }

    fun saveHistory(entries: List<HistoryEntry>) {
        val arr = JSONArray()
        entries.take(300).forEach { entry ->
            arr.put(
                JSONObject()
                    .put("id", entry.id)
                    .put("title", entry.title)
                    .put("url", entry.url)
                    .put("visitedAt", entry.visitedAt)
            )
        }
        historyFile.writeText(arr.toString())
    }

    fun saveSessionSnapshot(snapshot: SessionSnapshot) {
        val root = JSONObject()
        val tabsArr = JSONArray()
        snapshot.tabs.forEach { t ->
            tabsArr.put(
                JSONObject()
                    .put("id", t.id)
                    .put("title", t.title)
                    .put("url", t.url)
                    .put("workspaceId", t.workspaceId)
                    .put("isPinned", t.isPinned)
                    .put("groupId", t.groupId ?: "")
            )
        }
        val groupsArr = JSONArray()
        snapshot.groups.forEach { g ->
            groupsArr.put(
                JSONObject()
                    .put("id", g.id)
                    .put("name", g.name)
                    .put("isCollapsed", g.isCollapsed)
            )
        }
        val splitsArr = JSONArray()
        snapshot.splitUnits.forEach { s ->
            val ids = JSONArray()
            s.tabIds.forEach { ids.put(it) }
            splitsArr.put(
                JSONObject()
                    .put("id", s.id)
                    .put("tabIds", ids)
                    .put("splitRatio", s.splitRatio.toDouble())
            )
        }
        root.put("tabs", tabsArr)
        root.put("groups", groupsArr)
        root.put("splitUnits", splitsArr)
        root.put("activeSingleTabId", snapshot.activeSingleTabId ?: "")
        root.put("activeSplitUnitId", snapshot.activeSplitUnitId ?: "")
        sessionFile.writeText(root.toString())
    }

    fun loadSessionSnapshot(): SessionSnapshot? {
        if (!sessionFile.exists()) return null
        return runCatching {
            val root = JSONObject(sessionFile.readText())
            val tabsArr = root.optJSONArray("tabs") ?: JSONArray()
            val tabs = buildList {
                for (i in 0 until tabsArr.length()) {
                    val o = tabsArr.getJSONObject(i)
                    val url = o.optString("url", "")
                    if (url.isNotBlank()) {
                        add(
                            SavedTabRecord(
                                id = o.optString("id", UUID.randomUUID().toString()),
                                title = o.optString("title", "Tab"),
                                url = url,
                                workspaceId = o.optString("workspaceId", "default"),
                                isPinned = o.optBoolean("isPinned", false),
                                groupId = o.optString("groupId", "").ifBlank { null }
                            )
                        )
                    }
                }
            }
            if (tabs.isEmpty()) return null
            val groupsArr = root.optJSONArray("groups") ?: JSONArray()
            val groups = buildList {
                for (i in 0 until groupsArr.length()) {
                    val o = groupsArr.getJSONObject(i)
                    add(
                        SavedGroupRecord(
                            id = o.optString("id", UUID.randomUUID().toString()),
                            name = o.optString("name", "Group"),
                            isCollapsed = o.optBoolean("isCollapsed", false)
                        )
                    )
                }
            }
            val splitsArr = root.optJSONArray("splitUnits") ?: JSONArray()
            val splits = buildList {
                for (i in 0 until splitsArr.length()) {
                    val o = splitsArr.getJSONObject(i)
                    val idsArr = o.optJSONArray("tabIds") ?: JSONArray()
                    val ids = buildList {
                        for (j in 0 until idsArr.length()) {
                            val id = idsArr.optString(j, "")
                            if (id.isNotBlank()) add(id)
                        }
                    }
                    if (ids.size >= 2) {
                        add(
                            SavedSplitUnitRecord(
                                id = o.optString("id", UUID.randomUUID().toString()),
                                tabIds = ids,
                                splitRatio = o.optDouble("splitRatio", 0.5).toFloat().coerceIn(0.25f, 0.75f)
                            )
                        )
                    }
                }
            }
            SessionSnapshot(
                tabs = tabs,
                groups = groups,
                splitUnits = splits,
                activeSingleTabId = root.optString("activeSingleTabId", "").ifBlank { null },
                activeSplitUnitId = root.optString("activeSplitUnitId", "").ifBlank { null }
            )
        }.getOrNull()
    }

    fun loadCustomWorkspaces(): List<WorkspaceProfile> {
        if (!workspacesFile.exists()) return emptyList()
        return runCatching {
            val arr = JSONArray(workspacesFile.readText())
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        WorkspaceProfile(
                            id = o.optString("id", UUID.randomUUID().toString()),
                            name = o.optString("name", "Workspace"),
                            contextId = o.optString("contextId", "tabyou-ws"),
                            isPrivate = o.optBoolean("isPrivate", false),
                            colorHex = o.optLong("colorHex", 0xFF4C8DFF)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveCustomWorkspaces(items: List<WorkspaceProfile>) {
        val arr = JSONArray()
        items.forEach { w ->
            arr.put(
                JSONObject()
                    .put("id", w.id)
                    .put("name", w.name)
                    .put("contextId", w.contextId)
                    .put("isPrivate", w.isPrivate)
                    .put("colorHex", w.colorHex)
            )
        }
        workspacesFile.writeText(arr.toString())
    }

    fun loadSpeedDialTiles(): List<SpeedDialTile> {
        if (!speedDialFile.exists()) {
            return listOf(
                SpeedDialTile(title = "DuckDuckGo", url = "https://duckduckgo.com"),
                SpeedDialTile(title = "Wikipedia", url = "https://en.wikipedia.org"),
                SpeedDialTile(title = "GitHub", url = "https://github.com"),
                SpeedDialTile(title = "YouTube", url = "https://www.youtube.com")
            )
        }
        return runCatching {
            val arr = JSONArray(speedDialFile.readText())
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val url = o.optString("url", "")
                    if (url.isNotBlank()) {
                        add(
                            SpeedDialTile(
                                id = o.optString("id", UUID.randomUUID().toString()),
                                title = o.optString("title", url),
                                url = url
                            )
                        )
                    }
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveSpeedDialTiles(tiles: List<SpeedDialTile>) {
        val arr = JSONArray()
        tiles.forEach { t ->
            arr.put(
                JSONObject()
                    .put("id", t.id)
                    .put("title", t.title)
                    .put("url", t.url)
            )
        }
        speedDialFile.writeText(arr.toString())
    }

    fun loadBurnedAshes(): List<BurnedAshesRecord> {
        if (!ashesFile.exists()) return emptyList()
        return runCatching {
            val arr = JSONArray(ashesFile.readText())
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val tabsArr = o.optJSONArray("tabs") ?: JSONArray()
                    val tabList = buildList {
                        for (j in 0 until tabsArr.length()) {
                            val t = tabsArr.getJSONObject(j)
                            add(
                                SavedTabRecord(
                                    id = t.optString("id", UUID.randomUUID().toString()),
                                    title = t.optString("title", "Tab"),
                                    url = t.optString("url", ""),
                                    workspaceId = t.optString("workspaceId", "default"),
                                    isPinned = t.optBoolean("isPinned", false),
                                    groupId = t.optString("groupId", "").ifBlank { null }
                                )
                            )
                        }
                    }.filter { it.url.isNotBlank() }
                    if (tabList.isNotEmpty()) {
                        add(
                            BurnedAshesRecord(
                                id = o.optString("id", UUID.randomUUID().toString()),
                                workspaceName = o.optString("workspaceName", "Burned"),
                                burnedAt = o.optLong("burnedAt", 0L),
                                tabs = tabList
                            )
                        )
                    }
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveBurnedAshes(records: List<BurnedAshesRecord>) {
        val arr = JSONArray()
        records.take(15).forEach { r ->
            val tabsArr = JSONArray()
            r.tabs.forEach { t ->
                tabsArr.put(
                    JSONObject()
                        .put("id", t.id)
                        .put("title", t.title)
                        .put("url", t.url)
                        .put("workspaceId", t.workspaceId)
                        .put("isPinned", t.isPinned)
                        .put("groupId", t.groupId ?: "")
                )
            }
            arr.put(
                JSONObject()
                    .put("id", r.id)
                    .put("workspaceName", r.workspaceName)
                    .put("burnedAt", r.burnedAt)
                    .put("tabs", tabsArr)
            )
        }
        ashesFile.writeText(arr.toString())
    }

    fun loadReadingList(): List<ReadingListItem> {
        if (!readingListFile.exists()) return emptyList()
        return runCatching {
            val arr = JSONArray(readingListFile.readText())
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        ReadingListItem(
                            id = o.optString("id", UUID.randomUUID().toString()),
                            title = o.optString("title", "Saved Page"),
                            url = o.optString("url", ""),
                            savedAt = o.optLong("savedAt", 0L),
                            htmlFileName = o.optString("htmlFileName", "")
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveReadingList(items: List<ReadingListItem>) {
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(
                JSONObject()
                    .put("id", item.id)
                    .put("title", item.title)
                    .put("url", item.url)
                    .put("savedAt", item.savedAt)
                    .put("htmlFileName", item.htmlFileName)
            )
        }
        readingListFile.writeText(arr.toString())
    }

    fun writeOfflineHtml(fileName: String, html: String) {
        File(offlinePagesDir, fileName).writeText(html)
    }

    fun readOfflineHtml(fileName: String): String? {
        val f = File(offlinePagesDir, fileName)
        return if (f.exists()) runCatching { f.readText() }.getOrNull() else null
    }

    fun deleteOfflineHtml(fileName: String) {
        runCatching { File(offlinePagesDir, fileName).delete() }
    }
}
