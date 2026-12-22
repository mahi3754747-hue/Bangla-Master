package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.example.data.FreeMatchTicketDoc
import com.example.data.MatchRegistration
import com.example.data.PublicLeaderboardDoc
import com.example.data.Tournament
import com.example.data.UserProfile
import com.example.ui.components.AnimatedMatchCountdown
import com.example.ui.components.LivePulseBadge
import com.example.ui.components.ModeImage
import com.example.ui.components.PlayerIdentityLine
import com.example.ui.components.formatBdt
import com.example.util.RulesTtsSpeaker
import com.example.ui.theme.BgObsidian
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.EsportsCrimson
import com.example.ui.theme.EsportsEmerald
import com.example.ui.theme.EsportsEmeraldDark
import com.example.ui.theme.EsportsGold
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun MatchDetailScreen(
    tournament: Tournament,
    registration: MatchRegistration?,
    profile: UserProfile?,
    isBusy: Boolean,
    onBack: () -> Unit,
    onJoinConfirm: (ign: String, ffUid: String, slotNumber: Int, teamMode: String, teammates: List<Pair<String, String>>, freeTicketId: String?) -> Unit,
    onGoToWallet: () -> Unit,
    onCopyMessage: (String) -> Unit,
    roster: List<MatchRegistration> = emptyList(),
    freeTickets: List<FreeMatchTicketDoc> = emptyList(),
    onPlayerClick: (PublicLeaderboardDoc) -> Unit = {}
) {
    BackHandler(onBack = onBack)

    var activeTab by remember { mutableIntStateOf(0) }
    var showJoinDialog by remember { mutableStateOf(false) }
    var isSpeakingRules by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val ttsSpeaker = remember(context) { RulesTtsSpeaker(context) }
    DisposableEffect(ttsSpeaker) { onDispose { ttsSpeaker.shutdown() } }

    val tabs = listOf("Overview", "Prize", "Rules", "Players", "Room ID")
    val isJoined = registration != null
    val filled = if (isJoined) (tournament.filledSlots + 1).coerceAtMost(tournament.totalSlots) else tournament.filledSlots
    val progress = (filled.toFloat() / tournament.totalSlots.toFloat()).coerceIn(0f, 1f)
    val clipboard = LocalClipboardManager.current
    val usableTickets = remember(freeTickets, tournament.id) {
        freeTickets.filter { !it.used && (it.matchId.isBlank() || it.matchId == tournament.id) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgObsidian)
            .navigationBarsPadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
        ) {
            ModeImage(
                imageData = tournament.bannerData,
                presetKey = tournament.presetKey,
                contentDescription = tournament.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Black.copy(alpha = 0.55f),
                                Color.Black.copy(alpha = 0.25f),
                                BgObsidian
                            )
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(BgObsidian.copy(alpha = 0.65f))
                        .testTag("match_detail_back")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                }
                if (tournament.isLive) {
                    LivePulseBadge("ROOM LIVE")
                }
            }
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Text(
                    text = tournament.category.title.uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = EsportsEmerald
                )
                Text(
                    text = tournament.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Schedule, contentDescription = null, tint = EsportsGold, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = tournament.scheduleLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }

        TabRow(
            selectedTabIndex = activeTab,
            containerColor = BgObsidian,
            contentColor = EsportsEmerald,
            indicator = { tabPositions ->
                SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[activeTab]),
                    color = EsportsEmerald
                )
            }
        ) {
            tabs.forEachIndexed { idx, title ->
                Tab(
                    selected = activeTab == idx,
                    onClick = { activeTab = idx },
                    text = {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (activeTab == idx) EsportsEmerald else TextMuted
                        )
                    }
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (activeTab) {
                0 -> {
                    if (usableTickets.isNotEmpty()) {
                        item {
                            Surface(
                                color = EsportsGold.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(14.dp),
                                border = androidx.compose.foundation.BorderStroke(1.5.dp, EsportsGold),
                                modifier = Modifier.fillMaxWidth().testTag("match_detail_free_ticket_banner")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.ConfirmationNumber, contentDescription = null, tint = EsportsGold, modifier = Modifier.size(22.dp))
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            "ফ্রি ম্যাচ টিকেট পাওয়া গেছে!",
                                            color = EsportsGold,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 13.5.sp
                                        )
                                        Text(
                                            "Join বাটনে ক্লিক করলে এই ম্যাচে এন্ট্রি ফি ৳0 হবে।",
                                            color = TextPrimary,
                                            fontSize = 11.5.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                    item {
                        Surface(
                            color = SurfaceCard,
                            shape = RoundedCornerShape(16.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, BorderSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                InfoPairRow("Game", tournament.gameName, "Mode", tournament.matchType)
                                InfoPairRow("Map", tournament.mapName, "Version", tournament.version)
                                InfoPairRow(
                                    "Prize Pool",
                                    formatBdt(tournament.prizePool.toLong()),
                                    "Per Kill",
                                    if (tournament.perKill > 0) formatBdt(tournament.perKill.toLong()) else "Match Win"
                                )
                                InfoPairRow(
                                    "Entry Fee",
                                    if (tournament.entryFee == 0) "FREE" else formatBdt(tournament.entryFee.toLong()),
                                    "Your Balance",
                                    formatBdt(profile?.walletBalance ?: 0L)
                                )
                            }
                        }
                    }
                    item {
                        Surface(
                            color = SurfaceCard,
                            shape = RoundedCornerShape(16.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, BorderSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("SLOT STATUS", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                                    Text(
                                        "$filled / ${tournament.totalSlots} Joined",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = EsportsEmerald
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = EsportsEmerald,
                                    trackColor = SurfaceElevated,
                                    strokeCap = StrokeCap.Round
                                )
                                Spacer(Modifier.height(10.dp))
                                AnimatedMatchCountdown(
                                    startAtMillis = tournament.startAtMillis,
                                    fallbackSchedule = tournament.scheduleLabel
                                )
                            }
                        }
                    }
                }
                1 -> {
                    items(tournament.prizeBreakdown) { (place, reward) ->
                        Surface(
                            color = SurfaceCard,
                            shape = RoundedCornerShape(14.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, BorderSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(place, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Text(reward, style = MaterialTheme.typography.titleLarge, color = EsportsGold)
                            }
                        }
                    }
                }
                2 -> {
                    item {
                        Surface(
                            color = SurfaceCard,
                            shape = RoundedCornerShape(14.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, EsportsEmerald.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "ম্যাচের নিয়মাবলী (শুনতে চাপুন)",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                                IconButton(
                                    onClick = {
                                        if (isSpeakingRules) {
                                            ttsSpeaker.stop()
                                            isSpeakingRules = false
                                        } else {
                                            val text = tournament.rules.joinToString(". ")
                                            isSpeakingRules = true
                                            ttsSpeaker.speak(text)
                                        }
                                    },
                                    modifier = Modifier.testTag("match_rules_tts_button")
                                ) {
                                    Icon(
                                        imageVector = if (isSpeakingRules) Icons.Filled.StopCircle else Icons.Filled.VolumeUp,
                                        contentDescription = "ম্যাচের নিয়ম পড়ে শোনান",
                                        tint = if (isSpeakingRules) EsportsGold else EsportsEmerald
                                    )
                                }
                            }
                        }
                    }
                    items(tournament.rules.withIndex().toList()) { (index, rule) ->
                        Surface(
                            color = SurfaceCard,
                            shape = RoundedCornerShape(14.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, BorderSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "${index + 1}.",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = EsportsEmerald
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = rule,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
                3 -> {
                    if (roster.isEmpty()) {
                        item {
                            Surface(
                                color = SurfaceCard,
                                shape = RoundedCornerShape(14.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, BorderSubtle),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    "এখনো কোনো প্লেয়ার জয়েন করেননি। প্রথম স্লটটি আপনি নিন!",
                                    color = TextSecondary,
                                    modifier = Modifier.padding(18.dp)
                                )
                            }
                        }
                    } else {
                        items(roster.withIndex().toList(), key = { (_, r) -> "${r.userId}_${r.slotNumber}" }) { (index, r) ->
                            Surface(
                                color = SurfaceCard,
                                shape = RoundedCornerShape(14.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, BorderSubtle),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onPlayerClick(
                                            PublicLeaderboardDoc(
                                                userId = r.userId,
                                                displayName = r.ign,
                                                ign = r.ign,
                                                username = r.payerUsername,
                                                badges = r.userBadges,
                                                equippedTitle = r.equippedTitle,
                                                totalKills = r.killsAwarded,
                                                totalEarnings = r.prizeAwarded
                                            )
                                        )
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = "${index + 1}.",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = TextMuted
                                    )
                                    Surface(
                                        color = EsportsEmerald.copy(alpha = 0.16f),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = "Slot #${r.slotNumber}",
                                            color = EsportsEmerald,
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        PlayerIdentityLine(
                                            name = r.ign,
                                            badges = r.userBadges,
                                            equippedTitle = r.equippedTitle,
                                            textColor = TextPrimary
                                        )
                                        Text(
                                            text = "${r.teamMode} • FF UID: ${r.ffUid}" +
                                                if (r.teammatesSummary.isNotBlank()) " • +${r.teammatesSummary}" else "",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                4 -> {
                    item {
                        if (registration != null) {
                            Surface(
                                color = SurfaceCard,
                                shape = RoundedCornerShape(16.dp),
                                border = androidx.compose.foundation.BorderStroke(1.5.dp, EsportsEmerald),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = EsportsEmerald)
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = "SLOT #${registration.slotNumber} CONFIRMED (${registration.ign})",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = EsportsEmerald
                                        )
                                    }
                                    CredentialCopyRow(
                                        label = "ROOM ID",
                                        value = registration.roomId,
                                        accent = EsportsEmerald,
                                        onCopy = {
                                            clipboard.setText(AnnotatedString(registration.roomId))
                                            onCopyMessage("Room ID copied!")
                                        }
                                    )
                                    CredentialCopyRow(
                                        label = "ROOM PASSWORD",
                                        value = registration.roomPassword,
                                        accent = EsportsGold,
                                        onCopy = {
                                            clipboard.setText(AnnotatedString(registration.roomPassword))
                                            onCopyMessage("Password copied!")
                                        }
                                    )
                                }
                            }
                        } else {
                            Surface(
                                color = SurfaceCard,
                                shape = RoundedCornerShape(16.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, BorderSubtle),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(Icons.Filled.Lock, contentDescription = null, tint = EsportsGold, modifier = Modifier.size(44.dp))
                                    Spacer(Modifier.height(10.dp))
                                    Text("Room ID Locked", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        "Join this match to unlock your assigned Slot number, Room ID & Password.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bottom Sticky CTA Bar
        Surface(
            color = SurfaceCard,
            tonalElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .border(0.5.dp, BorderSubtle)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("ENTRY FEE", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    Text(
                        text = if (tournament.entryFee == 0) "FREE" else formatBdt(tournament.entryFee.toLong()),
                        style = MaterialTheme.typography.headlineMedium,
                        color = if (tournament.entryFee == 0) EsportsEmerald else EsportsGold
                    )
                }
                if (isJoined) {
                    Button(
                        onClick = { activeTab = 4 },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SurfaceElevated,
                            contentColor = EsportsEmerald
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(50.dp)
                    ) {
                        Icon(Icons.Filled.Key, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("VIEW ROOM ID", style = MaterialTheme.typography.labelLarge)
                    }
                } else {
                    Button(
                        onClick = {
                            val balance = profile?.walletBalance ?: 0L
                            if (balance < tournament.entryFee && usableTickets.isEmpty()) {
                                onGoToWallet()
                            } else {
                                showJoinDialog = true
                            }
                        },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EsportsEmerald,
                            contentColor = EsportsEmeraldDark
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(50.dp)
                            .testTag("detail_join_now_button")
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = EsportsEmeraldDark, strokeWidth = 2.dp)
                        } else {
                            val canAfford = (profile?.walletBalance ?: 0L) >= tournament.entryFee || usableTickets.isNotEmpty()
                            Text(
                                text = when {
                                    usableTickets.isNotEmpty() -> "JOIN WITH FREE TICKET"
                                    canAfford -> "JOIN MATCH NOW"
                                    else -> "ADD MONEY TO JOIN"
                                },
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    }

    if (showJoinDialog) {
        JoinTournamentDialog(
            tournament = tournament,
            defaultIgn = profile?.ign.orEmpty(),
            defaultUid = profile?.ffUid.orEmpty(),
            walletBalance = profile?.walletBalance ?: 0L,
            usableTickets = usableTickets,
            onDismiss = { showJoinDialog = false },
            onGoToWallet = {
                showJoinDialog = false
                onGoToWallet()
            },
            onConfirm = { ign, uid, slot, teamMode, teammates, ticketId ->
                showJoinDialog = false
                onJoinConfirm(ign, uid, slot, teamMode, teammates, ticketId)
            }
        )
    }
}

@Composable
private fun InfoPairRow(l1: String, v1: String, l2: String, v2: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(10.dp))
                .background(SurfaceElevated)
                .padding(10.dp)
        ) {
            Text(l1, style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Text(v1, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(10.dp))
                .background(SurfaceElevated)
                .padding(10.dp)
        ) {
            Text(l2, style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Text(v2, style = MaterialTheme.typography.titleMedium, color = EsportsGold)
        }
    }
}

@Composable
private fun CredentialCopyRow(
    label: String,
    value: String,
    accent: Color,
    onCopy: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceElevated)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Text(value, style = MaterialTheme.typography.headlineMedium, color = accent)
        }
        IconButton(onClick = onCopy) {
            Icon(Icons.Filled.ContentCopy, contentDescription = "Copy $label", tint = TextPrimary)
        }
    }
}

@Composable
private fun JoinTournamentDialog(
    tournament: Tournament,
    defaultIgn: String,
    defaultUid: String,
    walletBalance: Long,
    usableTickets: List<FreeMatchTicketDoc> = emptyList(),
    onDismiss: () -> Unit,
    onGoToWallet: () -> Unit,
    onConfirm: (ign: String, ffUid: String, slot: Int, teamMode: String, teammates: List<Pair<String, String>>, freeTicketId: String?) -> Unit
) {
    val formatLower = tournament.matchType.trim().lowercase()
    val allowedModes = remember(formatLower) {
        when {
            formatLower.contains("squad") -> listOf("SOLO", "DUO", "SQUAD")
            formatLower.contains("duo") -> listOf("SOLO", "DUO")
            else -> listOf("SOLO")
        }
    }
    var selectedMode by remember(allowedModes) { mutableStateOf(allowedModes.first()) }
    var selectedTicketId by remember(usableTickets) { mutableStateOf(usableTickets.firstOrNull()?.id) }
    val playerCount = when (selectedMode) {
        "DUO" -> 2
        "SQUAD" -> 4
        else -> 1
    }
    val requiredTeammates = playerCount - 1
    val totalFee = if (!selectedTicketId.isNullOrBlank()) 0L else tournament.entryFee.toLong() * playerCount.toLong()
    val canAfford = walletBalance >= totalFee

    var ign by remember { mutableStateOf(defaultIgn) }
    var ffUid by remember { mutableStateOf(defaultUid) }
    var p2Ign by remember { mutableStateOf("") }
    var p2Uid by remember { mutableStateOf("") }
    var p3Ign by remember { mutableStateOf("") }
    var p3Uid by remember { mutableStateOf("") }
    var p4Ign by remember { mutableStateOf("") }
    var p4Uid by remember { mutableStateOf("") }
    var selectedSlot by remember { mutableIntStateOf(((tournament.filledSlots + 1).coerceAtMost(tournament.totalSlots)).coerceAtLeast(1)) }
    var validationError by remember { mutableStateOf<String?>(null) }
    val slotOptions = (1..tournament.totalSlots).take(16)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceCard,
        title = {
            Text("Join ${tournament.title}", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Match Format: ${tournament.matchType.uppercase()} • 1 জন ফি: ${if (tournament.entryFee == 0) "FREE" else formatBdt(tournament.entryFee.toLong())}",
                    style = MaterialTheme.typography.bodySmall,
                    color = EsportsGold
                )

                Text("রেজিস্ট্রেশন টাইপ নির্বাচন করুন:", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    allowedModes.forEach { mode ->
                        val count = when (mode) { "DUO" -> 2; "SQUAD" -> 4; else -> 1 }
                        FilterChip(
                            selected = selectedMode == mode,
                            onClick = { selectedMode = mode; validationError = null },
                            label = { Text("$mode ($count)", fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EsportsEmerald,
                                selectedLabelColor = EsportsEmeraldDark
                            ),
                            modifier = Modifier.weight(1f).testTag("join_mode_${mode.lowercase()}")
                        )
                    }
                }

                if (usableTickets.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = EsportsGold.copy(alpha = 0.16f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "🎟️ ফ্রি ম্যাচ টিকেট পাওয়া গেছে! এই ম্যাচের এন্ট্রি ফি ৳0!",
                            color = EsportsGold,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        FilterChip(
                            selected = selectedTicketId == null,
                            onClick = { selectedTicketId = null },
                            label = { Text("টাকা দিয়ে") }
                        )
                        val firstTicket = usableTickets.first()
                        FilterChip(
                            selected = selectedTicketId == firstTicket.id,
                            onClick = { selectedTicketId = firstTicket.id },
                            leadingIcon = { Icon(Icons.Filled.ConfirmationNumber, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text("Free Ticket (৳0)") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EsportsGold,
                                selectedLabelColor = Color(0xFF1F1300)
                            ),
                            modifier = Modifier.testTag("join_apply_free_ticket_chip")
                        )
                    }
                }

                // Fee Summary Pill
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (canAfford) EsportsEmerald.copy(alpha = 0.14f) else EsportsCrimson.copy(alpha = 0.14f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (!selectedTicketId.isNullOrBlank()) "FREE ENTRY TICKET APPLIED (৳0)" else "মোট এন্ট্রি ফি ($playerCount জন)",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = if (!selectedTicketId.isNullOrBlank()) FontWeight.ExtraBold else FontWeight.Normal,
                            color = if (!selectedTicketId.isNullOrBlank()) EsportsGold else TextPrimary
                        )
                        Text(
                            if (totalFee == 0L) "৳0 FREE" else formatBdt(totalFee),
                            style = MaterialTheme.typography.titleMedium,
                            color = if (canAfford) EsportsEmerald else EsportsCrimson,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                Text("Player 1 (Captain / আপনি)", style = MaterialTheme.typography.labelMedium, color = EsportsEmerald)
                OutlinedTextField(
                    value = ign,
                    onValueChange = { ign = it; validationError = null },
                    label = { Text("In-Game Name (IGN)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("join_ign_input")
                )
                OutlinedTextField(
                    value = ffUid,
                    onValueChange = { ffUid = it.filter { ch -> ch.isDigit() }; validationError = null },
                    label = { Text("Free Fire UID") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("join_uid_input")
                )

                if (requiredTeammates >= 1) {
                    Text("Player 2 (Partner)", style = MaterialTheme.typography.labelMedium, color = EsportsGold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = p2Ign,
                            onValueChange = { p2Ign = it; validationError = null },
                            label = { Text("IGN 2") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = p2Uid,
                            onValueChange = { p2Uid = it.filter { ch -> ch.isDigit() }; validationError = null },
                            label = { Text("UID 2") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (requiredTeammates >= 3) {
                    Text("Player 3 (Teammate)", style = MaterialTheme.typography.labelMedium, color = EsportsGold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = p3Ign,
                            onValueChange = { p3Ign = it; validationError = null },
                            label = { Text("IGN 3") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = p3Uid,
                            onValueChange = { p3Uid = it.filter { ch -> ch.isDigit() }; validationError = null },
                            label = { Text("UID 3") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Text("Player 4 (Teammate)", style = MaterialTheme.typography.labelMedium, color = EsportsGold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = p4Ign,
                            onValueChange = { p4Ign = it; validationError = null },
                            label = { Text("IGN 4") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = p4Uid,
                            onValueChange = { p4Uid = it.filter { ch -> ch.isDigit() }; validationError = null },
                            label = { Text("UID 4") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Text("Select Slot", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(slotOptions) { slot ->
                        FilterChip(
                            selected = selectedSlot == slot,
                            onClick = { selectedSlot = slot },
                            label = { Text("#$slot") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EsportsEmerald,
                                selectedLabelColor = EsportsEmeraldDark
                            )
                        )
                    }
                }
                if (validationError != null) {
                    Text(validationError ?: "", color = EsportsCrimson, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            if (!canAfford) {
                Button(
                    onClick = onGoToWallet,
                    colors = ButtonDefaults.buttonColors(containerColor = EsportsGold, contentColor = Color(0xFF1F1300))
                ) {
                    Text("ADD MONEY (৳${totalFee - walletBalance})")
                }
            } else {
                Button(
                    onClick = {
                        val mates = buildList {
                            if (requiredTeammates >= 1) add(p2Ign.trim() to p2Uid.trim())
                            if (requiredTeammates >= 3) {
                                add(p3Ign.trim() to p3Uid.trim())
                                add(p4Ign.trim() to p4Uid.trim())
                            }
                        }
                        when {
                            ign.trim().length < 2 -> validationError = "Player 1-এর IGN লিখুন (কমপক্ষে ২ অক্ষর)"
                            ffUid.trim().length < 5 -> validationError = "Player 1-এর সঠিক Free Fire UID দিন"
                            mates.any { it.first.length < 2 || it.second.length < 5 } ->
                                validationError = if (requiredTeammates == 1) {
                                    "Duo-এর জন্য পার্টনারের IGN ও সঠিক FF UID দিন।"
                                } else {
                                    "Squad-এর জন্য বাকি ৩ জন প্লেয়ারের IGN ও সঠিক FF UID দিন।"
                                }
                            else -> onConfirm(ign.trim(), ffUid.trim(), selectedSlot, selectedMode, mates, selectedTicketId)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EsportsEmerald, contentColor = EsportsEmeraldDark),
                    modifier = Modifier.testTag("confirm_join_button")
                ) {
                    Text(
                        if (totalFee == 0L) "FREE JOIN NOW" else "PAY ৳$totalFee & JOIN",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}
