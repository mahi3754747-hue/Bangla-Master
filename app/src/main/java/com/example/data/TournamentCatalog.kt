package com.example.data

import androidx.annotation.DrawableRes
import com.example.R

enum class GameCategory(val id: String, val title: String, val subtitle: String, val matchesCountLabel: String) {
    BR_MATCH("br_match", "BR Match", "Full Map Classic", "15 matches found"),
    CLASH_SQUAD("clash_squad", "Clash Squad", "4v4 Custom Room", "18 matches found"),
    CS_2V2("cs_2v2", "CS 2 Vs 2", "Duo Tactical Rush", "6 matches found"),
    CS_1V1("cs_1v1", "CS 1 Vs 1", "Headshot Duel Room", "28 matches found"),
    LONE_WOLF("lone_wolf", "Lone Wolf", "1v1 / 2v2 Fast Duel", "12 matches found"),
    FREE_MATCH("free_match", "Free Match", "Zero Entry Practice", "8 matches found")
}

data class Tournament(
    val id: String,
    val title: String,
    val category: GameCategory,
    val gameName: String,
    val matchType: String,
    val mapName: String,
    val version: String,
    val scheduleLabel: String,
    val entryFee: Int,
    val prizePool: Int,
    val perKill: Int,
    val totalSlots: Int,
    val filledSlots: Int,
    val isLive: Boolean,
    val isFeatured: Boolean,
    val demoRoomId: String,
    val demoRoomPassword: String,
    @DrawableRes val bannerRes: Int,
    val prizeBreakdown: List<Pair<String, String>>,
    val rules: List<String>,
    val modeId: String = "",
    val bannerData: String = "",
    val presetKey: String = "br",
    val startAtMillis: Long = 0L,
    val prizeListText: String = "",
    val rulesText: String = ""
)

data class TopUpPackage(
    val id: String,
    val name: String,
    val diamonds: Int,
    val bonusLabel: String,
    val priceBdt: Int,
    val badge: String? = null
)

data class LeaderboardEntry(
    val rank: Int,
    val name: String,
    val paidMatches: Int,
    val winningsBdt: Int,
    val rewardPrizeBdt: Int
)

object TournamentCatalog {
    const val SAMPLE_SEND_MONEY_NUMBER = "01811000000"

    val prizeTiers: List<Pair<String, String>> = listOf(
        "১ম" to "৳300",
        "২য়" to "৳200",
        "৩য়" to "৳150",
        "৪র্থ" to "৳80",
        "৫ম" to "৳70",
        "৬ষ্ঠ" to "৳60",
        "৭ম" to "৳50",
        "৮ম" to "৳40",
        "৯ম" to "৳30",
        "১০ম" to "৳20"
    )

    val videoPromoPayouts: List<Pair<String, String>> = listOf(
        "১,০০০" to "৳৩০",
        "২,০০০" to "৳৬০",
        "৩,০০০" to "৳৯০",
        "৪,০০০" to "৳১২০",
        "৫,০০০" to "৳১৫০",
        "১০,০০০" to "৳৩০০",
        "২০,০০০" to "৳৫০০",
        "৩০,০০০" to "৳৬০০",
        "৪০,০০০" to "৳৮০০",
        "৫০,০০০" to "৳১,০০০"
    )

    val tournaments: List<Tournament> = listOf(
        Tournament(
            id = "bm_br_mega_01",
            title = "Bangla Master Grand Cup #48",
            category = GameCategory.BR_MATCH,
            gameName = "Free Fire",
            matchType = "Squad",
            mapName = "Bermuda",
            version = "TPP Mobile",
            scheduleLabel = "Today • 09:00 PM",
            entryFee = 40,
            prizePool = 5000,
            perKill = 25,
            totalSlots = 48,
            filledSlots = 39,
            isLive = true,
            isFeatured = true,
            demoRoomId = "84920173",
            demoRoomPassword = "BM48",
            bannerRes = R.drawable.img_hero_arena_1797635257376,
            prizeBreakdown = listOf(
                "1st Place (Booyah)" to "৳1,500",
                "2nd Place" to "৳900",
                "3rd Place" to "৳600",
                "Per Kill Bonus" to "৳25 / Kill"
            ),
            rules = listOf(
                "Mobile players only — emulators, scripts, or panel hacks lead to instant ban.",
                "Room ID & Password unlock in My Matches 15 minutes before start.",
                "Sit strictly in your assigned slot number or you may be kicked.",
                "No teaming with rival squads. Match recording may be requested for top 3."
            )
        ),
        Tournament(
            id = "bm_br_solo_02",
            title = "BR Solo Survivor Night #112",
            category = GameCategory.BR_MATCH,
            gameName = "Free Fire",
            matchType = "Solo",
            mapName = "Purgatory",
            version = "TPP Mobile",
            scheduleLabel = "Today • 10:15 PM",
            entryFee = 20,
            prizePool = 1200,
            perKill = 15,
            totalSlots = 48,
            filledSlots = 31,
            isLive = false,
            isFeatured = true,
            demoRoomId = "73829104",
            demoRoomPassword = "SOLO",
            bannerRes = R.drawable.img_mode_br_1797635254708,
            prizeBreakdown = listOf(
                "1st Place" to "৳400",
                "2nd Place" to "৳220",
                "3rd Place" to "৳130",
                "Per Kill Bonus" to "৳15 / Kill"
            ),
            rules = listOf(
                "Minimum account level 35 required to enter paid BR rooms.",
                "Room closes strictly at match time — join at least 5 minutes early.",
                "Use the exact In-Game Name (IGN) entered during registration."
            )
        ),
        Tournament(
            id = "bm_cs_4v4_03",
            title = "Clash Squad Pro 4v4 #89",
            category = GameCategory.CLASH_SQUAD,
            gameName = "Free Fire",
            matchType = "4v4 Squad",
            mapName = "Bermuda CS",
            version = "Unlimited Ammo",
            scheduleLabel = "Today • 08:30 PM",
            entryFee = 50,
            prizePool = 800,
            perKill = 0,
            totalSlots = 8,
            filledSlots = 6,
            isLive = true,
            isFeatured = true,
            demoRoomId = "55201948",
            demoRoomPassword = "CS89",
            bannerRes = R.drawable.img_mode_cs_1797635257069,
            prizeBreakdown = listOf(
                "Winning Squad" to "৳720",
                "MVP Bonus" to "৳80"
            ),
            rules = listOf(
                "No double sniper, no roof camping, and no grenade spam in Round 1–2.",
                "Gun properties OFF, character skills ON (strictly no hack/config).",
                "Wait for host command in room chat before starting."
            )
        ),
        Tournament(
            id = "bm_cs1v1_09",
            title = "CS 1 Vs 1 Headshot Duel #28",
            category = GameCategory.CS_1V1,
            gameName = "Free Fire",
            matchType = "1v1 Solo",
            mapName = "Bermuda CS",
            version = "Desert Eagle + M1887",
            scheduleLabel = "Today • 07:00 PM",
            entryFee = 30,
            prizePool = 500,
            perKill = 0,
            totalSlots = 2,
            filledSlots = 1,
            isLive = true,
            isFeatured = true,
            demoRoomId = "66441122",
            demoRoomPassword = "HS28",
            bannerRes = R.drawable.img_mode_cs_1797635257069,
            prizeBreakdown = listOf(
                "Match Winner" to "৳460",
                "Headshot Bonus" to "৳40"
            ),
            rules = listOf(
                "Best of 7 rounds, Desert Eagle / M1887 / UMP allowed.",
                "No rooftop camping or zone holding."
            )
        ),
        Tournament(
            id = "bm_lw_1v1_04",
            title = "Lone Wolf One-Tap Duel #204",
            category = GameCategory.LONE_WOLF,
            gameName = "Free Fire",
            matchType = "1v1 Solo",
            mapName = "Iron Cage",
            version = "Desert Eagle + M1887",
            scheduleLabel = "Starts in 25 min",
            entryFee = 30,
            prizePool = 500,
            perKill = 0,
            totalSlots = 2,
            filledSlots = 1,
            isLive = true,
            isFeatured = false,
            demoRoomId = "90124455",
            demoRoomPassword = "LW01",
            bannerRes = R.drawable.img_mode_cs_1797635257069,
            prizeBreakdown = listOf(
                "Match Winner" to "৳460",
                "High Headshot Bonus" to "৳40"
            ),
            rules = listOf(
                "Best of 7 rounds, headshots and fair rush encouraged.",
                "No medkit abuse outside zone, no double gun glitches."
            )
        ),
        Tournament(
            id = "bm_free_05",
            title = "Daily Free Community Scrim #19",
            category = GameCategory.FREE_MATCH,
            gameName = "Free Fire",
            matchType = "Solo",
            mapName = "Kalahari",
            version = "TPP Mobile",
            scheduleLabel = "Today • 07:45 PM",
            entryFee = 0,
            prizePool = 300,
            perKill = 5,
            totalSlots = 48,
            filledSlots = 41,
            isLive = false,
            isFeatured = false,
            demoRoomId = "33918274",
            demoRoomPassword = "FREE",
            bannerRes = R.drawable.img_mode_br_1797635254708,
            prizeBreakdown = listOf(
                "1st Place (Booyah)" to "৳100",
                "2nd Place" to "৳60",
                "Per Kill" to "৳5 / Kill"
            ),
            rules = listOf(
                "100% free entry open to all verified Bangla Master players.",
                "One slot per account per day to keep scrims fair."
            )
        ),
        Tournament(
            id = "bm_cs2v2_06",
            title = "CS 2 Vs 2 Rush Arena #57",
            category = GameCategory.CS_2V2,
            gameName = "Free Fire",
            matchType = "2v2 Duo",
            mapName = "Alpine CS",
            version = "No Skills",
            scheduleLabel = "Tomorrow • 03:00 PM",
            entryFee = 30,
            prizePool = 600,
            perKill = 0,
            totalSlots = 4,
            filledSlots = 2,
            isLive = false,
            isFeatured = false,
            demoRoomId = "61728394",
            demoRoomPassword = "DUO2",
            bannerRes = R.drawable.img_mode_cs_1797635257069,
            prizeBreakdown = listOf(
                "Winning Duo" to "৳540",
                "Top Killer" to "৳60"
            ),
            rules = listOf(
                "Limited ammo ON, no Gloo Wall break glitches, no skill spam.",
                "Captains must join 10 minutes before scheduled match time."
            )
        ),
        Tournament(
            id = "bm_br_duo_07",
            title = "Weekend Duo Royale Cup #12",
            category = GameCategory.BR_MATCH,
            gameName = "Free Fire",
            matchType = "Duo",
            mapName = "NexTerra",
            version = "TPP Mobile",
            scheduleLabel = "Friday • 09:30 PM",
            entryFee = 35,
            prizePool = 3000,
            perKill = 20,
            totalSlots = 48,
            filledSlots = 26,
            isLive = false,
            isFeatured = false,
            demoRoomId = "44102938",
            demoRoomPassword = "CUP12",
            bannerRes = R.drawable.img_trophy_banner_1797635258529,
            prizeBreakdown = listOf(
                "1st Place Duo" to "৳900",
                "2nd Place Duo" to "৳550",
                "3rd Place Duo" to "৳350",
                "Per Kill Bonus" to "৳20 / Kill"
            ),
            rules = listOf(
                "Both duo teammates must use registered IGNs.",
                "Payouts settle within 30 minutes of result verification."
            )
        )
    )

    val topUpPackages: List<TopUpPackage> = listOf(
        TopUpPackage("dm_25", "25 Diamonds", 25, "Instant BD UID", 25),
        TopUpPackage("dm_50", "50 Diamonds", 50, "Instant BD UID", 45),
        TopUpPackage("dm_115", "115 Diamonds", 115, "Most Popular", 85, "HOT"),
        TopUpPackage("dm_240", "240 Diamonds", 240, "Fast Delivery", 175),
        TopUpPackage("dm_610", "610 Diamonds", 610, "Best Value", 435, "SAVE"),
        TopUpPackage("dm_weekly", "Weekly Membership", 450, "450💎 Total", 160, "VIP"),
        TopUpPackage("dm_monthly", "Monthly Membership", 2600, "2600💎 Total", 790, "PRO"),
        TopUpPackage("dm_levelup", "Level Up Pass", 800, "One-Time", 165)
    )

    fun leaderboardFor(tabIndex: Int): List<LeaderboardEntry> {
        val base = listOf(
            LeaderboardEntry(1, "618074", 273, 14230, 300),
            LeaderboardEntry(2, "immvpx7", 222, 6110, 200),
            LeaderboardEntry(3, "sajid009", 214, 10920, 150),
            LeaderboardEntry(4, "RXSELH", 205, 11995, 80),
            LeaderboardEntry(5, "SK_RAFI_YT", 188, 9840, 70),
            LeaderboardEntry(6, "BM_NAHID_X", 171, 8420, 60),
            LeaderboardEntry(7, "PRO_TANVIR", 159, 7650, 50),
            LeaderboardEntry(8, "SILENT_ARIF", 142, 6310, 40),
            LeaderboardEntry(9, "MR_JIHAD_07", 131, 5120, 30),
            LeaderboardEntry(10, "NOOB_FAHIM", 119, 4490, 20)
        )
        return when (tabIndex) {
            1 -> base.map { it.copy(name = "${it.name}_S11", paidMatches = (it.paidMatches * 0.85).toInt(), winningsBdt = (it.winningsBdt * 0.9).toInt()) }
            2 -> base.map { it.copy(paidMatches = it.paidMatches * 3, winningsBdt = it.winningsBdt * 3) }
            else -> base
        }
    }

    fun bannerResFor(category: GameCategory): Int = when (category) {
        GameCategory.BR_MATCH, GameCategory.FREE_MATCH -> R.drawable.img_mode_br_1797635254708
        GameCategory.CLASH_SQUAD, GameCategory.CS_2V2, GameCategory.CS_1V1, GameCategory.LONE_WOLF -> R.drawable.img_mode_cs_1797635257069
    }
}
