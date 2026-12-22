package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
        val leadBadge = badges.firstOrNull { it == "V_BADGE" }
            ?: badges.firstOrNull { it == "PRO_BADGE" }
            ?: badges.firstOrNull()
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
