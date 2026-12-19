package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String = "",
    val ign: String = "",
    val ffUid: String = "",
    val mobileNumber: String = "",
    val teamName: String = "",
    val walletBalance: Long = 0L,
    val depositBalance: Long = 0L,
    val winningBalance: Long = 0L,
    val totalMatches: Long = 0L,
    val totalKills: Long = 0L,
    val totalWins: Long = 0L,
    val totalEarnings: Long = 0L,
    val referralCode: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MatchRegistration(
    @DocumentId val id: String = "",
    val userId: String = "",
    val tournamentId: String = "",
    val tournamentTitle: String = "",
    val gameMode: String = "",
    val mapName: String = "",
    val matchType: String = "",
    val entryFee: Long = 0L,
    val prizePool: Long = 0L,
    val perKill: Long = 0L,
    val scheduleLabel: String = "",
    val slotNumber: Long = 1L,
    val ign: String = "",
    val ffUid: String = "",
    val status: String = "REGISTERED",
    val roomId: String = "",
    val roomPassword: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WalletTransaction(
    @DocumentId val id: String = "",
    val userId: String = "",
    val type: String = "DEPOSIT",
    val amount: Long = 0L,
    val method: String = "Wallet",
    val accountNumber: String = "",
    val trxId: String = "",
    val invoiceId: String = "",
    val status: String = "PENDING",
    val note: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppNotification(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val body: String = "",
    val category: String = "MATCH",
    val unread: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TopUpOrder(
    @DocumentId val id: String = "",
    val userId: String = "",
    val packageName: String = "",
    val diamonds: Long = 0L,
    val price: Long = 0L,
    val playerUid: String = "",
    val method: String = "Wallet",
    val status: String = "PENDING",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class VideoPromoSubmission(
    @DocumentId val id: String = "",
    val userId: String = "",
    val videoUrl: String = "",
    val platform: String = "TikTok",
    val status: String = "PENDING",
    val rewardAmount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

enum class RegistrationStatus(val label: String) {
    REGISTERED("Joined"),
    LIVE("Room Live"),
    COMPLETED("Completed");

    companion object {
        fun fromRaw(raw: String): RegistrationStatus =
            entries.firstOrNull { it.name == raw } ?: REGISTERED
    }
}

enum class TransactionType(val label: String) {
    DEPOSIT("Add Money"),
    WITHDRAW("Withdraw"),
    ENTRY_FEE("Match Entry"),
    WINNING("Winning"),
    TOP_UP("Diamond Top-Up"),
    BONUS("Bonus");

    companion object {
        fun fromRaw(raw: String): TransactionType =
            entries.firstOrNull { it.name == raw } ?: DEPOSIT
    }
}

enum class TransactionStatus(val label: String) {
    COMPLETED("Success"),
    PENDING("Pending"),
    REJECTED("Rejected");

    companion object {
        fun fromRaw(raw: String): TransactionStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

object AdminConfig {
    val ADMIN_EMAILS = setOf("mahi3754747@gmail.com")
    fun isAdminEmail(email: String?): Boolean =
        !email.isNullOrBlank() && email.trim().lowercase() in ADMIN_EMAILS
}

@Keep
@IgnoreExtraProperties
data class AppSettings(
    val sendMoneyNumber: String = TournamentCatalog.SAMPLE_SEND_MONEY_NUMBER,
    val marqueeText: String = "কম দামে ডায়মন্ড টপ আপ করতে নিচে Top Up বাটনে ক্লিক করুন।   •   ডিপোজিট বোনাস অফার চলছে — আজই অ্যাড মানি করুন!",
    val popupTitle: String = "Bangla Master Notice",
    val popupBody: String = "Deposit 299 Tk = 50 Tk Extra Bonus\nDeposit 499 Tk = 100 Tk Extra Bonus\nDeposit 999 Tk = 250 Tk Extra Bonus",
    val popupEnabled: Boolean = true,
    val minWithdraw: Long = 100L,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

