package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppSettings
import com.example.data.FreeMatchTicketDoc
import com.example.data.GiftBoxDoc
import com.example.data.MissionClaimDoc
import com.example.data.MissionDoc
import com.example.data.PlayerProgressionUtils
import com.example.data.UserProfile
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandGold
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.DisplayFontFamily

@Composable
fun MissionsAndGiftBoxScreen(
    profile: UserProfile?,
    settings: AppSettings,
    missions: List<MissionDoc>,
    claims: List<MissionClaimDoc>,
    giftBoxes: List<GiftBoxDoc>,
    freeTickets: List<FreeMatchTicketDoc>,
    isBusy: Boolean,
    onClaimMission: (MissionDoc) -> Unit,
    onOpenGiftBox: (GiftBoxDoc, (String) -> Unit) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedTab by remember { mutableIntStateOf(0) }
    var revealDialogText by remember { mutableStateOf<String?>(null) }

    val xp = profile?.xp ?: 0L
    val xpStep = settings.xpPerLevel.coerceAtLeast(50L)
    val level = PlayerProgressionUtils.effectiveLevel(profile?.level ?: 1L, xp, xpStep).toInt()
    val xpInLevel = PlayerProgressionUtils.xpIntoCurrentLevel(xp, xpStep)
    val progress = (xpInLevel.toFloat() / xpStep.toFloat()).coerceIn(0f, 1f)
    val claimedIds = remember(claims) { claims.map { it.missionId }.toSet() }
    val xpMissions = remember(missions) { missions.filter { it.missionType != "PRIZE" && it.active } }
    val prizeMissions = remember(missions) { missions.filter { it.missionType == "PRIZE" && it.active } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        SimpleSubHeader(title = "Level, Missions & Gift Box", onBack = onBack)

        // Dark Esports Level & XP Hero Card
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = Color.Transparent,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .background(Brush.linearGradient(listOf(Color(0xFF0F172A), Color(0xFF1E3A8A), Color(0xFF4C1D95))))
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("PLAYER LEVEL", fontSize = 10.5.sp, color = Color(0xFFFDE68A), fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        Text(
                            text = "LVL $level",
                            fontFamily = DisplayFontFamily,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.14f)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("TOTAL XP", fontSize = 9.5.sp, color = Color.White.copy(alpha = 0.8f), fontWeight = FontWeight.Bold)
                            Text("$xp", fontFamily = DisplayFontFamily, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = BrandGold)
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    color = BrandGold,
                    trackColor = Color.White.copy(alpha = 0.2f),
                    modifier = Modifier.fillMaxWidth().height(9.dp).clip(RoundedCornerShape(999.dp))
                )
                Spacer(Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("$xpInLevel / $xpStep XP পরবর্তী লেভেলের জন্য", fontSize = 11.sp, color = Color.White.copy(alpha = 0.85f))
                    Text("লেভেল-আপ রিওয়ার্ড: ৳${settings.levelUpRewardBdt}", fontSize = 11.sp, color = BrandTeal, fontWeight = FontWeight.Bold)
                }
            }
        }

        TabRow(selectedTabIndex = selectedTab, containerColor = MaterialTheme.colorScheme.surface) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("XP Missions", fontWeight = FontWeight.Bold, fontSize = 12.sp) })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Prize Missions", fontWeight = FontWeight.Bold, fontSize = 12.sp) })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = {
                val unopened = giftBoxes.count { !it.opened }
                Text(if (unopened > 0) "Gifts ($unopened)" else "Gifts & Tickets", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            })
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (selectedTab) {
                0 -> {
                    if (xpMissions.isEmpty()) {
                        item { EmptyHint("কোনো XP Mission এখন চালু নেই। অ্যাডমিন শীঘ্রই যোগ করবেন!") }
                    } else {
                        items(xpMissions, key = { it.id }) { m ->
                            MissionRowCard(m, profile, xpStep, m.id in claimedIds, isBusy) { onClaimMission(m) }
                        }
                    }
                }
                1 -> {
                    if (prizeMissions.isEmpty()) {
                        item { EmptyHint("কোনো Prize Mission এখন চালু নেই।") }
                    } else {
                        items(prizeMissions, key = { it.id }) { m ->
                            MissionRowCard(m, profile, xpStep, m.id in claimedIds, isBusy) { onClaimMission(m) }
                        }
                    }
                }
                2 -> {
                    item {
                        Text("মিস্ট্রি গিফট বক্স (Mystery Gift Boxes)", fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                    }
                    if (giftBoxes.isEmpty()) {
                        item { EmptyHint("কোনো গিফট বক্স নেই। স্পিন বা অ্যাডমিন ইভেন্ট থেকে জিতুন!") }
                    } else {
                        items(giftBoxes, key = { it.id }) { box ->
                            AnimatedGiftBoxCard(box, isBusy) {
                                onOpenGiftBox(box) { msg -> revealDialogText = msg }
                            }
                        }
                    }
                    item {
                        Spacer(Modifier.height(6.dp))
                        Text("আমার ফ্রি ম্যাচ টিকেট (Free Match Tickets)", fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                    }
                    if (freeTickets.isEmpty()) {
                        item { EmptyHint("কোনো ফ্রি ম্যাচ টিকেট নেই।") }
                    } else {
                        items(freeTickets, key = { it.id }) { t ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxWidth().border(1.dp, if (t.used) MaterialTheme.colorScheme.outline else BrandTeal, RoundedCornerShape(16.dp))
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.ConfirmationNumber, contentDescription = null, tint = if (t.used) Color.Gray else BrandTeal, modifier = Modifier.size(28.dp))
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(t.matchTitle.ifBlank { "Special Match Ticket" }, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Text(if (t.used) "ব্যবহৃত (Used)" else "ম্যাচে জয়েন করলে এন্ট্রি ফি ফ্রি (৳0)", fontSize = 12.sp, color = if (t.used) Color.Gray else BrandTeal)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (revealDialogText != null) {
        AlertDialog(
            onDismissRequest = { revealDialogText = null },
            icon = { Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = BrandGold, modifier = Modifier.size(40.dp)) },
            title = { Text("গিফট বক্স খোলা হয়েছে!", fontWeight = FontWeight.ExtraBold) },
            text = { Text(revealDialogText.orEmpty(), fontSize = 15.sp, fontWeight = FontWeight.SemiBold) },
            confirmButton = {
                TextButton(onClick = { revealDialogText = null }) { Text("দারুণ!") }
            }
        )
    }
}

@Composable
private fun MissionRowCard(
    mission: MissionDoc,
    profile: UserProfile?,
    xpPerLevel: Long,
    claimed: Boolean,
    isBusy: Boolean,
    onClaim: () -> Unit
) {
    val eval = PlayerProgressionUtils.evaluateMission(
        mission = mission,
        totalMatches = profile?.totalMatches ?: 0L,
        totalKills = profile?.totalKills ?: 0L,
        storedLevel = profile?.level ?: 1L,
        xp = profile?.xp ?: 0L,
        xpPerLevel = xpPerLevel
    )
    val eligible = eval.eligible
    val accent = if (mission.missionType == "PRIZE") BrandGold else BrandViolet

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth().border(1.dp, if (eligible && !claimed) accent else MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = accent)
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(mission.title, fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                    Text(mission.description, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = buildString {
                            if (mission.rewardXp > 0) append("+${mission.rewardXp} XP ")
                            if (mission.rewardBdt > 0) append("• ৳${mission.rewardBdt} ")
                            if (mission.rewardTitleId.isNotBlank()) append("• Title")
                        },
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = accent
                    )
                }
                if (claimed) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = "Claimed", tint = BrandTeal)
                } else {
                    Button(
                        onClick = onClaim,
                        enabled = eligible && !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = if (eligible) accent else Color.Gray),
                        modifier = Modifier.height(48.dp).testTag("claim_mission_${mission.id}")
                    ) {
                        Text(if (eligible) "Claim" else "Locked", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            if (!claimed) {
                LinearProgressIndicator(
                    progress = { eval.progress },
                    color = if (eligible) BrandTeal else accent,
                    trackColor = accent.copy(alpha = 0.14f),
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(999.dp))
                )
                Text(
                    text = if (eligible) "সম্পূর্ণ হয়েছে! Claim চাপুন ✓  (${eval.summaryBn})" else eval.summaryBn,
                    fontSize = 11.sp,
                    fontWeight = if (eligible) FontWeight.Bold else FontWeight.Normal,
                    color = if (eligible) BrandTeal else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun AnimatedGiftBoxCard(box: GiftBoxDoc, isBusy: Boolean, onOpen: () -> Unit) {
    val wiggle by rememberInfiniteTransition(label = "gift_${box.id}").animateFloat(
        initialValue = 0.96f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(tween(800, easing = LinearEasing), RepeatMode.Reverse),
        label = "gift_scale"
    )
    val scale by animateFloatAsState(
        targetValue = if (box.opened) 1f else wiggle,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "gift_bounce"
    )
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent,
        modifier = Modifier.fillMaxWidth().scale(if (box.opened) 1f else scale)
    ) {
        Row(
            modifier = Modifier
                .background(
                    if (box.opened) Brush.linearGradient(listOf(Color(0xFF334155), Color(0xFF1E293B)))
                    else Brush.linearGradient(listOf(Color(0xFFF59E0B), Color(0xFFEC4899)))
                )
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Rounded.CardGiftcard, contentDescription = null, tint = Color.White, modifier = Modifier.size(36.dp))
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(box.title, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = Color.White)
                Text(
                    text = if (box.opened) "খোলা হয়েছে ✓" else "ট্যাপ করে মিস্ট্রি রিওয়ার্ড খুলুন!",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
            if (!box.opened) {
                Button(
                    onClick = onOpen,
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = BrandBlue),
                    modifier = Modifier.height(48.dp).testTag("open_gift_${box.id}")
                ) {
                    Text("Open", fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

@Composable
private fun EmptyHint(text: String) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
    ) {
        Text(text, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(18.dp))
    }
}
