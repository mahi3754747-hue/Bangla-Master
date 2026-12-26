package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Three ultra-animated title tiers rendered IN FRONT OF player names.
 * Only Admins can grant these directly or via missions.
 */
enum class PlayerTitle(
    val id: String,
    val label: String,
    val shortLabel: String,
    val category: String
) {
    WINNING_TITLE("WINNING_TITLE", "Booyah King", "KING", "WINNING"),
    KILL_TITLE("KILL_TITLE", "Headshot Hunter", "SLAYER", "KILL"),
    LEADERBOARD_TITLE("LEADERBOARD_TITLE", "Top #1 Legend", "#1 PRO", "LEADERBOARD");

    companion object {
        fun fromId(id: String): PlayerTitle? = entries.firstOrNull { it.id == id }
    }
}

@Keep
@IgnoreExtraProperties
data class AppRuleItem(
    val title: String = "",
    val body: String = ""
)

@Keep
@IgnoreExtraProperties
data class RulesConfig(
    val appRules: List<AppRuleItem> = defaultAppRules(),
    val matchRules: List<AppRuleItem> = defaultMatchRules(),
    val roomRules: List<AppRuleItem> = defaultRoomRules(),
    val fairPlayRules: List<AppRuleItem> = defaultFairPlayRules(),
    val withdrawRules: List<AppRuleItem> = defaultWithdrawRules(),
    val rulesVersion: Long = 1L,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    companion object {
        fun defaultAppRules(): List<AppRuleItem> = listOf(
            AppRuleItem("১. ফেয়ার প্লে নিয়ম", "কোনো ধরনের হ্যাক, প্যানেল, স্ক্রিপ্ট, কনফিগ বা এমুলেটর ব্যবহার করলে অ্যাকাউন্ট স্থায়ীভাবে ব্যান করা হবে এবং টাকা রিফান্ড হবে না।"),
            AppRuleItem("২. সময় ও স্লট শৃঙ্খলা", "ম্যাচ শুরুর ১৫ মিনিট আগে MY MATCHES ও নোটিফিকেশনে Room ID ও Password পাবেন। নিজ নির্ধারিত স্লটে না বসলে কিক করা হতে পারে।"),
            AppRuleItem("৩. অ্যাড মানি ও অটো ডিপোজিট", "ভুয়া TrxID বা মিথ্যা ডিপোজিট রিকোয়েস্ট দিলে অ্যাকাউন্ট সাসপেন্ড হবে। সব পেমেন্ট সিস্টেম ও অ্যাডমিন দ্বারা যাচাইকৃত।"),
            AppRuleItem("৪. উইথড্র ও প্রাইজ মানি", "শুধুমাত্র Winning Balance (সর্বনিম্ন ৳১০০) bKash/Nagad/Rocket-এ উইথড্র করা যাবে। ফলাফল যাচাইয়ের পর প্রাইজ মানি যোগ হবে।"),
            AppRuleItem("৫. আচরণ ও সাপোর্ট", "রুম চ্যাটে বা সাপোর্ট চ্যাটে গালিগালাজ বা স্প্যামিং নিষিদ্ধ। সমস্যা হলে ইন-অ্যাপ লাইভ সাপোর্টে যোগাযোগ করুন।")
        )

        fun defaultMatchRules(): List<AppRuleItem> = listOf(
            AppRuleItem("স্লট নিয়ম", "ম্যাচে জয়েন করে আপনার নির্ধারিত Slot (#1–#48) নম্বরে বসুন।"),
            AppRuleItem("মোবাইল অনলি", "শুধুমাত্র মোবাইল প্লেয়াররা খেলতে পারবেন; পিসি/এমুলেটর সম্পূর্ণ নিষিদ্ধ।"),
            AppRuleItem("নো হ্যাক / নো টিমিং", "হ্যাক, প্যানেল বা Solo ম্যাচে টিমিং করলে পুরস্কার বাতিল ও ব্যান হবে।"),
            AppRuleItem("রুম আইডি শেয়ার নিষিদ্ধ", "বাইরের কাউকে Room ID ও Password দিলে পুরো স্কোয়াড বাতিল হবে।")
        )

        fun defaultRoomRules(): List<AppRuleItem> = listOf(
            AppRuleItem("১. Room ID ও Password প্রকাশের সময়", "ম্যাচ শুরুর ১০–১৫ মিনিট আগে এখানে ও নোটিফিকেশনে Room ID এবং Password দেওয়া হবে।"),
            AppRuleItem("২. নিজ নির্ধারিত স্লটে বসুন", "রেজিস্ট্রেশনের সময় পাওয়া Slot নম্বরেই বসতে হবে। অন্যের স্লটে বসলে কিক করা হবে ও রিফান্ড পাবেন না।"),
            AppRuleItem("৩. রুম তথ্য শেয়ার করবেন না", "বাইরের কোনো প্লেয়ারকে Room ID বা Password শেয়ার করলে আপনার ও স্কোয়াডের অ্যাকাউন্ট ব্যান হবে।"),
            AppRuleItem("৪. স্ক্রিনশট ও সঠিক তথ্য", "ম্যাচ চলাকালীন ও শেষে ফলাফলের স্ক্রিনশট সংরক্ষণ করুন এবং সঠিক In-Game Name ও UID দিয়ে জয়েন করুন।")
        )

        fun defaultFairPlayRules(): List<AppRuleItem> = listOf(
            AppRuleItem("১. নো হ্যাক ও নো প্যানেল", "যেকোনো ধরনের হ্যাক, হেডশট প্যানেল, রেগএডিট বা থার্ড-পার্টি টুল ব্যবহার সম্পূর্ণ নিষিদ্ধ।"),
            AppRuleItem("২. নো এমুলেটর ও নো টিমিং", "পিসি/এমুলেটর ব্যবহার অথবা Solo ম্যাচে অন্য প্লেয়ারের সাথে টিমিং করলে পুরস্কার বাতিল হবে।"),
            AppRuleItem("৩. ভদ্র আচরণ", "রুম বা ইন-অ্যাপ চ্যাটে গালাগালি, স্প্যাম বা প্রতারণামূলক আচরণ করলে স্থায়ী ব্যান দেওয়া হবে।")
        )

        fun defaultWithdrawRules(): List<AppRuleItem> = listOf(
            AppRuleItem("১. উইথড্র ব্যালেন্স", "শুধুমাত্র Winning Balance থেকে উইথড্র করা যাবে। Deposit ব্যালেন্স দিয়ে ম্যাচ খেলতে হবে।"),
            AppRuleItem("২. সঠিক পেমেন্ট নাম্বার", "bKash, Nagad বা Rocket এর সঠিক পার্সোনাল নাম্বার দিন। ভুল নাম্বারে টাকা গেলে কর্তৃপক্ষ দায়ী থাকবে না।"),
            AppRuleItem("৩. যাচাইয়ের সময়", "সাধারণত ১০ মিনিট থেকে ২৪ ঘণ্টার মধ্যে উইথড্র রিকোয়েস্ট যাচাই করে পেমেন্ট পাঠানো হয়।")
        )
    }
}

@Keep
@IgnoreExtraProperties
data class MissionDoc(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val missionType: String = "XP", // "XP" or "PRIZE"
    val rewardXp: Long = 50L,
    val rewardBdt: Long = 0L,
    val rewardTitleId: String = "",
    val targetMatches: Long = 1L,
    val targetKills: Long = 0L,
    val targetLevel: Long = 0L,
    val targetXp: Long = 0L,
    val active: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MissionClaimDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val missionId: String = "",
    val missionType: String = "XP",
    val rewardXp: Long = 0L,
    val rewardBdt: Long = 0L,
    @ServerTimestamp val claimedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CustomSpinGrantDoc(
    @DocumentId val id: String = "",
    val title: String = "Admin Bonus Spin",
    val targetUserId: String = "ALL", // "ALL" or specific UID
    val segments: List<SpinSegment> = emptyList(),
    val active: Boolean = true,
    val claimedBy: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GiftBoxDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "Mystery Gift Box",
    val rewardType: String = "CASH", // CASH, FREE_TICKET, TITLE
    val amountBdt: Long = 0L,
    val ticketMatchId: String = "",
    val ticketMatchTitle: String = "",
    val titleId: String = "",
    val opened: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FreeMatchTicketDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val matchId: String = "",
    val matchTitle: String = "",
    val used: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UsernameIndexDoc(
    @DocumentId val usernameLower: String = "",
    val userId: String = "",
    val displayName: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

/**
 * Helper to compute player rating, level, and hash/verify recovery backup passwords securely.
 * Passwords are NEVER stored in plaintext — always salted PBKDF2-HMAC-SHA256.
 */
object PlayerProgressionUtils {
    fun computeRating(totalKills: Long, totalWins: Long, totalEarnings: Long, totalMatches: Long): Double {
        val score = (totalKills * 2.5) + (totalWins * 25.0) + (totalEarnings * 0.08) + (totalMatches * 1.5)
        return (100.0 + score).coerceAtMost(9999.0)
    }

    fun computeLevel(xp: Long, xpPerLevel: Long): Int {
        val step = xpPerLevel.coerceAtLeast(50L)
        return ((xp / step) + 1L).toInt().coerceAtLeast(1)
    }

    fun xpIntoCurrentLevel(xp: Long, xpPerLevel: Long): Long {
        val step = xpPerLevel.coerceAtLeast(50L)
        return xp % step
    }

    /**
     * Reconciles stored profile level with level computed from live XP so players who leveled up
     * via matches, spins, missions, or admin grants never appear stuck on a lower level.
     */
    fun effectiveLevel(storedLevel: Long, xp: Long, xpPerLevel: Long): Long {
        val fromXp = computeLevel(xp, xpPerLevel).toLong()
        return maxOf(storedLevel.coerceAtLeast(1L), fromXp)
    }

    data class MissionProgress(
        val eligible: Boolean,
        val progress: Float,
        val curMatches: Long,
        val curKills: Long,
        val curLevel: Long,
        val curXp: Long,
        val hasAnyTarget: Boolean,
        val summaryBn: String
    )

    fun evaluateMission(
        mission: MissionDoc,
        totalMatches: Long,
        totalKills: Long,
        storedLevel: Long,
        xp: Long,
        xpPerLevel: Long
    ): MissionProgress {
        val curLevel = effectiveLevel(storedLevel, xp, xpPerLevel)
        val ratios = mutableListOf<Float>()
        val parts = mutableListOf<String>()

        if (mission.targetMatches > 0L) {
            ratios += (totalMatches.toFloat() / mission.targetMatches.toFloat()).coerceIn(0f, 1f)
            parts += "ম্যাচ: ${totalMatches.coerceAtMost(mission.targetMatches)}/${mission.targetMatches}"
        }
        if (mission.targetKills > 0L) {
            ratios += (totalKills.toFloat() / mission.targetKills.toFloat()).coerceIn(0f, 1f)
            parts += "কিল: ${totalKills.coerceAtMost(mission.targetKills)}/${mission.targetKills}"
        }
        if (mission.targetLevel > 0L) {
            ratios += (curLevel.toFloat() / mission.targetLevel.toFloat()).coerceIn(0f, 1f)
            parts += "লেভেল: ${curLevel.coerceAtMost(mission.targetLevel)}/${mission.targetLevel}"
        }
        if (mission.targetXp > 0L) {
            ratios += (xp.toFloat() / mission.targetXp.toFloat()).coerceIn(0f, 1f)
            parts += "XP: ${xp.coerceAtMost(mission.targetXp)}/${mission.targetXp}"
        }

        val matchesOk = totalMatches >= mission.targetMatches
        val killsOk = totalKills >= mission.targetKills
        val levelOk = curLevel >= mission.targetLevel
        val xpOk = xp >= mission.targetXp
        val eligible = matchesOk && killsOk && levelOk && xpOk
        val overallProgress = if (ratios.isEmpty()) 1f else ratios.average().toFloat().coerceIn(0f, 1f)
        val summary = if (parts.isEmpty()) "তাৎক্ষণিকভাবে ক্লেইমযোগ্য!" else parts.joinToString("  •  ")

        return MissionProgress(
            eligible = eligible,
            progress = if (eligible) 1f else overallProgress,
            curMatches = totalMatches,
            curKills = totalKills,
            curLevel = curLevel,
            curXp = xp,
            hasAnyTarget = parts.isNotEmpty(),
            summaryBn = summary
        )
    }

    fun formatCountdown(targetMillis: Long, nowMillis: Long): String {
        val diff = targetMillis - nowMillis
        if (diff <= 0L) return "LIVE NOW"
        val totalSec = diff / 1000L
        val days = totalSec / 86_400L
        val hours = (totalSec % 86_400L) / 3_600L
        val minutes = (totalSec % 3_600L) / 60L
        val seconds = totalSec % 60L
        return if (days > 0L) {
            "${days}d ${hours}h ${minutes}m"
        } else {
            String.format("%02d:%02d:%02d", hours, minutes, seconds)
        }
    }

    fun formatSuspendCountdown(untilMillis: Long, nowMillis: Long): String {
        val diff = untilMillis - nowMillis
        if (diff <= 0L) return "Expired"
        val totalSec = diff / 1000L
        val days = totalSec / 86_400L
        val hours = (totalSec % 86_400L) / 3_600L
        val minutes = (totalSec % 3_600L) / 60L
        val seconds = totalSec % 60L
        return if (days > 0L) {
            "${days} দিন ${hours} ঘণ্টা ${minutes} মি."
        } else {
            String.format("%02d:%02d:%02d", hours, minutes, seconds)
        }
    }

    fun hashPassword(password: String): String {
        val salt = ByteArray(16)
        SecureRandom().nextBytes(salt)
        val spec = PBEKeySpec(password.toCharArray(), salt, 12_000, 256)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val hash = factory.generateSecret(spec).encoded
        val enc = Base64.getEncoder()
        return "${enc.encodeToString(salt)}:${enc.encodeToString(hash)}"
    }

    fun verifyPassword(password: String, storedHash: String): Boolean {
        val parts = storedHash.split(":")
        if (parts.size != 2) return false
        return runCatching {
            val dec = Base64.getDecoder()
            val salt = dec.decode(parts[0])
            val expected = dec.decode(parts[1])
            val spec = PBEKeySpec(password.toCharArray(), salt, 12_000, 256)
            val actual = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
            if (actual.size != expected.size) return false
            var diff = 0
            for (i in actual.indices) diff = diff or (actual[i].toInt() xor expected[i].toInt())
            diff == 0
        }.getOrDefault(false)
    }
}
