package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val BanglaMasterColorScheme = darkColorScheme(
    primary = DeepIndigo,
    onPrimary = Color.White,
    primaryContainer = DarkElevated,
    onPrimaryContainer = TextPrimary,
    secondary = SunsetOrange,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF3A2210),
    onSecondaryContainer = AmberGold,
    tertiary = EmeraldAction,
    onTertiary = Color.White,
    background = DarkShell,
    onBackground = TextPrimary,
    surface = DarkCard,
    onSurface = TextPrimary,
    surfaceVariant = DarkElevated,
    onSurfaceVariant = TextSecondary,
    outline = DarkBorder,
    error = StatusLive,
    onError = Color.White
)

private val BanglaMasterShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun BanglaMasterTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = BanglaMasterColorScheme,
        typography = Typography,
        shapes = BanglaMasterShapes,
        content = content
    )
}
