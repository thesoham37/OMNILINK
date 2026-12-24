package com.omnilink.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

val LocalOmniColors = staticCompositionLocalOf<OmniColors> { DarkOmniColors }

object OmniTheme {
    val colors: OmniColors
        @Composable
        @ReadOnlyComposable
        get() = LocalOmniColors.current
}

private val OmniDarkColorScheme = darkColorScheme(
    primary = OmniCyan,
    onPrimary = OmniMidnightBg,
    primaryContainer = OmniElectricBlue,
    onPrimaryContainer = OmniTextPrimary,
    secondary = OmniBrightBlue,
    onSecondary = OmniMidnightBg,
    secondaryContainer = OmniGraphiteElevated,
    onSecondaryContainer = OmniTextPrimary,
    tertiary = OmniBlueViolet,
    onTertiary = OmniTextPrimary,
    tertiaryContainer = Color(0xFF2E1065),
    onTertiaryContainer = Color(0xFFEDE9FE),
    background = OmniMidnightBg,
    onBackground = OmniTextPrimary,
    surface = OmniDeepNavy,
    onSurface = OmniTextPrimary,
    surfaceVariant = OmniGraphiteCard,
    onSurfaceVariant = OmniTextSecondary,
    surfaceContainerLowest = OmniMidnightBg,
    surfaceContainerLow = OmniDeepNavy,
    surfaceContainer = OmniGraphiteCard,
    surfaceContainerHigh = OmniGraphiteElevated,
    surfaceContainerHighest = Color(0xFF1A3158),
    outline = OmniCardBorder,
    outlineVariant = Color(0xFF162C4B),
    error = OmniRed,
    onError = Color.White,
    errorContainer = Color(0xFF450A0A),
    onErrorContainer = Color(0xFFFEE2E2)
)

private val OmniLightColorScheme = lightColorScheme(
    primary = OmniLightPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0F2FE),
    onPrimaryContainer = Color(0xFF0C4A6E),
    secondary = OmniLightBlue,
    onSecondary = Color.White,
    secondaryContainer = OmniLightElevated,
    onSecondaryContainer = OmniLightTextPrimary,
    tertiary = OmniLightViolet,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFEDE9FE),
    onTertiaryContainer = Color(0xFF4C1D95),
    background = OmniLightBg,
    onBackground = OmniLightTextPrimary,
    surface = OmniLightSurface,
    onSurface = OmniLightTextPrimary,
    surfaceVariant = OmniLightElevated,
    onSurfaceVariant = OmniLightTextSecondary,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = OmniLightBg,
    surfaceContainer = OmniLightSurface,
    surfaceContainerHigh = OmniLightElevated,
    surfaceContainerHighest = Color(0xFFDCE6F7),
    outline = OmniLightBorder,
    outlineVariant = Color(0xFFE2E8F0),
    error = OmniLightRed,
    onError = Color.White,
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF7F1D1D)
)

val OmniShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun OmniTheme(
    themeMode: String = "DARK",
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDarkTheme = when (themeMode.uppercase()) {
        "LIGHT" -> false
        "SYSTEM" -> systemDark
        else -> true
    }

    val omniColors = if (useDarkTheme) DarkOmniColors else LightOmniColors
    val colorScheme = if (useDarkTheme) OmniDarkColorScheme else OmniLightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val activity = view.context as? Activity ?: return@SideEffect
            val window = activity.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !useDarkTheme
            insetsController.isAppearanceLightNavigationBars = !useDarkTheme
        }
    }

    CompositionLocalProvider(LocalOmniColors provides omniColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = OmniTypography,
            shapes = OmniShapes,
            content = content
        )
    }
}
