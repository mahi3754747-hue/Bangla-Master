package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PauseCircle
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PlayerProgressionUtils
import com.example.data.PlayerTitle
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandGold
import com.example.ui.theme.BrandRed
import com.example.ui.theme.BrandRose
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.DisplayFontFamily
import kotlinx.coroutines.delay

/**
 * Ultra-animated shimmer title pill (Winning Title, Kill Title, Leaderboard Title).
 */
@Composable
fun AnimatedTitleChip(
    titleId: String,
    compact: Boolean = true,
    modifier: Modifier = Modifier
) {
    val title = PlayerTitle.fromId(titleId) ?: return
    val transition = rememberInfiniteTransition(label = "title_$titleId")
    val shift by transition.animateFloat(
        initialValue = -1.2f,
        targetValue = 2.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(1650, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "title_shimmer"
    )
    val glowScale by transition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100),
            repeatMode = RepeatMode.Reverse
        ),
        label = "title_glow"
    )

    val (colors, icon) = when (title) {
        PlayerTitle.WINNING_TITLE -> listOf(Color(0xFFF59E0B), Color(0xFFFFE066), Color(0xFFEA580C)) to Icons.Rounded.EmojiEvents
        PlayerTitle.KILL_TITLE -> listOf(Color(0xFFEF4444), Color(0xFFFB7185), Color(0xFFF97316)) to Icons.Rounded.LocalFireDepartment
        PlayerTitle.LEADERBOARD_TITLE -> listOf(Color(0xFF7B42F6), Color(0xFF06B6D4), Color(0xFF1E78FF)) to Icons.Rounded.AutoAwesome
    }

    val brush = Brush.linearGradient(
        colors = listOf(colors[0], colors[1], colors[2], colors[0]),
        start = Offset(shift * 90f, 0f),
        end = Offset(shift * 90f + 95f, 36f)
    )

    Row(
        modifier = modifier
            .scale(glowScale)
            .clip(RoundedCornerShape(999.dp))
            .background(brush)
            .primeShimmerSweep(durationMillis = 2200, shimmerAlpha = 0.48f, cornerRadius = 999.dp)
            .border(1.dp, Color.White.copy(alpha = 0.78f), RoundedCornerShape(999.dp))
            .padding(horizontal = if (compact) 6.dp else 9.dp, vertical = if (compact) 2.dp else 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title.label,
            tint = Color.White,
            modifier = Modifier.size(if (compact) 11.dp else 13.dp)
        )
        Spacer(Modifier.width(3.dp))
        Text(
            text = if (compact) title.shortLabel else title.label.uppercase(),
            fontFamily = DisplayFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = if (compact) 8.5.sp else 10.sp,
            color = Color.White,
            letterSpacing = 0.6.sp
        )
    }
}

/**
 * Renders animated Badge(s) & Title DIRECTLY IN FRONT OF the player's name (visible across
 * leaderboards, match rosters, profiles, and admin lists).
 */
@Composable
fun PlayerIdentityLine(
    name: String,
    badges: List<String> = emptyList(),
    equippedTitle: String = "",
    fontSize: TextUnit = 14.5.sp,
    textColor: Color = MaterialTheme.colorScheme.onSurface,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        if (equippedTitle.isNotBlank()) {
            AnimatedTitleChip(titleId = equippedTitle, compact = true)
        }
        val leadPriority = listOf(
            "PRIME_8", "PRIME_7", "PRIME_6",
            "ESPORTS_PRO", "MODERATOR", "CREATOR_V3",
            "V_BADGE", "PRO_BADGE",
            "PRIME_5", "PRIME_4", "PRIME_3", "PRIME_2", "PRIME_1",
            "CREATOR_V2", "CREATOR_V1", "CHAMPION", "LEGEND", "TOP_FRAGGER", "CREATOR"
        )
        val leadBadge = leadPriority.firstOrNull { it in badges } ?: badges.firstOrNull()
        if (!leadBadge.isNullOrBlank()) {
            AnimatedBadgeChip(badgeId = leadBadge, compact = true)
        }
        Text(
            text = name,
            fontSize = fontSize,
            fontWeight = FontWeight.Bold,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false)
        )
    }
}

/**
 * Premium animated live countdown timer displayed under every match card.
 * Shows days + hours when >24h away (e.g., 5d 12h 30m) and HH:MM:SS as start approaches.
 */
@Composable
fun AnimatedMatchCountdown(
    startAtMillis: Long,
    fallbackSchedule: String,
    modifier: Modifier = Modifier
) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(startAtMillis) {
        if (startAtMillis > 0L) {
            while (true) {
                now = System.currentTimeMillis()
                delay(1000L)
            }
        }
    }
    val pulse = rememberInfiniteTransition(label = "cd_pulse").animateFloat(
        initialValue = 0.72f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "cd_alpha"
    )

    val text = if (startAtMillis > 0L) {
        PlayerProgressionUtils.formatCountdown(startAtMillis, now)
    } else {
        fallbackSchedule
    }
    val isLive = startAtMillis > 0L && now >= startAtMillis
    val accent = if (isLive) BrandRose else BrandTeal

    Surface(
        shape = RoundedCornerShape(999.dp),
        color = accent.copy(alpha = 0.13f),
        modifier = modifier.border(1.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(999.dp))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .scale(if (isLive) pulse.value else 1f)
                    .clip(CircleShape)
                    .background(accent)
            )
            Spacer(Modifier.width(6.dp))
            Icon(Icons.Rounded.Timer, contentDescription = null, tint = accent, modifier = Modifier.size(13.dp))
            Spacer(Modifier.width(4.dp))
            Text(
                text = if (isLive) "LIVE / শুরু হয়েছে" else text,
                fontFamily = DisplayFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 12.sp,
                color = accent,
                letterSpacing = 0.6.sp
            )
        }
    }
}

/**
 * Premium animated countdown card for suspended players showing remaining days/hours/minutes/seconds.
 */
@Composable
fun AnimatedSuspendCountdownCard(
    status: String,
    reason: String,
    suspendedUntil: Long,
    modifier: Modifier = Modifier
) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(suspendedUntil) {
        if (suspendedUntil > 0L) {
            while (true) {
                now = System.currentTimeMillis()
                delay(1000L)
            }
        }
    }
    val isBanned = status.equals("BANNED", ignoreCase = true)
    val accent = if (isBanned) BrandRed else BrandGold
    val pulse by rememberInfiniteTransition(label = "susp_pulse").animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
        label = "susp_scale"
    )

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .background(Brush.linearGradient(listOf(Color(0xFF1F1220), Color(0xFF3B1219))))
                .border(1.5.dp, accent.copy(alpha = 0.7f), RoundedCornerShape(20.dp))
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                Icons.Rounded.PauseCircle,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(40.dp).scale(pulse)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = if (isBanned) "অ্যাকাউন্ট স্থায়ীভাবে ব্যান" else "অ্যাকাউন্ট সাময়িকভাবে সাসপেন্ড",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 17.sp,
                color = Color.White
            )
            if (reason.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text("কারণ: $reason", fontSize = 12.5.sp, color = Color.White.copy(alpha = 0.85f))
            }
            if (!isBanned && suspendedUntil > 0L) {
                Spacer(Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = accent.copy(alpha = 0.18f),
                    modifier = Modifier.border(1.dp, accent, RoundedCornerShape(12.dp))
                ) {
                    Text(
                        text = "বাকি সময়: ${PlayerProgressionUtils.formatSuspendCountdown(suspendedUntil, now)}",
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp,
                        color = Color(0xFFFDE68A),
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}

/**
 * Free Fire-style glowing animated Level badge (`LVL X`).
 * Supports BOTH tap and press-and-hold (`combinedClickable`) to pop open the player's XP & next-level card.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FreeFireLevelBadge(
    level: Long,
    xp: Long,
    xpPerLevel: Long = 250L,
    levelUpRewardBdt: Long = 10L,
    showXpHint: Boolean = false,
    modifier: Modifier = Modifier
) {
    val safeLevel = level.coerceAtLeast(1L)
    val safeStep = xpPerLevel.coerceAtLeast(50L)
    val knownXp = if (xp > 0L) xp else ((safeLevel - 1L) * safeStep)
    val xpInLevel = PlayerProgressionUtils.xpIntoCurrentLevel(knownXp, safeStep)
    val xpNeeded = (safeStep - xpInLevel).coerceAtLeast(0L)
    val hasExactXp = xp > 0L || safeLevel == 1L
    var showPopup by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current

    val inf = rememberInfiniteTransition(label = "ff_lvl_$safeLevel")
    val shimmer by inf.animateFloat(
        initialValue = -1f,
        targetValue = 2.2f,
        animationSpec = infiniteRepeatable(tween(2100, easing = LinearEasing), RepeatMode.Restart),
        label = "lvl_shimmer"
    )
    val pulse by inf.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(tween(1300), RepeatMode.Reverse),
        label = "lvl_pulse"
    )

    val (gradColors, borderCol) = when {
        safeLevel >= 50L -> listOf(Color(0xFFDC2626), Color(0xFFF59E0B), Color(0xFF9333EA)) to Color(0xFFFDE047)
        safeLevel >= 25L -> listOf(Color(0xFF7C3AED), Color(0xFFEC4899), Color(0xFFF59E0B)) to Color(0xFFFBCFE8)
        safeLevel >= 10L -> listOf(Color(0xFF1D4ED8), Color(0xFF06B6D4), Color(0xFF10B981)) to Color(0xFF67E8F9)
        else -> listOf(Color(0xFF0F172A), Color(0xFF1E40AF), Color(0xFFF59E0B)) to Color(0xFFFDE68A)
    }

    val badgeBrush = Brush.linearGradient(
        colors = listOf(gradColors[0], gradColors[1], gradColors[2], gradColors[0]),
        start = Offset(shimmer * 60f, 0f),
        end = Offset(shimmer * 60f + 90f, 40f)
    )

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color.Transparent,
        shadowElevation = 5.dp,
        modifier = modifier
            .scale(pulse)
            .clip(RoundedCornerShape(10.dp))
            .combinedClickable(
                onClick = { showPopup = true },
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    showPopup = true
                }
            )
            .testTag("free_fire_level_badge_$safeLevel")
    ) {
        Row(
            modifier = Modifier
                .background(badgeBrush)
                .primeShimmerSweep(durationMillis = 2300, shimmerAlpha = 0.44f, cornerRadius = 10.dp)
                .border(1.5.dp, borderCol, RoundedCornerShape(10.dp))
                .padding(horizontal = 9.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Shield,
                contentDescription = "Level $safeLevel",
                tint = borderCol,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = "LVL $safeLevel",
                fontFamily = DisplayFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.5.sp,
                letterSpacing = 0.7.sp,
                color = Color.White
            )
            if (showXpHint) {
                Text(
                    text = "XP",
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = borderCol
                )
            }
        }
    }

    if (showPopup) {
        val rawPct = if (hasExactXp) (xpInLevel.toFloat() / safeStep.toFloat()).coerceIn(0f, 1f) else 0.08f
        val animPct by animateFloatAsState(
            targetValue = rawPct,
            animationSpec = tween(650),
            label = "popup_xp_bar"
        )
        Dialog(onDismissRequest = { showPopup = false }) {
            AnimatedVisibility(visible = true, enter = fadeIn() + scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy))) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color(0xFF0F172A),
                    shadowElevation = 14.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(2.dp, borderCol, RoundedCornerShape(24.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(66.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(badgeBrush)
                                .border(2.dp, borderCol, RoundedCornerShape(18.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("LVL", fontSize = 10.sp, color = borderCol, fontWeight = FontWeight.ExtraBold)
                                Text(
                                    "$safeLevel",
                                    fontFamily = DisplayFontFamily,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            }
                        }
                        Text(
                            text = "Player Level $safeLevel",
                            fontFamily = DisplayFontFamily,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        if (hasExactXp) {
                            Text(
                                text = "মোট XP: $knownXp  •  বর্তমান লেভেল: $xpInLevel / $safeStep XP",
                                fontSize = 12.5.sp,
                                color = Color(0xFFE2E8F0),
                                textAlign = TextAlign.Center
                            )
                            LinearProgressIndicator(
                                progress = { animPct },
                                color = BrandGold,
                                trackColor = Color.White.copy(alpha = 0.2f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(999.dp))
                            )
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = BrandTeal.copy(alpha = 0.16f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Level ${safeLevel + 1}-এ উঠতে আর $xpNeeded XP দরকার!\nলেভেল-আপ রিওয়ার্ড: +৳$levelUpRewardBdt",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF86EFAC),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        } else {
                            Text(
                                text = "বর্তমান লেভেল: LVL $safeLevel (প্রতি লেভেলে $safeStep XP)",
                                fontSize = 13.sp,
                                color = Color(0xFFE2E8F0),
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "ম্যাচ খেলে ও কিল করে XP বাড়ান!",
                                fontSize = 12.sp,
                                color = BrandGold,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Button(
                            onClick = { showPopup = false },
                            colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text("ঠিক আছে", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

