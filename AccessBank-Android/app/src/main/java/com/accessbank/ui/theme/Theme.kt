package com.accessbank.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import com.accessbank.model.TextSize

// Standard palette
private val Navy = Color(0xFF0D1526)
private val NavyLight = Color(0xFF1A2540)
private val Blue = Color(0xFF4F9BFF)
private val BlueDeep = Color(0xFF1A3A8F)
private val TextPrimary = Color(0xFFE8EEFF)
private val TextSecondary = Color(0xFF6B7DB3)
private val Green = Color(0xFF4ADE80)
private val Red = Color(0xFFFF6B6B)
private val Amber = Color(0xFFEF9F27)

// High contrast palette
private val HC_Background = Color(0xFF000000)
private val HC_Surface = Color(0xFF0A0A0A)
private val HC_OnBackground = Color(0xFFFFFFFF)
private val HC_Primary = Color(0xFF5AAFFF)
private val HC_Secondary = Color(0xFF00FF88)

private val DarkColorScheme = darkColorScheme(
    primary = Blue,
    onPrimary = Navy,
    primaryContainer = BlueDeep,
    onPrimaryContainer = TextPrimary,
    secondary = Green,
    onSecondary = Navy,
    background = Navy,
    onBackground = TextPrimary,
    surface = NavyLight,
    onSurface = TextPrimary,
    surfaceVariant = NavyLight,
    onSurfaceVariant = TextSecondary,
    error = Red,
    onError = Navy,
    outline = TextSecondary
)

private val HighContrastColorScheme = darkColorScheme(
    primary = HC_Primary,
    onPrimary = HC_Background,
    primaryContainer = Color(0xFF003366),
    onPrimaryContainer = HC_OnBackground,
    secondary = HC_Secondary,
    onSecondary = HC_Background,
    background = HC_Background,
    onBackground = HC_OnBackground,
    surface = HC_Surface,
    onSurface = HC_OnBackground,
    surfaceVariant = Color(0xFF111111),
    onSurfaceVariant = Color(0xFFCCCCCC),
    error = Color(0xFFFF4444),
    onError = HC_Background,
    outline = Color(0xFF555555)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF185FA5),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFB5D4F4),
    onPrimaryContainer = Color(0xFF042C53),
    secondary = Color(0xFF3B6D11),
    onSecondary = Color.White,
    background = Color(0xFFF5F7FF),
    onBackground = Color(0xFF0A0F1E),
    surface = Color.White,
    onSurface = Color(0xFF0A0F1E),
    surfaceVariant = Color(0xFFE8EDF8),
    onSurfaceVariant = Color(0xFF4A5680),
    error = Color(0xFFB00020),
    outline = Color(0xFF9BA5C4)
)

@Composable
fun AccessBankTheme(
    highContrast: Boolean = false,
    largeFontScale: TextSize = TextSize.MEDIUM,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        highContrast -> HighContrastColorScheme
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val density = LocalDensity.current
    val scaledDensity = Density(
        density = density.density,
        fontScale = largeFontScale.scale
    )

    androidx.compose.runtime.CompositionLocalProvider(
        LocalDensity provides scaledDensity
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography(),
            content = content
        )
    }
}
