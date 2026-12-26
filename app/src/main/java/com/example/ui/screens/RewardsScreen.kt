package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppSettings
import com.example.data.MissionClaimDoc
import com.example.data.MissionDoc
import com.example.data.PlayerProgressionUtils
import com.example.data.UserProfile
import com.example.ui.components.primeGlowBorder
import com.example.ui.components.primeShimmerSweep
import com.example.ui.theme.BrandGold
import com.example.ui.theme.BrandPink
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.DisplayFontFamily

/**
 * Dedicated User Panel "Reward" screen — XP Level progress, XP Missions & Prize Missions,
 * completely separate from the Gift Vault screen.
 */
@Composable
fun RewardsScreen(
    profile: UserProfile?,
    settings: AppSettings,
    missions: List<MissionDoc>,
    claims: List<MissionClaimDoc>,
    unopenedGiftCount: Int,
    isBusy: Boolean,
    onClaimMission: (MissionDoc) -> Unit,
    onOpenGifts: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedTab by remember { mutableIntStateOf(0) }
    val xp = profile?.xp ?: 0L
    val xpStep = settings.xpPerLevel.coerceAtLeast(50L)
    val level = PlayerProgressionUtils.effectiveLevel(profile?.level ?: 1L, xp, xpStep).toInt()
    val xpInLevel = PlayerProgressionUtils.xpIntoCurrentLevel(xp, xpStep)
    val rawProgress = (xpInLevel.toFloat() / xpStep.toFloat()).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "reward_xp_bar"
    )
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
        SimpleSubHeader(title = "Reward (রিওয়ার্ড ও মিশন)", onBack = onBack)

        // Level & XP Progress Hero Card
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = Color.Transparent,
            shadowElevation = 5.dp,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .background(Brush.linearGradient(listOf(Color(0xFF0F172A), Color(0xFF1E3A8A), Color(0xFF5B21B6))))
                    .primeShimmerSweep(durationMillis = 2600, pauseFraction = 0.32f, shimmerAlpha = 0.34f, cornerRadius = 22.dp)
                    .primeGlowBorder(borderWidth = 1.4.dp, cornerRadius = 22.dp)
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
                            fontSize = 32.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.14f)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("TOTAL XP", fontSize = 9.5.sp, color = Color.White.copy(alpha = 0.8f), fontWeight = FontWeight.Bold)
                            Text("$xp", fontFamily = DisplayFontFamily, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, color = BrandGold)
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    color = BrandGold,
                    trackColor = Color.White.copy(alpha = 0.22f),
                    modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(999.dp))
                )
                Spacer(Modifier.height(7.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("$xpInLevel / $xpStep XP (আর ${xpStep - xpInLevel} XP দরকার)", fontSize = 11.sp, color = Color.White.copy(alpha = 0.9f))
                    Text("লেভেল-আপ: +৳${settings.levelUpRewardBdt}", fontSize = 11.sp, color = BrandTeal, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Quick link to separate Gift screen if gifts are waiting
        if (unopenedGiftCount > 0) {
            Surface(
                onClick = onOpenGifts,
                shape = RoundedCornerShape(14.dp),
                color = BrandPink.copy(alpha = 0.14f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp)
                    .border(1.dp, BrandPink, RoundedCornerShape(14.dp))
                    .testTag("rewards_gift_banner")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.CardGiftcard, contentDescription = null, tint = BrandPink)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "${unopenedGiftCount}টি নতুন গিফট বক্স অপেক্ষায় আছে! খুলতে ট্যাপ করুন →",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandPink
                    )
                }
            }
        }

        TabRow(selectedTabIndex = selectedTab, containerColor = MaterialTheme.colorScheme.surface) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("XP Missions (${xpMissions.size})", fontWeight = FontWeight.Bold, fontSize = 12.5.sp) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Prize Rewards (${prizeMissions.size})", fontWeight = FontWeight.Bold, fontSize = 12.5.sp) }
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val activeList = if (selectedTab == 0) xpMissions else prizeMissions
            if (activeList.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = BrandGold, modifier = Modifier.size(34.dp))
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = if (selectedTab == 0) "কোনো XP Mission এখন চালু নেই।" else "কোনো Prize Reward এখন চালু নেই।",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            } else {
                items(activeList, key = { it.id }) { m ->
                    RewardMissionCard(m, profile, xpStep, m.id in claimedIds, isBusy) { onClaimMission(m) }
                }
            }
        }
    }
}

@Composable
private fun RewardMissionCard(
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
    val totalProgress = eval.progress
    val accent = if (mission.missionType == "PRIZE") BrandGold else BrandViolet

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = if (eligible && !claimed) 3.dp else 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (eligible && !claimed) 1.5.dp else 1.dp,
                color = if (eligible && !claimed) accent else MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
                shape = RoundedCornerShape(18.dp)
            )
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(44.dp).clip(RoundedCornerShape(13.dp)).background(accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = accent)
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(mission.title, fontWeight = FontWeight.ExtraBold, fontSize = 14.5.sp, color = MaterialTheme.colorScheme.onSurface)
                    if (mission.description.isNotBlank()) {
                        Text(mission.description, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(
                        text = buildString {
                            if (mission.rewardXp > 0) append("+${mission.rewardXp} XP ")
                            if (mission.rewardBdt > 0) append("• ৳${mission.rewardBdt} ")
                            if (mission.rewardTitleId.isNotBlank()) append("• Title")
                        }.trim(),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = accent
                    )
                }
                if (claimed) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = "Claimed", tint = BrandTeal, modifier = Modifier.size(28.dp))
                } else {
                    Button(
                        onClick = onClaim,
                        enabled = eligible && !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = if (eligible) accent else Color.Gray),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(48.dp).testTag("claim_reward_${mission.id}")
                    ) {
                        Text(if (eligible) "Claim" else "Locked", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            if (!claimed) {
                LinearProgressIndicator(
                    progress = { totalProgress },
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
