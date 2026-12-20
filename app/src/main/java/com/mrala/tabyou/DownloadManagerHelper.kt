package com.mrala.tabyou

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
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
        val entry = DownloadEntry(
            id = id,
            fileName = fileName,
            url = sourceUrl,
            destinationLabel = if (!downloadFolderUri.isNullOrBlank()) "SAF Folder" else profileDownloadSubfolder(profileId),
            status = "Downloading…",
            mimeType = mimeType
        )
        downloads.add(0, entry)
        Handler(Looper.getMainLooper()).post {
            Toast.makeText(context, "Downloading $fileName…", Toast.LENGTH_SHORT).show()
        }

        CoroutineScope(Dispatchers.IO).launch {
            var writtenBytes = 0L
            var savedUri: String? = null
            val resultStatus = runCatching {
                val safUriStr = downloadFolderUri?.takeIf { it.isNotBlank() }
                if (safUriStr != null) {
                    val tree = DocumentFile.fromTreeUri(context, Uri.parse(safUriStr))
                        ?: error("Invalid SAF folder")
                    val doc = tree.createFile(mimeType, fileName)
                        ?: error("Could not create SAF file")
                    context.contentResolver.openOutputStream(doc.uri)?.use { out ->
                        writtenBytes = input.copyTo(out)
                    } ?: error("Cannot open SAF output stream")
                    savedUri = doc.uri.toString()
                } else {
                    val dir = File(context.getExternalFilesDir(null), profileDownloadSubfolder(profileId)).apply { mkdirs() }
                    val outFile = File(dir, fileName)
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

            val idx = downloads.indexOfFirst { it.id == id }
            if (idx >= 0) {
                downloads[idx] = downloads[idx].copy(
                    status = resultStatus,
                    bytesWritten = writtenBytes,
                    localUri = savedUri
                )
            }
            Handler(Looper.getMainLooper()).post {
                val msg = if (resultStatus == "Completed") "Downloaded $fileName" else "Download failed: $fileName"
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
    }

    fun clearCompleted() {
        downloads.removeAll { !it.status.startsWith("Downloading") }
    }

    companion object {
        /** Computes the isolated app-private download subfolder path for [profileId]. */
        fun profileDownloadSubfolder(profileId: String): String {
            val clean = profileId.trim().replace(Regex("[^a-zA-Z0-9_-]"), "_")
            return if (clean.isBlank() || clean == "default") "Downloads" else "Downloads/profile_$clean"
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
