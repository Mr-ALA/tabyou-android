package com.mrala.tabyou

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

class ScheduledVaultSyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        return runCatching {
            val storage = WorkspaceStorage(applicationContext)
            val passwordVault = EncryptedPasswordVault(applicationContext)
            val settings = BrowserSettingsState(applicationContext)
            val backupDir = File(applicationContext.getExternalFilesDir(null), "Backups").apply { mkdirs() }
            val bookmarks = storage.loadBookmarks()
            val history = storage.loadHistory()
            val scripts = storage.loadUserScripts()
            val payload = org.json.JSONObject().apply {
                put("exportedAt", System.currentTimeMillis())
                put("bookmarksCount", bookmarks.size)
                put("historyCount", history.size)
                put("scriptsCount", scripts.size)
                put("vaultLoginsCount", passwordVault.entries.size)
            }.toString()
            val outFile = File(backupDir, "tabyou_scheduled_snapshot.json")
            outFile.writeText(payload)
            val stamp = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
            settings.lastSyncLabel = "Auto-backup: $stamp"
            applicationContext.getSharedPreferences("tabyou_settings", Context.MODE_PRIVATE)
                .edit()
                .putString("last_sync_label", settings.lastSyncLabel)
                .apply()
            Result.success()
        }.getOrElse {
            Result.retry()
        }
    }
}

object VaultSyncScheduler {
    private const val WORK_NAME = "tabyou_scheduled_vault_sync"

    fun schedule(context: Context, intervalHours: Int) {
        val wm = WorkManager.getInstance(context)
        if (intervalHours <= 0) {
            wm.cancelUniqueWork(WORK_NAME)
            return
        }
        val request = PeriodicWorkRequestBuilder<ScheduledVaultSyncWorker>(
            intervalHours.toLong().coerceAtLeast(1L),
            TimeUnit.HOURS
        ).build()
        wm.enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }
}
