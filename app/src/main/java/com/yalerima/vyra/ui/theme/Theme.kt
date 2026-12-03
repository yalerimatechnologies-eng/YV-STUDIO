package com.yalerima.vyra.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Navy = Color(0xFF080D19)
val ElectricBlue = Color(0xFF176BFF)
val ElectricGreen = Color(0xFF00E6A8)
val Violet = Color(0xFF8B5CFF)
val GlassSurface = Color(0xFF111C30)
val LightBg = Color(0xFFF2F6FF)
val Gold = Color(0xFFFFBE32)

enum class ThemeMode { System, Dark, Light }

private val DarkScheme = darkColorScheme(
    primary = ElectricBlue, onPrimary = Color.White,
    secondary = ElectricGreen, tertiary = Violet,
    background = Navy, surface = GlassSurface, surfaceVariant = Color(0xFF1A2942),
    onBackground = Color(0xFFE8EEFF), onSurface = Color(0xFFE8EEFF), onSurfaceVariant = Color(0xFF9FB0D0)
)

private val LightScheme = lightColorScheme(
    primary = ElectricBlue, onPrimary = Color.White,
    secondary = Color(0xFF00A77D), tertiary = Violet,
    background = LightBg, surface = Color.White, surfaceVariant = Color(0xFFE2EAFB),
    onBackground = Navy, onSurface = Navy, onSurfaceVariant = Color(0xFF51627F)
)

@Composable
fun YVTheme(mode: ThemeMode, content: @Composable () -> Unit) {
    val dark = when (mode) {
        ThemeMode.System -> isSystemInDarkTheme()
        ThemeMode.Dark -> true
        ThemeMode.Light -> false
    }
    MaterialTheme(colorScheme = if (dark) DarkScheme else LightScheme, content = content)
}
