package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

data class TopUpAiDecision(
    val verified: Boolean,
    val summaryBn: String,
    val riskFlag: String,
    val aiPowered: Boolean
)

/**
 * Uses Firebase AI Logic (Gemini 3.5 Flash-Lite, structured JSON) to validate Diamond Top-Up
 * orders (Free Fire UID format, pack/amount sanity, duplicate order risk) and produce an
 * instant Bengali order receipt note. Never fakes Garena server diamond delivery.
 */
object TopUpAiVerifier {
    private const val TAG = "TopUpAiVerifier"
    private const val TIMEOUT_MS = 18_000L

    private val schema = Schema.obj(
        properties = mapOf(
            "verified" to Schema.boolean(description = "True if UID and order details look valid and low-risk"),
            "riskFlag" to Schema.enumeration(
                values = listOf("OK", "CHECK_UID", "DUPLICATE_RISK"),
                description = "Risk classification for the top-up order"
            ),
            "summaryBn" to Schema.string(description = "Concise 1-sentence Bengali receipt note for the player (max 140 chars)")
        )
    )

    private val model by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
                maxOutputTokens = 1024
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            }
        )
    }

    suspend fun verifyOrder(
        pkg: TopUpPackage,
        playerUid: String,
        method: String,
        trxId: String,
        recentOrders: List<TopUpOrder>
    ): TopUpAiDecision {
        val recentSameUidCount = recentOrders.count {
            it.playerUid == playerUid && it.status in setOf("PENDING", "PROCESSING")
        }
        val prompt = buildString {
            appendLine("Validate this Free Fire Bangladesh diamond top-up order.")
            appendLine("Package: ${pkg.name} (${pkg.diamonds} diamonds), Price: ${pkg.priceBdt} BDT.")
            appendLine("Free Fire Player UID: $playerUid")
            appendLine("Payment Method: $method, TrxID: ${trxId.ifBlank { "Wallet-Instant" }}")
            appendLine("Open pending/processing orders for same UID: $recentSameUidCount")
            appendLine("Rule: BD Free Fire UIDs are normally 6 to 12 digits (not all identical digits). Do NOT claim diamonds are already sent to Garena; state that payment is verified and queued for fast delivery.")
            appendLine("Respond only with the JSON schema.")
        }

        return try {
            val jsonText = withTimeout(TIMEOUT_MS) {
                val buf = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    buf.append(chunk.text.orEmpty())
                }
                buf.toString()
            }
            if (jsonText.isBlank()) {
                return fallbackDecision(playerUid, recentSameUidCount, "AI খালি উত্তর দিয়েছে")
            }
            val json = JSONObject(jsonText)
            TopUpAiDecision(
                verified = json.optBoolean("verified", true),
                summaryBn = json.optString("summaryBn", "অর্ডার যাচাই সফল! দ্রুত ডেলিভারির জন্য কিউতে রাখা হয়েছে।").take(180),
                riskFlag = json.optString("riskFlag", "OK"),
                aiPowered = true
            )
        } catch (e: TimeoutCancellationException) {
            Log.w(TAG, "AI top-up verification timed out", e)
            fallbackDecision(playerUid, recentSameUidCount, "AI টাইমআউট হয়েছে")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "AI top-up verification unavailable: ${e.message}", e)
            fallbackDecision(playerUid, recentSameUidCount, e.localizedMessage ?: "AI সংযোগ পাওয়া যায়নি")
        }
    }

    private fun fallbackDecision(
        playerUid: String,
        recentSameUidCount: Int,
        reason: String
    ): TopUpAiDecision {
        val allSame = playerUid.length >= 6 && playerUid.all { it == playerUid.first() }
        val validLen = playerUid.length in 6..15 && playerUid.all { it.isDigit() }
        val flag = when {
            !validLen || allSame -> "CHECK_UID"
            recentSameUidCount >= 2 -> "DUPLICATE_RISK"
            else -> "OK"
        }
        val msg = when (flag) {
            "CHECK_UID" -> "UID ফরম্যাট চেক করুন ($playerUid) • ($reason)"
            "DUPLICATE_RISK" -> "একই UID-তে একাধিক অর্ডার রয়েছে • প্রসেসিংয়ে আছে"
            else -> "পেমেন্ট ভেরিফায়েড • ডেলিভারির জন্য কিউতে আছে"
        }
        return TopUpAiDecision(
            verified = flag == "OK",
            summaryBn = msg.take(180),
            riskFlag = flag,
            aiPowered = false
        )
    }
}
