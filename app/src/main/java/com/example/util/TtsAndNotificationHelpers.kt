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
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Base64
import android.util.Log
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.isAppCheckRateLimited
import com.example.markAppCheckRateLimitedIfNeeded
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.InlineDataPart
import com.google.firebase.ai.type.PublicPreviewAPI
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.SpeechConfig
import com.google.firebase.ai.type.SpeechMetadata
import com.google.firebase.ai.type.Voice
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.cancel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.io.File
import java.security.MessageDigest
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
 * Verbatim Bangla & English Rules voice speaker used across App Rules, Match Rules, Room Rules,
 * Fair Play Rules, and Withdraw Rules.
 *
 * 1) For Bengali rules, synthesizes exact verbatim Bangla audio using Firebase AI Logic
 *    `gemini-3.8-flash-lite-tts` (failover: `gemini-3.8-flash-tts`) with on-disk WAV caching so
 *    every Android device plays natural Bangla even without a pre-installed phone TTS voice pack.
 * 2) Falls back to on-device Android TextToSpeech when offline/unavailable, WITHOUT ever reading
 *    Bengali script through an English voice.
 */
class RulesTtsSpeaker(
    context: Context,
    private var onSpeakingChanged: (Boolean) -> Unit = {},
    private var onLoadingChanged: (Boolean) -> Unit = {}
) {
    private val mainHandler = Handler(Looper.getMainLooper())
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var cloudJob: Job? = null
    private var mediaPlayer: MediaPlayer? = null

    private var tts: TextToSpeech? = null
    private var ready = false
    private var pendingLocalItems: List<String>? = null
    private var activeLastUtteranceId: String? = null
    private var hasBanglaVoice = false
    private var banglaLocale: Locale = Locale("bn", "BD")
    private var hasEnglishVoice = false
    private var englishLocale: Locale = Locale.US
    private var warnedMissingBangla = false
    private var activeGenerationId = 0L

    private val cacheDir: File by lazy {
        File(appContext.cacheDir, "rules_tts_wav").apply { mkdirs() }
    }

    private fun notifySpeaking(speaking: Boolean) {
        mainHandler.post { onSpeakingChanged(speaking) }
    }

    private fun notifyLoading(loading: Boolean) {
        mainHandler.post { onLoadingChanged(loading) }
    }

    fun setOnSpeakingChangedListener(listener: (Boolean) -> Unit) {
        onSpeakingChanged = listener
    }

    fun setOnLoadingChangedListener(listener: (Boolean) -> Unit) {
        onLoadingChanged = listener
    }

    private fun containsBengali(text: String): Boolean =
        text.any { ch -> ch in '\u0980'..'\u09FF' }

    private fun sha256Hex(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }.take(28)
    }

    private fun isLocaleAvailable(engine: TextToSpeech, locale: Locale): Boolean {
        val code = runCatching { engine.isLanguageAvailable(locale) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
        return code == TextToSpeech.LANG_AVAILABLE ||
            code == TextToSpeech.LANG_COUNTRY_AVAILABLE ||
            code == TextToSpeech.LANG_COUNTRY_VAR_AVAILABLE
    }

    private fun detectInstalledLocales(engine: TextToSpeech) {
        val bd = Locale("bn", "BD")
        val bnIn = Locale("bn", "IN")
        val bnAny = Locale("bn")
        when {
            isLocaleAvailable(engine, bd) -> { hasBanglaVoice = true; banglaLocale = bd }
            isLocaleAvailable(engine, bnIn) -> { hasBanglaVoice = true; banglaLocale = bnIn }
            isLocaleAvailable(engine, bnAny) -> { hasBanglaVoice = true; banglaLocale = bnAny }
            else -> hasBanglaVoice = false
        }

        val enIn = Locale("en", "IN")
        when {
            isLocaleAvailable(engine, Locale.US) -> { hasEnglishVoice = true; englishLocale = Locale.US }
            isLocaleAvailable(engine, enIn) -> { hasEnglishVoice = true; englishLocale = enIn }
            isLocaleAvailable(engine, Locale.ENGLISH) -> { hasEnglishVoice = true; englishLocale = Locale.ENGLISH }
            else -> hasEnglishVoice = false
        }
    }

    private fun ensureLocalTtsInitialized() {
        if (tts != null) return
        tts = TextToSpeech(appContext) { status ->
            val engine = tts
            if (status == TextToSpeech.SUCCESS && engine != null) {
                detectInstalledLocales(engine)
                if (hasBanglaVoice) engine.language = banglaLocale
                else if (hasEnglishVoice) engine.language = englishLocale
                engine.setSpeechRate(0.92f)
                engine.setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        notifyLoading(false)
                        notifySpeaking(true)
                    }

                    override fun onDone(utteranceId: String?) {
                        if (utteranceId == null || utteranceId == activeLastUtteranceId) {
                            activeLastUtteranceId = null
                            notifyLoading(false)
                            notifySpeaking(false)
                        }
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        activeLastUtteranceId = null
                        notifyLoading(false)
                        notifySpeaking(false)
                    }

                    override fun onError(utteranceId: String?, errorCode: Int) {
                        activeLastUtteranceId = null
                        notifyLoading(false)
                        notifySpeaking(false)
                    }
                })
                ready = true
                val queued = pendingLocalItems
                pendingLocalItems = null
                if (!queued.isNullOrEmpty()) {
                    mainHandler.post { speakLocalSegments(queued) }
                }
            } else {
                pendingLocalItems = null
                activeLastUtteranceId = null
                notifyLoading(false)
                notifySpeaking(false)
            }
        }
    }

    init {
        ensureLocalTtsInitialized()
    }

    private fun splitIntoSafeChunks(text: String, maxLen: Int): List<String> {
        val clean = text.trim()
        if (clean.isEmpty()) return emptyList()
        if (clean.length <= maxLen) return listOf(clean)
        val out = mutableListOf<String>()
        var remaining = clean
        while (remaining.length > maxLen) {
            val cut = remaining.lastIndexOfAny(charArrayOf('।', '.', '\n', ',', ' '), startIndex = maxLen - 1)
                .takeIf { it > maxLen / 2 } ?: (maxLen - 1)
            out.add(remaining.substring(0, cut + 1).trim())
            remaining = remaining.substring(cut + 1).trim()
        }
        if (remaining.isNotEmpty()) out.add(remaining)
        return out
    }

    private fun isTransientCloudError(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        val msg = e.message.orEmpty().lowercase()
        if ("app check" in msg || "403" in msg || "400" in msg || "401" in msg) return false
        return e is ServerException && (
            "429" in msg || "503" in msg || "504" in msg ||
                "overloaded" in msg || "unavailable" in msg || "high demand" in msg ||
                "quota" in msg || "timeout" in msg || "deadline" in msg
            )
    }

    @OptIn(PublicPreviewAPI::class)
    private suspend fun synthesizeBanglaWavBytes(transcript: String): ByteArray {
        val config = generationConfig {
            responseModalities = listOf(ResponseModality.AUDIO)
            speechConfig = SpeechConfig(
                voice = Voice("Kore"),
                languageCode = "bn-IN"
            )
        }
        val prompt = content {
            text(
                text = transcript,
                speechMetadata = SpeechMetadata(style = "clear, calm, natural Bangladeshi Bengali announcer")
            )
        }

        suspend fun callModel(modelName: String): ByteArray {
            val model = Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
                modelName = modelName,
                generationConfig = config
            )
            val response = model.generateContent(prompt)
            val part = response.candidates.firstOrNull()?.content?.parts?.firstOrNull { it is InlineDataPart }
            if (part is InlineDataPart && part.inlineData.isNotEmpty()) {
                return part.inlineData
            }
            error("Empty audio response from $modelName")
        }

        try {
            return withTimeout(18_000L) { callModel("gemini-3.8-flash-lite-tts") }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w("RulesTtsSpeaker", "Primary TTS model timed out; trying gemini-3.8-flash-tts", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientCloudError(e)) throw e
            Log.w("RulesTtsSpeaker", "Primary TTS model hit transient error; trying gemini-3.8-flash-tts", e)
        }
        return withTimeout(26_000L) { callModel("gemini-3.8-flash-tts") }
    }

    private fun playWavFile(file: File, genId: Long) {
        stopMediaPlayerOnly()
        runCatching {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(file.absolutePath)
                setOnPreparedListener { mp ->
                    if (genId != activeGenerationId) {
                        runCatching { mp.release() }
                        return@setOnPreparedListener
                    }
                    notifyLoading(false)
                    notifySpeaking(true)
                    mp.start()
                }
                setOnCompletionListener {
                    if (genId == activeGenerationId) {
                        stopMediaPlayerOnly()
                        notifyLoading(false)
                        notifySpeaking(false)
                    }
                }
                setOnErrorListener { _, _, _ ->
                    if (genId == activeGenerationId) {
                        stopMediaPlayerOnly()
                        notifyLoading(false)
                        notifySpeaking(false)
                        Toast.makeText(appContext, "বাংলা অডিও প্লে করা যায়নি।", Toast.LENGTH_SHORT).show()
                    }
                    true
                }
                prepareAsync()
            }
            mediaPlayer = player
        }.onFailure { err ->
            Log.e("RulesTtsSpeaker", "Failed to play WAV file", err)
            if (genId == activeGenerationId) {
                stopMediaPlayerOnly()
                notifyLoading(false)
                notifySpeaking(false)
            }
        }
    }

    private fun stopMediaPlayerOnly() {
        runCatching {
            mediaPlayer?.stop()
        }
        runCatching {
            mediaPlayer?.release()
        }
        mediaPlayer = null
    }

    /**
     * Plays exact Bengali rules via cached Gemini 3.8 Flash TTS (works even when the phone has no
     * Bangla TTS voice pack installed), falling back cleanly to on-device Bangla TTS if available.
     */
    private fun speakBanglaCloudFirst(cleanSegments: List<String>) {
        val genId = ++activeGenerationId
        val transcript = cleanSegments.joinToString("\n").take(3200)
        val cacheFile = File(cacheDir, "bn_${sha256Hex("v38_kore_bn_$transcript")}.wav")

        notifyLoading(true)
        notifySpeaking(true)

        cloudJob?.cancel()
        cloudJob = scope.launch {
            if (cacheFile.exists() && cacheFile.length() > 128L) {
                if (genId == activeGenerationId) {
                    playWavFile(cacheFile, genId)
                }
                return@launch
            }

            if (!isAppCheckRateLimited()) {
                try {
                    val wavBytes = withContext(Dispatchers.IO) {
                        val bytes = synthesizeBanglaWavBytes(transcript)
                        runCatching {
                            val tmp = File(cacheDir, "${cacheFile.name}.tmp")
                            tmp.writeBytes(bytes)
                            tmp.renameTo(cacheFile)
                        }
                        bytes
                    }
                    if (genId != activeGenerationId) return@launch
                    warnedMissingBangla = false
                    val playFile = if (cacheFile.exists() && cacheFile.length() > 128L) {
                        cacheFile
                    } else {
                        File(cacheDir, "bn_last.wav").apply { writeBytes(wavBytes) }
                    }
                    playWavFile(playFile, genId)
                    return@launch
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    markAppCheckRateLimitedIfNeeded(e.message)
                    Log.w("RulesTtsSpeaker", "Cloud Bangla TTS failed; checking local Bangla voice", e)
                }
            }

            if (genId != activeGenerationId) return@launch

            // Fallback strictly to on-device Bangla voice ONLY (never English voice for Bengali rules!)
            notifyLoading(false)
            if (!speakLocalSegments(cleanSegments)) {
                notifySpeaking(false)
                Toast.makeText(
                    appContext,
                    "বাংলা ভয়েস চালু করতে ইন্টারনেট সংযোগ রাখুন অথবা Settings > Text-to-speech থেকে Bangla (Bangladesh) ইনস্টল করুন।",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun speakLocalSegments(cleanSegments: List<String>): Boolean {
        if (cleanSegments.isEmpty()) {
            notifyLoading(false)
            notifySpeaking(false)
            return false
        }
        ensureLocalTtsInitialized()
        if (!ready) {
            pendingLocalItems = cleanSegments
            notifySpeaking(true)
            return true
        }
        val engine = tts ?: return false

        val hasBengaliScript = cleanSegments.any { containsBengali(it) }
        if (hasBengaliScript && !hasBanglaVoice) {
            detectInstalledLocales(engine)
        }

        if (hasBengaliScript) {
            if (!hasBanglaVoice) {
                return false
            }
            // Set ONCE for the whole batch to avoid async queue language-override races!
            engine.language = banglaLocale
        } else if (hasEnglishVoice) {
            engine.language = englishLocale
        }

        val maxLen = runCatching { TextToSpeech.getMaxSpeechInputLength() }.getOrDefault(3500).coerceAtLeast(400)
        val chunks = cleanSegments.flatMap { splitIntoSafeChunks(it, maxLen - 40) }
        if (chunks.isEmpty()) {
            notifyLoading(false)
            notifySpeaking(false)
            return false
        }

        val stamp = System.currentTimeMillis()
        activeLastUtteranceId = "bm_rules_${stamp}_${chunks.lastIndex}"
        notifyLoading(false)
        notifySpeaking(true)
        var okCount = 0
        chunks.forEachIndexed { idx, chunk ->
            val mode = if (idx == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            val r = engine.speak(chunk, mode, null, "bm_rules_${stamp}_$idx")
            if (r == TextToSpeech.SUCCESS) okCount++
        }
        if (okCount == 0) {
            activeLastUtteranceId = null
            notifySpeaking(false)
            return false
        }
        return true
    }

    private fun speakSegments(segments: List<String>) {
        stop()
        val cleanSegments = segments.map { it.trim() }.filter { it.isNotEmpty() }
        if (cleanSegments.isEmpty()) {
            notifyLoading(false)
            notifySpeaking(false)
            return
        }
        if (cleanSegments.any { containsBengali(it) }) {
            speakBanglaCloudFirst(cleanSegments)
        } else {
            if (!speakLocalSegments(cleanSegments)) {
                notifyLoading(false)
                notifySpeaking(false)
            }
        }
    }

    fun speak(text: String) {
        speakSegments(listOf(text))
    }

    /**
     * Reads every rule strictly verbatim (exact Admin-written title & body, zero extra prefixes or fallbacks).
     */
    fun speakRules(rules: List<com.example.data.AppRuleItem>) {
        val segments = rules.mapNotNull { item ->
            val t = item.title.trim()
            val b = item.body.trim()
            when {
                t.isNotEmpty() && b.isNotEmpty() -> "$t। $b"
                t.isNotEmpty() -> t
                b.isNotEmpty() -> b
                else -> null
            }
        }
        speakSegments(segments)
    }

    fun stop() {
        activeGenerationId++
        cloudJob?.cancel()
        cloudJob = null
        pendingLocalItems = null
        activeLastUtteranceId = null
        stopMediaPlayerOnly()
        runCatching { tts?.stop() }
        notifyLoading(false)
        notifySpeaking(false)
    }

    fun release() {
        activeGenerationId++
        cloudJob?.cancel()
        cloudJob = null
        pendingLocalItems = null
        activeLastUtteranceId = null
        stopMediaPlayerOnly()
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
        ready = false
        scope.cancel()
        notifyLoading(false)
        notifySpeaking(false)
    }

    fun shutdown() = release()
}

/**
 * Lightweight voice clip recorder & player for Support Chat & Social Chat voice messages.
 * Supports both HTTPS Storage URLs and compact `data:audio/mp4;base64,...` inline voice clips.
 */
class VoiceMessageController(private val context: Context) {
    private var recorder: MediaRecorder? = null
    private var player: MediaPlayer? = null
    private var currentFile: File? = null
    private var tempPlaybackFile: File? = null
    private var startedAtMs: Long = 0L

    fun startRecording(): File? {
        stopRecording()
        stopPlayback()
        return runCatching {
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
                // Compact bitrate keeps short voice messages small enough for inline fallback if needed.
                setAudioEncodingBitRate(24_000)
                setAudioSamplingRate(16_000)
                setAudioChannels(1)
                setOutputFile(file.absolutePath)
                prepare()
                start()
            }
            recorder = rec
            currentFile = file
            startedAtMs = System.currentTimeMillis()
            file
        }.onFailure { err ->
            Log.e("VoiceMsgCtrl", "Failed to start voice recording", err)
            runCatching { recorder?.release() }
            recorder = null
            currentFile = null
        }.getOrNull()
    }

    fun stopRecording(): Pair<File, Long>? {
        val file = currentFile ?: return null
        val elapsedMs = System.currentTimeMillis() - startedAtMs
        val durationSec = (elapsedMs / 1000L).coerceAtLeast(1L)
        val stopOk = runCatching { recorder?.stop() }.isSuccess
        runCatching { recorder?.release() }
        recorder = null
        currentFile = null
        if (!stopOk || elapsedMs < 400L || !file.exists() || file.length() <= 256L) {
            runCatching { file.delete() }
            return null
        }
        return file to durationSec
    }

    fun playUrl(url: String, onFinished: () -> Unit = {}, onError: (String) -> Unit = {}) {
        stopPlayback()
        if (url.isBlank()) {
            onError("ভয়েস ফাইল পাওয়া যায়নি।")
            onFinished()
            return
        }
        runCatching {
            val audioMgr = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            if (audioMgr.mode != AudioManager.MODE_IN_COMMUNICATION) {
                audioMgr.mode = AudioManager.MODE_NORMAL
                audioMgr.isSpeakerphoneOn = true
            }

            val sourcePath: String = if (url.startsWith("data:audio/", ignoreCase = true) && url.contains("base64,")) {
                val b64 = url.substringAfter("base64,")
                val bytes = Base64.decode(b64, Base64.DEFAULT)
                val cacheAudio = File(context.cacheDir, "voice_play_${System.currentTimeMillis()}.m4a")
                cacheAudio.writeBytes(bytes)
                tempPlaybackFile = cacheAudio
                cacheAudio.absolutePath
            } else {
                url
            }

            player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(sourcePath)
                setOnPreparedListener { it.start() }
                setOnCompletionListener {
                    stopPlayback()
                    onFinished()
                }
                setOnErrorListener { _, _, _ ->
                    stopPlayback()
                    onError("ভয়েস মেসেজ প্লে করা যায়নি।")
                    onFinished()
                    true
                }
                prepareAsync()
            }
        }.onFailure { err ->
            Log.e("VoiceMsgCtrl", "Failed to play voice URL", err)
            stopPlayback()
            onError("ভয়েস মেসেজ প্লে করা যায়নি।")
            onFinished()
        }
    }

    fun stopPlayback() {
        runCatching { player?.stop() }
        runCatching { player?.release() }
        player = null
        tempPlaybackFile?.let { f -> runCatching { f.delete() } }
        tempPlaybackFile = null
    }

    fun release() {
        stopRecording()
        stopPlayback()
    }
}
