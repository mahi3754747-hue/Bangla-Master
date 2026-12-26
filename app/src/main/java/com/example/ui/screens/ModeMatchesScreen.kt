package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameModeDoc
import com.example.data.MatchRegistration
import com.example.data.Tournament
import com.example.data.TournamentDoc
import com.example.data.toLegacyTournament
import com.example.ui.components.ModeImage
import com.example.ui.components.premiumCardEntrance
import com.example.ui.components.primeShimmerSweep
import com.example.ui.theme.DisplayFontFamily
import kotlin.math.max

private val EmeraldPrimary = Color(0xFF16A34A)
private val EmeraldSoftTint = Color(0xFFE8FBF0)
private val EmeraldMintBorder = Color(0xFF34D399)

/**
 * Redesigned Battle Royal / Game Mode match list matching reference Screenshots 2 & 4
 * with UPCOMING / RESULTS pill switcher, crisp banner overlay, 3-column metrics,
 * emerald progress bar, countdown pill, Prizes / Rules dialogs, and bold emerald CTA.
 */
@Composable
fun ModeMatchesScreen(
    mode: GameModeDoc,
    allTournaments: List<TournamentDoc>,
    registrations: List<MatchRegistration>,
    onTournamentClick: (Tournament) -> Unit,
    onBack: () -> Unit,
    matchAutoDeleteMinutes: Long = 5L,
    rulesConfig: com.example.data.RulesConfig = com.example.data.RulesConfig()
) {
    BackHandler(onBack = onBack)

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = UPCOMING, 1 = RESULTS
    var refreshTick by remember { mutableIntStateOf(0) }
    var dialogPrizesFor by remember { mutableStateOf<Tournament?>(null) }
    var dialogRulesFor by remember { mutableStateOf<Tournament?>(null) }

    val nowMillis = remember(refreshTick) { System.currentTimeMillis() }
    val modeMatches = remember(allTournaments, mode.id, nowMillis, matchAutoDeleteMinutes) {
        allTournaments.filter { doc ->
            doc.modeId == mode.id &&
                (doc.startAtMillis <= 0L ||
                    doc.status.equals("COMPLETED", ignoreCase = true) ||
                    nowMillis <= doc.startAtMillis + matchAutoDeleteMinutes.coerceAtLeast(1L) * 60_000L)
        }
    }
    val upcomingMatches = remember(modeMatches) {
        modeMatches.filter { !it.status.equals("COMPLETED", ignoreCase = true) }
    }
    val resultMatches = remember(modeMatches) {
        modeMatches.filter { it.status.equals("COMPLETED", ignoreCase = true) }
    }
    val joinedIds = remember(registrations) { registrations.map { it.tournamentId }.toSet() }

    val isDark = MaterialTheme.colorScheme.background.red < 0.3f
    val screenBg = if (isDark) MaterialTheme.colorScheme.background else Color(0xFFF6F7FA)
    val cardBg = if (isDark) MaterialTheme.colorScheme.surface else Color.White
    val headerBg = if (isDark) MaterialTheme.colorScheme.surface else Color.White
    val titleColor = if (isDark) MaterialTheme.colorScheme.onSurface else Color(0xFF0F172A)
    val mutedColor = if (isDark) MaterialTheme.colorScheme.onSurfaceVariant else Color(0xFF64748B)
    val pillBg = if (isDark) MaterialTheme.colorScheme.surfaceVariant else Color(0xFFF1F5F9)
    val mintBg = if (isDark) EmeraldPrimary.copy(alpha = 0.2f) else EmeraldSoftTint
    val displayed = if (selectedTab == 0) upcomingMatches else resultMatches

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(screenBg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Crisp Top Bar matching Screenshots 2 & 4
        Surface(
            color = headerBg,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("mode_matches_back_btn")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = titleColor)
                }
                Text(
                    text = mode.title.uppercase(),
                    fontFamily = DisplayFontFamily,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = titleColor,
                    letterSpacing = 0.6.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = { refreshTick++ },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("mode_matches_refresh_btn")
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(mintBg)
                            .border(1.dp, EmeraldMintBorder.copy(alpha = 0.7f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.Refresh,
                            contentDescription = "Refresh",
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }

        // UPCOMING (N) / RESULTS (N) Two-tab pill switcher
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ModeTabPill(
                label = "UPCOMING (${upcomingMatches.size})",
                icon = Icons.Rounded.Bolt,
                iconTint = Color(0xFFF59E0B),
                selected = selectedTab == 0,
                isDark = isDark,
                onClick = { selectedTab = 0 },
                modifier = Modifier.weight(1f).testTag("mode_tab_upcoming")
            )
            ModeTabPill(
                label = "RESULTS (${resultMatches.size})",
                icon = Icons.Rounded.EmojiEvents,
                iconTint = Color(0xFFF59E0B),
                selected = selectedTab == 1,
                isDark = isDark,
                onClick = { selectedTab = 1 },
                modifier = Modifier.weight(1f).testTag("mode_tab_results")
            )
        }

        AnimatedContent(
            targetState = selectedTab,
            transitionSpec = { fadeIn(tween(240)) togetherWith fadeOut(tween(180)) },
            label = "mode_tab_content",
            modifier = Modifier.weight(1f)
        ) { tab ->
            val list = if (tab == 0) upcomingMatches else resultMatches
            if (list.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = cardBg,
                        shadowElevation = 2.dp,
                        modifier = Modifier.border(1.dp, if (isDark) Color(0xFF1F2937) else Color(0xFFE2E8F0), RoundedCornerShape(22.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(44.dp))
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = if (tab == 0) "এই মোডে এখনো কোনো ম্যাচ নেই" else "এখনো কোনো রেজাল্ট নেই",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = titleColor
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (tab == 0) "অ্যাডমিন নতুন ম্যাচ যোগ করলে এখানে সাথে সাথে দেখা যাবে।" else "ম্যাচ শেষ হলে রেজাল্ট এখানে দেখাবে।",
                                fontSize = 12.5.sp,
                                color = mutedColor
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    itemsIndexed(list, key = { _, it -> it.id.ifBlank { it.docId } }) { idx, doc ->
                        val legacy = remember(doc, mode.imageUrl, mode.presetKey) {
                            doc.toLegacyTournament(modeImageData = mode.imageUrl, modePresetKey = mode.presetKey)
                        }
                        val joined = doc.id in joinedIds
                        val rawCode = doc.id.ifBlank { doc.docId }.takeLast(6).uppercase()
                        val matchCode = "#$rawCode"
                        val pctTarget = if (doc.totalSlots > 0) (doc.filledSlots.toFloat() / doc.totalSlots).coerceIn(0f, 1f) else 0f
                        val pct by animateFloatAsState(
                            targetValue = pctTarget,
                            animationSpec = tween(durationMillis = 680, easing = FastOutSlowInEasing),
                            label = "slot_progress_$rawCode"
                        )
                        val countdownLabel = remember(doc.startAtMillis, nowMillis) {
                            if (doc.startAtMillis <= 0L) "Starts In: Soon"
                            else {
                                val diffSec = max(0L, (doc.startAtMillis - nowMillis) / 1000L)
                                val h = diffSec / 3600L
                                val m = (diffSec % 3600L) / 60L
                                val s = diffSec % 60L
                                if (h > 0L) "Starts In: ${h}h ${m}m" else "Starts In: ${m}m ${s}s"
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = cardBg,
                            shadowElevation = if (isDark) 2.dp else 5.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .premiumCardEntrance(delayMillis = (idx.coerceAtMost(5)) * 55)
                                .border(
                                    width = 1.dp,
                                    color = if (isDark) Color(0xFF1F2937) else Color(0xFFE5E7EB),
                                    shape = RoundedCornerShape(22.dp)
                                )
                                .clip(RoundedCornerShape(22.dp))
                                .clickable { onTournamentClick(legacy) }
                        ) {
                            Column {
                                // Full-width Banner with top-left UPCOMING pill, top-right #CODE pill & bottom title/subtitle gradient
                                Box(modifier = Modifier.fillMaxWidth().height(152.dp)) {
                                    ModeImage(
                                        imageData = mode.imageUrl,
                                        presetKey = mode.presetKey.ifBlank { doc.presetKey },
                                        contentDescription = doc.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    // Bottom gradient scrim for crisp white text
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(92.dp)
                                            .align(Alignment.BottomCenter)
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f))
                                                )
                                            )
                                    )
                                    // Top-left status pill
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = if (doc.isLive) Color(0xFFEF4444) else EmeraldPrimary,
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(12.dp)
                                    ) {
                                        Text(
                                            text = if (doc.isLive) "LIVE" else doc.status.ifBlank { "UPCOMING" }.uppercase(),
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White,
                                            letterSpacing = 0.5.sp,
                                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 4.dp)
                                        )
                                    }
                                    // Top-right #CODE dark translucent pill
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = Color.Black.copy(alpha = 0.58f),
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(12.dp)
                                    ) {
                                        Text(
                                            text = matchCode,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                    // Bottom title & subtitle
                                    Column(
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .padding(horizontal = 14.dp, vertical = 12.dp)
                                    ) {
                                        Text(
                                            text = doc.title.uppercase(),
                                            fontFamily = DisplayFontFamily,
                                            fontSize = 19.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                Icons.Rounded.SportsEsports,
                                                contentDescription = null,
                                                tint = Color.White.copy(alpha = 0.9f),
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Text(
                                                text = "${doc.matchType.ifBlank { "Solo" }} · Mobile · ${doc.mapName.ifBlank { "BERMUDA" }}",
                                                fontSize = 12.sp,
                                                color = Color.White.copy(alpha = 0.92f),
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                    }
                                }

                                // 3 Centered Metrics (ENTRY | PRIZE POOL | PLAYERS)
                                Column(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceEvenly
                                    ) {
                                        CenteredMatchMetric(
                                            value = "${doc.entryFee}৳",
                                            label = "ENTRY",
                                            valueColor = titleColor,
                                            labelColor = mutedColor,
                                            modifier = Modifier.weight(1f)
                                        )
                                        CenteredMatchMetric(
                                            value = "${doc.prizePool}৳",
                                            label = "PRIZE POOL",
                                            valueColor = EmeraldPrimary,
                                            labelColor = mutedColor,
                                            modifier = Modifier.weight(1f)
                                        )
                                        CenteredMatchMetric(
                                            value = "${doc.filledSlots}/${doc.totalSlots}",
                                            label = "PLAYERS",
                                            valueColor = titleColor,
                                            labelColor = mutedColor,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }

                                    // Thin emerald progress bar
                                    LinearProgressIndicator(
                                        progress = { pct },
                                        color = EmeraldPrimary,
                                        trackColor = if (isDark) Color(0xFF1F2937) else Color(0xFFE5E7EB),
                                        strokeCap = StrokeCap.Round,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(5.dp)
                                            .clip(RoundedCornerShape(999.dp))
                                    )

                                    // Date + Starts In mint pill row
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(9.dp),
                                            color = pillBg
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    Icons.Rounded.CalendarMonth,
                                                    contentDescription = null,
                                                    tint = mutedColor,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                                Spacer(Modifier.width(4.dp))
                                                Text(
                                                    text = doc.scheduleLabel,
                                                    fontSize = 11.5.sp,
                                                    color = titleColor,
                                                    fontWeight = FontWeight.Medium
                                                )
                                            }
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(9.dp),
                                            color = mintBg
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    Icons.Rounded.Schedule,
                                                    contentDescription = null,
                                                    tint = EmeraldPrimary,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                                Spacer(Modifier.width(4.dp))
                                                Text(
                                                    text = countdownLabel,
                                                    fontSize = 11.5.sp,
                                                    color = EmeraldPrimary,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }
                                        }
                                    }

                                    // Action Row: Prizes | Rules | Bold Emerald CTA (Room ID / Join Now)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            onClick = { dialogPrizesFor = legacy },
                                            shape = RoundedCornerShape(14.dp),
                                            color = pillBg,
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(15.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("Prizes", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = titleColor)
                                            }
                                        }
                                        Surface(
                                            onClick = { dialogRulesFor = legacy },
                                            shape = RoundedCornerShape(14.dp),
                                            color = pillBg,
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(Icons.Rounded.FormatListBulleted, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(15.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("Rules", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = titleColor)
                                            }
                                        }
                                        Button(
                                            onClick = { onTournamentClick(legacy) },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = EmeraldPrimary,
                                                contentColor = Color.White
                                            ),
                                            shape = RoundedCornerShape(14.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .primeShimmerSweep(durationMillis = 2700, pauseFraction = 0.40f, shimmerAlpha = 0.30f, cornerRadius = 14.dp)
                                                .testTag("mode_match_cta_$rawCode")
                                        ) {
                                            Icon(
                                                imageVector = if (joined || doc.isLive) Icons.Rounded.Key else Icons.AutoMirrored.Rounded.Login,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(Modifier.width(5.dp))
                                            Text(
                                                text = if (joined || doc.isLive) "Room ID" else "Join Now",
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 13.sp,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    dialogPrizesFor?.let { t ->
        AlertDialog(
            onDismissRequest = { dialogPrizesFor = null },
            title = { Text("${t.title} — Prizes", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    t.prizeBreakdown.forEach { (place, reward) ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(place, fontWeight = FontWeight.SemiBold)
                            Text(reward, color = EmeraldPrimary, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { dialogPrizesFor = null }) { Text("Close") }
            }
        )
    }

    dialogRulesFor?.let { t ->
        val displayMatchRules = rulesConfig.matchRules.filter { it.title.isNotBlank() || it.body.isNotBlank() }
            .ifEmpty { com.example.data.RulesConfig.defaultMatchRules() }
        val displayRoomRules = rulesConfig.roomRules.filter { it.title.isNotBlank() || it.body.isNotBlank() }
            .ifEmpty { com.example.data.RulesConfig.defaultRoomRules() }
        AlertDialog(
            onDismissRequest = { dialogRulesFor = null },
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${t.title} — নিয়মাবলী",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    com.example.ui.components.RulesSpeakerButton(
                        rules = displayMatchRules + displayRoomRules,
                        accentColor = EmeraldPrimary,
                        testTag = "mode_dialog_rules_speaker_btn"
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("ম্যাচের নিয়মাবলী", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = EmeraldPrimary)
                    displayMatchRules.forEachIndexed { idx, r ->
                        Text("${idx + 1}. ${r.title}: ${r.body}", fontSize = 12.5.sp)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text("Room ID ও Password নিয়মাবলী", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = EmeraldPrimary)
                    displayRoomRules.forEachIndexed { idx, r ->
                        Text("${idx + 1}. ${r.title}: ${r.body}", fontSize = 12.5.sp)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { dialogRulesFor = null }) { Text("বন্ধ করুন") }
            }
        )
    }
}

@Composable
private fun ModeTabPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    selected: Boolean,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = when {
        selected && isDark -> EmeraldPrimary.copy(alpha = 0.22f)
        selected -> EmeraldSoftTint
        isDark -> MaterialTheme.colorScheme.surface
        else -> Color.White
    }
    val borderColor = when {
        selected -> EmeraldMintBorder
        isDark -> Color(0xFF334155)
        else -> Color(0xFFE2E8F0)
    }
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = bg,
        border = BorderStroke(if (selected) 1.4.dp else 1.dp, borderColor),
        modifier = modifier.height(48.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(5.dp))
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (selected) EmeraldPrimary else if (isDark) Color(0xFFCBD5E1) else Color(0xFF475569),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun CenteredMatchMetric(
    value: String,
    label: String,
    valueColor: Color,
    labelColor: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontFamily = DisplayFontFamily,
            fontSize = 17.sp,
            fontWeight = FontWeight.ExtraBold,
            color = valueColor,
            maxLines = 1
        )
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = labelColor,
            letterSpacing = 0.5.sp
        )
    }
}
