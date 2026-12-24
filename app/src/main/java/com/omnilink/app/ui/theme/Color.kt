package com.omnilink.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Dark theme tokens (default signature OMNILINK look)
val OmniMidnightBg = Color(0xFF050B1A)
val OmniDeepNavy = Color(0xFF091326)
val OmniGraphiteCard = Color(0xFF0E1B33)
val OmniGraphiteElevated = Color(0xFF142544)
val OmniCardBorder = Color(0xFF1E3A5F)
val OmniCardBorderGlow = Color(0xFF00C2FF)
val OmniCyan = Color(0xFF00E5FF)
val OmniElectricBlue = Color(0xFF2563EB)
val OmniBrightBlue = Color(0xFF3B82F6)
val OmniBlueViolet = Color(0xFF7C3AED)
val OmniEmerald = Color(0xFF22C55E)
val OmniEmeraldBright = Color(0xFF4ADE80)
val OmniAmber = Color(0xFFF59E0B)
val OmniRed = Color(0xFFEF4444)
val OmniTextPrimary = Color(0xFFF1F5F9)
val OmniTextSecondary = Color(0xFF94A3B8)
val OmniTextMuted = Color(0xFF64748B)

// Light theme tokens (clean, premium daylight equivalent)
val OmniLightBg = Color(0xFFF4F7FC)
val OmniLightSurface = Color(0xFFFFFFFF)
val OmniLightElevated = Color(0xFFEAF0FA)
val OmniLightBorder = Color(0xFFCBD8EE)
val OmniLightTextPrimary = Color(0xFF0B1528)
val OmniLightTextSecondary = Color(0xFF475569)
val OmniLightPrimary = Color(0xFF0284C7)
val OmniLightBlue = Color(0xFF1D4ED8)
val OmniLightViolet = Color(0xFF6D28D9)
val OmniLightEmerald = Color(0xFF16A34A)
val OmniLightAmber = Color(0xFFD97706)
val OmniLightRed = Color(0xFFDC2626)
val OmniLightTextMuted = Color(0xFF64748B)

@Immutable
data class OmniColors(
    val isDark: Boolean,
    val background: Color,
    val backgroundDeep: Color,
    val surfaceCard: Color,
    val surfaceElevated: Color,
    val cardBorder: Color,
    val cardBorderGlow: Color,
    val cyan: Color,
    val electricBlue: Color,
    val brightBlue: Color,
    val blueViolet: Color,
    val emerald: Color,
    val emeraldBright: Color,
    val amber: Color,
    val red: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val navBarBg: Color,
    val gradientStart: Color,
    val gradientEnd: Color
)

val DarkOmniColors = OmniColors(
    isDark = true,
    background = OmniMidnightBg,
    backgroundDeep = OmniDeepNavy,
    surfaceCard = OmniGraphiteCard,
    surfaceElevated = OmniGraphiteElevated,
    cardBorder = OmniCardBorder,
    cardBorderGlow = OmniCardBorderGlow,
    cyan = OmniCyan,
    electricBlue = OmniElectricBlue,
    brightBlue = OmniBrightBlue,
    blueViolet = OmniBlueViolet,
    emerald = OmniEmerald,
    emeraldBright = OmniEmeraldBright,
    amber = OmniAmber,
    red = OmniRed,
    textPrimary = OmniTextPrimary,
    textSecondary = OmniTextSecondary,
    textMuted = OmniTextMuted,
    navBarBg = Color(0xFF071022),
    gradientStart = OmniElectricBlue,
    gradientEnd = OmniCyan
)

val LightOmniColors = OmniColors(
    isDark = false,
    background = OmniLightBg,
    backgroundDeep = OmniLightElevated,
    surfaceCard = OmniLightSurface,
    surfaceElevated = OmniLightElevated,
    cardBorder = OmniLightBorder,
    cardBorderGlow = OmniLightPrimary,
    cyan = OmniLightPrimary,
    electricBlue = OmniLightBlue,
    brightBlue = OmniLightPrimary,
    blueViolet = OmniLightViolet,
    emerald = OmniLightEmerald,
    emeraldBright = OmniEmerald,
    amber = OmniLightAmber,
    red = OmniLightRed,
    textPrimary = OmniLightTextPrimary,
    textSecondary = OmniLightTextSecondary,
    textMuted = OmniLightTextMuted,
    navBarBg = OmniLightSurface,
    gradientStart = OmniLightBlue,
    gradientEnd = OmniLightPrimary
)
