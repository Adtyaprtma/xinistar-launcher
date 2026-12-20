package com.glasslauncher.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Token warna Surya Launcher (dari tailwind-config desain). */
@Immutable
data class SuryaColors(
    val isDark: Boolean,
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val secondary: Color,
    val tertiary: Color,
    val error: Color,
    val background: Color,
    val onBackground: Color,
    val surface: Color,
    val surfaceContainerLow: Color,
    val surfaceContainer: Color,
    val surfaceContainerHigh: Color,
    val surfaceContainerHighest: Color,
    val onSurface: Color,
    val surfaceVariant: Color,
    val onSurfaceVariant: Color,
    val outline: Color,
    val outlineVariant: Color
)

val SuryaDarkColors = SuryaColors(
    isDark = true,
    primary = Color(0xFFFFD47C),
    onPrimary = Color(0xFF402D00),
    primaryContainer = Color(0xFFF0B418),
    onPrimaryContainer = Color(0xFF261900),
    secondary = Color(0xFFE4C281),
    tertiary = Color(0xFFABE1FF),
    error = Color(0xFFFFB4AB),
    background = Color(0xFF17130A),
    onBackground = Color(0xFFECE1D1),
    surface = Color(0xFF17130A),
    surfaceContainerLow = Color(0xFF201B11),
    surfaceContainer = Color(0xFF241F15),
    surfaceContainerHigh = Color(0xFF2F291F),
    surfaceContainerHighest = Color(0xFF3A3429),
    onSurface = Color(0xFFECE1D1),
    surfaceVariant = Color(0xFF4F4533),
    onSurfaceVariant = Color(0xFFD4C5AC),
    outline = Color(0xFF9C8F79),
    outlineVariant = Color(0xFF4F4533)
)

val SuryaLightColors = SuryaColors(
    isDark = false,
    primary = Color(0xFF7A5900),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFF0B418),
    onPrimaryContainer = Color(0xFF261900),
    secondary = Color(0xFF745B24),
    tertiary = Color(0xFF006687),
    error = Color(0xFFBA1A1A),
    background = Color(0xFFFFF8F2),
    onBackground = Color(0xFF201B11),
    surface = Color(0xFFFFF8F2),
    surfaceContainerLow = Color(0xFFFEF2E2),
    surfaceContainer = Color(0xFFF8ECDC),
    surfaceContainerHigh = Color(0xFFF2E7D7),
    surfaceContainerHighest = Color(0xFFECE1D1),
    onSurface = Color(0xFF201B11),
    surfaceVariant = Color(0xFFF0E0C7),
    onSurfaceVariant = Color(0xFF4F4533),
    outline = Color(0xFF827661),
    outlineVariant = Color(0xFFD4C5AC)
)

val LocalSuryaColors = staticCompositionLocalOf { SuryaDarkColors }
