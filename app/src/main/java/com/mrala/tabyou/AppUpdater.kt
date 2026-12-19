package com.mrala.tabyou

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

data class ReleaseInfo(
    val tagName: String,
    val apkDownloadUrl: String?,
    val notes: String
)

/**
 * Pure semantic-version comparator for v0.0.x and standard semver tags.
 */
object VersionHelper {
    fun isNewerVersion(current: String, latestTag: String): Boolean {
        val curParts = parseParts(current)
        val latParts = parseParts(latestTag)
        val maxLen = maxOf(curParts.size, latParts.size)
        for (i in 0 until maxLen) {
            val c = curParts.getOrElse(i) { 0 }
            val l = latParts.getOrElse(i) { 0 }
            if (l > c) return true
            if (l < c) return false
        }
        return false
    }

    private fun parseParts(raw: String): List<Int> {
        val clean = raw.trim().removePrefix("v").removePrefix("V").substringBefore('-')
        return clean.split('.').map { it.toIntOrNull() ?: 0 }
    }
}

/**
 * Checks GitHub Releases for newer TabYou APKs and launches Android's package installer.
 */
class AppUpdater(private val context: Context) {
    var isDownloading by mutableStateOf(false)
        private set
    var downloadProgress by mutableFloatStateOf(0f)
        private set

    companion object {
        const val LATEST_RELEASE_API = "https://api.github.com/repos/Mr-ALA/tabyou-android/releases/latest"
    }

    suspend fun checkLatestRelease(): Result<ReleaseInfo> = withContext(Dispatchers.IO) {
        runCatching {
            val conn = (URL(LATEST_RELEASE_API).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "TabYou-Android/${BuildConfig.VERSION_NAME}")
                connectTimeout = 12000
                readTimeout = 12000
            }
            val code = conn.responseCode
            require(code in 200..299) { "GitHub API returned HTTP $code" }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()

            val json = JSONObject(body)
            val tag = json.optString("tag_name", "")
            val notes = json.optString("body", "")
            val assets = json.optJSONArray("assets")
            var apkUrl: String? = null
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val asset = assets.getJSONObject(i)
                    val name = asset.optString("name", "")
                    if (name.endsWith(".apk", ignoreCase = true) && !name.contains("debug", ignoreCase = true)) {
                        apkUrl = asset.optString("browser_download_url", "")
                        break
                    }
                }
            }
            ReleaseInfo(tagName = tag, apkDownloadUrl = apkUrl, notes = notes)
        }
    }

    suspend fun downloadAndInstallApk(apkUrl: String): Result<Unit> = withContext(Dispatchers.IO) {
        withContext(Dispatchers.Main) {
            isDownloading = true
            downloadProgress = 0f
        }
        try {
            runCatching {
                val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
                val apkFile = File(updatesDir, "tabyou-update.apk")

                val conn = (URL(apkUrl).openConnection() as HttpURLConnection).apply {
                    instanceFollowRedirects = true
                    connectTimeout = 15000
                    readTimeout = 30000
                }
                require(conn.responseCode in 200..299) { "Download failed: HTTP ${conn.responseCode}" }
                val totalBytes = conn.contentLengthLong
                var downloaded = 0L
                val buf = ByteArray(8192)
                conn.inputStream.use { input ->
                    apkFile.outputStream().use { out ->
                        while (true) {
                            val read = input.read(buf)
                            if (read <= 0) break
                            out.write(buf, 0, read)
                            downloaded += read
                            if (totalBytes > 0) {
                                val pct = (downloaded.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f)
                                downloadProgress = pct
                            }
                        }
                    }
                }
                conn.disconnect()
                downloadProgress = 1f

                val contentUri = FileProvider.getUriForFile(
                    context,
                    "${BuildConfig.APPLICATION_ID}.fileprovider",
                    apkFile
                )
                val installIntent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(contentUri, "application/vnd.android.package-archive")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                withContext(Dispatchers.Main) {
                    context.startActivity(installIntent)
                }
            }
        } finally {
            withContext(Dispatchers.Main) {
                isDownloading = false
            }
        }
    }
}
