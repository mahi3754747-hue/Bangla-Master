package com.example.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.delay
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PlayerBadge
import com.example.ui.theme.BrandGold
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.DisplayFontFamily

/**
 * Reusable Video 3–inspired diagonal specular metallic light-sweep shimmer overlay.
 * Glides smoothly from left-to-right across any card, button, banner, or badge with a crisp pause gap.
 */
fun Modifier.primeShimmerSweep(
    durationMillis: Int = 2600,
    pauseFraction: Float = 0.35f,
    shimmerAlpha: Float = 0.38f,
    bandWidthFraction: Float = 0.30f,
    tint: Color = Color.White,
    cornerRadius: Dp = 0.dp
): Modifier = composed {
    val transition = rememberInfiniteTransition(label = "prime_sweep")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMillis, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "prime_sweep_p"
    )
    this.drawWithContent {
        drawContent()
        val activeSpan = (1f - pauseFraction).coerceIn(0.1f, 1f)
        if (progress <= activeSpan) {
            val t = progress / activeSpan
            val w = size.width
            val h = size.height
            val bandW = (w * bandWidthFraction).coerceAtLeast(18f)
            val slant = h * 0.48f
            val xStart = -bandW - slant + (w + bandW * 2f + slant * 2f) * t
            val sweepBrush = Brush.linearGradient(
                colors = listOf(
                    Color.Transparent,
                    tint.copy(alpha = shimmerAlpha * 0.35f),
                    tint.copy(alpha = shimmerAlpha),
                    Color(0xFFFFF4C2).copy(alpha = shimmerAlpha * 0.55f),
                    Color.Transparent
                ),
                start = Offset(xStart, 0f),
                end = Offset(xStart + bandW, h * 0.35f)
            )
            if (cornerRadius.value > 0f) {
                val cr = cornerRadius.toPx()
                drawRoundRect(brush = sweepBrush, cornerRadius = CornerRadius(cr, cr))
            } else {
                drawRect(brush = sweepBrush)
            }
        }
    }
}

/**
 * Animated metallic & amethyst rotating gradient border (inspired by Video 3 Prime 8 emblem).
 */
fun Modifier.primeGlowBorder(
    borderWidth: Dp = 1.6.dp,
    cornerRadius: Dp = 16.dp,
    colors: List<Color> = listOf(
        Color(0xFFFFD54F),
        Color(0xFFA855F7),
        Color(0xFFFFB300),
        Color(0xFF38BDF8),
        Color(0xFFFFD54F)
    )
): Modifier = composed {
    val transition = rememberInfiniteTransition(label = "prime_border")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "prime_border_angle"
    )
    this.drawWithContent {
        drawContent()
        val strokePx = borderWidth.toPx()
        val cr = cornerRadius.toPx()
        val brush = Brush.sweepGradient(colors = colors, center = center)
        rotate(degrees = angle, pivot = center) {
            drawRoundRect(
                brush = brush,
                cornerRadius = CornerRadius(cr, cr),
                style = Stroke(width = strokePx)
            )
        }
    }
}

/**
 * Official Free Fire / Pic 2 style animated badges — includes all 13 new Pic 2 badges
 * (Moderator, Esports Pro, Content Creators V-I..V-III, Prime 1..8) plus classic badges,
 * all animated with the Video 3 diagonal specular metallic light-sweep shimmer.
 */
/**
 * Smooth, non-bouncing fade-and-rise entrance modifier for cards & sections.
 */
fun Modifier.premiumCardEntrance(
    delayMillis: Int = 0,
    durationMillis: Int = 420,
    offsetY: Float = 26f
): Modifier = composed {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        if (delayMillis > 0) delay(delayMillis.toLong())
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = durationMillis, easing = FastOutSlowInEasing)
        )
    }
    graphicsLayer {
        alpha = progress.value
        translationY = (1f - progress.value) * offsetY
    }
}

@Composable
fun AnimatedBadgeChip(
    badgeId: String,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val badge = PlayerBadge.fromId(badgeId) ?: return
    val isUltraPremium = badge == PlayerBadge.PRIME_8 ||
        badge == PlayerBadge.PRIME_7 ||
        badge == PlayerBadge.CREATOR_V3 ||
        badge == PlayerBadge.ESPORTS_PRO ||
        badge == PlayerBadge.MODERATOR

    val transition = rememberInfiniteTransition(label = "badge_${badge.id}")
    val glowAlpha by transition.animateFloat(
        initialValue = 0.58f,
        targetValue = 0.98f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_a"
    )

    val (bgColors, borderColor) = badgePalette(badge)
    val bgBrush = Brush.linearGradient(colors = bgColors)
    val chipShape = RoundedCornerShape(999.dp)

    Row(
        modifier = modifier
            .clip(chipShape)
            .background(bgBrush)
            .primeShimmerSweep(
                durationMillis = if (isUltraPremium) 2100 else 2600,
                pauseFraction = if (isUltraPremium) 0.25f else 0.35f,
                shimmerAlpha = if (isUltraPremium) 0.58f else 0.42f,
                bandWidthFraction = 0.36f,
                cornerRadius = 999.dp
            )
            .border(
                width = if (isUltraPremium) 1.3.dp else 1.dp,
                color = borderColor.copy(alpha = glowAlpha),
                shape = chipShape
            )
            .padding(
                horizontal = if (compact) 6.dp else 9.dp,
                vertical = if (compact) 2.dp else 4.dp
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Pic2BadgeEmblem(
            badge = badge,
            size = if (compact) 16.dp else 22.dp,
            withShimmer = false
        )
        Spacer(Modifier.width(if (compact) 3.dp else 5.dp))
        Text(
            text = if (compact) badge.shortLabel else badge.label.uppercase(),
            color = Color.White,
            fontSize = if (compact) 8.5.sp else 10.sp,
            fontWeight = FontWeight.ExtraBold,
            fontFamily = DisplayFontFamily,
            letterSpacing = 0.45.sp
        )
    }
}

private fun badgePalette(badge: PlayerBadge): Pair<List<Color>, Color> = when (badge) {
    PlayerBadge.MODERATOR -> listOf(Color(0xFF0F1117), Color(0xFF272011), Color(0xFF423210)) to Color(0xFFFFD54F)
    PlayerBadge.ESPORTS_PRO -> listOf(Color(0xFF451A03), Color(0xFFB45309), Color(0xFF78350F)) to Color(0xFFFDE047)
    PlayerBadge.CREATOR_V1 -> listOf(Color(0xFF431407), Color(0xFF9A3412), Color(0xFFC2410C)) to Color(0xFFFDBA74)
    PlayerBadge.CREATOR_V2 -> listOf(Color(0xFF450A0A), Color(0xFFB91C1C), Color(0xFFD97706)) to Color(0xFFFDE047)
    PlayerBadge.CREATOR_V3 -> listOf(Color(0xFF3B0764), Color(0xFF9D174D), Color(0xFFB45309)) to Color(0xFFF5D0FE)
    PlayerBadge.PRIME_1,
    PlayerBadge.PRIME_2,
    PlayerBadge.PRIME_3 -> listOf(Color(0xFF1F160A), Color(0xFF784E10), Color(0xFFB45309)) to Color(0xFFFCD34D)
    PlayerBadge.PRIME_4,
    PlayerBadge.PRIME_5,
    PlayerBadge.PRIME_6 -> listOf(Color(0xFF271405), Color(0xFF9A5B06), Color(0xFFD97706)) to Color(0xFFFDE047)
    PlayerBadge.PRIME_7 -> listOf(Color(0xFF3B1304), Color(0xFFB45309), Color(0xFFF59E0B)) to Color(0xFFFEF08A)
    PlayerBadge.PRIME_8 -> listOf(Color(0xFF24093A), Color(0xFF7C3AED), Color(0xFFD97706)) to Color(0xFFFDE047)
    PlayerBadge.V_BADGE -> listOf(Color(0xFFFF416C), Color(0xFFFF9800), Color(0xFFFFD54F)) to Color.White
    PlayerBadge.PRO_BADGE -> listOf(Color(0xFF00C6FF), Color(0xFF0072FF), Color(0xFF7B42F6)) to Color.White
    PlayerBadge.CHAMPION -> listOf(Color(0xFFF59E0B), Color(0xFFFFE066), Color(0xFFEA580C)) to Color.White
    PlayerBadge.TOP_FRAGGER -> listOf(Color(0xFFEF4444), Color(0xFFB91C1C), Color(0xFFF97316)) to Color.White
    PlayerBadge.LEGEND -> listOf(Color(0xFF8B5CF6), Color(0xFFEC4899), Color(0xFF6366F1)) to Color.White
    PlayerBadge.CREATOR -> listOf(Color(0xFF10B981), Color(0xFF06B6D4), Color(0xFF0EA5E9)) to Color.White
}

/**
 * Rich custom Compose Canvas emblem renderer matching every badge in Pic 2 + Video 3 Prime 8!
 * Can be used standalone in showcases, profile hero banners, or inside [AnimatedBadgeChip].
 */
@Composable
fun Pic2BadgeEmblem(
    badge: PlayerBadge,
    size: Dp = 36.dp,
    withShimmer: Boolean = true,
    modifier: Modifier = Modifier
) {
    val shimmerMod = if (withShimmer) {
        modifier.primeShimmerSweep(
            durationMillis = if (badge == PlayerBadge.PRIME_8) 2000 else 2500,
            pauseFraction = 0.28f,
            shimmerAlpha = 0.55f,
            bandWidthFraction = 0.34f,
            cornerRadius = size * 0.25f
        )
    } else modifier

    Box(
        modifier = shimmerMod.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            when (badge) {
                PlayerBadge.MODERATOR -> drawModeratorEmblem(w, h)
                PlayerBadge.ESPORTS_PRO -> drawEsportsProEmblem(w, h)
                PlayerBadge.CREATOR_V1 -> drawCreatorV1Emblem(w, h)
                PlayerBadge.CREATOR_V2 -> drawCreatorV2Emblem(w, h)
                PlayerBadge.CREATOR_V3 -> drawCreatorV3Emblem(w, h)
                PlayerBadge.PRIME_1,
                PlayerBadge.PRIME_2,
                PlayerBadge.PRIME_3,
                PlayerBadge.PRIME_4,
                PlayerBadge.PRIME_5,
                PlayerBadge.PRIME_6,
                PlayerBadge.PRIME_7,
                PlayerBadge.PRIME_8 -> drawPrimeEmblem(w, h, badge.tier)
                PlayerBadge.V_BADGE -> drawClassicV(w, h)
                PlayerBadge.PRO_BADGE -> drawClassicPro(w, h)
                else -> drawClassicStar(w, h)
            }
        }
    }
}

private fun DrawScope.drawCenteredLabel(
    text: String,
    cx: Float,
    cy: Float,
    textSizePx: Float,
    fillColor: Color,
    strokeColor: Color? = Color(0xFF1A1205),
    strokeWidthPx: Float = textSizePx * 0.14f,
    italic: Boolean = false
) {
    val style = if (italic) Typeface.BOLD_ITALIC else Typeface.BOLD
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.textSize = textSizePx
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT, style)
    }
    val baseline = cy - (paint.descent() + paint.ascent()) / 2f
    if (strokeColor != null && strokeWidthPx > 0f) {
        paint.style = Paint.Style.STROKE
        paint.strokeJoin = Paint.Join.ROUND
        paint.strokeWidth = strokeWidthPx
        paint.color = strokeColor.toArgb()
        drawContext.canvas.nativeCanvas.drawText(text, cx, baseline, paint)
    }
    paint.style = Paint.Style.FILL
    paint.color = fillColor.toArgb()
    drawContext.canvas.nativeCanvas.drawText(text, cx, baseline, paint)
}

private fun hexagonPath(w: Float, h: Float, scale: Float = 0.94f): Path {
    val cx = w / 2f
    val cy = h / 2f
    val rx = w * 0.48f * scale
    val ry = h * 0.50f * scale
    return Path().apply {
        moveTo(cx, cy - ry)
        lineTo(cx + rx, cy - ry * 0.48f)
        lineTo(cx + rx, cy + ry * 0.48f)
        lineTo(cx, cy + ry)
        lineTo(cx - rx, cy + ry * 0.48f)
        lineTo(cx - rx, cy - ry * 0.48f)
        close()
    }
}

private fun DrawScope.drawModeratorEmblem(w: Float, h: Float) {
    val goldGrad = Brush.linearGradient(
        listOf(Color(0xFFFFF1A8), Color(0xFFF59E0B), Color(0xFF92400E)),
        start = Offset(0f, 0f),
        end = Offset(w, h)
    )
    val outer = hexagonPath(w, h, 0.96f)
    drawPath(outer, Color(0xFF0A0A0D))
    drawPath(outer, goldGrad, style = Stroke(width = w * 0.085f, join = StrokeJoin.Miter))
    drawPath(hexagonPath(w, h, 0.78f), Color(0xFF1A1610))
    drawPath(hexagonPath(w, h, 0.78f), Color(0xFFFFD54F).copy(alpha = 0.55f), style = Stroke(width = w * 0.03f))
    drawCenteredLabel(
        text = "F",
        cx = w * 0.50f,
        cy = h * 0.51f,
        textSizePx = h * 0.54f,
        fillColor = Color(0xFFFFD54F),
        strokeColor = Color(0xFF451A03),
        italic = true
    )
}

private fun DrawScope.drawEsportsProEmblem(w: Float, h: Float) {
    val goldGrad = Brush.linearGradient(
        listOf(Color(0xFFFEF08A), Color(0xFFF59E0B), Color(0xFFB45309)),
        start = Offset(0f, 0f),
        end = Offset(0f, h)
    )
    // Crown top
    val crown = Path().apply {
        moveTo(w * 0.14f, h * 0.42f)
        lineTo(w * 0.08f, h * 0.16f)
        lineTo(w * 0.34f, h * 0.28f)
        lineTo(w * 0.50f, h * 0.06f)
        lineTo(w * 0.66f, h * 0.28f)
        lineTo(w * 0.92f, h * 0.16f)
        lineTo(w * 0.86f, h * 0.42f)
        close()
    }
    drawPath(crown, goldGrad)
    drawPath(crown, Color(0xFF271300), style = Stroke(width = w * 0.045f, join = StrokeJoin.Round))
    // Lower shield bar
    val shield = Path().apply {
        moveTo(w * 0.10f, h * 0.40f)
        lineTo(w * 0.90f, h * 0.40f)
        lineTo(w * 0.86f, h * 0.82f)
        lineTo(w * 0.50f, h * 0.94f)
        lineTo(w * 0.14f, h * 0.82f)
        close()
    }
    drawPath(shield, Color(0xFF1F1204))
    drawPath(shield, goldGrad, style = Stroke(width = w * 0.065f, join = StrokeJoin.Round))
    // Center crown diamond gem
    val gem = Path().apply {
        moveTo(w * 0.50f, h * 0.18f)
        lineTo(w * 0.58f, h * 0.30f)
        lineTo(w * 0.50f, h * 0.38f)
        lineTo(w * 0.42f, h * 0.30f)
        close()
    }
    drawPath(gem, Color(0xFFFEF9C3))
    drawCenteredLabel(
        text = "PRO",
        cx = w * 0.50f,
        cy = h * 0.63f,
        textSizePx = h * 0.31f,
        fillColor = Color(0xFFFFE082),
        strokeColor = Color(0xFF1C0F02)
    )
}

private fun DrawScope.drawCreatorV1Emblem(w: Float, h: Float) {
    val bronze = Brush.linearGradient(
        listOf(Color(0xFFFDBA74), Color(0xFFEA580C), Color(0xFF7C2D12)),
        start = Offset(0f, 0f),
        end = Offset(w, h)
    )
    val hex = hexagonPath(w, h, 0.95f)
    drawPath(hex, bronze)
    drawPath(hex, Color(0xFF431407), style = Stroke(width = w * 0.06f, join = StrokeJoin.Miter))
    drawPath(hexagonPath(w, h, 0.72f), Color(0xFF9A3412).copy(alpha = 0.6f))
    drawClassicV(w, h, inset = 0.22f, color = Color(0xFFFFF7ED))
}

private fun DrawScope.drawCreatorV2Emblem(w: Float, h: Float) {
    val wingGold = Brush.linearGradient(
        listOf(Color(0xFFFEF08A), Color(0xFFF59E0B), Color(0xFFB45309))
    )
    val crimson = Brush.linearGradient(
        listOf(Color(0xFFEF4444), Color(0xFF991B1B), Color(0xFF450A0A))
    )
    // Winged wreath leaves
    for (dir in listOf(-1f, 1f)) {
        for (i in 0..2) {
            val yBase = h * (0.34f + i * 0.17f)
            val leaf = Path().apply {
                moveTo(w * 0.50f + dir * w * 0.22f, yBase + h * 0.08f)
                lineTo(w * 0.50f + dir * w * (0.48f - i * 0.03f), yBase - h * 0.09f)
                lineTo(w * 0.50f + dir * w * 0.34f, yBase + h * 0.09f)
                close()
            }
            drawPath(leaf, wingGold)
            drawPath(leaf, Color(0xFF451A03), style = Stroke(width = w * 0.025f))
        }
    }
    val hex = hexagonPath(w, h, 0.72f)
    drawPath(hex, crimson)
    drawPath(hex, wingGold, style = Stroke(width = w * 0.065f))
    drawClassicV(w, h, inset = 0.28f, color = Color.White)
}

private fun DrawScope.drawCreatorV3Emblem(w: Float, h: Float) {
    val royal = Brush.linearGradient(
        listOf(Color(0xFFF0ABFC), Color(0xFF9333EA), Color(0xFFDB2777), Color(0xFF4C1D95)),
        start = Offset(0f, 0f),
        end = Offset(w, h)
    )
    val gold = Brush.linearGradient(
        listOf(Color(0xFFFEF08A), Color(0xFFF59E0B), Color(0xFFB45309))
    )
    // Top royal crown spikes
    val crown = Path().apply {
        moveTo(w * 0.30f, h * 0.22f)
        lineTo(w * 0.36f, h * 0.07f)
        lineTo(w * 0.50f, h * 0.16f)
        lineTo(w * 0.64f, h * 0.07f)
        lineTo(w * 0.70f, h * 0.22f)
        close()
    }
    drawPath(crown, gold)
    // Large golden wreath wings
    for (dir in listOf(-1f, 1f)) {
        for (i in 0..3) {
            val yBase = h * (0.28f + i * 0.145f)
            val leaf = Path().apply {
                moveTo(w * 0.50f + dir * w * 0.20f, yBase + h * 0.09f)
                lineTo(w * 0.50f + dir * w * (0.50f - i * 0.025f), yBase - h * 0.08f)
                lineTo(w * 0.50f + dir * w * 0.36f, yBase + h * 0.10f)
                close()
            }
            drawPath(leaf, gold)
            drawPath(leaf, Color(0xFF3B0764), style = Stroke(width = w * 0.022f))
        }
    }
    val hex = hexagonPath(w, h, 0.74f)
    drawPath(hex, royal)
    drawPath(hex, gold, style = Stroke(width = w * 0.065f))
    drawClassicV(w, h, inset = 0.27f, color = Color.White)
}

/**
 * Draws Prime Badges 1..8 matching Pic 2 AND Video 3 (Prime 8 purple amethyst crystal side shards +
 * radiant golden diamond apex + bevelled frame + bold tier numeral).
 */
private fun DrawScope.drawPrimeEmblem(w: Float, h: Float, tier: Int) {
    val safeTier = tier.coerceIn(1, 8)
    val isPrime7 = safeTier == 7
    val isPrime8 = safeTier == 8

    val goldOuter = Brush.linearGradient(
        colors = listOf(Color(0xFFFEF08A), Color(0xFFF59E0B), Color(0xFF92400E)),
        start = Offset(0f, 0f),
        end = Offset(w, h)
    )
    val goldInner = Brush.linearGradient(
        colors = listOf(Color(0xFFFFFBEB), Color(0xFFFCD34D), Color(0xFFD97706)),
        start = Offset(0f, 0f),
        end = Offset(0f, h)
    )

    // Tier 8 Video 3 amethyst/purple crystal side shards!
    if (isPrime8) {
        val amethyst = Brush.linearGradient(
            listOf(Color(0xFFF5D0FE), Color(0xFFA855F7), Color(0xFF581C87))
        )
        for (dir in listOf(-1f, 1f)) {
            val crystalOuter = Path().apply {
                moveTo(w * 0.50f + dir * w * 0.16f, h * 0.44f)
                lineTo(w * 0.50f + dir * w * 0.48f, h * 0.18f)
                lineTo(w * 0.50f + dir * w * 0.34f, h * 0.54f)
                close()
            }
            val crystalInner = Path().apply {
                moveTo(w * 0.50f + dir * w * 0.18f, h * 0.36f)
                lineTo(w * 0.50f + dir * w * 0.36f, h * 0.12f)
                lineTo(w * 0.50f + dir * w * 0.30f, h * 0.42f)
                close()
            }
            drawPath(crystalOuter, amethyst)
            drawPath(crystalOuter, Color(0xFF3B0764), style = Stroke(width = w * 0.025f))
            drawPath(crystalInner, Color(0xFFE9D5FF))
        }
    }

    // Tier 7 & 8 extra golden upper wing spikes
    if (isPrime7 || isPrime8) {
        for (dir in listOf(-1f, 1f)) {
            val spike = Path().apply {
                moveTo(w * 0.50f + dir * w * 0.14f, h * 0.48f)
                lineTo(w * 0.50f + dir * w * 0.48f, h * 0.34f)
                lineTo(w * 0.50f + dir * w * 0.32f, h * 0.62f)
                close()
            }
            drawPath(spike, goldOuter)
            drawPath(spike, Color(0xFF271300), style = Stroke(width = w * 0.03f))
        }
    }

    // Lower golden wings (all Prime tiers, expanding with tier)
    val wingSpread = 0.34f + safeTier * 0.018f
    for (dir in listOf(-1f, 1f)) {
        val wing = Path().apply {
            moveTo(w * 0.50f + dir * w * 0.18f, h * 0.58f)
            lineTo(w * 0.50f + dir * w * wingSpread.coerceAtMost(0.49f), h * 0.48f)
            lineTo(w * 0.50f + dir * w * (wingSpread - 0.10f).coerceAtLeast(0.24f), h * 0.74f)
            lineTo(w * 0.50f + dir * w * 0.10f, h * 0.80f)
            close()
        }
        drawPath(wing, goldOuter)
        drawPath(wing, Color(0xFF1F1204), style = Stroke(width = w * 0.032f, join = StrokeJoin.Round))
    }

    // Core dark-outlined diamond/triangle crest
    val core = Path().apply {
        moveTo(w * 0.50f, h * 0.06f)
        lineTo(w * 0.82f, h * 0.52f)
        lineTo(w * 0.50f, h * 0.94f)
        lineTo(w * 0.18f, h * 0.52f)
        close()
    }
    drawPath(core, Color(0xFF140D05))
    drawPath(core, goldOuter, style = Stroke(width = w * 0.075f, join = StrokeJoin.Miter))

    val innerDiamond = Path().apply {
        moveTo(w * 0.50f, h * 0.15f)
        lineTo(w * 0.72f, h * 0.52f)
        lineTo(w * 0.50f, h * 0.85f)
        lineTo(w * 0.28f, h * 0.52f)
        close()
    }
    drawPath(innerDiamond, if (isPrime8) Color(0xFF2E1065) else Color(0xFF271705))
    drawPath(innerDiamond, goldInner, style = Stroke(width = w * 0.028f))

    // Top apex jewel on Prime 6–8
    if (safeTier >= 6) {
        val apex = Path().apply {
            moveTo(w * 0.50f, h * 0.09f)
            lineTo(w * 0.56f, h * 0.20f)
            lineTo(w * 0.50f, h * 0.28f)
            lineTo(w * 0.44f, h * 0.20f)
            close()
        }
        drawPath(apex, if (isPrime8) Color(0xFFFEF08A) else Color(0xFFFDE68A))
    }

    drawCenteredLabel(
        text = safeTier.toString(),
        cx = w * 0.50f,
        cy = h * 0.53f,
        textSizePx = h * (if (isPrime8) 0.50f else 0.45f),
        fillColor = Color(0xFFFFF3B0),
        strokeColor = Color(0xFF1A0F02),
        strokeWidthPx = w * 0.065f
    )
}

private fun DrawScope.drawClassicV(w: Float, h: Float, inset: Float = 0.14f, color: Color = Color.White) {
    val p = Path().apply {
        moveTo(w * inset, h * (inset + 0.02f))
        lineTo(w * 0.50f, h * (1f - inset + 0.02f))
        lineTo(w * (1f - inset), h * (inset + 0.02f))
        lineTo(w * (1f - inset - 0.17f), h * (inset + 0.02f))
        lineTo(w * 0.50f, h * 0.56f)
        lineTo(w * (inset + 0.17f), h * (inset + 0.02f))
        close()
    }
    drawPath(p, color)
}

private fun DrawScope.drawClassicPro(w: Float, h: Float) {
    val p = Path().apply {
        moveTo(w * 0.50f, h * 0.08f)
        lineTo(w * 0.90f, h * 0.28f)
        lineTo(w * 0.80f, h * 0.78f)
        lineTo(w * 0.50f, h * 0.94f)
        lineTo(w * 0.20f, h * 0.78f)
        lineTo(w * 0.10f, h * 0.28f)
        close()
    }
    drawPath(p, Color.White, style = Stroke(width = w * 0.14f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawCircle(Color(0xFFFFD54F), radius = w * 0.18f, center = Offset(w * 0.50f, h * 0.50f))
}

private fun DrawScope.drawClassicStar(w: Float, h: Float) {
    val star = Path().apply {
        moveTo(w * 0.50f, h * 0.08f)
        lineTo(w * 0.63f, h * 0.38f)
        lineTo(w * 0.94f, h * 0.42f)
        lineTo(w * 0.70f, h * 0.64f)
        lineTo(w * 0.77f, h * 0.94f)
        lineTo(w * 0.50f, h * 0.78f)
        lineTo(w * 0.23f, h * 0.94f)
        lineTo(w * 0.30f, h * 0.64f)
        lineTo(w * 0.06f, h * 0.42f)
        lineTo(w * 0.37f, h * 0.38f)
        close()
    }
    drawPath(star, Color.White)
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
 * Glowing avatar ring with rotating metallic/amethyst halo AND real photoUrl rendering via ModeImage!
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
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(3600, easing = LinearEasing),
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
            rotate(degrees = angle, pivot = center) {
                drawCircle(
                    brush = brush,
                    radius = (this.size.minDimension / 2f) - 2f,
                    alpha = 0.24f
                )
                drawCircle(
                    brush = brush,
                    radius = (size.toPx() / 2f) + 2f,
                    style = Stroke(width = 3.8.dp.toPx())
                )
            }
        }
        Box(
            modifier = Modifier
                .size(size - 2.dp)
                .clip(CircleShape)
                .background(Color.White)
                .primeShimmerSweep(
                    durationMillis = 3200,
                    pauseFraction = 0.55f,
                    shimmerAlpha = 0.26f,
                    cornerRadius = 999.dp
                ),
            contentAlignment = Alignment.Center
        ) {
            if (photoUrl.isNotBlank()) {
                ModeImage(
                    imageData = photoUrl,
                    presetKey = "avatar",
                    contentDescription = initials.ifBlank { "Player avatar" },
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().clip(CircleShape)
                )
            } else {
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
}
