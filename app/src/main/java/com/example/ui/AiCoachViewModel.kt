package com.example.ui

import android.util.Log
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appCheckCooldownRemainingSeconds
import com.example.getAppCheckDiagnostic
import com.example.isAppCheckRateLimited
import com.example.tryRefreshAppCheckTokenAsync
import com.example.data.AppRuleItem
import com.example.data.RulesConfig
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeout
import kotlin.coroutines.resume

import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

private const val TAG = "AiCoachVM"
private const val PRIMARY_TIMEOUT_MS = 16_000L
private const val FALLBACK_TIMEOUT_MS = 24_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|500|502|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
    "deadline",
    "timed out",
    "timeout",
    "connection",
    "network",
    "unable to resolve host",
    "failed to connect",
)

enum class AiCoachPersona(
    val id: String,
    val title: String,
    val titleBn: String,
    val subtitle: String,
    val accentHex: Color,
    val systemPrompt: String,
    val quickPrompts: List<String>
) {
    HEADSHOT_GUIDE(
        id = "headshot",
        title = "Gameplay & Headshot AI",
        titleBn = "হেডশট ও সেটিংস কোচ",
        subtitle = "Sensitivity, DPI, HUD & Phone Settings",
        accentHex = Color(0xFF1E78FF),
        systemPrompt = "You are Bangla Master's elite Free Fire Gameplay, Headshot Sensitivity, and Phone Settings Coach for Bangladeshi players. Reply clearly and practically in natural Bengali (or English if asked). Always give exact sensitivity numbers (General, Red Dot, 2x, 4x, Sniper, Free Look), DPI advice, fire button size %, 2/3/4-finger HUD suggestions, and Android phone settings tweaks when relevant.",
        quickPrompts = listOf(
            "4GB RAM ফোনে বেস্ট হেডশট সেনসিটিভিটি দাও",
            "Desert Eagle ও M1887 ওয়ান-ট্যাপ টিপস",
            "3-Finger HUD সেটিংস কিভাবে করবো?"
        )
    ),
    MAP_STRATEGY(
        id = "strategy",
        title = "Tournament Strategy AI",
        titleBn = "ম্যাপ ও স্ট্র্যাটেজি কোচ",
        subtitle = "Drop zones, zone rotation & squad tactics",
        accentHex = Color(0xFF10B981),
        systemPrompt = "You are a Free Fire Bangladesh Esports Tournament Coach specializing in Battle Royale (Bermuda, Purgatory, Kalahari, NexTerra) and Clash Squad 4v4 tactics. Give crisp, actionable drop zones, looting speed, safe-zone rotation, and end-zone holding tips in Bengali or English matching the user's language.",
        quickPrompts = listOf(
            "Bermuda-তে টুর্নামেন্টের সেফ ড্রপ কোনটি?",
            "Clash Squad 4v4 জিতার স্ট্র্যাটেজি",
            "লাস্ট জোনে স্কোয়াড পজিশন টিপস"
        )
    ),
    LAG_FIX(
        id = "lagfix",
        title = "Device & Lag Fix AI",
        titleBn = "ল্যাগ ফিক্স ও FPS অপটিমাইজার",
        subtitle = "Smooth FPS, RAM cleanup & ping boost",
        accentHex = Color(0xFF7B42F6),
        systemPrompt = "You are an Android mobile gaming performance specialist helping Free Fire players in Bangladesh eliminate lag, frame drops, overheating, and high ping. Ask/consider phone RAM, processor, and battery settings, and provide safe, official Android optimization steps (no root or shady apps). Reply concisely in Bengali or English matching the user.",
        quickPrompts = listOf(
            "আমার ফোনে 60 FPS স্মুথ গেমপ্লে সেটিংস",
            "খেলার সময় ফোন গরম ও ল্যাগ কমানোর উপায়",
            "হাই পিং (Ping 200+) ফিক্স করার টিপস"
        )
    ),
    LOADOUT(
        id = "loadout",
        title = "Gun & Skill Loadout AI",
        titleBn = "গান ও ক্যারেক্টার কম্বো AI",
        subtitle = "Meta weapon combos & active/passive skills",
        accentHex = Color(0xFFF59E0B),
        systemPrompt = "You are a Free Fire meta analyst specializing in weapon combinations, gun attachments, pet skills, and active/passive character skill loadouts for BR Rank, Clash Squad, and Lone Wolf duels. Keep suggestions practical and updated for competitive mobile rooms in Bengali or English matching the user.",
        quickPrompts = listOf(
            "BR ম্যাচের বেস্ট ক্যারেক্টার স্কিল কম্বো",
            "CS রাশারদের জন্য সেরা গান কম্বো",
            "স্নাইপার প্লেয়ারদের সেরা পেট ও স্কিল"
        )
    ),
    RULES_SUPPORT(
        id = "support_ai",
        title = "Rules & Wallet Guide AI",
        titleBn = "অ্যাপ গাইড ও রুলস AI",
        subtitle = "Deposits, Withdraws, Room ID & Spin help",
        accentHex = Color(0xFF06B6D4),
        systemPrompt = "You are the official AI guide for Bangla Master Esports Tournament App. Explain clearly in Bengali/English how to join matches, find Room ID & Password inside MY MATCHES 15 minutes before start, deposit via Hybrid Auto Deposit (bKash/Nagad/Rocket TrxID), withdraw Winning Balance (min ৳100), claim Daily Free Spin, invite friends for ৳5 bonus, and earn animated V-Badge/Pro Badge from admins.Remind users never to share passwords or use hacks.",
        quickPrompts = listOf(
            "Room ID ও Password কোথায় পাবো?",
            "উইথড্র কত মিনিটে ও কিভাবে হয়?",
            "V-Badge বা Pro Badge কিভাবে পাবো?"
        )
    ),
    CONTENT_SCRIPT(
        id = "creator",
        title = "TikTok & YT Script AI",
        titleBn = "কনটেন্ট ও স্ক্রিপ্ট AI",
        subtitle = "Viral hooks & Bangla scripts for promo rewards",
        accentHex = Color(0xFFEC4899),
        systemPrompt = "You are a viral Bangladeshi Free Fire TikTok, YouTube Shorts, and Facebook Reels scriptwriter. Help Bangla Master players write punchy 15–45 second Bengali scripts, hooks, captions, and trending hashtags to promote Bangla Master and qualify for the Video Promotion Offer (up to ৳1,000 reward).",
        quickPrompts = listOf(
            "TikTok-এ ৳১০০০ অফারের ভাইরাল স্ক্রিপ্ট দাও",
            "Booyah হাইলাইটস রিলসের ক্যাপশন ও হ্যাশট্যাগ",
            "YouTube Shorts-এর জন্য ১৫ সেকেন্ডের হুক"
        )
    )
}

data class AiChatBubble(
    val id: String,
    val isUser: Boolean,
    val text: String
)

sealed interface AiGenState {
    data object Idle : AiGenState
    data class Loading(val statusText: String = "AI উত্তর তৈরি করছে...") : AiGenState
    data class Streaming(val text: String) : AiGenState
    data class Error(val message: String, val isRateLimited: Boolean = false, val retryAfterSec: Int = 0) : AiGenState
}

class AiCoachViewModel : ViewModel() {

    private val _selectedPersona = MutableStateFlow(AiCoachPersona.HEADSHOT_GUIDE)
    val selectedPersona: StateFlow<AiCoachPersona> = _selectedPersona.asStateFlow()

    private val _messagesByPersona = MutableStateFlow<Map<String, List<AiChatBubble>>>(emptyMap())
    val messagesByPersona: StateFlow<Map<String, List<AiChatBubble>>> = _messagesByPersona.asStateFlow()

    private val _genState = MutableStateFlow<AiGenState>(AiGenState.Idle)
    val genState: StateFlow<AiGenState> = _genState.asStateFlow()

    private var lastFailedPromptByPersona = mutableMapOf<String, String>()
    private val modelCache = mutableMapOf<String, Pair<GenerativeModel, GenerativeModel>>()
    private var liveRulesConfig: RulesConfig? = null

    private fun formatRulesSection(label: String, list: List<AppRuleItem>): String {
        val clean = list.filter { it.title.isNotBlank() || it.body.isNotBlank() }
        if (clean.isEmpty()) return ""
        return buildString {
            appendLine("### $label")
            clean.forEachIndexed { idx, item ->
                val t = item.title.trim()
                val b = item.body.trim()
                appendLine("${idx + 1}. " + listOf(t, b).filter { it.isNotEmpty() }.joinToString(" — "))
            }
        }
    }

    /**
     * Syncs the exact Admin-controlled rules from Firestore into the RULES_SUPPORT AI coach
     * so the AI quotes ONLY the real rules configured by Admin instead of static defaults.
     */
    fun updateLiveRulesContext(config: RulesConfig) {
        if (liveRulesConfig == config) return
        liveRulesConfig = config
        modelCache.remove(AiCoachPersona.RULES_SUPPORT.id)
    }

    private fun buildSystemPrompt(persona: AiCoachPersona): String {
        if (persona != AiCoachPersona.RULES_SUPPORT) return persona.systemPrompt
        val cfg = liveRulesConfig ?: return persona.systemPrompt
        val officialRulesText = buildString {
            appendLine(formatRulesSection("App Rules (অ্যাপের নিয়মাবলী)", cfg.appRules))
            appendLine(formatRulesSection("Match Rules (ম্যাচের নিয়মাবলী)", cfg.matchRules))
            appendLine(formatRulesSection("Room ID & Password Rules (রুম নিয়মাবলী)", cfg.roomRules))
            appendLine(formatRulesSection("Fair Play Rules (ফেয়ার প্লে নিয়মাবলী)", cfg.fairPlayRules))
            appendLine(formatRulesSection("Withdraw Rules (উইথড্র নিয়মাবলী)", cfg.withdrawRules))
        }.trim()
        return """
            You are the official AI guide for Bangla Master Esports Tournament App.
            STRICT RULE: Whenever a user asks about app rules, match rules, room rules, fair play rules, or withdraw rules, answer strictly using ONLY the EXACT official rules below (do NOT alter, invent, contradict, or replace any rule text with generic assumptions). Reply in the same language as the user (Bengali or English).

            $officialRulesText
        """.trimIndent()
    }

    private fun modelsFor(persona: AiCoachPersona): Pair<GenerativeModel, GenerativeModel> =
        modelCache.getOrPut(persona.id) {
            val sys = content { text(buildSystemPrompt(persona)) }
            val primary = Firebase.ai.generativeModel(
                modelName = "gemini-4-hydrogen",
                systemInstruction = sys,
                generationConfig = generationConfig {
                    thinkingConfig = thinkingConfig {
                        thinkingLevel = ThinkingLevel.LOW
                    }
                }
            )
            val fallback = Firebase.ai.generativeModel(
                modelName = "gemini-3.5-flash-lite",
                systemInstruction = sys,
                generationConfig = generationConfig {
                    thinkingConfig = thinkingConfig {
                        thinkingLevel = ThinkingLevel.MINIMAL
                    }
                }
            )
            primary to fallback
        }

    fun selectPersona(persona: AiCoachPersona) {
        _selectedPersona.value = persona
        _genState.value = AiGenState.Idle
    }

    fun clearChat(persona: AiCoachPersona) {
        _messagesByPersona.update { map -> map - persona.id }
        lastFailedPromptByPersona.remove(persona.id)
        _genState.value = AiGenState.Idle
    }

    fun retryLastPrompt() {
        val persona = _selectedPersona.value
        val last = lastFailedPromptByPersona[persona.id] ?: return
        if (isAppCheckRateLimited()) {
            val waitSec = appCheckCooldownRemainingSeconds().coerceAtLeast(1)
            _genState.value = AiGenState.Error(
                message = "Firebase App Check বিরতি চলছে। দয়া করে ${waitSec} সেকেন্ড পর আবার চাপুন।",
                isRateLimited = true,
                retryAfterSec = waitSec
            )
            return
        }
        sendPrompt(last, appendUserBubble = false)
    }

    private var warmedUpOnce = false

    /**
     * Lazily fetches the cached Firebase App Check token once when entering AI Chat
     * (never forces a refresh, so it never triggers reCAPTCHA rate-limit lockouts).
     */
    fun warmUpAppCheck() {
        if (warmedUpOnce || isAppCheckRateLimited()) return
        warmedUpOnce = true
        tryRefreshAppCheckTokenAsync(forceRefresh = false) { _, _ -> }
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is SocketTimeoutException || e is UnknownHostException || e is ConnectException || e is IOException) {
            return true
        }
        val cause = e.cause
        if (cause is SocketTimeoutException || cause is UnknownHostException || cause is ConnectException || cause is IOException) {
            return true
        }
        val message = (e.message.orEmpty() + " " + cause?.message.orEmpty()).lowercase()
        if ("app check" in message || "too many attempts" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
            return false
        }
        if (e is ServerException) {
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; falling back to fast model", e)
            _genState.value = AiGenState.Loading("নেটওয়ার্ক ধীর! দ্রুত ব্যাকআপ AI মডেলে চেষ্টা হচ্ছে...")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient failure; falling back to fast model", e)
            _genState.value = AiGenState.Loading("দ্রুত ব্যাকআপ AI মডেলে পুনরায় চেষ্টা হচ্ছে...")
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    fun sendPrompt(rawPrompt: String, appendUserBubble: Boolean = true) {
        val prompt = rawPrompt.trim()
        if (prompt.isEmpty() || _genState.value is AiGenState.Loading || _genState.value is AiGenState.Streaming) {
            return
        }
        val persona = _selectedPersona.value
        val existing = _messagesByPersona.value[persona.id].orEmpty()
        val historySource = if (appendUserBubble) existing else existing.dropLast(1)
        val historyContent: List<Content> = historySource.takeLast(12).map { bubble ->
            content(if (bubble.isUser) "user" else "model") { text(bubble.text) }
        }

        if (appendUserBubble) {
            val userBubble = AiChatBubble(
                id = "u_${System.currentTimeMillis()}",
                isUser = true,
                text = prompt
            )
            _messagesByPersona.update { map ->
                map + (persona.id to (existing + userBubble))
            }
        }
        lastFailedPromptByPersona[persona.id] = prompt
        _genState.value = AiGenState.Loading("সর্বোত্তম AI মডেলে সংযোগ হচ্ছে...")

        viewModelScope.launch {
            suspend fun executeChat(): String {
                val (primary, fallback) = modelsFor(persona)
                return runWithFallback(primary, fallback) { model ->
                    val chat = model.startChat(history = historyContent)
                    val buffer = StringBuilder()
                    chat.sendMessageStream(prompt).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            buffer.append(delta)
                            _genState.value = AiGenState.Streaming(buffer.toString())
                        }
                    }
                    buffer.toString()
                }
            }

            try {
                if (isAppCheckRateLimited()) {
                    val waitSec = appCheckCooldownRemainingSeconds().coerceAtLeast(1)
                    _genState.value = AiGenState.Error(
                        message = "অনেকবার চেষ্টা করার কারণে Firebase App Check সাময়িকভাবে বিরতি দিয়েছে।\nদয়া করে ${waitSec} সেকেন্ড অপেক্ষা করে 'আবার চেষ্টা করুন' চাপুন।\n\nস্ট্যাটাস: ${getAppCheckDiagnostic()}",
                        isRateLimited = true,
                        retryAfterSec = waitSec
                    )
                    return@launch
                }

                val finalReply = try {
                    executeChat()
                } catch (firstErr: Exception) {
                    val rawFirst = firstErr.localizedMessage.orEmpty()
                    val isAppCheckErr = rawFirst.contains("app check", ignoreCase = true) ||
                        rawFirst.contains("403") ||
                        rawFirst.contains("attestation", ignoreCase = true)
                    if (isAppCheckErr && !isAppCheckRateLimited() && !rawFirst.contains("too many attempts", ignoreCase = true)) {
                        // Use cached token check (never force-refresh immediately on failure) to prevent hammering reCAPTCHA.
                        val ready = suspendCancellableCoroutine<Boolean> { cont ->
                            tryRefreshAppCheckTokenAsync(forceRefresh = false) { ok, _ ->
                                if (cont.isActive) cont.resume(ok)
                            }
                        }
                        if (ready) {
                            modelCache.remove(persona.id)
                            executeChat()
                        } else {
                            throw firstErr
                        }
                    } else {
                        throw firstErr
                    }
                }
                if (finalReply.isNotBlank()) {
                    lastFailedPromptByPersona.remove(persona.id)
                    val aiBubble = AiChatBubble(
                        id = "m_${System.currentTimeMillis()}",
                        isUser = false,
                        text = finalReply.trim()
                    )
                    _messagesByPersona.update { map ->
                        val current = map[persona.id].orEmpty()
                        map + (persona.id to (current + aiBubble))
                    }
                    _genState.value = AiGenState.Idle
                } else {
                    _genState.value = AiGenState.Error("AI থেকে খালি উত্তর এসেছে। আবার চেষ্টা করুন।")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI request timed out", e)
                _genState.value = AiGenState.Error("সময় শেষ হয়েছে। অনুগ্রহ করে আবার চেষ্টা করুন।")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Firebase AI generation failed", e)
                val raw = e.localizedMessage.orEmpty()
                val diag = getAppCheckDiagnostic()
                val isRateLimited = isAppCheckRateLimited() ||
                    raw.contains("too many attempts", ignoreCase = true) ||
                    diag.contains("too many attempts", ignoreCase = true) ||
                    diag.contains("Rate limited", ignoreCase = true)
                val waitSec = appCheckCooldownRemainingSeconds().coerceAtLeast(30)
                val msg = when {
                    isRateLimited -> {
                        "অনেকবার চেষ্টা করার কারণে Firebase App Check সাময়িকভাবে বিরতি দিয়েছে।\nদয়া করে প্রায় ${waitSec} সেকেন্ড অপেক্ষা করে নিচের বাটন থেকে আবার চেষ্টা করুন।\n\nস্ট্যাটাস: $diag"
                    }
                    raw.contains("app check", ignoreCase = true) || raw.contains("403") -> {
                        "AI চালু করতে App Check যাচাই ব্যর্থ হয়েছে।\nস্ট্যাটাস: $diag\n\nসমাধান:\n১) এই APK-এর SHA-1 ও SHA-256 কী Firebase Console-এ যোগ করুন।\n২) Firebase Console → App Check-এ reCAPTCHA Enterprise (com.aistudio.banglamaster.kqzvpr) চালু রাখুন।"
                    }
                    raw.contains("timeout", ignoreCase = true) ||
                        raw.contains("timed out", ignoreCase = true) ||
                        raw.contains("deadline", ignoreCase = true) ||
                        e is SocketTimeoutException -> {
                        "নেটওয়ার্ক ধীর হওয়ার কারণে AI সময়মতো উত্তর দিতে পারেনি। অনুগ্রহ করে ইন্টারনেট চেক করে আবার চেষ্টা করুন।"
                    }
                    raw.contains("unable to resolve host", ignoreCase = true) ||
                        e is UnknownHostException || e is ConnectException -> {
                        "ইন্টারনেট সংযোগ পাওয়া যায়নি। ডাটা বা Wi-Fi চালু করে আবার চেষ্টা করুন।"
                    }
                    else -> {
                        raw.ifBlank { "AI কানেকশন সমস্যা হয়েছে। ইন্টারনেট চেক করে আবার চেষ্টা করুন।" }
                    }
                }
                _genState.value = AiGenState.Error(
                    message = msg,
                    isRateLimited = isRateLimited,
                    retryAfterSec = if (isRateLimited) waitSec else 0
                )
            }
        }
    }
}
