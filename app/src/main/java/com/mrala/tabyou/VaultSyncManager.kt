package com.mrala.tabyou

import android.content.Context
import android.net.Uri
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.eclipse.jgit.api.Git
import org.eclipse.jgit.transport.UsernamePasswordCredentialsProvider
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL
import java.nio.charset.StandardCharsets

data class SyncDiffSummary(
    val newBookmarks: Int = 0,
    val newLogins: Int = 0,
    val newProfiles: Int = 0,
    val newTemplates: Int = 0,
    val newBangs: Int = 0
) {
    val totalNew: Int
        get() = newBookmarks + newLogins + newProfiles + newTemplates + newBangs

    fun formatSummary(): String {
        if (totalNew == 0) return "Already up to date (0 new items)"
        val parts = buildList {
            if (newBookmarks > 0) add("+$newBookmarks bookmarks")
            if (newLogins > 0) add("+$newLogins logins")
            if (newProfiles > 0) add("+$newProfiles profiles")
            if (newTemplates > 0) add("+$newTemplates templates")
            if (newBangs > 0) add("+$newBangs bangs")
        }
        return "Merged: ${parts.joinToString(", ")}"
    }
}

/** Pure-Kotlin diff calculator for conflict-free Sync v3 summaries (JVM test safe). */
object SyncDiffCalculator {
    fun compute(
        localBookmarkUrls: Set<String>,
        remoteBookmarkUrls: Set<String>,
        localLoginKeys: Set<String>,
        remoteLoginKeys: Set<String>,
        localProfileNames: Set<String>,
        remoteProfileNames: Set<String>,
        localTemplateKeys: Set<String>,
        remoteTemplateKeys: Set<String>,
        localBangs: Set<String>,
        remoteBangs: Set<String>
    ): SyncDiffSummary = SyncDiffSummary(
        newBookmarks = remoteBookmarkUrls.count { it.isNotBlank() && it !in localBookmarkUrls },
        newLogins = remoteLoginKeys.count { it.isNotBlank() && it !in localLoginKeys },
        newProfiles = remoteProfileNames.count { it.isNotBlank() && it.lowercase() !in localProfileNames.map(String::lowercase).toSet() },
        newTemplates = remoteTemplateKeys.count { it.isNotBlank() && it !in localTemplateKeys },
        newBangs = remoteBangs.count { it.isNotBlank() && it.lowercase() !in localBangs.map(String::lowercase).toSet() }
    )
}

/**
 * Handles encrypted local SAF backup/restore and WebDAV / Git encrypted blob sync.
 */
class VaultSyncManager(
    private val context: Context,
    private val storage: WorkspaceStorage
) {
    companion object {
        const val VAULT_FILENAME = "tabyou-vault.enc"
        private const val MAX_HTTPS_REDIRECTS = 3

        /**
         * Ensures sync endpoints (WebDAV/Git) use HTTPS with a valid host and no embedded credentials.
         */
        fun requireHttpsSyncUrl(rawUrl: String): String {
            val trimmed = rawUrl.trim()
            require(trimmed.isNotEmpty()) { "Sync URL must not be empty" }
            val uri = try {
                URI(trimmed)
            } catch (e: Exception) {
                throw IllegalArgumentException("Invalid sync URL: ${e.message}")
            }
            require(uri.scheme.equals("https", ignoreCase = true)) {
                "Refusing to send sync credentials over non-HTTPS URL (scheme=${uri.scheme ?: "none"})"
            }
            require(!uri.host.isNullOrBlank()) { "Sync URL must include a valid host" }
            require(uri.rawUserInfo == null) {
                "Sync URL must not embed credentials in the URL; use the dedicated credential fields"
            }
            return trimmed
        }

        /**
         * Resolves a redirect target against [currentUrl], rejects any downgrade away from HTTPS,
         * and enforces same-origin (scheme + host + effective port) so Basic Auth credentials are
         * never leaked to a third-party redirect host.
         */
        fun resolveHttpsRedirect(currentUrl: String, location: String?): String {
            val cleanLoc = location?.trim().orEmpty()
            require(cleanLoc.isNotEmpty()) { "Server returned redirect without a Location header" }
            val currentUri = URI(requireHttpsSyncUrl(currentUrl))
            val resolvedStr = currentUri.resolve(cleanLoc).toString()
            val resolvedUri = URI(requireHttpsSyncUrl(resolvedStr))

            val curPort = if (currentUri.port >= 0) currentUri.port else 443
            val resPort = if (resolvedUri.port >= 0) resolvedUri.port else 443
            require(
                resolvedUri.scheme.equals(currentUri.scheme, ignoreCase = true) &&
                    resolvedUri.host.equals(currentUri.host, ignoreCase = true) &&
                    resPort == curPort
            ) {
                "Refusing cross-origin redirect from ${currentUri.host}:$curPort to ${resolvedUri.host}:$resPort"
            }
            return resolvedStr
        }
    }

    fun exportSnapshotJson(state: TabYouState): String {
        val root = JSONObject()
        root.put("schema", 3)
        root.put("exportedAt", System.currentTimeMillis())

        val bms = JSONArray()
        state.bookmarks.forEach { bm ->
            bms.put(
                JSONObject()
                    .put("id", bm.id)
                    .put("title", bm.title)
                    .put("url", bm.url)
                    .put("createdAt", bm.createdAt)
            )
        }
        root.put("bookmarks", bms)

        val scripts = JSONArray()
        state.userScripts.forEach { s ->
            scripts.put(
                JSONObject()
                    .put("id", s.id)
                    .put("hostPattern", s.hostPattern)
                    .put("css", s.css)
                    .put("js", s.js)
                    .put("enabled", s.enabled)
            )
        }
        root.put("userScripts", scripts)

        val tiles = JSONArray()
        state.speedDialTiles.forEach { t ->
            tiles.put(
                JSONObject()
                    .put("id", t.id)
                    .put("title", t.title)
                    .put("url", t.url)
            )
        }
        root.put("speedDialTiles", tiles)

        val customSpaces = JSONArray()
        state.workspaces.filter { it.id !in setOf("default", "work", "private") }.forEach { w ->
            customSpaces.put(
                JSONObject()
                    .put("id", w.id)
                    .put("name", w.name)
                    .put("contextId", w.contextId)
                    .put("isPrivate", w.isPrivate)
                    .put("colorHex", w.colorHex)
            )
        }
        root.put("customWorkspaces", customSpaces)

        val rlArr = JSONArray()
        state.readingList.forEach { rl ->
            rlArr.put(
                JSONObject()
                    .put("id", rl.id)
                    .put("title", rl.title)
                    .put("url", rl.url)
                    .put("savedAt", rl.savedAt)
                    .put("htmlFileName", rl.htmlFileName)
            )
        }
        root.put("readingList", rlArr)

        val loginsArr = JSONArray()
        state.passwordVault?.entries?.forEach { e ->
            loginsArr.put(
                JSONObject()
                    .put("origin", e.origin)
                    .put("username", e.username)
                    .put("password", e.password)
                    .put("totpSecret", e.totpSecret)
            )
        }
        root.put("vaultLogins", loginsArr)

        val profArr = JSONArray()
        state.profileManager?.profiles?.forEach { p ->
            profArr.put(
                JSONObject()
                    .put("id", p.id)
                    .put("name", p.name)
                    .put("colorHex", p.colorHex)
                    .put("requireBiometric", p.requireBiometric)
            )
        }
        root.put("profiles", profArr)

        // Schema v3 additions: session templates, site permissions, and custom search bangs
        state.settings?.let { s ->
            root.put("sessionTemplatesEncoded", s.sessionTemplatesJson)
            root.put("sitePermissionsJson", s.sitePermissionsJson)
            root.put("customBangsJson", s.customBangsJson)
        }
        return root.toString()
    }

    fun mergeSnapshotJson(state: TabYouState, json: String) {
        val root = JSONObject(json)
        val bms = root.optJSONArray("bookmarks")
        if (bms != null) {
            val existingUrls = state.bookmarks.map { it.url }.toMutableSet()
            for (i in 0 until bms.length()) {
                val obj = bms.getJSONObject(i)
                val url = obj.optString("url", "")
                if (url.isNotBlank() && existingUrls.add(url)) {
                    state.bookmarks.add(
                        BookmarkItem(
                            id = obj.optString("id"),
                            title = obj.optString("title", url),
                            url = url,
                            createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                        )
                    )
                }
            }
            storage.saveBookmarks(state.bookmarks)
        }

        val scripts = root.optJSONArray("userScripts")
        if (scripts != null) {
            val existingIds = state.userScripts.map { it.id }.toMutableSet()
            for (i in 0 until scripts.length()) {
                val obj = scripts.getJSONObject(i)
                val id = obj.optString("id", "")
                if (id.isNotBlank() && existingIds.add(id)) {
                    state.userScripts.add(
                        UserScriptRule(
                            id = id,
                            hostPattern = obj.optString("hostPattern", "*"),
                            css = obj.optString("css", ""),
                            js = obj.optString("js", ""),
                            enabled = obj.optBoolean("enabled", true)
                        )
                    )
                }
            }
            storage.saveUserScripts(state.userScripts)
        }

        val tiles = root.optJSONArray("speedDialTiles")
        if (tiles != null) {
            val existingTileUrls = state.speedDialTiles.map { it.url }.toMutableSet()
            for (i in 0 until tiles.length()) {
                val obj = tiles.getJSONObject(i)
                val url = obj.optString("url", "")
                if (url.isNotBlank() && existingTileUrls.add(url)) {
                    state.speedDialTiles.add(
                        SpeedDialTile(
                            id = obj.optString("id"),
                            title = obj.optString("title", url),
                            url = url
                        )
                    )
                }
            }
            storage.saveSpeedDialTiles(state.speedDialTiles)
        }

        val customSpaces = root.optJSONArray("customWorkspaces")
        if (customSpaces != null) {
            val existingWsIds = state.workspaces.map { it.id }.toMutableSet()
            for (i in 0 until customSpaces.length()) {
                val obj = customSpaces.getJSONObject(i)
                val id = obj.optString("id", "")
                if (id.isNotBlank() && existingWsIds.add(id)) {
                    state.workspaces.add(
                        WorkspaceProfile(
                            id = id,
                            name = obj.optString("name", "Workspace"),
                            contextId = obj.optString("contextId", "tabyou-$id"),
                            isPrivate = obj.optBoolean("isPrivate", false),
                            colorHex = obj.optLong("colorHex", 0xFF4C8DFF)
                        )
                    )
                }
            }
            storage.saveCustomWorkspaces(state.workspaces.filter { it.id !in setOf("default", "work", "private") })
        }

        val rlArr = root.optJSONArray("readingList")
        if (rlArr != null) {
            val existingRlUrls = state.readingList.map { it.url }.toMutableSet()
            for (i in 0 until rlArr.length()) {
                val obj = rlArr.getJSONObject(i)
                val url = obj.optString("url", "")
                if (url.isNotBlank() && existingRlUrls.add(url)) {
                    state.readingList.add(
                        ReadingListItem(
                            id = obj.optString("id"),
                            title = obj.optString("title", url),
                            url = url,
                            savedAt = obj.optLong("savedAt", System.currentTimeMillis()),
                            htmlFileName = obj.optString("htmlFileName", "")
                        )
                    )
                }
            }
            storage.saveReadingList(state.readingList)
        }

        val loginsArr = root.optJSONArray("vaultLogins")
        if (loginsArr != null) {
            for (i in 0 until loginsArr.length()) {
                val obj = loginsArr.getJSONObject(i)
                val origin = obj.optString("origin", "")
                val user = obj.optString("username", "")
                val pass = obj.optString("password", "")
                val totp = obj.optString("totpSecret", "")
                if (origin.isNotBlank() && user.isNotBlank() && pass.isNotBlank()) {
                    state.passwordVault?.addOrUpdateEntry(origin, user, pass, totp)
                }
            }
        }

        val profArr = root.optJSONArray("profiles")
        val pm = state.profileManager
        if (profArr != null && pm != null) {
            val existingNames = pm.profiles.map { it.name.lowercase() }.toMutableSet()
            for (i in 0 until profArr.length()) {
                val obj = profArr.getJSONObject(i)
                val name = obj.optString("name", "")
                if (name.isNotBlank() && existingNames.add(name.lowercase())) {
                    pm.createProfile(
                        name = name,
                        colorHex = obj.optLong("colorHex", 0xFF4C8DFFL),
                        requireBiometric = obj.optBoolean("requireBiometric", false)
                    )
                }
            }
        }

        // Schema v3 conflict-free merges (backward-compatible with v1/v2 blobs)
        val settings = state.settings
        if (settings != null) {
            val remoteTplEncoded = root.optString("sessionTemplatesEncoded", "")
            if (remoteTplEncoded.isNotBlank()) {
                val remoteTpls = SessionTemplateCodec.decode(remoteTplEncoded)
                val existingKeys = settings.getSessionTemplates()
                    .map { "${it.name.lowercase()}\u0000${it.urls.joinToString(",")}" }
                    .toMutableSet()
                remoteTpls.forEach { tpl ->
                    val key = "${tpl.name.lowercase()}\u0000${tpl.urls.joinToString(",")}"
                    if (existingKeys.add(key)) {
                        settings.saveSessionTemplate(tpl.name, tpl.urls)
                    }
                }
            }

            val remotePermsStr = root.optString("sitePermissionsJson", "")
            if (remotePermsStr.isNotBlank()) {
                runCatching {
                    val remotePerms = JSONObject(remotePermsStr)
                    remotePerms.keys().forEach { host ->
                        val siteObj = remotePerms.optJSONObject(host) ?: return@forEach
                        SitePermissionType.entries.forEach { pType ->
                            val rawMode = siteObj.optString(pType.key, "")
                            if (rawMode.isNotBlank() && settings.getSitePermission(host, pType) == SitePermissionMode.ASK) {
                                val mode = SitePermissionMode.entries.firstOrNull { it.name == rawMode }
                                if (mode != null && mode != SitePermissionMode.ASK) {
                                    settings.setSitePermission(host, pType, mode)
                                }
                            }
                        }
                    }
                }
            }

            val remoteBangsStr = root.optString("customBangsJson", "")
            if (remoteBangsStr.isNotBlank()) {
                runCatching {
                    val remoteBangs = JSONObject(remoteBangsStr)
                    val existing = settings.getCustomBangsMap()
                    remoteBangs.keys().forEach { bang ->
                        val tpl = remoteBangs.optString(bang, "")
                        if (tpl.isNotBlank() && !existing.containsKey(bang.lowercase())) {
                            settings.setCustomBang(bang, tpl)
                        }
                    }
                }
            }
        }
    }

    fun computeSnapshotDiff(state: TabYouState, json: String): SyncDiffSummary = runCatching {
        val root = JSONObject(json)
        val remoteBookmarks = buildSet {
            val arr = root.optJSONArray("bookmarks") ?: return@buildSet
            for (i in 0 until arr.length()) add(arr.getJSONObject(i).optString("url", ""))
        }
        val remoteLogins = buildSet {
            val arr = root.optJSONArray("vaultLogins") ?: return@buildSet
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val o = obj.optString("origin", "")
                val u = obj.optString("username", "")
                if (o.isNotBlank() && u.isNotBlank()) add("$o\u0000$u")
            }
        }
        val remoteProfiles = buildSet {
            val arr = root.optJSONArray("profiles") ?: return@buildSet
            for (i in 0 until arr.length()) add(arr.getJSONObject(i).optString("name", ""))
        }
        val remoteTemplates = SessionTemplateCodec.decode(root.optString("sessionTemplatesEncoded", ""))
            .map { "${it.name.lowercase()}\u0000${it.urls.joinToString(",")}" }.toSet()
        val remoteBangs = buildSet {
            val raw = root.optString("customBangsJson", "")
            if (raw.isNotBlank()) {
                val obj = JSONObject(raw)
                obj.keys().forEach { add(it.lowercase()) }
            }
        }
        val settings = state.settings
        SyncDiffCalculator.compute(
            localBookmarkUrls = state.bookmarks.map { it.url }.toSet(),
            remoteBookmarkUrls = remoteBookmarks,
            localLoginKeys = state.passwordVault?.entries?.map { "${it.origin}\u0000${it.username}" }?.toSet().orEmpty(),
            remoteLoginKeys = remoteLogins,
            localProfileNames = state.profileManager?.profiles?.map { it.name }?.toSet().orEmpty(),
            remoteProfileNames = remoteProfiles,
            localTemplateKeys = settings?.getSessionTemplates()?.map { "${it.name.lowercase()}\u0000${it.urls.joinToString(",")}" }?.toSet().orEmpty(),
            remoteTemplateKeys = remoteTemplates,
            localBangs = settings?.getCustomBangsMap()?.keys.orEmpty(),
            remoteBangs = remoteBangs
        )
    }.getOrDefault(SyncDiffSummary())

    suspend fun exportToSaf(uri: Uri, passphrase: String, state: TabYouState): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val jsonBytes = exportSnapshotJson(state).toByteArray(StandardCharsets.UTF_8)
                val encrypted = VaultCrypto.encrypt(jsonBytes, passphrase)
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(encrypted)
                } ?: error("Could not open SAF output stream")
                "Exported encrypted vault (${encrypted.size} bytes)"
            }
        }

    suspend fun importFromSaf(uri: Uri, passphrase: String, state: TabYouState): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val encrypted = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    ?: error("Could not read SAF file")
                val plaintext = VaultCrypto.decrypt(encrypted, passphrase)
                val json = String(plaintext, StandardCharsets.UTF_8)
                val diff = computeSnapshotDiff(state, json)
                withContext(Dispatchers.Main) {
                    mergeSnapshotJson(state, json)
                }
                "Imported vault — ${diff.formatSummary()}"
            }
        }

    suspend fun syncWebDav(
        baseUrl: String,
        username: String,
        password: String,
        passphrase: String,
        state: TabYouState
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val safeBaseUrl = requireHttpsSyncUrl(baseUrl)
            val targetUrl = safeBaseUrl.trimEnd('/') + "/" + VAULT_FILENAME
            val authHeader = "Basic " + Base64.encodeToString(
                "$username:$password".toByteArray(StandardCharsets.UTF_8),
                Base64.NO_WRAP
            )

            // 1. Pull remote vault if present (HTTPS-only, manual redirect validation)
            var getUrl = targetUrl
            var getRedirects = 0
            var getConn: HttpURLConnection
            while (true) {
                getConn = (URL(getUrl).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    instanceFollowRedirects = false
                    setRequestProperty("Authorization", authHeader)
                    connectTimeout = 15000
                    readTimeout = 15000
                }
                val code = getConn.responseCode
                if (code in setOf(301, 302, 303, 307, 308)) {
                    val location = getConn.getHeaderField("Location")
                    getConn.disconnect()
                    require(++getRedirects <= MAX_HTTPS_REDIRECTS) { "Too many WebDAV redirects" }
                    getUrl = resolveHttpsRedirect(getUrl, location)
                    continue
                }
                if (code in 200..299) {
                    val remoteBytes = getConn.inputStream.use { it.readBytes() }
                    val remoteJson = String(VaultCrypto.decrypt(remoteBytes, passphrase), StandardCharsets.UTF_8)
                    withContext(Dispatchers.Main) {
                        mergeSnapshotJson(state, remoteJson)
                    }
                }
                getConn.disconnect()
                break
            }

            // 2. Push merged encrypted vault (HTTPS-only, reject cross-scheme redirects)
            val mergedBytes = VaultCrypto.encrypt(
                exportSnapshotJson(state).toByteArray(StandardCharsets.UTF_8),
                passphrase
            )
            var putUrl = targetUrl
            var putRedirects = 0
            val putCode: Int
            while (true) {
                val putConn = (URL(putUrl).openConnection() as HttpURLConnection).apply {
                    requestMethod = "PUT"
                    instanceFollowRedirects = false
                    doOutput = true
                    setRequestProperty("Authorization", authHeader)
                    setRequestProperty("Content-Type", "application/octet-stream")
                    connectTimeout = 15000
                    readTimeout = 15000
                }
                putConn.outputStream.use { it.write(mergedBytes) }
                val code = putConn.responseCode
                if (code in setOf(301, 302, 303, 307, 308)) {
                    val location = putConn.getHeaderField("Location")
                    putConn.disconnect()
                    require(++putRedirects <= MAX_HTTPS_REDIRECTS) { "Too many WebDAV redirects" }
                    putUrl = resolveHttpsRedirect(putUrl, location)
                    continue
                }
                putCode = code
                putConn.disconnect()
                break
            }
            require(putCode in 200..299) { "WebDAV PUT failed with HTTP $putCode" }
            "WebDAV sync complete (${mergedBytes.size} bytes)"
        }
    }

    suspend fun syncGit(
        repoUrl: String,
        pat: String,
        passphrase: String,
        state: TabYouState
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val safeRepoUrl = requireHttpsSyncUrl(repoUrl)
            val repoDir = File(context.filesDir, "sync_git_repo")
            val creds = UsernamePasswordCredentialsProvider("git", pat)

            val git = if (File(repoDir, ".git").exists()) {
                Git.open(repoDir).also { g ->
                    val remoteUrl = g.repository.config.getString("remote", "origin", "url").orEmpty()
                    requireHttpsSyncUrl(remoteUrl)
                    g.pull().setCredentialsProvider(creds).call()
                }
            } else {
                repoDir.deleteRecursively()
                Git.cloneRepository()
                    .setURI(safeRepoUrl)
                    .setDirectory(repoDir)
                    .setCredentialsProvider(creds)
                    .call()
            }

            git.use { g ->
                val vaultFile = File(repoDir, VAULT_FILENAME)
                if (vaultFile.exists()) {
                    val remoteJson = String(
                        VaultCrypto.decrypt(vaultFile.readBytes(), passphrase),
                        StandardCharsets.UTF_8
                    )
                    withContext(Dispatchers.Main) {
                        mergeSnapshotJson(state, remoteJson)
                    }
                }

                val encrypted = VaultCrypto.encrypt(
                    exportSnapshotJson(state).toByteArray(StandardCharsets.UTF_8),
                    passphrase
                )
                vaultFile.writeBytes(encrypted)
                g.add().addFilepattern(VAULT_FILENAME).call()
                g.commit()
                    .setMessage("chore(sync): update encrypted TabYou vault")
                    .setAuthor("TabYou", "sync@tabyou.local")
                    .call()
                g.push().setCredentialsProvider(creds).call()
            }
            "Git encrypted sync complete"
        }
    }
}
