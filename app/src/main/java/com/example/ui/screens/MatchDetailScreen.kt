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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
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
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import com.example.data.RulesConfig
import com.example.data.Tournament
import com.example.data.UserProfile
import com.example.ui.components.AnimatedMatchCountdown
import com.example.ui.components.AnimatedRevealText
import com.example.ui.components.AnimatedTypingCaption
import com.example.ui.components.LivePulseBadge
import com.example.ui.components.ModeImage
import com.example.ui.components.PlayerIdentityLine
import com.example.ui.components.animatedTypingGlow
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
    rulesConfig: RulesConfig = RulesConfig(),
    onPlayerClick: (PublicLeaderboardDoc) -> Unit = {}
) {
    BackHandler(onBack = onBack)

    var activeTab by remember { mutableIntStateOf(0) }
    var showJoinDialog by remember { mutableStateOf(false) }
    var isSpeakingRules by remember { mutableStateOf(false) }
    var isLoadingRulesTts by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val ttsSpeaker = remember(context) {
        RulesTtsSpeaker(
            context = context,
            onSpeakingChanged = { speaking -> isSpeakingRules = speaking },
            onLoadingChanged = { loading -> isLoadingRulesTts = loading }
        )
    }
    DisposableEffect(ttsSpeaker) { onDispose { ttsSpeaker.shutdown() } }

    val activeMatchRules = remember(rulesConfig.matchRules) {
        rulesConfig.matchRules.filter { it.title.isNotBlank() || it.body.isNotBlank() }
            .ifEmpty { RulesConfig.defaultMatchRules() }
    }
    val activeRoomRules = remember(rulesConfig.roomRules) {
        rulesConfig.roomRules.filter { it.title.isNotBlank() || it.body.isNotBlank() }
            .ifEmpty { RulesConfig.defaultRoomRules() }
    }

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

        val slotMap = remember(roster) { roster.associateBy { it.slotNumber.toInt() } }
        val displaySlots = remember(tournament.totalSlots) {
            (1..tournament.totalSlots.coerceIn(2, 100)).toList()
        }
        val isDarkUi = MaterialTheme.colorScheme.background.red < 0.3f
        val purpleAccent = Color(0xFF7C3AED)
        val orangeTop = Color(0xFFEA580C)
        val creamBg = if (isDarkUi) Color(0xFF451A03).copy(alpha = 0.55f) else Color(0xFFFFF3E0)
        val emptyBadgeBg = if (isDarkUi) Color(0xFF1F2937) else Color(0xFFF1F5F9)
        val rowSurface = if (isDarkUi) SurfaceCard else Color.White
        val rowBorder = if (isDarkUi) BorderSubtle else Color(0xFFE5E7EB)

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
                                        if (isSpeakingRules || isLoadingRulesTts) {
                                            ttsSpeaker.stop()
                                            isSpeakingRules = false
                                            isLoadingRulesTts = false
                                        } else {
                                            ttsSpeaker.speakRules(activeMatchRules)
                                        }
                                    },
                                    modifier = Modifier.testTag("match_rules_tts_button")
                                ) {
                                    if (isLoadingRulesTts) {
                                        CircularProgressIndicator(
                                            color = EsportsGold,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = if (isSpeakingRules) Icons.Filled.StopCircle else Icons.Filled.VolumeUp,
                                            contentDescription = "ম্যাচের নিয়ম বাংলায় পড়ে শোনান",
                                            tint = if (isSpeakingRules) EsportsGold else EsportsEmerald
                                        )
                                    }
                                }
                            }
                        }
                    }
                    items(activeMatchRules.withIndex().toList()) { (index, rule) ->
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
                                    color = EsportsEmerald,
                                    modifier = Modifier.width(24.dp)
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    if (rule.title.isNotBlank()) {
                                        Text(
                                            text = rule.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary
                                        )
                                    }
                                    if (rule.body.isNotBlank()) {
                                        Text(
                                            text = rule.body,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                3 -> {
                    items(displaySlots, key = { "slot_row_$it" }) { slotNo ->
                        val occupant = slotMap[slotNo]
                        val isMe = occupant != null && occupant.userId == profile?.userId
                        val isTopAccent = occupant != null && !isMe && slotNo <= 5
                        val leftBg = when {
                            isMe -> purpleAccent
                            isTopAccent -> creamBg
                            else -> emptyBadgeBg
                        }
                        val leftText = when {
                            isMe -> Color.White
                            isTopAccent -> orangeTop
                            else -> if (isDarkUi) Color(0xFF94A3B8) else Color(0xFF475569)
                        }
                        Surface(
                            color = rowSurface,
                            shape = RoundedCornerShape(999.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                width = if (isMe) 1.8.dp else 1.dp,
                                color = if (isMe) purpleAccent else rowBorder
                            ),
                            shadowElevation = if (isMe) 3.dp else 0.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(999.dp))
                                .clickable {
                                    if (occupant != null) {
                                        onPlayerClick(
                                            PublicLeaderboardDoc(
                                                userId = occupant.userId,
                                                displayName = occupant.ign,
                                                ign = occupant.ign,
                                                username = occupant.payerUsername,
                                                badges = occupant.userBadges,
                                                equippedTitle = occupant.equippedTitle,
                                                totalKills = occupant.killsAwarded,
                                                totalEarnings = occupant.prizeAwarded
                                            )
                                        )
                                    } else if (!isJoined) {
                                        showJoinDialog = true
                                    }
                                }
                                .testTag("slot_list_row_$slotNo")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(50.dp)
                                        .fillMaxSize()
                                        .background(leftBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "$slotNo",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 15.sp,
                                        color = leftText
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                // Avatar circle
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                isMe -> purpleAccent.copy(alpha = 0.14f)
                                                occupant != null -> Color(0xFFE2E8F0)
                                                else -> emptyBadgeBg
                                            }
                                        )
                                        .border(
                                            width = if (isMe) 1.5.dp else 0.dp,
                                            color = if (isMe) purpleAccent else Color.Transparent,
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = occupant?.ign?.trim()?.firstOrNull()?.uppercase() ?: "-",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp,
                                        color = when {
                                            isMe -> purpleAccent
                                            occupant != null -> Color(0xFF0F172A)
                                            else -> Color(0xFF94A3B8)
                                        }
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    if (occupant != null) {
                                        Text(
                                            text = occupant.ign.uppercase(),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = if (isMe) purpleAccent else if (isDarkUi) TextPrimary else Color(0xFF0F172A),
                                            maxLines = 1
                                        )
                                    } else {
                                        Text(
                                            text = "-------",
                                            color = if (isDarkUi) Color(0xFF64748B) else Color(0xFFCBD5E1),
                                            fontSize = 14.sp,
                                            letterSpacing = 1.5.sp
                                        )
                                    }
                                }
                                if (isMe) {
                                    Icon(
                                        Icons.Filled.Edit,
                                        contentDescription = "Your slot",
                                        tint = purpleAccent,
                                        modifier = Modifier.padding(end = 16.dp).size(18.dp)
                                    )
                                } else {
                                    Spacer(Modifier.width(14.dp))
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
                                            text = "স্লট #${registration.slotNumber} নিশ্চিত (${registration.ign})",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = EsportsEmerald
                                        )
                                    }
                                    CredentialCopyRow(
                                        label = "ROOM ID",
                                        value = registration.roomId.ifBlank { "শীঘ্রই আসছে..." },
                                        accent = EsportsEmerald,
                                        onCopy = {
                                            if (registration.roomId.isNotBlank()) {
                                                clipboard.setText(AnnotatedString(registration.roomId))
                                                onCopyMessage("Room ID কপি হয়েছে!")
                                            }
                                        }
                                    )
                                    CredentialCopyRow(
                                        label = "ROOM PASSWORD",
                                        value = registration.roomPassword.ifBlank { "শীঘ্রই আসছে..." },
                                        accent = EsportsGold,
                                        onCopy = {
                                            if (registration.roomPassword.isNotBlank()) {
                                                clipboard.setText(AnnotatedString(registration.roomPassword))
                                                onCopyMessage("Password কপি হয়েছে!")
                                            }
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
                                    Text("Room ID লক করা আছে", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        "আপনার নির্ধারিত স্লট নাম্বার, Room ID এবং Password দেখতে এই ম্যাচে জয়েন করুন।",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    }
                    // Admin-controlled Room ID & Password Rules (with Speaker button)
                    item {
                        Surface(
                            color = SurfaceCard,
                            shape = RoundedCornerShape(14.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, EsportsGold.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Room ID ও Password নিয়মাবলী",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                                IconButton(
                                    onClick = {
                                        if (isSpeakingRules || isLoadingRulesTts) {
                                            ttsSpeaker.stop()
                                            isSpeakingRules = false
                                            isLoadingRulesTts = false
                                        } else {
                                            ttsSpeaker.speakRules(activeRoomRules)
                                        }
                                    },
                                    modifier = Modifier.testTag("room_rules_tts_button")
                                ) {
                                    if (isLoadingRulesTts) {
                                        CircularProgressIndicator(
                                            color = EsportsGold,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = if (isSpeakingRules) Icons.Filled.StopCircle else Icons.Filled.VolumeUp,
                                            contentDescription = "রুমের নিয়ম বাংলায় পড়ে শোনান",
                                            tint = if (isSpeakingRules) EsportsGold else EsportsEmerald
                                        )
                                    }
                                }
                            }
                        }
                    }
                    items(activeRoomRules.withIndex().toList()) { (index, rule) ->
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
                                    color = EsportsGold,
                                    modifier = Modifier.width(24.dp)
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    if (rule.title.isNotBlank()) {
                                        Text(
                                            text = rule.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary
                                        )
                                    }
                                    if (rule.body.isNotBlank()) {
                                        Text(
                                            text = rule.body,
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
            roster = roster,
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
            AnimatedRevealText(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = accent
            )
        }
        IconButton(onClick = onCopy) {
            Icon(Icons.Filled.ContentCopy, contentDescription = "Copy $label", tint = TextPrimary)
        }
    }
}

@Composable
private fun JoinTournamentDialog(
    tournament: Tournament,
    roster: List<MatchRegistration> = emptyList(),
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
    var step by remember { mutableIntStateOf(1) } // 1 = Select Slot, 2 = Player Info, 3 = Confirm & Pay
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

    val takenMap = remember(roster) { roster.associateBy { it.slotNumber.toInt() } }
    val totalSlots = remember(tournament.totalSlots) { tournament.totalSlots.coerceIn(2, 100) }
    val firstOpenSlot = remember(takenMap, totalSlots) {
        (1..totalSlots).firstOrNull { it !in takenMap } ?: 1
    }
    var selectedSlot by remember(firstOpenSlot) { mutableIntStateOf(firstOpenSlot) }
    var ign by remember { mutableStateOf(defaultIgn) }
    var ffUid by remember { mutableStateOf(defaultUid) }
    var p2Ign by remember { mutableStateOf("") }
    var p2Uid by remember { mutableStateOf("") }
    var p3Ign by remember { mutableStateOf("") }
    var p3Uid by remember { mutableStateOf("") }
    var p4Ign by remember { mutableStateOf("") }
    var p4Uid by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

    val purple = Color(0xFF7C3AED)
    val bgLavender = Color(0xFFF5F3FF)
    val cardWhite = Color.White
    val charcoal = Color(0xFF18181B)
    val takenGrey = Color(0xFFE9E7F0)
    val textDark = Color(0xFF0F172A)
    val textSub = Color(0xFF64748B)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(bgLavender)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Top bar with Back arrow + 3-Step Connected Stepper matching Screenshot 5
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { if (step > 1) step-- else onDismiss() },
                    modifier = Modifier.testTag("slot_picker_back_btn")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = textDark)
                }
                Spacer(Modifier.width(8.dp))
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    listOf(1, 2, 3).forEachIndexed { idx, s ->
                        val active = step >= s
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(if (active) purple else Color(0xFFE2E8F0)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$s",
                                color = if (active) Color.White else textSub,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp
                            )
                        }
                        if (idx < 2) {
                            Box(
                                modifier = Modifier
                                    .width(42.dp)
                                    .height(3.dp)
                                    .background(if (step > s) purple else Color(0xFFCBD5E1))
                            )
                        }
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = textSub)
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                when (step) {
                    1 -> {
                        Text(
                            text = "Select Your Slot",
                            fontSize = 23.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = textDark
                        )
                        Text(
                            text = "Pick a slot to secure your position",
                            fontSize = 13.sp,
                            color = textSub
                        )
                        Spacer(Modifier.height(14.dp))
                        val slotPairs = remember(totalSlots) { (1..totalSlots).toList().chunked(2) }
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 16.dp)
                        ) {
                            items(slotPairs) { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    pair.forEach { slotNo ->
                                        val occupant = takenMap[slotNo]
                                        val isTaken = occupant != null
                                        val isSelected = selectedSlot == slotNo && !isTaken
                                        Surface(
                                            onClick = { if (!isTaken) selectedSlot = slotNo },
                                            enabled = !isTaken,
                                            shape = RoundedCornerShape(16.dp),
                                            color = if (isTaken) takenGrey else cardWhite,
                                            border = androidx.compose.foundation.BorderStroke(
                                                width = if (isSelected) 2.2.dp else 1.dp,
                                                color = when {
                                                    isSelected -> purple
                                                    isTaken -> Color(0xFFD8D5E2)
                                                    else -> Color(0xFFE5E7EB)
                                                }
                                            ),
                                            shadowElevation = if (isSelected) 4.dp else 0.dp,
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(66.dp)
                                                .testTag("slot_grid_card_$slotNo")
                                        ) {
                                            Box(modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 8.dp)) {
                                                if (isTaken) {
                                                    Text(
                                                        text = occupant?.ign?.uppercase().orEmpty(),
                                                        color = Color(0xFF475569),
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 12.sp,
                                                        maxLines = 1,
                                                        modifier = Modifier.align(Alignment.CenterStart).padding(end = 22.dp)
                                                    )
                                                    Text(
                                                        text = "$slotNo",
                                                        color = Color(0xFF94A3B8),
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 11.sp,
                                                        modifier = Modifier.align(Alignment.TopEnd)
                                                    )
                                                } else {
                                                    Surface(
                                                        shape = RoundedCornerShape(10.dp),
                                                        color = if (isSelected) purple else charcoal,
                                                        modifier = Modifier.align(Alignment.Center)
                                                    ) {
                                                        Text(
                                                            text = "$slotNo",
                                                            color = Color.White,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            fontSize = 15.sp,
                                                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)
                                                        )
                                                    }
                                                    if (isSelected) {
                                                        Text(
                                                            text = "✓",
                                                            color = purple,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            fontSize = 12.sp,
                                                            modifier = Modifier.align(Alignment.TopEnd)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    2 -> {
                        Text(
                            text = "Player Details",
                            fontSize = 23.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = textDark
                        )
                        Text(
                            text = "Slot #$selectedSlot selected • ${tournament.title}",
                            fontSize = 13.sp,
                            color = purple,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(12.dp))
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            val joinFieldColors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = textDark,
                                unfocusedTextColor = textDark,
                                cursorColor = purple,
                                focusedBorderColor = purple,
                                unfocusedBorderColor = Color(0xFF94A3B8),
                                focusedLabelColor = purple,
                                unfocusedLabelColor = textSub,
                                focusedContainerColor = cardWhite,
                                unfocusedContainerColor = cardWhite
                            )
                            val joinChipColors = FilterChipDefaults.filterChipColors(
                                containerColor = cardWhite,
                                labelColor = textDark,
                                selectedContainerColor = purple,
                                selectedLabelColor = Color.White
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                allowedModes.forEach { mode ->
                                    val count = when (mode) { "DUO" -> 2; "SQUAD" -> 4; else -> 1 }
                                    FilterChip(
                                        selected = selectedMode == mode,
                                        onClick = { selectedMode = mode; validationError = null },
                                        label = { Text("$mode ($count)", fontWeight = FontWeight.Bold) },
                                        colors = joinChipColors,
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
                                        color = Color(0xFF92400E),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    FilterChip(
                                        selected = selectedTicketId == null,
                                        onClick = { selectedTicketId = null },
                                        label = { Text("টাকা দিয়ে") },
                                        colors = joinChipColors
                                    )
                                    val firstTicket = usableTickets.first()
                                    FilterChip(
                                        selected = selectedTicketId == firstTicket.id,
                                        onClick = { selectedTicketId = firstTicket.id },
                                        leadingIcon = { Icon(Icons.Filled.ConfirmationNumber, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                        label = { Text("Free Ticket (৳0)") },
                                        colors = FilterChipDefaults.filterChipColors(
                                            containerColor = cardWhite,
                                            labelColor = textDark,
                                            selectedContainerColor = EsportsGold,
                                            selectedLabelColor = Color(0xFF1F1300)
                                        ),
                                        modifier = Modifier.testTag("join_apply_free_ticket_chip")
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = ign,
                                onValueChange = { ign = it; validationError = null },
                                label = { Text("Player 1 In-Game Name (IGN)") },
                                colors = joinFieldColors,
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .animatedTypingGlow(text = ign, accentColor = purple, secondaryColor = Color(0xFF06B6D4), cornerRadius = 12.dp)
                                    .testTag("join_ign_input")
                            )
                            AnimatedTypingCaption(text = ign, label = "IGN", accentColor = purple)

                            OutlinedTextField(
                                value = ffUid,
                                onValueChange = { ffUid = it.filter { ch -> ch.isDigit() }; validationError = null },
                                label = { Text("Player 1 Free Fire UID") },
                                colors = joinFieldColors,
                                shape = RoundedCornerShape(12.dp),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .animatedTypingGlow(text = ffUid, accentColor = purple, secondaryColor = Color(0xFF06B6D4), cornerRadius = 12.dp)
                                    .testTag("join_uid_input")
                            )
                            AnimatedTypingCaption(text = ffUid, label = "UID", accentColor = purple)

                            if (requiredTeammates >= 1) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = p2Ign,
                                        onValueChange = { p2Ign = it; validationError = null },
                                        label = { Text("IGN 2") },
                                        colors = joinFieldColors,
                                        shape = RoundedCornerShape(12.dp),
                                        singleLine = true,
                                        modifier = Modifier.weight(1f).animatedTypingGlow(text = p2Ign, accentColor = purple, cornerRadius = 12.dp)
                                    )
                                    OutlinedTextField(
                                        value = p2Uid,
                                        onValueChange = { p2Uid = it.filter { ch -> ch.isDigit() }; validationError = null },
                                        label = { Text("UID 2") },
                                        colors = joinFieldColors,
                                        shape = RoundedCornerShape(12.dp),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier.weight(1f).animatedTypingGlow(text = p2Uid, accentColor = purple, cornerRadius = 12.dp)
                                    )
                                }
                            }
                            if (requiredTeammates >= 3) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = p3Ign,
                                        onValueChange = { p3Ign = it; validationError = null },
                                        label = { Text("IGN 3") },
                                        colors = joinFieldColors,
                                        shape = RoundedCornerShape(12.dp),
                                        singleLine = true,
                                        modifier = Modifier.weight(1f).animatedTypingGlow(text = p3Ign, accentColor = purple, cornerRadius = 12.dp)
                                    )
                                    OutlinedTextField(
                                        value = p3Uid,
                                        onValueChange = { p3Uid = it.filter { ch -> ch.isDigit() }; validationError = null },
                                        label = { Text("UID 3") },
                                        colors = joinFieldColors,
                                        shape = RoundedCornerShape(12.dp),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier.weight(1f).animatedTypingGlow(text = p3Uid, accentColor = purple, cornerRadius = 12.dp)
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = p4Ign,
                                        onValueChange = { p4Ign = it; validationError = null },
                                        label = { Text("IGN 4") },
                                        colors = joinFieldColors,
                                        shape = RoundedCornerShape(12.dp),
                                        singleLine = true,
                                        modifier = Modifier.weight(1f).animatedTypingGlow(text = p4Ign, accentColor = purple, cornerRadius = 12.dp)
                                    )
                                    OutlinedTextField(
                                        value = p4Uid,
                                        onValueChange = { p4Uid = it.filter { ch -> ch.isDigit() }; validationError = null },
                                        label = { Text("UID 4") },
                                        colors = joinFieldColors,
                                        shape = RoundedCornerShape(12.dp),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier.weight(1f).animatedTypingGlow(text = p4Uid, accentColor = purple, cornerRadius = 12.dp)
                                    )
                                }
                            }
                            if (validationError != null) {
                                Text(validationError.orEmpty(), color = EsportsCrimson, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }

                    else -> {
                        Text(
                            text = "Confirm & Pay",
                            fontSize = 23.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = textDark
                        )
                        Text(
                            text = "Review your slot and entry fee",
                            fontSize = 13.sp,
                            color = textSub
                        )
                        Spacer(Modifier.height(16.dp))
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = cardWhite,
                            border = androidx.compose.foundation.BorderStroke(1.2.dp, purple.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Match", color = textSub)
                                    Text(tournament.title, color = textDark, fontWeight = FontWeight.Bold)
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Selected Slot", color = textSub)
                                    Text("Slot #$selectedSlot", color = purple, fontWeight = FontWeight.ExtraBold)
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Mode", color = textSub)
                                    Text("$selectedMode ($playerCount player)", color = textDark, fontWeight = FontWeight.Bold)
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Player 1", color = textSub)
                                    Text("${ign.trim()} • ${ffUid.trim()}", color = textDark, fontWeight = FontWeight.Bold)
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Wallet Balance", color = textSub)
                                    Text(formatBdt(walletBalance), color = textDark, fontWeight = FontWeight.Bold)
                                }
                                Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Color(0xFFE5E7EB)))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Total Entry Fee", color = textDark, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                                    Text(
                                        if (totalFee == 0L) "৳0 FREE" else formatBdt(totalFee),
                                        color = if (canAfford) Color(0xFF16A34A) else EsportsCrimson,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 18.sp
                                    )
                                }
                            }
                        }
                        if (!canAfford) {
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "ওয়ালেটে পর্যাপ্ত ব্যালেন্স নেই! আরও ৳${totalFee - walletBalance} অ্যাড করুন।",
                                color = EsportsCrimson,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // Sticky bottom purple CTA pill button matching Screenshot 5
            Surface(color = cardWhite, shadowElevation = 6.dp, modifier = Modifier.fillMaxWidth()) {
                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    when (step) {
                        1 -> Button(
                            onClick = { step = 2 },
                            enabled = selectedSlot !in takenMap,
                            colors = ButtonDefaults.buttonColors(containerColor = purple, contentColor = Color.White),
                            shape = RoundedCornerShape(999.dp),
                            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("slot_picker_next_btn")
                        ) {
                            Text("Next  •  Slot #$selectedSlot", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                        }
                        2 -> Button(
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
                                    else -> {
                                        validationError = null
                                        step = 3
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = purple, contentColor = Color.White),
                            shape = RoundedCornerShape(999.dp),
                            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("slot_picker_next_step2_btn")
                        ) {
                            Text("Next", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                        }
                        else -> if (!canAfford) {
                            Button(
                                onClick = onGoToWallet,
                                colors = ButtonDefaults.buttonColors(containerColor = EsportsGold, contentColor = Color(0xFF1F1300)),
                                shape = RoundedCornerShape(999.dp),
                                modifier = Modifier.fillMaxWidth().height(52.dp)
                            ) {
                                Text("Add Money (৳${totalFee - walletBalance})", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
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
                                    onConfirm(ign.trim(), ffUid.trim(), selectedSlot, selectedMode, mates, selectedTicketId)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = purple, contentColor = Color.White),
                                shape = RoundedCornerShape(999.dp),
                                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("confirm_join_button")
                            ) {
                                Text(
                                    if (totalFee == 0L) "Confirm Free Join" else "Confirm & Pay ৳$totalFee",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
