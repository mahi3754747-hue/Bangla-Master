package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.SkyPalette
import com.example.data.SkySettings
import com.example.ui.theme.DisplayFontFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class SkyColors(
    val top: Color,
    val mid: Color,
    val horizon: Color,
    val orbCore: Color,
    val orbHalo: Color,
    val duneNear: Color,
    val duneFar: Color,
    val accent: Color
)

private fun resolveSkyColors(palette: SkyPalette, isDark: Boolean): SkyColors = when (palette) {
    SkyPalette.CORAL -> if (isDark) SkyColors(
        top = Color(0xFF0E0B1F),
        mid = Color(0xFF2E1630),
        horizon = Color(0xFF6B2D3D),
        orbCore = Color(0xFFFFD8C4),
        orbHalo = Color(0xFFFF7A6B),
        duneNear = Color(0xFF140D1B),
        duneFar = Color(0xFF3E1F32),
        accent = Color(0xFFFF7A6B)
    ) else SkyColors(
        top = Color(0xFF5D9CE6),
        mid = Color(0xFFE79FA3),
        horizon = Color(0xFFFFCF9F),
        orbCore = Color(0xFFFFF4DC),
        orbHalo = Color(0xFFFF8F6B),
        duneNear = Color(0xFF7D3B46),
        duneFar = Color(0xFFC97875),
        accent = Color(0xFFE96A5C)
    )

    SkyPalette.AMBER -> if (isDark) SkyColors(
        top = Color(0xFF0B1120),
        mid = Color(0xFF241D2E),
        horizon = Color(0xFF5E3C23),
        orbCore = Color(0xFFFFF1C7),
        orbHalo = Color(0xFFF5A623),
        duneNear = Color(0xFF120F16),
        duneFar = Color(0xFF3C2819),
        accent = Color(0xFFF5A623)
    ) else SkyColors(
        top = Color(0xFF4F8ED6),
        mid = Color(0xFFA8C6DE),
        horizon = Color(0xFFFFDEA6),
        orbCore = Color(0xFFFFFAE0),
        orbHalo = Color(0xFFFFC14D),
        duneNear = Color(0xFF8C5A2B),
        duneFar = Color(0xFFD6A05F),
        accent = Color(0xFFD9820B)
    )

    SkyPalette.TEAL -> if (isDark) SkyColors(
        top = Color(0xFF06131E),
        mid = Color(0xFF0E2A3A),
        horizon = Color(0xFF1C5364),
        orbCore = Color(0xFFE2F9FF),
        orbHalo = Color(0xFF26D0CE),
        duneNear = Color(0xFF08141D),
        duneFar = Color(0xFF153B4A),
        accent = Color(0xFF00D4C8)
    ) else SkyColors(
        top = Color(0xFF3587C9),
        mid = Color(0xFF7ECAD3),
        horizon = Color(0xFFDDF5EC),
        orbCore = Color(0xFFFFFFEC),
        orbHalo = Color(0xFF4CE0D2),
        duneNear = Color(0xFF195F6C),
        duneFar = Color(0xFF58A7AE),
        accent = Color(0xFF0D9488)
    )

    SkyPalette.PURPLE -> if (isDark) SkyColors(
        top = Color(0xFF0B0A1F),
        mid = Color(0xFF201846),
        horizon = Color(0xFF4B2B77),
        orbCore = Color(0xFFF1E8FF),
        orbHalo = Color(0xFFA78BFA),
        duneNear = Color(0xFF0E0B21),
        duneFar = Color(0xFF301F57),
        accent = Color(0xFF9F7AEA)
    ) else SkyColors(
        top = Color(0xFF5B73D9),
        mid = Color(0xFFAC9CE8),
        horizon = Color(0xFFF5D8F6),
        orbCore = Color(0xFFFFF8FF),
        orbHalo = Color(0xFFC084FC),
        duneNear = Color(0xFF4D367B),
        duneFar = Color(0xFF9477C2),
        accent = Color(0xFF7C3AED)
    )
}

private data class StarSeed(val xFrac: Float, val yFrac: Float, val radius: Float, val phase: Float)

private fun blendColor(a: Color, b: Color, t: Float): Color {
    val c = t.coerceIn(0f, 1f)
    return Color(
        red = a.red + (b.red - a.red) * c,
        green = a.green + (b.green - a.green) * c,
        blue = a.blue + (b.blue - a.blue) * c,
        alpha = a.alpha + (b.alpha - a.alpha) * c
    )
}

/**
 * Live editable Liquid Glass Day/Night desert sky background inspired by Video 4:
 * - Radiant Sun (Day) or Crescent Moon + twinkling stars (Night)
 * - Smooth arc angle slider (0°–90°)
 * - Configurable multi-layer parallax desert dunes (3–5)
 * - 4 color mood presets (Coral, Amber, Teal, Purple)
 */
@Composable
fun LiquidGlassSkyBackground(
    sky: SkySettings,
    modifier: Modifier = Modifier
) {
    val target = remember(sky.palette, sky.isDark) { resolveSkyColors(sky.palette, sky.isDark) }
    val top by animateColorAsState(target.top, tween(520), label = "sky_top")
    val mid by animateColorAsState(target.mid, tween(520), label = "sky_mid")
    val horizon by animateColorAsState(target.horizon, tween(520), label = "sky_horizon")
    val orbCore by animateColorAsState(target.orbCore, tween(480), label = "sky_orb")
    val orbHalo by animateColorAsState(target.orbHalo, tween(480), label = "sky_halo")
    val duneNear by animateColorAsState(target.duneNear, tween(520), label = "sky_dune_near")
    val duneFar by animateColorAsState(target.duneFar, tween(520), label = "sky_dune_far")

    val smoothAngle by animateFloatAsState(
        targetValue = sky.sunAngle.coerceIn(0f, 90f),
        animationSpec = spring(stiffness = 140f, dampingRatio = 0.85f),
        label = "sky_angle"
    )
    val nightFactor by animateFloatAsState(
        targetValue = if (sky.isDark) 1f else 0f,
        animationSpec = tween(550),
        label = "sky_night_factor"
    )

    val drift by rememberInfiniteTransition(label = "sky_motion").animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
        label = "sky_drift"
    )

    val stars = remember {
        List(38) { idx ->
            val sx = ((idx * 73 + 19) % 97) / 97f
            val sy = ((idx * 41 + 11) % 58) / 100f
            val sr = if (idx % 5 == 0) 2.6f else if (idx % 3 == 0) 1.8f else 1.2f
            val ph = (idx * 0.71f)
            StarSeed(sx, sy, sr, ph)
        }
    }

    val duneCount = sky.duneCount.coerceIn(3, 5)

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Sky gradient backdrop
        drawRect(
            brush = Brush.verticalGradient(
                colorStops = arrayOf(
                    0f to top,
                    0.48f to mid,
                    0.82f to horizon,
                    1f to duneFar
                )
            )
        )

        // Twinkling stars (visible at night)
        if (nightFactor > 0.02f) {
            stars.forEach { star ->
                val twinkle = (0.45f + 0.55f * ((sin(drift * 2f + star.phase) + 1f) * 0.5f))
                drawCircle(
                    color = Color.White.copy(alpha = twinkle * nightFactor * 0.9f),
                    radius = star.radius * density * 0.7f,
                    center = Offset(w * star.xFrac, h * (0.04f + star.yFrac * 0.65f))
                )
            }
        }

        // Sun / Moon orb arc driven by 0°..90° angle
        val normalized = smoothAngle / 90f
        val orbX = w * (0.16f + normalized * 0.68f)
        val arcHeight = sin(normalized * PI.toFloat())
        val orbY = h * (0.36f - arcHeight * 0.22f)
        val orbRadius = minOf(w, h) * 0.072f

        // Outer soft halo
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    orbHalo.copy(alpha = if (sky.isDark) 0.42f else 0.55f),
                    orbHalo.copy(alpha = 0.14f),
                    Color.Transparent
                ),
                center = Offset(orbX, orbY),
                radius = orbRadius * 4.4f
            ),
            radius = orbRadius * 4.4f,
            center = Offset(orbX, orbY)
        )
        // Secondary crisp ring glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(orbCore.copy(alpha = 0.95f), orbHalo.copy(alpha = 0.35f), Color.Transparent),
                center = Offset(orbX, orbY),
                radius = orbRadius * 1.9f
            ),
            radius = orbRadius * 1.9f,
            center = Offset(orbX, orbY)
        )
        // Main orb
        drawCircle(
            color = orbCore,
            radius = orbRadius,
            center = Offset(orbX, orbY)
        )
        // Crescent shadow overlay in night mode
        if (nightFactor > 0.05f) {
            val maskColor = blendColor(mid, top, 0.55f)
            drawCircle(
                color = maskColor.copy(alpha = nightFactor * 0.95f),
                radius = orbRadius * 0.86f,
                center = Offset(orbX + orbRadius * 0.36f, orbY - orbRadius * 0.18f)
            )
        }

        // Layered desert dunes with gentle breathing parallax
        for (i in 0 until duneCount) {
            val layerT = if (duneCount == 1) 1f else i.toFloat() / (duneCount - 1).toFloat()
            val baseY = h * (0.58f + layerT * 0.25f)
            val amp = h * (0.045f - layerT * 0.012f).coerceAtLeast(0.018f)
            val freq = 1.6f + (i % 3) * 0.45f
            val phase = i * 1.35f + drift * (0.18f + layerT * 0.12f)
            val fill = blendColor(duneFar, duneNear, layerT)

            val path = Path().apply {
                moveTo(0f, h)
                lineTo(0f, baseY)
                val steps = 28
                for (s in 0..steps) {
                    val xf = s.toFloat() / steps.toFloat()
                    val x = xf * w
                    val ridge = sin(xf * PI.toFloat() * freq + phase) * amp +
                        cos(xf * PI.toFloat() * (freq * 0.5f) - phase * 0.6f) * amp * 0.42f
                    lineTo(x, baseY + ridge)
                }
                lineTo(w, h)
                close()
            }

            drawPath(
                path = path,
                color = fill.copy(alpha = 0.88f + layerT * 0.12f)
            )
        }
    }
}

/**
 * Frosted Liquid Glass editor dialog letting users customize the live sky:
 * Day/Night Time toggle, Dunes count (3..5), Sun/Moon angle (0°..90°), and 4 Color moods.
 */
@Composable
fun LiquidGlassSkyEditorDialog(
    sky: SkySettings,
    onUpdateDark: (Boolean) -> Unit,
    onUpdateDuneCount: (Int) -> Unit,
    onUpdateSunAngle: (Float) -> Unit,
    onUpdatePalette: (SkyPalette) -> Unit,
    onDismiss: () -> Unit
) {
    val accent = remember(sky.palette, sky.isDark) { resolveSkyColors(sky.palette, sky.isDark).accent }
    val glassBg = if (sky.isDark) Color(0xFF0C1628).copy(alpha = 0.86f) else Color.White.copy(alpha = 0.86f)
    val glassBorder = if (sky.isDark) Color.White.copy(alpha = 0.18f) else accent.copy(alpha = 0.35f)
    val textColor = if (sky.isDark) Color.White else Color(0xFF0F172A)
    val mutedColor = if (sky.isDark) Color(0xFFCBD5E1) else Color(0xFF475569)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = glassBg,
            shadowElevation = 18.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .border(1.2.dp, glassBorder, RoundedCornerShape(28.dp))
                .testTag("sky_editor_dialog")
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "স্কাই ও থিম স্টুডিও",
                            fontFamily = DisplayFontFamily,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = textColor
                        )
                        Text(
                            text = "দিন/রাত, টিলা, সূর্য/চাঁদের কোণ ও রঙ এডিট করুন",
                            fontSize = 11.5.sp,
                            color = mutedColor
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(48.dp).testTag("sky_editor_close_btn")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = textColor)
                    }
                }

                // Live Preview Window
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(112.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .border(1.dp, glassBorder, RoundedCornerShape(18.dp))
                ) {
                    LiquidGlassSkyBackground(sky = sky)
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color.Black.copy(alpha = 0.35f),
                        modifier = Modifier.align(Alignment.BottomStart).padding(10.dp)
                    ) {
                        Text(
                            text = "${if (sky.isDark) "রাত (Night)" else "দিন (Day)"} • ${sky.sunAngle.toInt()}° • ${sky.duneCount} Dunes",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                // TIME + DUNES Split Controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Time (Day/Night)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (sky.isDark) Color.White.copy(alpha = 0.06f) else Color.Black.copy(alpha = 0.04f))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("সময় (TIME)", fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, color = mutedColor)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            val daySelected = !sky.isDark
                            Surface(
                                onClick = { onUpdateDark(false) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (daySelected) accent else Color.Transparent,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .border(1.dp, if (daySelected) accent else glassBorder, RoundedCornerShape(12.dp))
                                    .testTag("sky_mode_day_btn")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Rounded.LightMode,
                                        contentDescription = "Day Mode",
                                        tint = if (daySelected) Color.White else textColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            val nightSelected = sky.isDark
                            Surface(
                                onClick = { onUpdateDark(true) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (nightSelected) accent else Color.Transparent,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .border(1.dp, if (nightSelected) accent else glassBorder, RoundedCornerShape(12.dp))
                                    .testTag("sky_mode_night_btn")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Rounded.DarkMode,
                                        contentDescription = "Night Mode",
                                        tint = if (nightSelected) Color.White else textColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Dunes Stepper (3..5)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (sky.isDark) Color.White.copy(alpha = 0.06f) else Color.Black.copy(alpha = 0.04f))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("টিলা (DUNES)", fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, color = mutedColor)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            IconButton(
                                onClick = { onUpdateDuneCount((sky.duneCount - 1).coerceIn(3, 5)) },
                                enabled = sky.duneCount > 3,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(accent.copy(alpha = 0.14f))
                                    .testTag("sky_dune_minus_btn")
                            ) {
                                Icon(Icons.Rounded.Remove, contentDescription = "Fewer dunes", tint = accent)
                            }
                            Text(
                                text = "${sky.duneCount}",
                                fontFamily = DisplayFontFamily,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = textColor
                            )
                            IconButton(
                                onClick = { onUpdateDuneCount((sky.duneCount + 1).coerceIn(3, 5)) },
                                enabled = sky.duneCount < 5,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(accent.copy(alpha = 0.14f))
                                    .testTag("sky_dune_plus_btn")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "More dunes", tint = accent)
                            }
                        }
                    }
                }

                // Sun / Moon Angle Slider (0°..90°)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (sky.isDark) Color.White.copy(alpha = 0.06f) else Color.Black.copy(alpha = 0.04f))
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (sky.isDark) "চাঁদের অবস্থান (MOON ANGLE)" else "সূর্যের অবস্থান (SUN ANGLE)",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            color = mutedColor
                        )
                        Text(
                            text = "${sky.sunAngle.toInt()}°",
                            fontFamily = DisplayFontFamily,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = accent
                        )
                    }
                    Slider(
                        value = sky.sunAngle.coerceIn(0f, 90f),
                        onValueChange = onUpdateSunAngle,
                        valueRange = 0f..90f,
                        colors = SliderDefaults.colors(
                            thumbColor = accent,
                            activeTrackColor = accent,
                            inactiveTrackColor = accent.copy(alpha = 0.2f)
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("sky_angle_slider")
                    )
                }

                // 4 Palette Swatch Split Picker
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "আকাশের রঙ (PALETTE)",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        color = mutedColor
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SkyPalette.entries.forEach { pal ->
                            val swatch = remember(pal, sky.isDark) { resolveSkyColors(pal, sky.isDark) }
                            val selected = sky.palette == pal
                            Surface(
                                onClick = { onUpdatePalette(pal) },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) swatch.accent.copy(alpha = 0.16f) else Color.Transparent,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(62.dp)
                                    .border(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) swatch.accent else glassBorder,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .testTag("sky_palette_${pal.id.lowercase()}")
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize().padding(6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(
                                                Brush.linearGradient(listOf(swatch.mid, swatch.horizon, swatch.duneFar))
                                            )
                                            .border(1.dp, Color.White.copy(alpha = 0.65f), CircleShape)
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = pal.label,
                                        fontSize = 10.5.sp,
                                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                                        color = if (selected) swatch.accent else textColor,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("sky_editor_done_btn")
                ) {
                    Text("সেভ ও সম্পন্ন", fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
        }
    }
}
