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

/**
 * Lightweight JSON persistence for bookmarks and browsing history inside app-private storage.
 */
class WorkspaceStorage(context: Context) {
    private val bookmarksFile = File(context.filesDir, "bookmarks.json")
    private val historyFile = File(context.filesDir, "history.json")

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
