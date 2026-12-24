package com.example.data

import com.example.BuildConfig
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

/**
 * Dual-mode RupantorPay payment client:
 * - If Admin sets a Cloud Functions proxy URL (`backendBaseUrl`), routes all calls through that server.
 * - Otherwise, calls RupantorPay REST API directly using `BuildConfig.RUPANTORPAY_API_KEY`
 *   (injected automatically from the AI Studio Secrets panel — works with zero computer/CLI setup).
 */
object RupantorPayClient {
    private const val CHECKOUT_URL = "https://payment.rupantorpay.com/api/payment/checkout"
    private const val VERIFY_URL = "https://payment.rupantorpay.com/api/payment/verify-payment"
    private const val CLIENT_HOST = "gen-lang-client-0684432759.web.app"
    private const val SUCCESS_URL = "https://$CLIENT_HOST/?payment=success"
    private const val CANCEL_URL = "https://$CLIENT_HOST/?payment=cancel"
    private const val TIMEOUT_MS = 25_000

    data class CheckoutSession(
        val paymentUrl: String,
        val invoiceId: String
    )

    data class VerificationResult(
        val transactionId: String,
        val trxId: String,
        val amountBdt: Int,
        val paymentMethod: String,
        val alreadyCreditedByServer: Boolean = false
    )

    fun hasDirectKey(): Boolean {
        val key = BuildConfig.RUPANTORPAY_API_KEY.trim()
        return key.isNotEmpty() && !key.contains("DEFAULT_VALUE", ignoreCase = true)
    }

    fun isProxyConfigured(backendBaseUrl: String?): Boolean {
        val clean = backendBaseUrl?.trim().orEmpty()
        return clean.startsWith("https://")
    }

    fun isAvailable(backendBaseUrl: String?): Boolean =
        isProxyConfigured(backendBaseUrl) || hasDirectKey()

    private suspend fun getFirebaseIdToken(): String {
        val user = FirebaseAuth.getInstance().currentUser
            ?: throw IllegalStateException("পেমেন্ট করার আগে অনুগ্রহ করে লগইন করুন।")
        return user.getIdToken(false).await().token
            ?: throw IllegalStateException("লগইন সেশন যাচাই করা যায়নি। আবার চেষ্টা করুন।")
    }

    suspend fun createCheckout(
        fullname: String,
        email: String,
        amountBdt: Int,
        userId: String,
        invoiceId: String,
        backendBaseUrl: String? = null
    ): Result<CheckoutSession> = withContext(Dispatchers.IO) {
        if (amountBdt !in 10..5000) {
            return@withContext Result.failure(
                IllegalArgumentException("টাকার পরিমাণ অবশ্যই ৳১০ থেকে ৳৫,০০০-এর মধ্যে হতে হবে।")
            )
        }

        val proxyBase = backendBaseUrl?.trim()?.trimEnd('/').takeIf { isProxyConfigured(it) }
        if (proxyBase != null) {
            return@withContext createCheckoutViaProxy(proxyBase, fullname, email, amountBdt, invoiceId)
        }

        val apiKey = BuildConfig.RUPANTORPAY_API_KEY.trim()
        if (!hasDirectKey()) {
            return@withContext Result.failure(
                IllegalStateException("AI Studio Secrets প্যানেলে RUPANTORPAY_API_KEY সেট করা নেই।")
            )
        }

        runCatching {
            val payload = JSONObject().apply {
                put("fullname", fullname.trim().ifBlank { "Bangla Master Player" }.take(60))
                put("email", email.trim().ifBlank { "player@banglamaster.app" }.take(120))
                put("amount", amountBdt.toString())
                put("success_url", SUCCESS_URL)
                put("cancel_url", CANCEL_URL)
                put(
                    "meta_data",
                    JSONObject().apply {
                        put("userId", userId)
                        put("invoiceId", invoiceId)
                        put("type", "DEPOSIT")
                    }
                )
            }
            val (code, body) = postJson(
                url = CHECKOUT_URL,
                headers = mapOf(
                    "X-API-KEY" to apiKey,
                    "X-CLIENT" to CLIENT_HOST
                ),
                payload = payload
            )
            val json = runCatching { JSONObject(body) }.getOrNull()
                ?: throw IllegalStateException("গেটওয়ে থেকে সঠিক উত্তর পাওয়া যায়নি (HTTP $code)।")
            val paymentUrl = json.optString("payment_url").trim()
            val message = json.optString("message").trim()

            if (code in 200..299 && paymentUrl.startsWith("https://")) {
                CheckoutSession(paymentUrl = paymentUrl, invoiceId = invoiceId)
            } else {
                throw IllegalStateException(message.ifBlank { "চেকআউট তৈরি হয়নি (HTTP $code)।" })
            }
        }
    }

    suspend fun verifyPayment(
        transactionId: String,
        invoiceId: String,
        backendBaseUrl: String? = null
    ): Result<VerificationResult> = withContext(Dispatchers.IO) {
        val cleanId = transactionId.trim()
        if (!Regex("^[A-Za-z0-9_-]{4,64}$").matches(cleanId)) {
            return@withContext Result.failure(
                IllegalArgumentException("সঠিক RupantorPay Transaction ID লিখুন।")
            )
        }

        val proxyBase = backendBaseUrl?.trim()?.trimEnd('/').takeIf { isProxyConfigured(it) }
        if (proxyBase != null) {
            return@withContext verifyViaProxy(proxyBase, cleanId, invoiceId)
        }

        val apiKey = BuildConfig.RUPANTORPAY_API_KEY.trim()
        if (!hasDirectKey()) {
            return@withContext Result.failure(
                IllegalStateException("AI Studio Secrets প্যানেলে RUPANTORPAY_API_KEY সেট করা নেই।")
            )
        }

        runCatching {
            val (code, body) = postJson(
                url = VERIFY_URL,
                headers = mapOf("X-API-KEY" to apiKey),
                payload = JSONObject().apply { put("transaction_id", cleanId) }
            )
            val json = runCatching { JSONObject(body) }.getOrNull()
                ?: throw IllegalStateException("পেমেন্ট যাচাইয়ের উত্তর পড়া যায়নি (HTTP $code)।")

            val status = json.optString("status").trim().uppercase()
            val rawAmount = json.optString("amount", "0").trim()
            val amountBdt = rawAmount.toDoubleOrNull()?.toInt() ?: json.optDouble("amount", 0.0).toInt()
            val verifiedTxnId = json.optString("transaction_id").trim().ifBlank { cleanId }
            val trxId = json.optString("trx_id").trim().ifBlank { verifiedTxnId }
            val method = json.optString("payment_method").trim().ifBlank { "RupantorPay" }
            val message = json.optString("message").trim()

            if (code !in 200..299) {
                throw IllegalStateException(message.ifBlank { "যাচাই ব্যর্থ (HTTP $code)।" })
            }
            if (status != "COMPLETED") {
                throw IllegalStateException(
                    when (status) {
                        "PENDING" -> "পেমেন্টটি এখনো পেন্ডিং অবস্থায় আছে। কয়েক সেকেন্ড পর আবার চেষ্টা করুন।"
                        "ERROR", "FAILED", "CANCELLED" -> "পেমেন্টটি সম্পন্ন হয়নি ($status)।"
                        else -> message.ifBlank { "পেমেন্ট নিশ্চিত হয়নি (স্ট্যাটাস: ${status.ifBlank { "UNKNOWN" }})।" }
                    }
                )
            }
            if (amountBdt !in 10..50000) {
                throw IllegalStateException("অবৈধ টাকার পরিমাণ পাওয়া গেছে: ৳$amountBdt।")
            }

            VerificationResult(
                transactionId = verifiedTxnId,
                trxId = trxId,
                amountBdt = amountBdt,
                paymentMethod = method,
                alreadyCreditedByServer = false
            )
        }
    }

    private suspend fun createCheckoutViaProxy(
        proxyBase: String,
        fullname: String,
        email: String,
        amountBdt: Int,
        invoiceId: String
    ): Result<CheckoutSession> = runCatching {
        val idToken = getFirebaseIdToken()
        val payload = JSONObject().apply {
            put("fullname", fullname.trim().ifBlank { "Bangla Master Player" }.take(60))
            put("email", email.trim().ifBlank { "player@banglamaster.app" }.take(120))
            put("amountBdt", amountBdt)
            put("invoiceId", invoiceId.trim().take(60))
        }
        val (code, body) = postJson(
            url = "$proxyBase/rupantorpayCheckout",
            headers = mapOf("Authorization" to "Bearer $idToken"),
            payload = payload
        )
        val json = runCatching { JSONObject(body) }.getOrNull()
            ?: throw IllegalStateException("সার্ভার থেকে সঠিক উত্তর আসেনি (HTTP $code)।")
        val paymentUrl = json.optString("paymentUrl").trim()
        val returnedInvoice = json.optString("invoiceId").trim().ifBlank { invoiceId }
        val errMsg = json.optString("error").trim()
        if (code in 200..299 && paymentUrl.startsWith("https://")) {
            CheckoutSession(paymentUrl = paymentUrl, invoiceId = returnedInvoice)
        } else {
            throw IllegalStateException(errMsg.ifBlank { "চেকআউট তৈরি ব্যর্থ হয়েছে (HTTP $code)।" })
        }
    }

    private suspend fun verifyViaProxy(
        proxyBase: String,
        cleanId: String,
        invoiceId: String
    ): Result<VerificationResult> = runCatching {
        val idToken = getFirebaseIdToken()
        val payload = JSONObject().apply {
            put("transactionId", cleanId)
            put("invoiceId", invoiceId.trim().take(60))
        }
        val (code, body) = postJson(
            url = "$proxyBase/rupantorpayVerify",
            headers = mapOf("Authorization" to "Bearer $idToken"),
            payload = payload
        )
        val json = runCatching { JSONObject(body) }.getOrNull()
            ?: throw IllegalStateException("যাচাই সার্ভার থেকে উত্তর আসেনি (HTTP $code)।")
        val ok = json.optBoolean("ok", false)
        val errMsg = json.optString("error").trim()
        if (code !in 200..299 || !ok) {
            throw IllegalStateException(errMsg.ifBlank { "পেমেন্ট যাচাই ব্যর্থ হয়েছে (HTTP $code)।" })
        }
        VerificationResult(
            transactionId = json.optString("transactionId").ifBlank { cleanId },
            trxId = json.optString("trxId").ifBlank { cleanId },
            amountBdt = json.optInt("amountBdt", 0),
            paymentMethod = json.optString("paymentMethod").ifBlank { "RupantorPay" },
            alreadyCreditedByServer = true
        )
    }

    private fun postJson(
        url: String,
        headers: Map<String, String>,
        payload: JSONObject
    ): Pair<Int, String> {
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = TIMEOUT_MS
            readTimeout = TIMEOUT_MS
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Accept", "application/json")
            headers.forEach { (k, v) -> setRequestProperty(k, v) }
        }
        return try {
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(payload.toString())
                writer.flush()
            }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val body = stream?.let {
                BufferedReader(InputStreamReader(it, Charsets.UTF_8)).use { reader -> reader.readText() }
            }.orEmpty()
            code to body
        } finally {
            conn.disconnect()
        }
    }
}
