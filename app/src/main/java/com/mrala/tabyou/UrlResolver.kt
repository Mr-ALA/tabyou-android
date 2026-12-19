package com.mrala.tabyou

import java.net.URLEncoder
import java.nio.charset.StandardCharsets

/**
 * Normalizes address bar input into either a navigable URL, a bang shortcut URL, or a search query.
 */
object UrlResolver {
    const val DEFAULT_HOME_URL = "tabyou://start"
    const val SETTINGS_URL = "tabyou://settings"
    const val BOOKMARKS_URL = "tabyou://bookmarks"
    const val HISTORY_URL = "tabyou://history"
    const val DOWNLOADS_URL = "tabyou://downloads"
    const val DEFAULT_SEARCH_TEMPLATE = "https://duckduckgo.com/?q=%s"
    const val AMO_EXTENSIONS_URL = "https://addons.mozilla.org/en-US/android/"

    private val BANG_TEMPLATES = mapOf(
        "!ddg" to "https://duckduckgo.com/?q=%s",
        "!g" to "https://www.google.com/search?q=%s",
        "!yt" to "https://www.youtube.com/results?search_query=%s",
        "!gh" to "https://github.com/search?q=%s",
        "!w" to "https://en.wikipedia.org/wiki/Special:Search?search=%s",
        "!amo" to "https://addons.mozilla.org/en-US/android/search/?q=%s"
    )

    fun resolveInputToUrl(
        rawInput: String,
        searchTemplate: String = DEFAULT_SEARCH_TEMPLATE
    ): String {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) return DEFAULT_HOME_URL

        val spaceIdx = trimmed.indexOfFirst { it.isWhitespace() }
        if (trimmed.startsWith("!")) {
            val bang = (if (spaceIdx > 0) trimmed.substring(0, spaceIdx) else trimmed).lowercase()
            val template = BANG_TEMPLATES[bang]
            if (template != null) {
                val query = if (spaceIdx > 0) trimmed.substring(spaceIdx + 1).trim() else ""
                val encoded = URLEncoder.encode(query, StandardCharsets.UTF_8.name())
                return template.replace("%s", encoded)
            }
        }

        val lower = trimmed.lowercase()
        if (lower.startsWith("http://") ||
            lower.startsWith("https://") ||
            lower.startsWith("about:") ||
            lower.startsWith("tabyou://") ||
            lower.startsWith("moz-extension://")
        ) {
            return trimmed
        }

        val hasWhitespace = spaceIdx >= 0
        val looksLikeHost = !hasWhitespace && (
            trimmed.contains('.') ||
                lower.startsWith("localhost") ||
                trimmed.contains(':')
            )

        if (looksLikeHost) {
            val scheme = if (lower.startsWith("localhost") || lower.startsWith("127.0.0.1")) {
                "http://"
            } else {
                "https://"
            }
            return "$scheme$trimmed"
        }

        val encoded = URLEncoder.encode(trimmed, StandardCharsets.UTF_8.name())
        return searchTemplate.replace("%s", encoded)
    }
}
