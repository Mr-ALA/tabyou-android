package com.mrala.tabyou

/**
 * Parses standard Netscape Bookmark HTML files exported by Brave, Chrome, Edge, or Firefox.
 */
object BookmarkImporter {
    private val LINK_REGEX = Regex(
        """<A\s+[^>]*HREF=["']([^"']+)["'][^>]*>(.*?)</A>""",
        setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
    )

    fun parseNetscapeBookmarksHtml(html: String): List<BookmarkItem> {
        val seen = HashSet<String>()
        val results = mutableListOf<BookmarkItem>()
        for (match in LINK_REGEX.findAll(html)) {
            val rawUrl = unescapeHtml(match.groupValues[1].trim())
            if (!rawUrl.startsWith("http://") && !rawUrl.startsWith("https://")) continue
            if (!seen.add(rawUrl)) continue
            val rawTitle = unescapeHtml(match.groupValues[2].replace(Regex("<[^>]+>"), "").trim())
            results.add(
                BookmarkItem(
                    title = rawTitle.ifBlank { rawUrl },
                    url = rawUrl
                )
            )
        }
        return results
    }

    private fun unescapeHtml(input: String): String {
        return input
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
    }
}
