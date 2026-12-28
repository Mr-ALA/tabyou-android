package com.mrala.tabyou

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.documentfile.provider.DocumentFile
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.mozilla.geckoview.WebResponse
import java.io.File
import java.io.InputStream
import java.util.UUID

data class DownloadEntry(
    val id: String = UUID.randomUUID().toString(),
    val fileName: String,
    val url: String,
    val destinationLabel: String,
    val status: String,
    val mimeType: String = "application/octet-stream",
    val bytesWritten: Long = 0L,
    val localUri: String? = null
)

/**
 * Handles file downloads from GeckoView [WebResponse] streams into a user-selected SAF folder
 * (or app-private Downloads fallback if no SAF folder has been picked yet).
 */
class DownloadManagerHelper(
    private val context: Context,
    private val storage: WorkspaceStorage,
    val profileId: String = "default"
) {
    val downloads = mutableStateListOf<DownloadEntry>()
    var downloadFolderUri by mutableStateOf(storage.loadDownloadFolderUri())
        private set

    init {
        ensureNotificationChannel()
        val restored = DownloadHistoryCodec.decode(storage.loadDownloadsHistory())
        if (restored.isNotEmpty()) {
            downloads.addAll(restored)
        }
    }

    private fun persistDownloads() {
        storage.saveDownloadsHistory(DownloadHistoryCodec.encode(downloads.toList()))
    }

    private fun ensureNotificationChannel() {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        if (nm.getNotificationChannel(DOWNLOAD_CHANNEL_ID) == null) {
            val channel = NotificationChannel(
                DOWNLOAD_CHANNEL_ID,
                context.getString(R.string.notif_downloads_channel),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = context.getString(R.string.notif_downloads_channel_desc)
            }
            nm.createNotificationChannel(channel)
        }
    }

    private fun canPostNotifications(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    private fun postProgressNotification(notifId: Int, fileName: String) {
        if (!canPostNotifications()) return
        runCatching {
            val notif = NotificationCompat.Builder(context, DOWNLOAD_CHANNEL_ID)
                .setSmallIcon(android.R.drawable.stat_sys_download)
                .setContentTitle(context.getString(R.string.notif_downloading_title))
                .setContentText(fileName)
                .setOngoing(true)
                .setProgress(0, 0, true)
                .setOnlyAlertOnce(true)
                .build()
            NotificationManagerCompat.from(context).notify(notifId, notif)
        }
    }

    private fun postFinishedNotification(notifId: Int, entry: DownloadEntry, completed: Boolean) {
        if (!canPostNotifications()) return
        runCatching {
            val builder = NotificationCompat.Builder(context, DOWNLOAD_CHANNEL_ID)
                .setSmallIcon(
                    if (completed) android.R.drawable.stat_sys_download_done
                    else android.R.drawable.stat_notify_error
                )
                .setContentTitle(context.getString(if (completed) R.string.notif_download_complete else R.string.notif_download_failed))
                .setContentText(entry.fileName)
                .setAutoCancel(true)
                .setOngoing(false)
                .setProgress(0, 0, false)
            if (completed && !entry.localUri.isNullOrBlank()) {
                val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(Uri.parse(entry.localUri), entry.mimeType.ifBlank { "*/*" })
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                val pi = PendingIntent.getActivity(
                    context,
                    notifId,
                    viewIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                builder.setContentIntent(pi)
            }
            NotificationManagerCompat.from(context).notify(notifId, builder.build())
        }
    }

    fun setSafFolder(uri: Uri) {
        downloadFolderUri = uri.toString()
        storage.saveDownloadFolderUri(uri.toString())
    }

    fun clearSafFolder() {
        downloadFolderUri = null
        storage.saveDownloadFolderUri("")
    }

    fun enqueueWebResponse(response: WebResponse) {
        val rawName = extractFileName(response.uri, response.headers["Content-Disposition"])
        val mimeType = response.headers["Content-Type"]?.substringBefore(';')?.trim()
            ?: "application/octet-stream"
        val input = response.body ?: return
        saveInputStream(rawName, mimeType, response.uri, input)
    }

    fun saveInputStream(
        fileName: String,
        mimeType: String,
        sourceUrl: String,
        input: InputStream
    ) {
        val id = UUID.randomUUID().toString()
        val notifId = (id.hashCode() and 0x7FFFFFFF).coerceAtLeast(1000)
        val existingNames = downloads.map { it.fileName }.toSet()
        val safeFileName = deduplicateFileName(existingNames, fileName)
        val entry = DownloadEntry(
            id = id,
            fileName = safeFileName,
            url = sourceUrl,
            destinationLabel = if (!downloadFolderUri.isNullOrBlank()) "SAF Folder" else profileDownloadSubfolder(profileId),
            status = "Downloading…",
            mimeType = mimeType
        )
        downloads.add(0, entry)
        persistDownloads()
        postProgressNotification(notifId, safeFileName)
        Handler(Looper.getMainLooper()).post {
            Toast.makeText(context, context.getString(R.string.toast_downloading_file, safeFileName), Toast.LENGTH_SHORT).show()
        }

        CoroutineScope(Dispatchers.IO).launch {
            var writtenBytes = 0L
            var savedUri: String? = null
            val resultStatus = runCatching {
                val safUriStr = downloadFolderUri?.takeIf { it.isNotBlank() }
                if (safUriStr != null) {
                    val tree = DocumentFile.fromTreeUri(context, Uri.parse(safUriStr))
                        ?: error("Invalid SAF folder")
                    val doc = tree.createFile(mimeType, safeFileName)
                        ?: error("Could not create SAF file")
                    context.contentResolver.openOutputStream(doc.uri)?.use { out ->
                        writtenBytes = input.copyTo(out)
                    } ?: error("Cannot open SAF output stream")
                    savedUri = doc.uri.toString()
                } else {
                    val dir = File(context.getExternalFilesDir(null), profileDownloadSubfolder(profileId)).apply { mkdirs() }
                    val outFile = File(dir, safeFileName)
                    outFile.outputStream().use { out ->
                        writtenBytes = input.copyTo(out)
                    }
                    savedUri = runCatching {
                        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile).toString()
                    }.getOrNull()
                }
                "Completed"
            }.getOrElse { err ->
                "Failed: ${err.message ?: "error"}"
            }

            val updated = entry.copy(
                status = resultStatus,
                bytesWritten = writtenBytes,
                localUri = savedUri
            )
            val idx = downloads.indexOfFirst { it.id == id }
            if (idx >= 0) {
                downloads[idx] = updated
            }
            persistDownloads()
            postFinishedNotification(notifId, updated, completed = resultStatus == "Completed")
            Handler(Looper.getMainLooper()).post {
                val msg = if (resultStatus == "Completed") "Downloaded $safeFileName" else "Download failed: $safeFileName"
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun openDownload(entry: DownloadEntry): Boolean {
        val uriStr = entry.localUri ?: return false
        return runCatching {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(Uri.parse(uriStr), entry.mimeType.ifBlank { "*/*" })
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun shareDownload(entry: DownloadEntry): Boolean {
        val uriStr = entry.localUri ?: return false
        return runCatching {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = entry.mimeType.ifBlank { "*/*" }
                putExtra(Intent.EXTRA_STREAM, Uri.parse(uriStr))
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(shareIntent, "Share ${entry.fileName}").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            true
        }.getOrDefault(false)
    }

    fun deleteDownload(entry: DownloadEntry, deleteFile: Boolean = true) {
        downloads.removeAll { it.id == entry.id }
        if (deleteFile) {
            runCatching {
                val dir = File(context.getExternalFilesDir(null), profileDownloadSubfolder(profileId))
                val f = File(dir, entry.fileName)
                if (f.exists()) f.delete()
            }
        }
        persistDownloads()
    }

    /** Removes completed app-private download records whose underlying file is no longer on disk. */
    fun pruneMissingFiles(): Int {
        val dir = File(context.getExternalFilesDir(null), profileDownloadSubfolder(profileId))
        val toRemove = downloads.filter { entry ->
            entry.status == "Completed" &&
                entry.destinationLabel != "SAF Folder" &&
                !File(dir, entry.fileName).exists()
        }
        if (toRemove.isNotEmpty()) {
            downloads.removeAll(toRemove.toSet())
            persistDownloads()
        }
        return toRemove.size
    }

    fun clearCompleted() {
        downloads.removeAll { !it.status.startsWith("Downloading") }
        persistDownloads()
    }

    enum class DownloadFileKind { IMAGE, VIDEO, AUDIO, PDF, ARCHIVE, APK, DOCUMENT, FILE }

    companion object {
        fun classifyFile(fileName: String, mimeType: String = ""): DownloadFileKind {
            val mime = mimeType.trim().lowercase()
            val ext = fileName.trim().lowercase().substringAfterLast('.', "")
            return when {
                mime.startsWith("image/") || ext in setOf("png", "jpg", "jpeg", "gif", "webp", "svg", "avif") -> DownloadFileKind.IMAGE
                mime.startsWith("video/") || ext in setOf("mp4", "mkv", "webm", "mov", "avi") -> DownloadFileKind.VIDEO
                mime.startsWith("audio/") || ext in setOf("mp3", "m4a", "wav", "flac", "ogg", "opus") -> DownloadFileKind.AUDIO
                mime == "application/pdf" || ext == "pdf" -> DownloadFileKind.PDF
                mime == "application/vnd.android.package-archive" || ext == "apk" -> DownloadFileKind.APK
                ext in setOf("zip", "rar", "7z", "tar", "gz", "xz") || mime.contains("zip") || mime.contains("compressed") -> DownloadFileKind.ARCHIVE
                ext in setOf("doc", "docx", "txt", "md", "csv", "xls", "xlsx", "ppt", "pptx", "json", "xml", "html") || mime.startsWith("text/") -> DownloadFileKind.DOCUMENT
                else -> DownloadFileKind.FILE
            }
        }
        const val DOWNLOAD_CHANNEL_ID = "tabyou_downloads"

        /** Computes the isolated app-private download subfolder path for [profileId]. */
        fun profileDownloadSubfolder(profileId: String): String {
            val clean = profileId.trim().replace(Regex("[^a-zA-Z0-9_-]"), "_")
            return if (clean.isBlank() || clean == "default") "Downloads" else "Downloads/profile_$clean"
        }

        /** Deduplicates [rawName] against [existingNames] by appending ` (1)`, ` (2)`, etc. */
        fun deduplicateFileName(existingNames: Set<String>, rawName: String): String {
            val clean = rawName.trim().ifBlank { "download.bin" }
            if (clean !in existingNames) return clean
            val dotIdx = clean.lastIndexOf('.')
            val base = if (dotIdx > 0) clean.substring(0, dotIdx) else clean
            val ext = if (dotIdx > 0) clean.substring(dotIdx) else ""
            var i = 1
            while ("$base ($i)$ext" in existingNames) i++
            return "$base ($i)$ext"
        }

        fun formatSize(bytes: Long): String {
            if (bytes <= 0L) return ""
            return when {
                bytes < 1024L -> "$bytes B"
                bytes < 1024L * 1024L -> "${bytes / 1024L} KB"
                else -> String.format("%.1f MB", bytes / (1024f * 1024f))
            }
        }

        fun extractFileName(url: String, contentDisposition: String?): String {
            if (!contentDisposition.isNullOrBlank()) {
                val match = Regex("""filename="?([^";]+)"?""", RegexOption.IGNORE_CASE)
                    .find(contentDisposition)
                val name = match?.groupValues?.getOrNull(1)?.trim()
                if (!name.isNullOrBlank()) return name
            }
            val pathPart = url.substringBefore('?').substringBefore('#').substringAfterLast('/')
            return if (pathPart.isNotBlank() && pathPart.contains('.')) pathPart else "download_${System.currentTimeMillis()}.bin"
        }
    }
}

/**
 * Pure-Kotlin Base64 line codec for persisting [DownloadEntry] records per profile
 * (avoids unmocked Android `org.json` stubs in JVM unit tests).
 */
object DownloadHistoryCodec {
    private fun enc(s: String): String =
        java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(s.toByteArray(Charsets.UTF_8))

    private fun dec(s: String): String =
        String(java.util.Base64.getUrlDecoder().decode(s), Charsets.UTF_8)

    fun encode(entries: List<DownloadEntry>): String =
        entries.take(200).joinToString("\n") { e ->
            listOf(
                enc(e.id),
                enc(e.fileName),
                enc(e.url),
                enc(e.destinationLabel),
                enc(if (e.status.startsWith("Downloading")) "Failed: interrupted" else e.status),
                enc(e.mimeType),
                e.bytesWritten.toString(),
                enc(e.localUri.orEmpty())
            ).joinToString("|")
        }

    fun decode(raw: String): List<DownloadEntry> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            raw.lineSequence()
                .filter { it.isNotBlank() }
                .mapNotNull { line ->
                    val parts = line.split('|')
                    if (parts.size < 8) return@mapNotNull null
                    DownloadEntry(
                        id = dec(parts[0]),
                        fileName = dec(parts[1]),
                        url = dec(parts[2]),
                        destinationLabel = dec(parts[3]),
                        status = dec(parts[4]),
                        mimeType = dec(parts[5]),
                        bytesWritten = parts[6].toLongOrNull() ?: 0L,
                        localUri = dec(parts[7]).ifBlank { null }
                    )
                }
                .toList()
        }.getOrDefault(emptyList())
    }
}
