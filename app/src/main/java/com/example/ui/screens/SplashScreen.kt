package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.DisplayFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Splash Screen matching Video 1 (0:00–0:02):
 * Deep navy canvas -> rounded square app icon pops centered with spring overshoot ->
 * smoothly slides left while revealing the "BANGLA MASTER" wordmark + tagline ->
 * clean fade out into Auth/Home.
 */
@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val iconScale = remember { Animatable(0.25f) }
    val iconAlpha = remember { Animatable(0f) }
    val splitProgress = remember { Animatable(0f) } // 0 = centered icon, 1 = icon left + wordmark revealed
    val exitAlpha = remember { Animatable(1f) }
    val barProgress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        // Phase 1: Icon pops into the center
        launch { iconAlpha.animateTo(1f, tween(280, easing = FastOutSlowInEasing)) }
        launch {
            iconScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.56f,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
        launch { barProgress.animateTo(1f, tween(1750, easing = FastOutSlowInEasing)) }

        delay(560)
        // Phase 2: Icon glides left while revealing BANGLA MASTER wordmark
        splitProgress.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = 0.78f,
                stiffness = Spring.StiffnessLow
            )
        )

        delay(680)
        // Phase 3: Crisp fade-out handoff into Auth / Home
        exitAlpha.animateTo(0f, tween(260, easing = FastOutSlowInEasing))
        onFinished()
    }

    val cyanAccent = Color(0xFF00E5FF)
    val deepNavy = Color(0xFF08102A)
    val midnight = Color(0xFF040814)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .alpha(exitAlpha.value)
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF10204A), deepNavy, midnight),
                    radius = 1200f
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Subtle ambient cyan/blue center aura
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width * 0.5f, size.height * 0.48f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        cyanAccent.copy(alpha = 0.16f * iconAlpha.value),
                        Color(0xFF2563EB).copy(alpha = 0.08f * iconAlpha.value),
                        Color.Transparent
                    ),
                    center = center,
                    radius = minOf(size.width, size.height) * 0.6f
                ),
                radius = minOf(size.width, size.height) * 0.6f,
                center = center
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
        ) {
            // Centered icon -> slides smoothly left while revealing wordmark
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        // Start visually centered when splitProgress == 0
                        translationX = (1f - splitProgress.value) * (size.width * 0.24f)
                    }
            ) {
                Box(
                    modifier = Modifier
                        .size(82.dp)
                        .scale(iconScale.value)
                        .alpha(iconAlpha.value)
                        .shadow(
                            elevation = 22.dp,
                            shape = RoundedCornerShape(22.dp),
                            ambientColor = cyanAccent,
                            spotColor = cyanAccent
                        )
                        .clip(RoundedCornerShape(22.dp))
                        .border(
                            width = 2.dp,
                            brush = Brush.linearGradient(
                                listOf(cyanAccent, Color(0xFF38BDF8), Color(0xFF0EA5E9))
                            ),
                            shape = RoundedCornerShape(22.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.bm_official_logo),
                        contentDescription = "Bangla Master Logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(Modifier.width((14f * splitProgress.value).dp))

                Box(
                    modifier = Modifier
                        .clipToBounds()
                        .alpha(splitProgress.value.coerceIn(0f, 1f))
                ) {
                    Column(
                        modifier = Modifier.offset {
                            IntOffset(x = ((-48) * (1f - splitProgress.value)).roundToInt(), y = 0)
                        }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "BANGLA",
                                fontFamily = DisplayFontFamily,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.6.sp,
                                color = Color.White,
                                maxLines = 1
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "MASTER",
                                fontFamily = DisplayFontFamily,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Light,
                                letterSpacing = 1.4.sp,
                                color = cyanAccent,
                                maxLines = 1
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "বাংলাদেশের প্রিমিয়াম ইস্পোর্টস এরিনা",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFFCBD5E1),
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(Modifier.height(42.dp))

            // Minimal glowing loading line
            Box(
                modifier = Modifier
                    .width(152.dp)
                    .height(3.5.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color.White.copy(alpha = 0.12f))
                    .alpha(splitProgress.value.coerceAtLeast(0.35f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(barProgress.value)
                        .height(3.5.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF2563EB), cyanAccent, Color(0xFF10B981))
                            )
                        )
                )
            }
        }
    }
}
