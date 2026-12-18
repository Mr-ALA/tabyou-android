package com.mrala.tabyou

import java.net.URLEncoder
import java.nio.charset.StandardCharsets

/**
 * Normalizes address bar input into either a navigable URL or a search query URL.
 */
object UrlResolver {
    const val DEFAULT_HOME_URL = "https://start.duckduckgo.com/"
    const val DEFAULT_SEARCH_TEMPLATE = "https://duckduckgo.com/?q=%s"
    const val AMO_EXTENSIONS_URL = "https://addons.mozilla.org/en-US/android/"

    fun resolveInputToUrl(
        rawInput: String,
        searchTemplate: String = DEFAULT_SEARCH_TEMPLATE
    ): String {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) return DEFAULT_HOME_URL

        val lower = trimmed.lowercase()
        if (lower.startsWith("http://") ||
            lower.startsWith("https://") ||
            lower.startsWith("about:") ||
            lower.startsWith("moz-extension://")
        ) {
            return trimmed
        }

        val hasWhitespace = trimmed.any { it.isWhitespace() }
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
