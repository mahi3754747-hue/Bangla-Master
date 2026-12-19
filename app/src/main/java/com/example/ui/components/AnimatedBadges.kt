package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PlayerBadge
import com.example.ui.theme.BrandGold
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.DisplayFontFamily

/**
 * Official Free Fire style animated V-Badge, Pro Badge, and custom animated player badges.
 */
@Composable
fun AnimatedBadgeChip(
    badgeId: String,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val badge = PlayerBadge.fromId(badgeId) ?: return
    val transition = rememberInfiniteTransition(label = "badge_$badgeId")
    val shimmer by transition.animateFloat(
        initialValue = -1f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val colors = when (badge) {
        PlayerBadge.V_BADGE -> listOf(Color(0xFFFF416C), Color(0xFFFF9800), Color(0xFFFFD54F))
        PlayerBadge.PRO_BADGE -> listOf(Color(0xFF00C6FF), Color(0xFF0072FF), Color(0xFF7B42F6))
        PlayerBadge.CHAMPION -> listOf(Color(0xFFF59E0B), Color(0xFFFFE066), Color(0xFFEA580C))
        PlayerBadge.TOP_FRAGGER -> listOf(Color(0xFFEF4444), Color(0xFFB91C1C), Color(0xFFF97316))
        PlayerBadge.LEGEND -> listOf(Color(0xFF8B5CF6), Color(0xFFEC4899), Color(0xFF6366F1))
        PlayerBadge.CREATOR -> listOf(Color(0xFF10B981), Color(0xFF06B6D4), Color(0xFF0EA5E9))
    }

    val brush = Brush.linearGradient(
        colors = listOf(colors[0], colors[1], colors[2], colors[0]),
        start = Offset(shimmer * 80f, 0f),
        end = Offset(shimmer * 80f + 70f, 40f)
    )

    val isCoreVOrPro = badge == PlayerBadge.V_BADGE || badge == PlayerBadge.PRO_BADGE

    Row(
        modifier = modifier
            .scale(if (isCoreVOrPro) pulse else 1f)
            .clip(RoundedCornerShape(999.dp))
            .background(brush)
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.7f),
                shape = RoundedCornerShape(999.dp)
            )
            .padding(
                horizontal = if (compact) 7.dp else 10.dp,
                vertical = if (compact) 2.dp else 4.dp
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BadgeGlyph(badge = badge, size = if (compact) 12.dp else 14.dp)
        Spacer(Modifier.width(4.dp))
        Text(
            text = if (compact) badge.shortLabel else badge.label.uppercase(),
            color = Color.White,
            fontSize = if (compact) 9.sp else 10.sp,
            fontWeight = FontWeight.ExtraBold,
            fontFamily = DisplayFontFamily,
            letterSpacing = 0.5.sp
        )
    }
}

@Composable
private fun BadgeGlyph(badge: PlayerBadge, size: Dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        when (badge) {
            PlayerBadge.V_BADGE -> {
                val p = Path().apply {
                    moveTo(w * 0.14f, h * 0.16f)
                    lineTo(w * 0.5f, h * 0.88f)
                    lineTo(w * 0.86f, h * 0.16f)
                    lineTo(w * 0.68f, h * 0.16f)
                    lineTo(w * 0.5f, h * 0.55f)
                    lineTo(w * 0.32f, h * 0.16f)
                    close()
                }
                drawPath(p, Color.White)
            }
            PlayerBadge.PRO_BADGE -> {
                val p = Path().apply {
                    moveTo(w * 0.5f, h * 0.08f)
                    lineTo(w * 0.9f, h * 0.28f)
                    lineTo(w * 0.8f, h * 0.78f)
                    lineTo(w * 0.5f, h * 0.94f)
                    lineTo(w * 0.2f, h * 0.78f)
                    lineTo(w * 0.1f, h * 0.28f)
                    close()
                }
                drawPath(p, Color.White, style = Stroke(width = w * 0.15f))
                drawCircle(Color(0xFFFFD54F), radius = w * 0.18f, center = Offset(w * 0.5f, h * 0.5f))
            }
            else -> {
                val star = Path().apply {
                    moveTo(w * 0.5f, h * 0.08f)
                    lineTo(w * 0.63f, h * 0.38f)
                    lineTo(w * 0.94f, h * 0.42f)
                    lineTo(w * 0.7f, h * 0.64f)
                    lineTo(w * 0.77f, h * 0.94f)
                    lineTo(w * 0.5f, h * 0.78f)
                    lineTo(w * 0.23f, h * 0.94f)
                    lineTo(w * 0.3f, h * 0.64f)
                    lineTo(w * 0.06f, h * 0.42f)
                    lineTo(w * 0.37f, h * 0.38f)
                    close()
                }
                drawPath(star, Color.White)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AnimatedBadgeRow(
    badges: List<String>,
    compact: Boolean = true,
    modifier: Modifier = Modifier
) {
    if (badges.isEmpty()) return
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        badges.forEach { badgeId ->
            AnimatedBadgeChip(badgeId = badgeId, compact = compact)
        }
    }
}

/**
 * Glowing avatar ring accent used on Profile Screen matching screenshots.
 */
@Composable
fun GlowingRingAvatar(
    initials: String,
    photoUrl: String,
    size: Dp = 104.dp,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "avatar_glow")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "glow_angle"
    )
    val ringColors = listOf(
        BrandTeal,
        Color(0xFF38BDF8),
        Color(0xFFA855F7),
        Color(0xFFEC4899),
        BrandGold,
        BrandTeal
    )
    Box(
        modifier = modifier.size(size + 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size + 14.dp)) {
            val brush = Brush.sweepGradient(colors = ringColors, center = center)
            drawCircle(
                brush = brush,
                radius = (this.size.minDimension / 2f) - 2f,
                alpha = 0.25f + (angle * 0.08f)
            )
            drawCircle(
                brush = brush,
                radius = (size.toPx() / 2f) + 2f,
                style = Stroke(width = 3.5.dp.toPx())
            )
        }
        Box(
            modifier = Modifier
                .size(size - 2.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initials.take(2).uppercase().ifBlank { "BM" },
                fontSize = (size.value * 0.34f).sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1E78FF),
                fontFamily = DisplayFontFamily
            )
        }
    }
}
