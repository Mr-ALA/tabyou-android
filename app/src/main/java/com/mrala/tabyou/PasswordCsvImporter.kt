package com.mrala.tabyou

import java.net.URI
import java.util.UUID

data class SavedLoginEntry(
    val id: String = UUID.randomUUID().toString(),
    val origin: String,
    val username: String,
    val password: String,
    val totpSecret: String = ""
)

/**
 * RFC-4180 CSV parser for Brave / Chrome / Edge password exports (`name,url,username,password`).
 */
object PasswordCsvImporter {

    fun parseCsv(csvText: String): List<SavedLoginEntry> {
        val rows = parseCsvRows(csvText)
        if (rows.isEmpty()) return emptyList()

        val header = rows.first().map { it.trim().lowercase() }
        val urlIdx = header.indexOfFirst { it == "url" || it == "login_uri" || it == "origin" }.let { if (it >= 0) it else 1 }
        val userIdx = header.indexOfFirst { it == "username" || it == "login_username" || it == "user" }.let { if (it >= 0) it else 2 }
        val passIdx = header.indexOfFirst { it == "password" || it == "login_password" || it == "pass" }.let { if (it >= 0) it else 3 }

        val hasHeader = header.any { it in setOf("url", "username", "password", "login_uri", "origin") }
        val dataRows = if (hasHeader) rows.drop(1) else rows

        val seen = HashSet<String>()
        val result = mutableListOf<SavedLoginEntry>()
        for (cols in dataRows) {
            val rawUrl = cols.getOrNull(urlIdx)?.trim().orEmpty()
            val username = cols.getOrNull(userIdx)?.trim().orEmpty()
            val password = cols.getOrNull(passIdx) ?: ""
            if (rawUrl.isBlank() || password.isEmpty()) continue

            val origin = normalizeOrigin(rawUrl) ?: continue
            val dedupKey = "$origin\u0000$username"
            if (!seen.add(dedupKey)) continue

            result.add(
                SavedLoginEntry(
                    origin = origin,
                    username = username,
                    password = password
                )
            )
        }
        return result
    }

    fun normalizeOrigin(rawUrl: String): String? {
        val trimmed = rawUrl.trim()
        val withScheme = if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            trimmed
        } else {
            "https://$trimmed"
        }
        return runCatching {
            val uri = URI(withScheme)
            val scheme = uri.scheme?.lowercase() ?: return null
            val host = uri.host?.lowercase() ?: return null
            val port = if (uri.port > 0) ":${uri.port}" else ""
            "$scheme://$host$port"
        }.getOrNull()
    }

    private fun parseCsvRows(text: String): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        var currentRow = mutableListOf<String>()
        val field = StringBuilder()
        var inQuotes = false
        var i = 0

        while (i < text.length) {
            val ch = text[i]
            if (inQuotes) {
                if (ch == '"') {
                    if (i + 1 < text.length && text[i + 1] == '"') {
                        field.append('"')
                        i++
                    } else {
                        inQuotes = false
                    }
                } else {
                    field.append(ch)
                }
            } else {
                when (ch) {
                    '"' -> inQuotes = true
                    ',' -> {
                        currentRow.add(field.toString())
                        field.clear()
                    }
                    '\r' -> {
                        if (i + 1 < text.length && text[i + 1] == '\n') i++
                        currentRow.add(field.toString())
                        field.clear()
                        if (currentRow.any { it.isNotEmpty() }) rows.add(currentRow)
                        currentRow = mutableListOf()
                    }
                    '\n' -> {
                        currentRow.add(field.toString())
                        field.clear()
                        if (currentRow.any { it.isNotEmpty() }) rows.add(currentRow)
                        currentRow = mutableListOf()
                    }
                    else -> field.append(ch)
                }
            }
            i++
        }
        if (field.isNotEmpty() || currentRow.isNotEmpty()) {
            currentRow.add(field.toString())
            if (currentRow.any { it.isNotEmpty() }) rows.add(currentRow)
        }
        return rows
    }
}
