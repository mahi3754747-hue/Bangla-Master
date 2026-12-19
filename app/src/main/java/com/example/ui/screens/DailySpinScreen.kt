package com.example.ui.screens

import android.graphics.Paint
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DefaultPresets
import com.example.data.SpinConfig
import com.example.data.SpinSegment
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandGold
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.DisplayFontFamily
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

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
    val segments = spinConfig.segments.ifEmpty { SpinConfig.defaultSegments() }
    val palette = remember { DefaultPresets.spinWheelColors() }

    val rotation = remember { Animatable(0f) }
    var isSpinning by remember { mutableStateOf(false) }
    var wonSegment by remember { mutableStateOf<SpinSegment?>(null) }

    val alreadySpun = lastSpinDate == todayKey
    val canSpin = spinConfig.enabled && !alreadySpun && !isSpinning && !isBusy

    fun pickWeightedIndex(): Int {
        val total = segments.sumOf { it.weight.coerceAtLeast(1L) }
        var r = Random.nextLong(total)
        segments.forEachIndexed { idx, seg ->
            r -= seg.weight.coerceAtLeast(1L)
            if (r < 0L) return idx
        }
        return 0
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        SimpleSubHeader(title = "Daily Free Spin Wheel", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (!spinConfig.enabled) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = BrandGold, modifier = Modifier.size(40.dp))
                        Spacer(Modifier.height(10.dp))
                        Text("ডেইলি স্পিন বর্তমানে বন্ধ আছে", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "অ্যাডমিন প্যানেল থেকে স্পিন চালু হলে আপনি প্রতিদিন ফ্রি বোনাস জিততে পারবেন।",
                            textAlign = TextAlign.Center,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Wheel + Top Pointer
            Box(
                modifier = Modifier.size(310.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(
                    modifier = Modifier
                        .size(292.dp)
                        .padding(top = 12.dp)
                ) {
                    val sweep = 360f / segments.size
                    val radius = size.minDimension / 2f
                    val center = Offset(size.width / 2f, size.height / 2f)

                    // Outer golden rim
                    drawCircle(color = BrandGold, radius = radius + 6.dp.toPx(), center = center)

                    rotate(degrees = rotation.value, pivot = center) {
                        segments.forEachIndexed { idx, seg ->
                            val startAngle = idx * sweep - 90f
                            val sliceColor = palette[(seg.colorIndex.toInt().coerceAtLeast(0)) % palette.size]
                            drawArc(
                                color = sliceColor,
                                startAngle = startAngle,
                                sweepAngle = sweep,
                                useCenter = true
                            )
                            drawArc(
                                color = Color.White.copy(alpha = 0.7f),
                                startAngle = startAngle,
                                sweepAngle = sweep,
                                useCenter = true,
                                style = Stroke(width = 2.dp.toPx())
                            )

                            val midAngle = Math.toRadians((startAngle + sweep / 2f).toDouble())
                            val tx = center.x + (cos(midAngle) * radius * 0.62f).toFloat()
                            val ty = center.y + (sin(midAngle) * radius * 0.62f).toFloat()
                            drawContext.canvas.nativeCanvas.apply {
                                val paint = Paint().apply {
                                    color = android.graphics.Color.WHITE
                                    textSize = 38f
                                    textAlign = Paint.Align.CENTER
                                    isFakeBoldText = true
                                    isAntiAlias = true
                                }
                                drawText(seg.label, tx, ty + 14f, paint)
                            }
                        }
                    }

                    // Center hub
                    drawCircle(color = Color.White, radius = 28.dp.toPx(), center = center)
                    drawCircle(color = BrandBlue, radius = 22.dp.toPx(), center = center)
                }

                // Top Indicator Triangle
                Canvas(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .size(34.dp)
                ) {
                    val path = Path().apply {
                        moveTo(size.width / 2f, size.height)
                        lineTo(0f, 0f)
                        lineTo(size.width, 0f)
                        close()
                    }
                    drawPath(path, Color(0xFFEF4444))
                    drawPath(path, Color.White, style = Stroke(width = 2.dp.toPx()))
                }
            }

            Spacer(Modifier.height(22.dp))

            Button(
                onClick = {
                    if (!canSpin) return@Button
                    isSpinning = true
                    wonSegment = null
                    val targetIdx = pickWeightedIndex()
                    val sweep = 360f / segments.size
                    val sliceCenter = targetIdx * sweep + sweep / 2f
                    val targetRotation = rotation.value + (360f * 6) + (360f - (rotation.value % 360f)) - sliceCenter
                    scope.launch {
                        rotation.animateTo(
                            targetValue = targetRotation,
                            animationSpec = tween(durationMillis = 4200, easing = FastOutSlowInEasing)
                        )
                        isSpinning = false
                        val picked = segments[targetIdx]
                        wonSegment = picked
                        onClaimPrize(picked)
                    }
                },
                enabled = canSpin,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrandBlue,
                    disabledContainerColor = MaterialTheme.colorScheme.outline
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("spin_now_button")
            ) {
                Icon(
                    imageVector = if (alreadySpun) Icons.Rounded.CheckCircle else Icons.Rounded.Casino,
                    contentDescription = null
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = when {
                        isSpinning -> "ঘুরছে..."
                        alreadySpun -> "আজকের স্পিন সম্পন্ন হয়েছে"
                        !spinConfig.enabled -> "স্পিন বন্ধ আছে"
                        else -> "SPIN NOW (ফ্রি স্পিন)"
                    },
                    fontFamily = DisplayFontFamily,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(Modifier.height(16.dp))

            wonSegment?.let { seg ->
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (seg.amount > 0) BrandTeal.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.5.dp,
                            if (seg.amount > 0) BrandTeal else MaterialTheme.colorScheme.outline,
                            RoundedCornerShape(18.dp)
                        )
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (seg.amount > 0) "অভিনন্দন! আপনি জিতেছেন" else "আবার চেষ্টা করুন আগামীকাল!",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (seg.amount > 0) BrandTeal else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = seg.label,
                            fontFamily = DisplayFontFamily,
                            fontSize = 34.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (seg.amount > 0) BrandTeal else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Prize legend chips
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Wheel Prizes (Admin Controlled)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        segments.take(4).forEach { seg ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = seg.label,
                                    fontFamily = DisplayFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
