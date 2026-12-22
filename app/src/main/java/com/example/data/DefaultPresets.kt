package com.example.data

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R

object DefaultPresets {

    val defaultModes: List<GameModeDoc> = listOf(
        GameModeDoc(
            id = "br_match",
            title = "BR Match",
            subtitle = "Full Map Classic",
            accentIndex = 0L,
            presetKey = "br",
            sortOrder = 0L,
            active = true
        ),
        GameModeDoc(
            id = "br_survival",
            title = "BR Survival",
            subtitle = "Zone Hold Challenge",
            accentIndex = 1L,
            presetKey = "hero",
            sortOrder = 1L,
            active = true
        ),
        GameModeDoc(
            id = "clash_squad",
            title = "Clash Squad",
            subtitle = "4v4 Custom Room",
            accentIndex = 2L,
            presetKey = "cs",
            sortOrder = 2L,
            active = true
        ),
        GameModeDoc(
            id = "katana_vs_katana",
            title = "Katana VS Katana",
            subtitle = "Blade Duel Room",
            accentIndex = 3L,
            presetKey = "trophy",
            sortOrder = 3L,
            active = true
        ),
        GameModeDoc(
            id = "cs_1v1",
            title = "CS 1 Vs 1",
            subtitle = "Headshot Duel",
            accentIndex = 4L,
            presetKey = "cs",
            sortOrder = 4L,
            active = true
        ),
        GameModeDoc(
            id = "lone_wolf",
            title = "Lone Wolf",
            subtitle = "Fast 1v1 / 2v2",
            accentIndex = 5L,
            presetKey = "br",
            sortOrder = 5L,
            active = true
        )
    )

    val defaultTournaments: List<TournamentDoc> = TournamentCatalog.tournaments.map { t ->
        TournamentDoc(
            id = t.id,
            title = t.title,
            modeId = when (t.category) {
                GameCategory.BR_MATCH -> "br_match"
                GameCategory.CLASH_SQUAD -> "clash_squad"
                GameCategory.CS_2V2 -> "clash_squad"
                GameCategory.CS_1V1 -> "cs_1v1"
                GameCategory.LONE_WOLF -> "lone_wolf"
                GameCategory.FREE_MATCH -> "br_survival"
            },
            modeTitle = t.category.title,
            gameName = t.gameName,
            matchType = t.matchType,
            mapName = t.mapName,
            version = t.version,
            scheduleLabel = t.scheduleLabel,
            entryFee = t.entryFee.toLong(),
            prizePool = t.prizePool.toLong(),
            perKill = t.perKill.toLong(),
            totalSlots = t.totalSlots.toLong(),
            filledSlots = t.filledSlots.toLong(),
            isLive = t.isLive,
            isFeatured = t.isFeatured,
            status = if (t.isLive) "LIVE" else "UPCOMING",
            roomId = t.demoRoomId,
            roomPassword = t.demoRoomPassword,
            bannerUrl = "",
            presetKey = when (t.category) {
                GameCategory.BR_MATCH, GameCategory.FREE_MATCH -> "br"
                else -> "cs"
            }
        )
    }

    @DrawableRes
    fun drawableForPreset(presetKey: String): Int = when (presetKey.lowercase()) {
        "hero" -> R.drawable.img_hero_arena_1797635257376
        "br" -> R.drawable.img_mode_br_1797635254708
        "cs" -> R.drawable.img_mode_cs_1797635257069
        "trophy" -> R.drawable.img_trophy_banner_1797635258529
        "logo" -> R.drawable.bm_official_logo
        else -> R.drawable.img_hero_arena_1797635257376
    }

    val modePresetOptions: List<Pair<String, String>> = listOf(
        "br" to "BR Island",
        "cs" to "Clash Squad",
        "hero" to "Arena Neon",
        "trophy" to "Champion Cup"
    )

    // Light pastel card footers matching reference screenshots
    fun lightCardTint(index: Long): Color = when ((index % 6L).toInt()) {
        0 -> Color(0xFFDCEEFF) // Sky blue
        1 -> Color(0xFFE6ECFF) // Soft indigo
        2 -> Color(0xFFE3F5EC) // Mint
        3 -> Color(0xFFFCE6EC) // Soft rose
        4 -> Color(0xFFEEE6FF) // Lavender
        else -> Color(0xFFFFF1DB) // Warm peach
    }

    fun lightCountColor(index: Long): Color = when ((index % 6L).toInt()) {
        0 -> Color(0xFF1D74D8)
        1 -> Color(0xFF3E5CE0)
        2 -> Color(0xFF158A5E)
        3 -> Color(0xFFD13F6B)
        4 -> Color(0xFF6B3FD1)
        else -> Color(0xFFC26A0B)
    }

    fun spinWheelColors(): List<Color> = listOf(
        Color(0xFF1E78FF),
        Color(0xFF10B981),
        Color(0xFF7B42F6),
        Color(0xFFF59E0B),
        Color(0xFF06B6D4),
        Color(0xFFEC4899),
        Color(0xFF6366F1),
        Color(0xFFEF4444)
    )
}

fun TournamentDoc.toLegacyTournament(
    modeImageData: String = "",
    modePresetKey: String = presetKey
): Tournament {
    val effectivePreset = modePresetKey.ifBlank { presetKey }.ifBlank { "br" }
    val effectiveBannerData = modeImageData.ifBlank { bannerUrl }
    val category = when (modeId) {
        "br_match" -> GameCategory.BR_MATCH
        "clash_squad" -> GameCategory.CLASH_SQUAD
        "cs_2v2" -> GameCategory.CS_2V2
        "cs_1v1" -> GameCategory.CS_1V1
        "lone_wolf" -> GameCategory.LONE_WOLF
        "free_match" -> GameCategory.FREE_MATCH
        else -> GameCategory.BR_MATCH
    }
    return Tournament(
        id = id.ifBlank { docId },
        title = title,
        category = category,
        gameName = gameName,
        matchType = matchType.ifBlank { "Solo" },
        mapName = mapName,
        version = version,
        scheduleLabel = scheduleLabel,
        entryFee = entryFee.toInt(),
        prizePool = prizePool.toInt(),
        perKill = perKill.toInt(),
        totalSlots = totalSlots.toInt(),
        filledSlots = filledSlots.toInt(),
        isLive = isLive,
        isFeatured = isFeatured,
        demoRoomId = roomId,
        demoRoomPassword = roomPassword,
        bannerRes = DefaultPresets.drawableForPreset(effectivePreset),
        prizeBreakdown = prizeListText
            .lines()
            .mapNotNull { line ->
                val trimmed = line.trim()
                if (trimmed.isBlank()) null
                else {
                    val parts = trimmed.split(":", "-", limit = 2)
                    if (parts.size == 2) parts[0].trim() to parts[1].trim()
                    else "Prize" to trimmed
                }
            }
            .ifEmpty {
                listOf(
                    "1st Place (Booyah)" to "৳${(prizePool * 0.45).toInt()}",
                    "2nd Place" to "৳${(prizePool * 0.25).toInt()}",
                    "3rd Place" to "৳${(prizePool * 0.15).toInt()}",
                    "Per Kill Bonus" to "৳$perKill / Kill"
                )
            },
        rules = rulesText
            .lines()
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .ifEmpty {
                listOf(
                    "Mobile players only — emulators, scripts, or panel hacks lead to instant ban.",
                    "Room ID & Password unlock in My Matches 15 minutes before start.",
                    "Sit strictly in your assigned slot number or you may be kicked.",
                    "No teaming with rival squads. Match recording may be requested for top 3."
                )
            },
        modeId = modeId,
        bannerData = effectiveBannerData,
        presetKey = effectivePreset,
        startAtMillis = startAtMillis,
        prizeListText = prizeListText,
        rulesText = rulesText
    )
}
