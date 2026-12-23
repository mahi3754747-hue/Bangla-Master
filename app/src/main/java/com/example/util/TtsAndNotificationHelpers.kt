package com.example.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import java.io.File
import java.util.Locale

private const val ROOM_CHANNEL_ID = "bangla_master_room_alerts"
private const val ADMIN_CHANNEL_ID = "bangla_master_admin_alerts"

/**
 * BroadcastReceiver allowing users to copy Room ID or Room Password straight from the notification shade
 * just like an OTP code notification.
 */
class CopyActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val label = intent.getStringExtra(EXTRA_LABEL) ?: "Room Info"
        val value = intent.getStringExtra(EXTRA_VALUE).orEmpty()
        if (value.isNotBlank()) {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText(label, value))
            Toast.makeText(context, "$label কপি হয়েছে: $value", Toast.LENGTH_SHORT).show()
        }
    }

    companion object {
        const val EXTRA_LABEL = "extra_copy_label"
        const val EXTRA_VALUE = "extra_copy_value"
    }
}

object RoomNotificationHelper {
    private val roomIdRegex = Regex("""(?i)(?:room\s*id|id)\s*[:=\-#]\s*([A-Za-z0-9]{4,24})""")
    private val roomPassRegex = Regex("""(?i)(?:password|pass|pwd)\s*[:=\-#]\s*([A-Za-z0-9@#_\-]{2,24})""")

    private fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val mgr = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val roomCh = NotificationChannel(
                ROOM_CHANNEL_ID,
                "Room ID & Match Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Instant heads-up alerts with 1-tap Copy Room ID & Copy Password"
                enableVibration(true)
                enableLights(true)
            }
            val adminCh = NotificationChannel(
                ADMIN_CHANNEL_ID,
                "Admin Notices & Rewards",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Important announcements, gifts, rewards, wallet and support alerts"
                enableVibration(true)
                enableLights(true)
            }
            mgr.createNotificationChannel(roomCh)
            mgr.createNotificationChannel(adminCh)
        }
    }

    fun showRoomAlert(
        context: Context,
        notifId: Int,
        title: String,
        body: String,
        roomId: String = "",
        roomPassword: String = ""
    ) = showAdminOrRoomAlert(
        context = context,
        notifId = notifId,
        title = title,
        body = body,
        category = "ROOM",
        roomId = roomId,
        roomPassword = roomPassword
    )

    fun showAdminOrRoomAlert(
        context: Context,
        notifId: Int,
        title: String,
        body: String,
        category: String = "ADMIN",
        roomId: String = "",
        roomPassword: String = ""
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        ensureChannels(context)

        val resolvedRoomId = roomId.trim().ifBlank {
            roomIdRegex.find(body)?.groupValues?.getOrNull(1).orEmpty()
        }
        val resolvedRoomPass = roomPassword.trim().ifBlank {
            roomPassRegex.find(body)?.groupValues?.getOrNull(1).orEmpty()
        }
        val isRoom = category.equals("ROOM", ignoreCase = true) ||
            resolvedRoomId.isNotBlank() || resolvedRoomPass.isNotBlank()
        val channelId = if (isRoom) ROOM_CHANNEL_ID else ADMIN_CHANNEL_ID

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPending = PendingIntent.getActivity(
            context,
            notifId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val subLabel = when {
            isRoom && resolvedRoomId.isNotBlank() -> "ID: $resolvedRoomId" +
                if (resolvedRoomPass.isNotBlank()) " • Pass: $resolvedRoomPass" else ""
            else -> category.uppercase()
        }

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_stat_bm)
            .setContentTitle(title.ifBlank { "Bangla Master Alert" })
            .setContentText(body)
            .setSubText(subLabel)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setCategory(if (isRoom) NotificationCompat.CATEGORY_EVENT else NotificationCompat.CATEGORY_MESSAGE)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setAutoCancel(true)
            .setContentIntent(openPending)

        if (resolvedRoomId.isNotBlank()) {
            val copyIdIntent = Intent(context, CopyActionReceiver::class.java).apply {
                putExtra(CopyActionReceiver.EXTRA_LABEL, "Room ID")
                putExtra(CopyActionReceiver.EXTRA_VALUE, resolvedRoomId)
            }
            val copyIdPending = PendingIntent.getBroadcast(
                context,
                notifId * 10 + 1,
                copyIdIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            builder.addAction(0, "Copy Room ID", copyIdPending)
        }

        if (resolvedRoomPass.isNotBlank()) {
            val copyPassIntent = Intent(context, CopyActionReceiver::class.java).apply {
                putExtra(CopyActionReceiver.EXTRA_LABEL, "Password")
                putExtra(CopyActionReceiver.EXTRA_VALUE, resolvedRoomPass)
            }
            val copyPassPending = PendingIntent.getBroadcast(
                context,
                notifId * 10 + 2,
                copyPassIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            builder.addAction(0, "Copy Pass", copyPassPending)
        }

        runCatching {
            NotificationManagerCompat.from(context).notify(notifId, builder.build())
        }
    }

    /**
     * Requests a standalone pinned launcher icon for BM Admin on the user's home screen.
     */
    fun pinAdminPortalShortcut(context: Context): Boolean {
        return runCatching {
            if (!androidx.core.content.pm.ShortcutManagerCompat.isRequestPinShortcutSupported(context)) {
                return false
            }
            val shortcut = androidx.core.content.pm.ShortcutInfoCompat.Builder(context, "bm_admin_standalone_icon")
                .setShortLabel("BM Admin")
                .setLongLabel("Bangla Master Admin Panel")
                .setIcon(androidx.core.graphics.drawable.IconCompat.createWithResource(context, R.mipmap.ic_launcher))
                .setIntent(
                    Intent(context, com.example.AdminPortalActivity::class.java).apply {
                        action = Intent.ACTION_VIEW
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    }
                )
                .build()
            androidx.core.content.pm.ShortcutManagerCompat.requestPinShortcut(context, shortcut, null)
        }.getOrDefault(false)
    }
}

/**
 * Lifecycle-safe Android TextToSpeech speaker used for App Rules & Match Rules voice read-aloud.
 */
class RulesTtsSpeaker(context: Context, private val onSpeakingChanged: (Boolean) -> Unit = {}) {
    private var tts: TextToSpeech? = null
    private var ready = false

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val bd = Locale("bn", "BD")
                val res = tts?.setLanguage(bd)
                if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    val ind = Locale("bn", "IN")
                    val res2 = tts?.setLanguage(ind)
                    if (res2 == TextToSpeech.LANG_MISSING_DATA || res2 == TextToSpeech.LANG_NOT_SUPPORTED) {
                        tts?.language = Locale.US
                    }
                }
                tts?.setSpeechRate(0.95f)
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) { onSpeakingChanged(true) }
                    override fun onDone(utteranceId: String?) { onSpeakingChanged(false) }
                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) { onSpeakingChanged(false) }
                })
                ready = true
            }
        }
    }

    fun speak(text: String) {
        if (!ready || text.isBlank()) return
        onSpeakingChanged(true)
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "bm_rules_${System.currentTimeMillis()}")
    }

    fun stop() {
        runCatching { tts?.stop() }
        onSpeakingChanged(false)
    }

    fun release() {
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
    }

    fun shutdown() = release()
}

/**
 * Lightweight voice clip recorder & player for Support Chat voice messages.
 */
class VoiceMessageController(private val context: Context) {
    private var recorder: MediaRecorder? = null
    private var player: MediaPlayer? = null
    private var currentFile: File? = null
    private var startedAtMs: Long = 0L

    fun startRecording(): File? = runCatching {
        stopRecording()
        val file = File(context.cacheDir, "voice_${System.currentTimeMillis()}.m4a")
        val rec = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }
        rec.apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            setAudioEncodingBitRate(64_000)
            setAudioSamplingRate(22_050)
            setOutputFile(file.absolutePath)
            prepare()
            start()
        }
        recorder = rec
        currentFile = file
        startedAtMs = System.currentTimeMillis()
        file
    }.getOrNull()

    fun stopRecording(): Pair<File, Long>? {
        val file = currentFile ?: return null
        val durationSec = ((System.currentTimeMillis() - startedAtMs) / 1000L).coerceAtLeast(1L)
        runCatching { recorder?.stop() }
        runCatching { recorder?.release() }
        recorder = null
        currentFile = null
        return if (file.exists() && file.length() > 0L) file to durationSec else null
    }

    fun playUrl(url: String, onFinished: () -> Unit = {}) {
        stopPlayback()
        runCatching {
            player = MediaPlayer().apply {
                setDataSource(url)
                setOnPreparedListener { start() }
                setOnCompletionListener { onFinished() }
                setOnErrorListener { _, _, _ -> onFinished(); true }
                prepareAsync()
            }
        }.onFailure { onFinished() }
    }

    fun stopPlayback() {
        runCatching { player?.stop() }
        runCatching { player?.release() }
        player = null
    }

    fun release() {
        stopRecording()
        stopPlayback()
    }
}
