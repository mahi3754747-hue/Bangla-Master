package com.example.ui.screens

import android.graphics.Paint
import android.graphics.Typeface
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SpinConfig
import com.example.data.SpinSegment
import com.example.ui.theme.BrandCyan
import com.example.ui.theme.BrandGold
import com.example.ui.theme.BrandPink
import com.example.ui.theme.BrandRose
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.DisplayFontFamily
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.random.Random

private data class ConfettiParticle(
    val xFraction: Float,
    val startY: Float,
    val speed: Float,
    val drift: Float,
    val radius: Float,
    val color: Color,
    val phase: Float
)

@Composable
fun DailySpinScreen(
    spinConfig: SpinConfig,
    lastSpinDate: String,
    todayKey: String,
    isBusy: Boolean,
    onClaimPrize: (SpinSegment) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val segments = spinConfig.segments.ifEmpty { SpinConfig.defaultSegments() }

    val slicePalettes = remember {
        listOf(
            Color(0xFF1E3A8A) to Color(0xFF3B82F6),
            Color(0xFF581C87) to Color(0xFFA855F7),
            Color(0xFF065F46) to Color(0xFF10B981),
            Color(0xFF9A3412) to Color(0xFFF97316),
            Color(0xFF831843) to Color(0xFFEC4899),
            Color(0xFF0E7490) to Color(0xFF06B6D4),
            Color(0xFF854D0E) to Color(0xFFFACC15),
            Color(0xFF991B1B) to Color(0xFFEF4444)
        )
    }

    val rotation = remember { Animatable(0f) }
    val flapperKick = remember { Animatable(0f) }
    val confettiProgress = remember { Animatable(0f) }
    var isSpinning by remember { mutableStateOf(false) }
    var wonSegment by remember { mutableStateOf<SpinSegment?>(null) }
    var lastBoundaryIndex by remember { mutableIntStateOf(-1) }

    val alreadySpun = lastSpinDate == todayKey
    val canSpin = spinConfig.enabled && !alreadySpun && !isSpinning && !isBusy

    val infiniteTransition = rememberInfiniteTransition(label = "spin_fx")
    val bulbPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 24f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isSpinning) 700 else 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "bulb_phase"
    )
    val pulseGlow by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_glow"
    )

    val confettiParticles = remember {
        val colors = listOf(BrandGold, BrandCyan, BrandPink, BrandTeal, BrandViolet, Color.White)
        List(56) { idx ->
            ConfettiParticle(
                xFraction = (idx * 37 % 100) / 100f,
                startY = -0.05f - (idx % 12) * 0.04f,
                speed = 0.85f + (idx % 7) * 0.14f,
                drift = ((idx % 11) - 5) * 0.015f,
                radius = 5f + (idx % 5) * 2.2f,
                color = colors[idx % colors.size],
                phase = idx * 0.9f
            )
        }
    }

    // Spring-loaded flapper deflection whenever a slice peg passes the top pointer
    val sweepAngle = 360f / segments.size.coerceAtLeast(1)
    LaunchedEffect(rotation.value, isSpinning) {
        if (isSpinning) {
            val normalized = ((rotation.value % 360f) + 360f) % 360f
            val idx = floor(normalized / sweepAngle).toInt()
            if (idx != lastBoundaryIndex) {
                lastBoundaryIndex = idx
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                scope.launch {
                    flapperKick.snapTo(-26f)
                    flapperKick.animateTo(
                        targetValue = 0f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        )
                    )
                }
            }
        }
    }

    fun pickWeightedIndex(): Int {
        val total = segments.sumOf { it.weight.coerceAtLeast(1L) }
        var r = Random.nextLong(total)
        segments.forEachIndexed { idx, seg ->
            r -= seg.weight.coerceAtLeast(1L)
            if (r < 0L) return idx
        }
        return 0
    }

    fun startSpin() {
        if (!canSpin) return
        val winnerIdx = pickWeightedIndex()
        val winner = segments[winnerIdx]
        val extraTurns = 7f * 360f // Smooth 7-rotation arcade momentum
        val desiredAngle = ((270f - (winnerIdx * sweepAngle + sweepAngle / 2f)) % 360f + 360f) % 360f
        val currentMod = ((rotation.value % 360f) + 360f) % 360f
        val delta = ((desiredAngle - currentMod) + 360f) % 360f
        val target = rotation.value + extraTurns + delta

        isSpinning = true
        wonSegment = null
        scope.launch {
            confettiProgress.snapTo(0f)
            rotation.animateTo(
                targetValue = target,
                animationSpec = tween(
                    durationMillis = 5200,
                    easing = CubicBezierEasing(0.12f, 0.88f, 0.16f, 1.0f)
                )
            )
            isSpinning = false
            wonSegment = winner
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onClaimPrize(winner)
            if (winner.amount > 0L) {
                confettiProgress.animateTo(1f, animationSpec = tween(2600, easing = LinearEasing))
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF070A16),
                        Color(0xFF111834),
                        Color(0xFF1E1138),
                        Color(0xFF090D1C)
                    )
                )
            )
    ) {
        // Ambient cosmic radial spotlight behind wheel
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height * 0.43f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        BrandViolet.copy(alpha = 0.28f * pulseGlow),
                        BrandCyan.copy(alpha = 0.12f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = size.minDimension * 0.72f
                ),
                center = center,
                radius = size.minDimension * 0.72f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        BrandGold.copy(alpha = 0.18f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = size.minDimension * 0.42f
                ),
                center = center,
                radius = size.minDimension * 0.42f
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Premium Dark Glass Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.10f))
                        .testTag("spin_back_button")
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "ROYAL LUCKY SPIN",
                            fontFamily = DisplayFontFamily,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            letterSpacing = 1.sp
                        )
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = BrandGold,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        "প্রতিদিন ১টি ফ্রি ডিজিটাল স্পিন • ইনস্ট্যান্ট ওয়ালেট রিওয়ার্ড",
                        fontSize = 11.5.sp,
                        color = Color.White.copy(alpha = 0.72f)
                    )
                }
            }

            Spacer(Modifier.height(6.dp))

            // Status Ribbon
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = if (alreadySpun && wonSegment == null) {
                    BrandRose.copy(alpha = 0.22f)
                } else {
                    BrandGold.copy(alpha = 0.20f)
                },
                modifier = Modifier.border(
                    1.dp,
                    if (alreadySpun && wonSegment == null) BrandRose.copy(alpha = 0.6f) else BrandGold.copy(alpha = 0.6f),
                    RoundedCornerShape(999.dp)
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = when {
                            isSpinning -> Icons.Rounded.Casino
                            alreadySpun && wonSegment == null -> Icons.Rounded.Lock
                            else -> Icons.Rounded.AutoAwesome
                        },
                        contentDescription = null,
                        tint = if (alreadySpun && wonSegment == null) Color(0xFFFDA4AF) else BrandGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = when {
                            !spinConfig.enabled -> "স্পিন ইভেন্ট সাময়িকভাবে বন্ধ"
                            isSpinning -> "ভাগ্য ঘুরছে... শুভকামনা!"
                            alreadySpun && wonSegment == null -> "আজকের ফ্রি স্পিন ব্যবহৃত হয়েছে"
                            wonSegment != null -> "রিওয়ার্ড ক্লেইম সম্পন্ন!"
                            else -> "১টি ফ্রি স্পিন প্রস্তুত!"
                        },
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Premium Digital Spin Wheel Arena
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 360.dp)
                    .padding(horizontal = 16.dp)
                    .aspectRatio(1f),
                contentAlignment = Alignment.Center
            ) {
                // Wheel Canvas
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 18.dp, start = 4.dp, end = 4.dp, bottom = 4.dp)
                ) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val outerRadius = (size.minDimension / 2f) - 4f
                    val rimRadius = outerRadius - 20f
                    val wheelRadius = rimRadius - 10f

                    // Outer Neon Halo
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                BrandCyan.copy(alpha = 0.25f * pulseGlow),
                                BrandGold.copy(alpha = 0.22f * pulseGlow),
                                Color.Transparent
                            ),
                            center = Offset(cx, cy),
                            radius = outerRadius + 16f
                        ),
                        center = Offset(cx, cy),
                        radius = outerRadius + 16f
                    )

                    // Metallic Gold Bezel Outer Ring
                    drawCircle(
                        brush = Brush.sweepGradient(
                            colors = listOf(
                                Color(0xFFFFF0A5),
                                Color(0xFFD97706),
                                Color(0xFFFDE047),
                                Color(0xFF92400E),
                                Color(0xFFFEF08A),
                                Color(0xFFD97706),
                                Color(0xFFFFF0A5)
                            ),
                            center = Offset(cx, cy)
                        ),
                        radius = outerRadius,
                        center = Offset(cx, cy)
                    )

                    // Dark Recessed LED Track
                    drawCircle(
                        color = Color(0xFF0E1325),
                        radius = rimRadius + 8f,
                        center = Offset(cx, cy)
                    )

                    // 24 Animated Chasing LED Bulbs
                    val bulbCount = 24
                    val bulbOrbit = rimRadius - 2f
                    for (i in 0 until bulbCount) {
                        val angleRad = (i * (360f / bulbCount) - 90f) * PI / 180.0
                        val bx = cx + cos(angleRad).toFloat() * bulbOrbit
                        val by = cy + sin(angleRad).toFloat() * bulbOrbit
                        val dist = kotlin.math.abs((i - bulbPhase + bulbCount) % bulbCount)
                        val isLit = dist < 2.2f || (i % 2 == 0 && (bulbPhase.toInt() % 2 == 0))
                        val bulbColor = when {
                            isLit && i % 3 == 0 -> Color(0xFF67E8F9)
                            isLit && i % 3 == 1 -> Color(0xFFFDE047)
                            isLit -> Color(0xFFF472B6)
                            else -> Color(0xFF334155)
                        }
                        if (isLit) {
                            drawCircle(
                                color = bulbColor.copy(alpha = 0.45f),
                                radius = 9.5f,
                                center = Offset(bx, by)
                            )
                        }
                        drawCircle(
                            color = bulbColor,
                            radius = if (isLit) 5.2f else 4f,
                            center = Offset(bx, by)
                        )
                    }

                    // Rotating Wheel Slices
                    rotate(degrees = rotation.value, pivot = Offset(cx, cy)) {
                        val topLeft = Offset(cx - wheelRadius, cy - wheelRadius)
                        val arcSize = Size(wheelRadius * 2f, wheelRadius * 2f)

                        segments.forEachIndexed { idx, seg ->
                            val startAngle = idx * sweepAngle
                            val (darkCol, lightCol) = slicePalettes[seg.colorIndex.toInt().mod(slicePalettes.size)]
                            val midAngleRad = (startAngle + sweepAngle / 2f) * PI / 180.0
                            val edgeX = cx + cos(midAngleRad).toFloat() * wheelRadius
                            val edgeY = cy + sin(midAngleRad).toFloat() * wheelRadius

                            // Glossy Radial Slice Fill
                            drawArc(
                                brush = Brush.linearGradient(
                                    colors = listOf(darkCol, lightCol, darkCol.copy(alpha = 0.92f)),
                                    start = Offset(cx, cy),
                                    end = Offset(edgeX, edgeY)
                                ),
                                startAngle = startAngle,
                                sweepAngle = sweepAngle,
                                useCenter = true,
                                topLeft = topLeft,
                                size = arcSize
                            )

                            // Metallic gold divider line
                            val divRad = startAngle * PI / 180.0
                            drawLine(
                                color = Color(0xFFFDE68A).copy(alpha = 0.85f),
                                start = Offset(cx, cy),
                                end = Offset(
                                    cx + cos(divRad).toFloat() * wheelRadius,
                                    cy + sin(divRad).toFloat() * wheelRadius
                                ),
                                strokeWidth = 3.2f,
                                cap = StrokeCap.Round
                            )

                            // Rim Peg dot
                            drawCircle(
                                color = Color.White,
                                radius = 4.5f,
                                center = Offset(
                                    cx + cos(divRad).toFloat() * (wheelRadius - 7f),
                                    cy + sin(divRad).toFloat() * (wheelRadius - 7f)
                                )
                            )

                            // Crisp high-contrast label with shadow
                            drawContext.canvas.nativeCanvas.save()
                            val labelAngle = startAngle + sweepAngle / 2f
                            drawContext.canvas.nativeCanvas.rotate(labelAngle, cx, cy)
                            val paint = Paint().apply {
                                isAntiAlias = true
                                color = android.graphics.Color.WHITE
                                textSize = if (segments.size > 8) 31f else 36f
                                textAlign = Paint.Align.CENTER
                                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                                setShadowLayer(8f, 0f, 3f, android.graphics.Color.argb(180, 0, 0, 0))
                            }
                            drawContext.canvas.nativeCanvas.drawText(
                                seg.label,
                                cx + wheelRadius * 0.62f,
                                cy + 12f,
                                paint
                            )
                            drawContext.canvas.nativeCanvas.restore()
                        }

                        // Inner glass ring bevel
                        drawCircle(
                            color = Color.White.copy(alpha = 0.22f),
                            radius = wheelRadius - 2f,
                            center = Offset(cx, cy),
                            style = Stroke(width = 3.5f)
                        )
                    }
                }

                // Spring-Loaded Top Flapper Pointer
                Canvas(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .size(width = 44.dp, height = 48.dp)
                        .offset(y = (-2).dp)
                ) {
                    rotate(degrees = flapperKick.value, pivot = Offset(size.width / 2f, 10f)) {
                        val path = Path().apply {
                            moveTo(size.width / 2f, size.height - 4f)
                            lineTo(6f, 12f)
                            lineTo(size.width - 6f, 12f)
                            close()
                        }
                        drawPath(
                            path = path,
                            brush = Brush.verticalGradient(
                                colors = listOf(Color(0xFFFFF0A5), BrandGold, Color(0xFFD97706))
                            )
                        )
                        drawPath(
                            path = path,
                            color = Color(0xFF451A03),
                            style = Stroke(width = 3f)
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 7f,
                            center = Offset(size.width / 2f, 14f)
                        )
                    }
                }

                // Central Glowing SPIN Jewel Button
                Box(
                    modifier = Modifier
                        .padding(top = 14.dp)
                        .size(84.dp)
                        .shadow(18.dp, CircleShape, ambientColor = BrandGold, spotColor = BrandCyan)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = if (canSpin) {
                                    listOf(Color(0xFFFFFBEB), BrandGold, Color(0xFFB45309))
                                } else {
                                    listOf(Color(0xFF64748B), Color(0xFF334155), Color(0xFF0F172A))
                                }
                            )
                        )
                        .border(3.5.dp, Color.White.copy(alpha = 0.85f), CircleShape)
                        .clickable(enabled = canSpin) { startSpin() }
                        .testTag("spin_center_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (isSpinning) "..." else "SPIN",
                            fontFamily = DisplayFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 19.sp,
                            color = if (canSpin) Color(0xFF1F1300) else Color.White.copy(alpha = 0.8f),
                            letterSpacing = 1.sp
                        )
                        if (canSpin) {
                            Text(
                                "FREE",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF78350F)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Celebratory Win Card
            AnimatedVisibility(
                visible = wonSegment != null,
                enter = fadeIn() + scaleIn(initialScale = 0.85f)
            ) {
                wonSegment?.let { seg ->
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.Transparent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 420.dp)
                            .padding(horizontal = 20.dp)
                            .background(
                                Brush.linearGradient(
                                    colors = if (seg.amount > 0L) {
                                        listOf(Color(0xFF065F46), Color(0xFF0F766E), Color(0xFF1E3A8A))
                                    } else {
                                        listOf(Color(0xFF312E81), Color(0xFF1E1B4B))
                                    }
                                ),
                                shape = RoundedCornerShape(20.dp)
                            )
                            .border(
                                1.5.dp,
                                if (seg.amount > 0L) BrandGold.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.25f),
                                RoundedCornerShape(20.dp)
                            )
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(BrandGold.copy(alpha = 0.25f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (seg.amount > 0L) Icons.Rounded.EmojiEvents else Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = if (seg.amount > 0L) BrandGold else BrandCyan,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (seg.amount > 0L) "অভিনন্দন! জিতেছেন ${seg.label}" else "পরের বার আরো ভালো!",
                                    fontFamily = DisplayFontFamily,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                                Text(
                                    text = if (seg.amount > 0L) {
                                        "৳${seg.amount} আপনার Deposit Wallet-এ অটো যোগ হয়েছে।"
                                    } else {
                                        "আগামীকাল আবার ফ্রি স্পিন করতে পারবেন।"
                                    },
                                    fontSize = 12.sp,
                                    color = Color.White.copy(alpha = 0.82f)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Primary Action CTA
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
                    .padding(horizontal = 20.dp)
            ) {
                Button(
                    onClick = { startSpin() },
                    enabled = canSpin,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrandGold,
                        contentColor = Color(0xFF1F1300),
                        disabledContainerColor = Color.White.copy(alpha = 0.14f),
                        disabledContentColor = Color.White.copy(alpha = 0.55f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("spin_now_button")
                ) {
                    Icon(
                        imageVector = if (alreadySpun) Icons.Rounded.Lock else Icons.Rounded.Casino,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = when {
                            !spinConfig.enabled -> "স্পিন বর্তমানে বন্ধ আছে"
                            isSpinning -> "ঘুরছে..."
                            alreadySpun -> "আগামীকাল আবার ফ্রি স্পিন"
                            else -> "এখনই স্পিন করুন (FREE)"
                        },
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.5.sp
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            // Live Prize Pool Preview Grid
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color.White.copy(alpha = 0.06f),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
                    .padding(horizontal = 20.dp)
                    .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(18.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "আজকের স্পিন প্রাইজসমূহ",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        segments.take(4).forEach { seg ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color.White.copy(alpha = 0.10f),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    seg.label,
                                    color = BrandGold,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            }
                        }
                    }
                    if (segments.size > 4) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            segments.drop(4).take(4).forEach { seg ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color.White.copy(alpha = 0.10f),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        seg.label,
                                        color = BrandCyan,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.sp,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
        }

        // Celebratory Confetti Overlay
        if (confettiProgress.value > 0f && confettiProgress.value < 1f) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val t = confettiProgress.value
                confettiParticles.forEach { p ->
                    val y = (p.startY + t * p.speed * 1.15f) * size.height
                    val x = (p.xFraction + sin(t * 9f + p.phase) * 0.04f + p.drift * t) * size.width
                    val alpha = (1f - t).coerceIn(0f, 1f)
                    if (y in 0f..size.height) {
                        drawCircle(
                            color = p.color.copy(alpha = alpha),
                            radius = p.radius,
                            center = Offset(x, y)
                        )
                    }
                }
            }
        }
    }
}
