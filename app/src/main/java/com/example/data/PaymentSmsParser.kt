package com.example.data

/**
 * Parses incoming Bangladesh mobile-banking payment confirmation messages
 * (bKash, Nagad, Rocket, Upay) into a structured record for TrxID auto-verification.
 */
data class ParsedPaymentSms(
    val trxId: String,
    val method: String,
    val amount: Long,
    val senderNumber: String,
    val rawMessage: String
)

object PaymentSmsParser {

    private val trxRegexes = listOf(
        Regex("""(?:TrxID|TxnID|Txn\s*ID|Transaction\s*ID|Trx\s*ID)[:\s#]*([A-Za-z0-9]{6,20})""", RegexOption.IGNORE_CASE),
        Regex("""(?:ID)[:\s]+([A-Z0-9]{8,16})""")
    )

    private val amountRegexes = listOf(
        Regex("""(?:Tk\.?|BDT|৳)\s*([0-9][0-9,]*(?:\.[0-9]{1,2})?)""", RegexOption.IGNORE_CASE),
        Regex("""(?:received|cash\s*in|amount)[:\s]*(?:Tk\.?|BDT|৳)?\s*([0-9][0-9,]*(?:\.[0-9]{1,2})?)""", RegexOption.IGNORE_CASE)
    )

    private val phoneRegex = Regex("""(?:\+?88)?(01[3-9][0-9]{8})""")

    fun parse(rawText: String, sourceHint: String = ""): ParsedPaymentSms? {
        val text = rawText.trim()
        if (text.length < 8) return null

        val lower = "$sourceHint $text".lowercase()
        val isIncomingPayment = listOf(
            "received", "cash in", "send money", "deposit", "টাকা", "পেয়েছেন", "ক্যাশ ইন", "trxid", "txnid"
        ).any { lower.contains(it) }
        if (!isIncomingPayment) return null

        val method = when {
            lower.contains("bkash") || lower.contains("b-kash") || lower.contains("বিকাশ") -> "bKash"
            lower.contains("nagad") || lower.contains("নগদ") -> "Nagad"
            lower.contains("rocket") || lower.contains("dbbl") || lower.contains("16216") || lower.contains("রকেট") -> "Rocket"
            lower.contains("upay") || lower.contains("উপায়") -> "Upay"
            else -> return null
        }

        val trxId = trxRegexes.firstNotNullOfOrNull { regex ->
            regex.find(text)?.groupValues?.getOrNull(1)?.uppercase()?.trim()
        }?.takeIf { Regex("^[A-Z0-9]{6,20}$").matches(it) } ?: return null

        val amountDouble = amountRegexes.firstNotNullOfOrNull { regex ->
            regex.find(text)?.groupValues?.getOrNull(1)?.replace(",", "")?.toDoubleOrNull()
        } ?: return null

        val amount = amountDouble.toLong()
        if (amount !in 1L..500_000L) return null

        val sender = phoneRegex.find(text)?.groupValues?.getOrNull(1).orEmpty()

        return ParsedPaymentSms(
            trxId = trxId,
            method = method,
            amount = amount,
            senderNumber = sender,
            rawMessage = text.take(400)
        )
    }
}
