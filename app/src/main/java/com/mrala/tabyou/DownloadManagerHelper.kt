package com.mrala.tabyou

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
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
    val status: String
)

/**
 * Handles file downloads from GeckoView [WebResponse] streams into a user-selected SAF folder
 * (or app-private Downloads fallback if no SAF folder has been picked yet).
 */
class DownloadManagerHelper(
    private val context: Context,
    private val storage: WorkspaceStorage
) {
    val downloads = mutableStateListOf<DownloadEntry>()
    var downloadFolderUri by mutableStateOf(storage.loadDownloadFolderUri())
        private set

    fun setSafFolder(uri: Uri) {
        downloadFolderUri = uri.toString()
        storage.saveDownloadFolderUri(uri.toString())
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
            destinationLabel = if (downloadFolderUri != null) "SAF Folder" else "App Downloads",
            status = "Downloading…"
        )
        downloads.add(0, entry)

        CoroutineScope(Dispatchers.IO).launch {
            val resultStatus = runCatching {
                val safUriStr = downloadFolderUri
                if (safUriStr != null) {
                    val tree = DocumentFile.fromTreeUri(context, Uri.parse(safUriStr))
                        ?: error("Invalid SAF folder")
                    val doc = tree.createFile(mimeType, fileName)
                        ?: error("Could not create SAF file")
                    context.contentResolver.openOutputStream(doc.uri)?.use { out ->
                        input.copyTo(out)
                    } ?: error("Cannot open SAF output stream")
                } else {
                    val dir = File(context.getExternalFilesDir(null), "Downloads").apply { mkdirs() }
                    File(dir, fileName).outputStream().use { out ->
                        input.copyTo(out)
                    }
                }
                "Completed"
            }.getOrElse { err ->
                "Failed: ${err.message ?: "error"}"
            }

            val idx = downloads.indexOfFirst { it.id == id }
            if (idx >= 0) {
                downloads[idx] = downloads[idx].copy(status = resultStatus)
            }
        }
    }

    fun clearCompleted() {
        downloads.removeAll { !it.status.startsWith("Downloading") }
    }

    companion object {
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
