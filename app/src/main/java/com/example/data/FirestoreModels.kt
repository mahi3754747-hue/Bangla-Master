package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class BadgeCategory(val label: String) {
    SPECIAL("Moderator & Esports"),
    CREATOR("Content Creators"),
    PRIME("Prime Badges"),
    CLASSIC("Classic Achievements")
}

enum class PlayerBadge(
    val id: String,
    val label: String,
    val shortLabel: String,
    val description: String,
    val category: BadgeCategory = BadgeCategory.CLASSIC,
    val tier: Int = 0
) {
    // --- Pic 2: Moderator & Esports ---
    MODERATOR(
        id = "MODERATOR",
        label = "Moderator",
        shortLabel = "MOD",
        description = "Official Bangla Master hexagonal gold 'F' moderator shield",
        category = BadgeCategory.SPECIAL,
        tier = 1
    ),
    ESPORTS_PRO(
        id = "ESPORTS_PRO",
        label = "Esports Pro",
        shortLabel = "E-PRO",
        description = "Crowned golden esports champion 'PRO' emblem",
        category = BadgeCategory.SPECIAL,
        tier = 2
    ),

    // --- Pic 2: Content Creators (3 V-Badge Tiers) ---
    CREATOR_V1(
        id = "CREATOR_V1",
        label = "Creator Tier I",
        shortLabel = "V-I",
        description = "Bronze hexagonal Content Creator V-Badge",
        category = BadgeCategory.CREATOR,
        tier = 1
    ),
    CREATOR_V2(
        id = "CREATOR_V2",
        label = "Creator Tier II",
        shortLabel = "V-II",
        description = "Crimson & gold winged wreath Creator V-Badge",
        category = BadgeCategory.CREATOR,
        tier = 2
    ),
    CREATOR_V3(
        id = "CREATOR_V3",
        label = "Creator Tier III",
        shortLabel = "V-III",
        description = "Royal purple & gold crowned wreath Creator V-Badge",
        category = BadgeCategory.CREATOR,
        tier = 3
    ),

    // --- Pic 2 & Video 3: Prime Badges 1-8 ---
    PRIME_1("PRIME_1", "Prime 1", "P1", "Prime Level 1 winged golden emblem", BadgeCategory.PRIME, 1),
    PRIME_2("PRIME_2", "Prime 2", "P2", "Prime Level 2 winged golden emblem", BadgeCategory.PRIME, 2),
    PRIME_3("PRIME_3", "Prime 3", "P3", "Prime Level 3 winged golden emblem", BadgeCategory.PRIME, 3),
    PRIME_4("PRIME_4", "Prime 4", "P4", "Prime Level 4 radiant diamond emblem", BadgeCategory.PRIME, 4),
    PRIME_5("PRIME_5", "Prime 5", "P5", "Prime Level 5 crest diamond emblem", BadgeCategory.PRIME, 5),
    PRIME_6("PRIME_6", "Prime 6", "P6", "Prime Level 6 gilded wing emblem", BadgeCategory.PRIME, 6),
    PRIME_7("PRIME_7", "Prime 7", "P7", "Prime Level 7 ascended spike-wing emblem", BadgeCategory.PRIME, 7),
    PRIME_8("PRIME_8", "Prime 8", "P8", "Ultimate Prime 8 amethyst crystal & radiant gold emblem", BadgeCategory.PRIME, 8),

    // --- Classic Existing Badges (preserved for compatibility) ---
    V_BADGE("V_BADGE", "V-Badge Verified", "V", "Official Free Fire style verified star badge", BadgeCategory.CLASSIC, 1),
    PRO_BADGE("PRO_BADGE", "Pro Badge", "PRO", "Bangladesh official esports pro tier emblem", BadgeCategory.CLASSIC, 2),
    CHAMPION("CHAMPION", "Champion", "CHAMP", "Tournament Booyah champion", BadgeCategory.CLASSIC, 3),
    TOP_FRAGGER("TOP_FRAGGER", "Top Fragger", "MVP", "Elite headshot & kill leader", BadgeCategory.CLASSIC, 4),
    LEGEND("LEGEND", "Legend", "LGND", "Veteran Bangla Master icon", BadgeCategory.CLASSIC, 5),
    CREATOR("CREATOR", "Verified Creator", "YT/TT", "Official content creator partner", BadgeCategory.CLASSIC, 6);

    companion object {
        fun fromId(id: String): PlayerBadge? = entries.firstOrNull { it.id == id }
    }
}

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
    val rulesAccepted: Boolean = false,
    val acceptedRulesVersion: Long = 0L,
    val signatureText: String = "",
    val signatureDate: String = "",
    val badges: List<String> = emptyList(),
    val referredBy: String = "",
    val referralCount: Long = 0L,
    val lastSpinDate: String = "",
    val accountStatus: String = "ACTIVE",
    val statusReason: String = "",
    val suspendedUntil: Long = 0L,
    val bestRank: String = "Bronze I",
    val seasonPoints: Long = 0L,
    val seasonMonth: String = "",
    val username: String = "",
    val recoveryEmail: String = "",
    val backupPasswordHash: String = "",
    val recoveryEmailVerified: Boolean = false,
    val phoneVerified: Boolean = false,
    val backupSetupDone: Boolean = false,
    val bannerUrl: String = "",
    val bio: String = "",
    val profileStatus: String = "Online",
    val rating: Double = 100.0,
    val xp: Long = 0L,
    val level: Long = 1L,
    val equippedTitle: String = "",
    val earnedTitles: List<String> = emptyList(),
    val lastActiveAtMillis: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GameModeDoc(
    @DocumentId val docId: String = "",
    val id: String = "",
    val title: String = "",
    val subtitle: String = "",
    val accentIndex: Long = 0L,
    val imageUrl: String = "",
    val presetKey: String = "br",
    val sortOrder: Long = 0L,
    val active: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TournamentDoc(
    @DocumentId val docId: String = "",
    val id: String = "",
    val title: String = "",
    val modeId: String = "br_match",
    val modeTitle: String = "BR Match",
    val gameName: String = "Free Fire",
    val matchType: String = "Squad",
    val mapName: String = "Bermuda",
    val version: String = "TPP Mobile",
    val scheduleLabel: String = "Today • 09:00 PM",
    val entryFee: Long = 20L,
    val prizePool: Long = 1000L,
    val perKill: Long = 15L,
    val totalSlots: Long = 48L,
    val filledSlots: Long = 0L,
    val isLive: Boolean = false,
    val isFeatured: Boolean = false,
    val status: String = "UPCOMING",
    val roomId: String = "",
    val roomPassword: String = "",
    val bannerUrl: String = "",
    val presetKey: String = "br",
    val winnerText: String = "",
    val startAtMillis: Long = 0L,
    val prizeListText: String = "",
    val rulesText: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PublicLeaderboardDoc(
    @DocumentId val docId: String = "",
    val userId: String = "",
    val displayName: String = "",
    val ign: String = "",
    val badges: List<String> = emptyList(),
    val totalMatches: Long = 0L,
    val totalKills: Long = 0L,
    val totalWins: Long = 0L,
    val totalEarnings: Long = 0L,
    val photoUrl: String = "",
    val bannerUrl: String = "",
    val bio: String = "",
    val profileStatus: String = "Online",
    val username: String = "",
    val rating: Double = 100.0,
    val level: Long = 1L,
    val equippedTitle: String = "",
    val earnedTitles: List<String> = emptyList(),
    val lastActiveAtMillis: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SupportThread(
    @DocumentId val docId: String = "",
    val userId: String = "",
    val userName: String = "",
    val userBadges: List<String> = emptyList(),
    val lastMessage: String = "",
    val lastSenderRole: String = "PLAYER",
    val unreadByAdmin: Boolean = false,
    val unreadByPlayer: Boolean = false,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SupportMessage(
    @DocumentId val id: String = "",
    val text: String = "",
    val senderRole: String = "PLAYER",
    val senderName: String = "",
    val mediaType: String = "TEXT", // TEXT, PHOTO, VIDEO, VOICE
    val mediaUrl: String = "",
    val mediaDurationSec: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SpinSegment(
    val label: String = "৳5",
    val amount: Long = 5L,
    val colorIndex: Long = 0L,
    val weight: Long = 10L,
    val rewardType: String = "CASH", // CASH, GIFT_BOX, FREE_TICKET
    val targetMatchId: String = "",
    val targetMatchTitle: String = ""
)

@Keep
@IgnoreExtraProperties
data class SpinConfig(
    val enabled: Boolean = true,
    val dailyLimit: Long = 1L,
    val segments: List<SpinSegment> = defaultSegments(),
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    companion object {
        fun defaultSegments(): List<SpinSegment> = listOf(
            SpinSegment("৳0", 0L, 0L, 25L),
            SpinSegment("৳2", 2L, 1L, 30L),
            SpinSegment("৳5", 5L, 2L, 20L),
            SpinSegment("৳10", 10L, 3L, 12L),
            SpinSegment("৳1", 1L, 4L, 25L),
            SpinSegment("৳20", 20L, 5L, 6L),
            SpinSegment("৳0", 0L, 6L, 20L),
            SpinSegment("৳50", 50L, 7L, 2L)
        )
    }
}

@Keep
@IgnoreExtraProperties
data class TutorialVideoItem(
    val id: String = "",
    val title: String = "",
    val subtitle: String = "",
    val videoUrl: String = "",
    val thumbnailUrl: String = "",
    val presetKey: String = "hero"
)

@Keep
@IgnoreExtraProperties
data class TutorialsConfig(
    val items: List<TutorialVideoItem> = defaultItems(),
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    companion object {
        fun defaultItems(): List<TutorialVideoItem> = listOf(
            TutorialVideoItem(
                id = "tut_withdraw",
                title = "কিভাবে টাকা উইথড্র করবেন?",
                subtitle = "Step-by-step bKash & Nagad Payout Guide",
                videoUrl = "https://www.youtube.com/results?search_query=free+fire+tournament+withdraw+guide",
                thumbnailUrl = "",
                presetKey = "hero"
            ),
            TutorialVideoItem(
                id = "tut_join",
                title = "টুর্নামেন্টে জয়েন ও Room ID নিয়ম",
                subtitle = "Join BR, Clash Squad & Claim Winnings Fast",
                videoUrl = "https://www.youtube.com/results?search_query=free+fire+custom+room+join+guide",
                thumbnailUrl = "",
                presetKey = "br"
            ),
            TutorialVideoItem(
                id = "tut_promo",
                title = "ভিডিও বানিয়ে ৳১,০০০ পর্যন্ত আয়!",
                subtitle = "TikTok / YouTube Video Promotion Offer",
                videoUrl = "https://www.youtube.com/results?search_query=free+fire+tiktok+edit+tutorial",
                thumbnailUrl = "",
                presetKey = "trophy"
            )
        )
    }
}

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
    val teamMode: String = "SOLO",
    val playerCount: Long = 1L,
    val totalFeePaid: Long = 0L,
    val teammatesSummary: String = "",
    val payerUsername: String = "",
    val userBadges: List<String> = emptyList(),
    val equippedTitle: String = "",
    val killsAwarded: Long = 0L,
    val positionAwarded: Long = 0L,
    val prizeAwarded: Long = 0L,
    val freeTicketUsed: Boolean = false,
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
    val verifyMode: String = "MANUAL",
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
    val roomId: String = "",
    val roomPassword: String = "",
    val tournamentId: String = "",
    val actionUrl: String = "",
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
    val trxId: String = "",
    val verifyMode: String = "WALLET_AUTO",
    val aiNote: String = "",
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
    BONUS("Bonus"),
    SPIN("Daily Spin"),
    REFERRAL("Referral Bonus");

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

@Keep
@IgnoreExtraProperties
data class AdminRoleDoc(
    @DocumentId val docId: String = "",
    val email: String = "",
    val displayName: String = "",
    val active: Boolean = true,
    val grantedBy: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PaymentSmsRecord(
    @DocumentId val docId: String = "",
    val trxId: String = "",
    val method: String = "bKash",
    val amount: Long = 0L,
    val senderNumber: String = "",
    val rawMessage: String = "",
    val claimed: Boolean = false,
    val claimedByUid: String = "",
    val uploadedByEmail: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

object AdminConfig {
    val OWNER_EMAILS = setOf("mahi3754747@gmail.com")
    val ADMIN_EMAILS = OWNER_EMAILS

    fun normalizeEmail(email: String?): String = email?.trim()?.lowercase().orEmpty()

    fun isOwnerEmail(email: String?): Boolean =
        normalizeEmail(email) in OWNER_EMAILS

    fun isAdminEmail(email: String?): Boolean = isOwnerEmail(email)
}

@Keep
@IgnoreExtraProperties
data class AppSettings(
    val sendMoneyNumber: String = TournamentCatalog.SAMPLE_SEND_MONEY_NUMBER,
    val bkashNumber: String = TournamentCatalog.SAMPLE_SEND_MONEY_NUMBER,
    val nagadNumber: String = TournamentCatalog.SAMPLE_SEND_MONEY_NUMBER,
    val rocketNumber: String = TournamentCatalog.SAMPLE_SEND_MONEY_NUMBER,
    val upayNumber: String = TournamentCatalog.SAMPLE_SEND_MONEY_NUMBER,
    val bkashEnabled: Boolean = true,
    val nagadEnabled: Boolean = true,
    val rocketEnabled: Boolean = true,
    val upayEnabled: Boolean = true,
    val marqueeText: String = "Booyah by BM_RAFI_YT  •  ৳1,500 Winner: PRO_TANVIR  •  RX. APURBO. 69  •  Daily Free Spin LIVE!",
    val winnersTickerText: String = "Booyah by IFN-SAMIR7, RX. APURBO. 69, BM_NAHID_X, PRO_TANVIR",
    val popupTitle: String = "Bangla Master Notice",
    val popupBody: String = "Deposit 299 Tk = 50 Tk Extra Bonus\nDeposit 499 Tk = 100 Tk Extra Bonus\nDeposit 999 Tk = 250 Tk Extra Bonus",
    val popupEnabled: Boolean = true,
    val minWithdraw: Long = 100L,
    val autoDepositEnabled: Boolean = true,
    val gatewayApiUrl: String = "",
    val referralBonus: Long = 5L,
    val welcomeBonusEnabled: Boolean = true,
    val welcomeBonusAmount: Long = 100L,
    val topBannerUrl: String = "",
    val topBannerLink: String = "",
    val xpPerLevel: Long = 200L,
    val levelUpRewardBdt: Long = 20L,
    val matchAutoDeleteMinutes: Long = 5L,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TopUpPackageDoc(
    @DocumentId val id: String = "",
    val name: String = "",
    val diamonds: String = "",
    val bonusLabel: String = "",
    val priceBdt: Long = 0L,
    val badge: String = "",
    val active: Boolean = true,
    val sortOrder: Int = 0,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toUiPackage(): TopUpPackage {
        val diamondInt = diamonds.filter { it.isDigit() }.toIntOrNull()
            ?: name.filter { it.isDigit() }.toIntOrNull()
            ?: 0
        return TopUpPackage(
            id = id.ifBlank { "pkg_${priceBdt}_${diamonds.filter { it.isLetterOrDigit() }}" },
            name = name.ifBlank { "$diamonds Diamond" },
            diamonds = diamondInt,
            bonusLabel = bonusLabel.ifBlank { "Direct UID" },
            priceBdt = priceBdt.toInt(),
            badge = badge.ifBlank { null }
        )
    }
}

@Keep
@IgnoreExtraProperties
data class SquadTeamDoc(
    @DocumentId val id: String = "",
    val name: String = "",
    val tag: String = "",
    val leaderUid: String = "",
    val leaderName: String = "",
    val captainUid: String = "",
    val captainName: String = "",
    val bio: String = "",
    val recruiting: Boolean = true,
    val maxMembers: Long = 4L,
    val memberUids: List<String> = emptyList(),
    val memberNames: List<String> = emptyList(),
    val seasonWins: Long = 0L,
    val totalWins: Long = 0L,
    val seasonPoints: Long = 0L,
    val totalEarnings: Long = 0L,
    val seasonMonth: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FairPlayReportDoc(
    @DocumentId val id: String = "",
    val reporterUid: String = "",
    val reporterName: String = "",
    val suspectUid: String = "",
    val suspectIgn: String = "",
    val matchTitle: String = "",
    val matchFee: String = "",
    val matchTime: String = "",
    val matchDate: String = "",
    val category: String = "Hack / Aimbot",
    val description: String = "",
    val evidenceUrl: String = "",
    val status: String = "OPEN",
    val adminNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SupportTicketDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val category: String = "General",
    val subject: String = "",
    val message: String = "",
    val status: String = "OPEN",
    val adminReply: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
