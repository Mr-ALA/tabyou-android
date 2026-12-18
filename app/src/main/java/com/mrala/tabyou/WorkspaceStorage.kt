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

/**
 * Lightweight JSON persistence for bookmarks and browsing history inside app-private storage.
 */
class WorkspaceStorage(context: Context) {
    private val bookmarksFile = File(context.filesDir, "bookmarks.json")
    private val historyFile = File(context.filesDir, "history.json")
    private val scriptsFile = File(context.filesDir, "userscripts.json")
    private val prefs = context.getSharedPreferences("tabyou_prefs", Context.MODE_PRIVATE)

    fun loadDownloadFolderUri(): String? = prefs.getString("download_folder_uri", null)

    fun saveDownloadFolderUri(uri: String) {
        prefs.edit().putString("download_folder_uri", uri).apply()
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
}
