package com.mrala.tabyou

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.speech.tts.TextToSpeech
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import java.util.Locale

/**
 * Pure-Kotlin helpers for Enhanced Reader Mode styling and reading-time estimates.
 */
object ReaderTools {
    fun estimateReadingMinutes(text: String, wordsPerMinute: Int = 200): Int {
        val words = text.trim().split(Regex("\\s+")).count { it.isNotBlank() }
        if (words == 0) return 0
        val wpm = wordsPerMinute.coerceAtLeast(60)
        return ((words + wpm - 1) / wpm).coerceAtLeast(1)
    }

    fun nextReadAloudRate(current: Float): Float = when {
        current < 1.0f -> 1.0f
        current < 1.25f -> 1.25f
        current < 1.5f -> 1.5f
        current < 2.0f -> 2.0f
        else -> 0.8f
    }

    fun nextLineHeight(current: Float): Float = when {
        current < 1.55f -> 1.65f
        current < 1.85f -> 2.0f
        else -> 1.4f
    }

    fun nextColumnWidth(current: Int): Int = when {
        current < 60 -> 68
        current < 78 -> 84
        else -> 54
    }

    fun buildReaderStyleJs(
        fontFamily: String = "sans-serif",
        fontSizePx: Int = 18,
        lineHeight: Float = 1.65f,
        maxWidthCh: Int = 68
    ): String {
        val safeFont = when (fontFamily.lowercase()) {
            "serif" -> "Georgia, serif"
            "mono", "monospace" -> "monospace"
            else -> "system-ui, -apple-system, sans-serif"
        }
        val size = fontSizePx.coerceIn(13, 30)
        val lh = lineHeight.coerceIn(1.2f, 2.4f)
        val width = maxWidthCh.coerceIn(45, 95)
        return """
            (function(){
              try {
                var r = document.getElementById('tabyou-reader-root') || document.body;
                r.style.fontFamily = '$safeFont';
                r.style.fontSize = '${size}px';
                r.style.lineHeight = '$lh';
                r.style.maxWidth = '${width}ch';
                r.style.margin = '0 auto';
              } catch (_) {}
            })();
        """.trimIndent()
    }
}

/**
 * Posts a compact Android notification while a TabYou tab is playing audio,
 * allowing quick jump back into the browser from the shade or lockscreen.
 */
class MediaNotificationHelper(private val context: Context) {
    companion object {
        const val CHANNEL_ID = "tabyou_media"
        private const val NOTIF_ID = 4201
    }

    init {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        if (nm != null && nm.getNotificationChannel(CHANNEL_ID) == null) {
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, context.getString(R.string.notif_media_channel), NotificationManager.IMPORTANCE_LOW).apply {
                    description = context.getString(R.string.notif_media_channel_desc)
                }
            )
        }
    }

    private fun canNotify(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
        } else true

    fun showPlaying(title: String, host: String) {
        if (!canNotify()) return
        runCatching {
            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pi = PendingIntent.getActivity(
                context,
                NOTIF_ID,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val notif = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_media_play)
                .setContentTitle(title.ifBlank { context.getString(R.string.notif_media_playing) })
                .setContentText(host.ifBlank { context.getString(R.string.notif_media_sub) })
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setContentIntent(pi)
                .build()
            NotificationManagerCompat.from(context).notify(NOTIF_ID, notif)
        }
    }

    fun clear() {
        runCatching {
            NotificationManagerCompat.from(context).cancel(NOTIF_ID)
        }
    }
}

/**
 * Lightweight Android [TextToSpeech] wrapper for Reader Mode Read Aloud.
 */
class ReadAloudHelper(context: Context) {
    private var tts: TextToSpeech? = null
    private var ready = false
    var isSpeaking by mutableStateOf(false)
        private set

    init {
        runCatching {
            tts = TextToSpeech(context.applicationContext) { status ->
                ready = status == TextToSpeech.SUCCESS
                if (ready) {
                    tts?.language = Locale.getDefault()
                }
            }
        }
    }

    fun speak(text: String, rate: Float = 1.0f) {
        val clean = text.trim()
        if (!ready || clean.isEmpty()) return
        runCatching {
            tts?.setSpeechRate(rate.coerceIn(0.6f, 2.0f))
            tts?.speak(clean.take(3800), TextToSpeech.QUEUE_FLUSH, null, "tabyou_read_aloud")
            isSpeaking = true
        }
    }

    fun stop() {
        runCatching { tts?.stop() }
        isSpeaking = false
    }

    fun shutdown() {
        stop()
        runCatching { tts?.shutdown() }
        tts = null
    }
}
