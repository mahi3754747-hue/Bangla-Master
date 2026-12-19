package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// --- Light-First XEB TOUR-inspired tokens ---
val LightBg = Color(0xFFF5F7FB)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceAlt = Color(0xFFEDF2FA)
val LightBorder = Color(0xFFE3EAF4)
val LightTextPrimary = Color(0xFF0F172A)
val LightTextMuted = Color(0xFF64748B)
val LightTextSecondary = Color(0xFF475569)

// --- Dark Midnight Toggle tokens ---
val DarkBg = Color(0xFF0B1120)
val DarkSurface = Color(0xFF131C31)
val DarkSurfaceAlt = Color(0xFF1B2742)
val DarkBorder = Color(0xFFE3EAF4) // Maps cleanly to Light outline for legacy screens
val DarkTextPrimary = Color(0xFFF8FAFC)
val DarkTextMuted = Color(0xFF94A3B8)

// --- Core Vibrant Brand Accents ---
val BrandBlue = Color(0xFF1E78FF)
val BrandBlueSoft = Color(0xFFDCEEFF)
val BrandViolet = Color(0xFF7B42F6)
val BrandCyan = Color(0xFF06B6D4)
val BrandTeal = Color(0xFF10B981)
val BrandPink = Color(0xFFEC4899)
val BrandRose = Color(0xFFF43F5E)
val BrandGold = Color(0xFFF59E0B)
val BrandOrange = Color(0xFFF97316)
val BrandRed = Color(0xFFEF4444)

// --- Signature Gradients matching reference screenshots ---
val WalletCardBrush = Brush.linearGradient(
    colors = listOf(Color(0xFF0F172A), Color(0xFF1E3A8A), Color(0xFF0D9488))
)

val AddMoneyBrush = Brush.linearGradient(
    colors = listOf(Color(0xFF10B981), Color(0xFF06B6D4))
)

val WithdrawBrush = Brush.linearGradient(
    colors = listOf(Color(0xFFF43F5E), Color(0xFFD946EF))
)

val SupportFabBrush = Brush.linearGradient(
    colors = listOf(Color(0xFF10B981), Color(0xFF38BDF8), Color(0xFF6366F1))
)

val HeroBrandBrush = Brush.linearGradient(
    colors = listOf(Color(0xFF1E78FF), Color(0xFF7B42F6))
)

val VBadgeBrush = Brush.linearGradient(
    colors = listOf(Color(0xFFFF4B2B), Color(0xFFFFB300), Color(0xFFFFD54F))
)

val ProBadgeBrush = Brush.linearGradient(
    colors = listOf(Color(0xFF00C6FF), Color(0xFF0072FF), Color(0xFF7B42F6))
)

// --- Compatible aliases mapped harmoniously to Light-first palette ---
val DarkShell = LightBg
val DarkCard = LightSurface
val DarkElevated = LightSurfaceAlt
val BgObsidian = LightBg
val CardWhite = LightSurface
val SurfaceCard = LightSurface
val SurfaceElevated = LightSurfaceAlt
val BorderSubtle = LightBorder

val AmberGold = BrandGold
val AmberOrange = BrandOrange
val AmberYellow = Color(0xFFFFC107)
val AmberSoftBg = Color(0xFFFFF8E1)
val ElectricViolet = BrandViolet
val ElectricIndigo = Color(0xFF4F46E5)
val DeepIndigo = Color(0xFF1E3A8A)
val EmeraldAction = BrandTeal
val SunsetOrange = BrandOrange
val SkyBlueTop = Color(0xFF38BDF8)
val SkyBlueBottom = Color(0xFF1E78FF)
val LightChipLavender = Color(0xFFEEE6FF)
val MagentaPromo = BrandPink

val EsportsCrimson = BrandRose
val EsportsCyan = BrandCyan
val EsportsEmerald = BrandTeal
val EsportsEmeraldDark = Color(0xFF047857)
val EsportsGold = BrandGold

val BkashPink = Color(0xFFE2136E)
val NagadOrange = Color(0xFFF6821F)
val RocketPurple = Color(0xFF8C3494)
val UpayBlue = Color(0xFF0055A5)
val UpayYellow = Color(0xFFFFC72C)

val StatusLive = BrandTeal
val StatusDanger = BrandRose
val StatusCyan = BrandCyan
val TextPrimary = LightTextPrimary
val TextMuted = LightTextMuted
val TextSecondary = LightTextSecondary
val TextSecondaryDark = Color(0xFF475569)
val NavPillActive = BrandBlueSoft
val NavIconMuted = Color(0xFF64748B)
val HeaderBlue = BrandBlue

val GoldBannerBrush = Brush.horizontalGradient(
    colors = listOf(Color(0xFFFFC107), Color(0xFFFF8F00))
)
val ElectricPurpleBrush = Brush.linearGradient(
    colors = listOf(BrandBlue, BrandViolet)
)
val CardHeroBrush = WalletCardBrush
