package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandGold
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.BrandViolet
import com.example.ui.theme.DisplayFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

/**
 * Premium animated Splash Screen showcasing the user's official 4th attached BM BANGLA MASTER logo.
 */
@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val logoScale = remember { Animatable(0.35f) }
    val logoAlpha = remember { Animatable(0f) }
    val textOffsetAlpha = remember { Animatable(0f) }
    val progress = remember { Animatable(0f) }
    val ringExpand = remember { Animatable(0.5f) }

    val infinite = rememberInfiniteTransition(label = "splash_glow")
    val sweepX by infinite.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sweep"
    )
    val rotateAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit"
    )

    LaunchedEffect(Unit) {
        launch {
            logoAlpha.animateTo(1f, tween(550))
        }
        launch {
            logoScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        launch {
            ringExpand.animateTo(1.25f, tween(1300, easing = FastOutSlowInEasing))
        }
        launch {
            delay(320)
            textOffsetAlpha.animateTo(1f, tween(600))
        }
        launch {
            progress.animateTo(1f, tween(2100, easing = FastOutSlowInEasing))
        }
        delay(2350)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF172C57),
                        Color(0xFF0C152B),
                        Color(0xFF050812)
                    ),
                    radius = 1200f
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Orbiting golden/emerald/red ambient particles & shockwave rings
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f - 40f
            val baseR = minOf(size.width, size.height) * 0.28f

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        BrandGold.copy(alpha = 0.22f),
                        BrandTeal.copy(alpha = 0.12f),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = baseR * 1.9f
                ),
                radius = baseR * 1.9f,
                center = Offset(cx, cy)
            )

            drawCircle(
                color = BrandGold.copy(alpha = 0.35f * (1.3f - ringExpand.value).coerceIn(0f, 1f)),
                radius = baseR * ringExpand.value * 1.25f,
                center = Offset(cx, cy),
                style = Stroke(width = 4f)
            )
            drawCircle(
                color = Color(0xFF00E676).copy(alpha = 0.25f),
                radius = baseR * 1.12f,
                center = Offset(cx, cy),
                style = Stroke(width = 2.5f)
            )

            // Subtle orbiting sparks
            for (i in 0 until 12) {
                val rad = Math.toRadians((rotateAngle + i * 30.0))
                val r = baseR * (1.18f + (i % 3) * 0.16f)
                val px = cx + (cos(rad) * r).toFloat()
                val py = cy + (sin(rad) * r).toFloat()
                val color = when (i % 3) {
                    0 -> BrandGold
                    1 -> Color(0xFF00E676)
                    else -> Color(0xFFFF4B6E)
                }
                drawCircle(
                    color = color.copy(alpha = 0.7f),
                    radius = if (i % 2 == 0) 6f else 4f,
                    center = Offset(px, py)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Official 4th attached BM BANGLA MASTER logo with shimmer glint overlay
            Box(
                modifier = Modifier
                    .size(210.dp)
                    .scale(logoScale.value)
                    .alpha(logoAlpha.value)
                    .clip(CircleShape)
                    .border(
                        width = 3.dp,
                        brush = Brush.linearGradient(
                            listOf(BrandGold, Color(0xFF00E676), Color(0xFFEF4444), BrandGold)
                        ),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.bm_official_logo),
                    contentDescription = "Bangla Master Official Logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val x = size.width * sweepX
                    drawLine(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.48f),
                                Color.Transparent
                            ),
                            start = Offset(x - 60f, 0f),
                            end = Offset(x + 60f, size.height)
                        ),
                        start = Offset(x - 40f, 0f),
                        end = Offset(x + 40f, size.height),
                        strokeWidth = 52f
                    )
                }
            }

            Spacer(Modifier.height(26.dp))

            Column(
                modifier = Modifier.alpha(textOffsetAlpha.value),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "BANGLA MASTER",
                    fontFamily = DisplayFontFamily,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 2.5.sp,
                    color = Color.White
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "বাংলাদেশের প্রিমিয়াম ইস্পোর্টস এরিনা",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFFFFD54F)
                )
                Spacer(Modifier.height(28.dp))

                // Sleek animated loading bar
                Box(
                    modifier = Modifier
                        .width(190.dp)
                        .height(5.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.White.copy(alpha = 0.14f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress.value)
                            .height(5.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(BrandBlue, BrandTeal, BrandGold, BrandViolet)
                                )
                            )
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "LOADING ARENA...",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 2.sp,
                    color = Color.White.copy(alpha = 0.6f)
                )
            }
        }
    }
}
