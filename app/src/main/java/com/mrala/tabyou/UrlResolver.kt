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

    fun isInternalUrl(url: String?): Boolean {
        val clean = url?.trim()?.lowercase().orEmpty()
        return clean.startsWith("tabyou://")
    }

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
        searchTemplate: String = DEFAULT_SEARCH_TEMPLATE,
        customBangs: Map<String, String> = emptyMap()
    ): String {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) return DEFAULT_HOME_URL

        val spaceIdx = trimmed.indexOfFirst { it.isWhitespace() }
        if (trimmed.startsWith("!")) {
            val bang = (if (spaceIdx > 0) trimmed.substring(0, spaceIdx) else trimmed).lowercase()
            val template = customBangs[bang] ?: BANG_TEMPLATES[bang]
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

    private val TRACKING_EXACT_PARAMS = setOf(
        "fbclid", "gclid", "dclid", "gbraid", "wbraid",
        "msclkid", "yclid", "igshid", "mc_cid", "mc_eid",
        "mkt_tok", "si", "_ga", "_gl", "oly_enc_id",
        "oly_anon_id", "vero_id", "s_kwcid"
    )

    /**
     * Strips common tracking query parameters (e.g. utm_*, fbclid, gclid, si)
     * from HTTP(S) URLs while preserving all functional query parameters and fragments.
     */
    fun stripTrackingParameters(rawUrl: String): String {
        val lower = rawUrl.lowercase()
        if (!lower.startsWith("http://") && !lower.startsWith("https://")) return rawUrl
        val qIdx = rawUrl.indexOf('?')
        if (qIdx < 0) return rawUrl

        val hashIdx = rawUrl.indexOf('#', startIndex = qIdx)
        val base = rawUrl.substring(0, qIdx)
        val query = if (hashIdx >= 0) rawUrl.substring(qIdx + 1, hashIdx) else rawUrl.substring(qIdx + 1)
        val fragment = if (hashIdx >= 0) rawUrl.substring(hashIdx) else ""
        if (query.isEmpty()) return rawUrl

        val parts = query.split('&')
        val kept = parts.filter { part ->
            if (part.isEmpty()) return@filter false
            val eqIdx = part.indexOf('=')
            val key = (if (eqIdx >= 0) part.substring(0, eqIdx) else part).lowercase()
            !(key.startsWith("utm_") || key in TRACKING_EXACT_PARAMS)
        }
        if (kept.size == parts.size) return rawUrl
        return if (kept.isEmpty()) "$base$fragment" else "$base?${kept.joinToString("&")}$fragment"
    }
}

/**
 * Pure Kotlin instant calculator & unit converter for the Omnibox dropdown.
 */
object OmniboxCalculator {
    private val UNIT_REGEX = Regex("""^\s*(-?\d+(?:\.\d+)?)\s*([a-zA-Z]+)\s+(?:to|in)\s+([a-zA-Z]+)\s*$""", RegexOption.IGNORE_CASE)
    private val MATH_CHARS = Regex("""^[0-9+\-*/().\s]+$""")

    fun tryEvaluate(raw: String): String? {
        val trimmed = raw.trim()
        if (trimmed.isBlank()) return null

        val unitMatch = UNIT_REGEX.matchEntire(trimmed)
        if (unitMatch != null) {
            val value = unitMatch.groupValues[1].toDoubleOrNull() ?: return null
            val from = unitMatch.groupValues[2].lowercase()
            val to = unitMatch.groupValues[3].lowercase()
            val converted = convertUnit(value, from, to) ?: return null
            return "= ${formatNum(converted)} $to"
        }

        if (MATH_CHARS.matches(trimmed) && trimmed.any { it in "+-*/" } && trimmed.any { it.isDigit() }) {
            val result = runCatching { evalArithmetic(trimmed) }.getOrNull() ?: return null
            if (result.isFinite()) return "= ${formatNum(result)}"
        }
        return null
    }

    private fun convertUnit(v: Double, from: String, to: String): Double? = when ("$from->$to") {
        "km->mi" -> v * 0.621371
        "mi->km" -> v * 1.60934
        "m->ft" -> v * 3.28084
        "ft->m" -> v / 3.28084
        "cm->in" -> v / 2.54
        "in->cm" -> v * 2.54
        "kg->lb" -> v * 2.20462
        "lb->kg" -> v / 2.20462
        "c->f" -> (v * 9.0 / 5.0) + 32.0
        "f->c" -> (v - 32.0) * 5.0 / 9.0
        else -> null
    }

    private fun formatNum(n: Double): String {
        val rounded = Math.round(n * 100.0) / 100.0
        return if (rounded == rounded.toLong().toDouble()) rounded.toLong().toString() else rounded.toString()
    }

    private fun evalArithmetic(expr: String): Double {
        var pos = -1
        var ch = 0
        fun nextChar() { ch = if (++pos < expr.length) expr[pos].code else -1 }
        fun eat(charToEat: Int): Boolean {
            while (ch == ' '.code) nextChar()
            if (ch == charToEat) { nextChar(); return true }
            return false
        }
        lateinit var parseExpression: () -> Double
        fun parseFactor(): Double {
            if (eat('+'.code)) return parseFactor()
            if (eat('-'.code)) return -parseFactor()
            val startPos = pos
            val x: Double = if (eat('('.code)) {
                val inner = parseExpression()
                if (!eat(')'.code)) error("Missing closing paren")
                inner
            } else if ((ch in '0'.code..'9'.code) || ch == '.'.code) {
                while ((ch in '0'.code..'9'.code) || ch == '.'.code) nextChar()
                expr.substring(startPos, pos).toDouble()
            } else {
                error("Unexpected char")
            }
            return x
        }
        fun parseTerm(): Double {
            var x = parseFactor()
            while (true) {
                when {
                    eat('*'.code) -> x *= parseFactor()
                    eat('/'.code) -> x /= parseFactor()
                    else -> return x
                }
            }
        }
        parseExpression = {
            var x = parseTerm()
            while (true) {
                when {
                    eat('+'.code) -> x += parseTerm()
                    eat('-'.code) -> x -= parseTerm()
                    else -> break
                }
            }
            x
        }
        nextChar()
        val result = parseExpression()
        while (ch == ' '.code) nextChar()
        if (pos < expr.length) error("Trailing input")
        return result
    }
}
