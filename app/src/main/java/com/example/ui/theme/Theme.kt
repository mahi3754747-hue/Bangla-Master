package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.data.AppLanguage
import com.example.data.SkySettings

val LocalBmIsDark = compositionLocalOf { false }
val LocalBmLanguage = compositionLocalOf { AppLanguage.ENGLISH }
val LocalBmSkySettings = compositionLocalOf { SkySettings() }

private val BanglaMasterLightColors = lightColorScheme(
    primary = BrandBlue,
    onPrimary = Color.White,
    primaryContainer = BrandBlueSoft,
    onPrimaryContainer = Color(0xFF0A3977),
    secondary = BrandViolet,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEDE7FF),
    onSecondaryContainer = Color(0xFF311B92),
    tertiary = BrandGold,
    onTertiary = Color(0xFF1A1200),
    tertiaryContainer = Color(0xFFFFF3CD),
    onTertiaryContainer = Color(0xFF5D4000),
    background = LightBg,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceAlt,
    onSurfaceVariant = LightTextMuted,
    outline = LightBorder,
    outlineVariant = Color(0xFFEAF0F7),
    error = BrandRose,
    onError = Color.White
)

private val BanglaMasterDarkColors = darkColorScheme(
    primary = Color(0xFF4DA3FF),
    onPrimary = Color(0xFF001B3D),
    primaryContainer = Color(0xFF16335A),
    onPrimaryContainer = Color(0xFFD5E7FF),
    secondary = Color(0xFFA78BFA),
    onSecondary = Color(0xFF1F0A4F),
    secondaryContainer = Color(0xFF2D1E57),
    onSecondaryContainer = Color(0xFFECE4FF),
    tertiary = BrandGold,
    onTertiary = Color(0xFF1A1200),
    tertiaryContainer = Color(0xFF4A3300),
    onTertiaryContainer = Color(0xFFFFDF8E),
    background = DarkBg,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceAlt,
    onSurfaceVariant = DarkTextMuted,
    outline = DarkBorder,
    outlineVariant = Color(0xFF1C2942),
    error = Color(0xFFFF6B81),
    onError = Color(0xFF3B000B)
)

@Composable
fun BanglaMasterTheme(
    darkTheme: Boolean = false,
    language: AppLanguage = AppLanguage.ENGLISH,
    skySettings: SkySettings = SkySettings(isDark = darkTheme),
    content: @Composable () -> Unit
) {
    val scheme = if (darkTheme) BanglaMasterDarkColors else BanglaMasterLightColors
    CompositionLocalProvider(
        LocalBmIsDark provides darkTheme,
        LocalBmLanguage provides language,
        LocalBmSkySettings provides skySettings
    ) {
        MaterialTheme(
            colorScheme = scheme,
            typography = BanglaMasterTypography,
            content = content
        )
    }
}

fun tr(lang: AppLanguage, en: String, bn: String): String =
    if (lang == AppLanguage.BANGLA) bn else en
