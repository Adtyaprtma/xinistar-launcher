package com.xinistar.launcher.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** Token warna Xinistar Launcher (diambil 1:1 dari desain; gelap = default, terang mengikuti sistem). */
@Immutable
data class XinistarColors(
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val surface: Color,
    val surfaceContainer: Color,
    val surfaceContainerHigh: Color,
    val surfaceContainerHighest: Color,
    val onSurface: Color,
    val onSurfaceVariant: Color,
    val outlineVariant: Color
)

val DarkXinistarColors = XinistarColors(
    primary = Color(0xFFFFD47C),
    onPrimary = Color(0xFF402D00),
    primaryContainer = Color(0xFFF0B418),
    onPrimaryContainer = Color(0xFF261900),
    surface = Color(0xFF17130A),
    surfaceContainer = Color(0xFF241F15),
    surfaceContainerHigh = Color(0xFF2F291F),
    surfaceContainerHighest = Color(0xFF3A3429),
    onSurface = Color(0xFFECE1D1),
    onSurfaceVariant = Color(0xFFD4C5AC),
    outlineVariant = Color(0xFF4F4533)
)

val LightXinistarColors = XinistarColors(
    primary = Color(0xFF7A5900),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFF0B418),
    onPrimaryContainer = Color(0xFF261900),
    surface = Color(0xFFFFF8F2),
    surfaceContainer = Color(0xFFF8ECDC),
    surfaceContainerHigh = Color(0xFFF2E7D7),
    surfaceContainerHighest = Color(0xFFECE1D1),
    onSurface = Color(0xFF201B11),
    onSurfaceVariant = Color(0xFF4F4533),
    outlineVariant = Color(0xFFD4C5AC)
)

val LocalXinistarColors = staticCompositionLocalOf { DarkXinistarColors }

object Xinistar {
    val colors: XinistarColors
        @Composable @ReadOnlyComposable get() = LocalXinistarColors.current
}

/** Radius dari desain: sm 8 · md 16 (squircle ikon) · lg 24 (kartu) · xl 32 (hero) · full. */
object XinistarShape {
    val sm = RoundedCornerShape(8.dp)
    val md = RoundedCornerShape(16.dp)
    val lg = RoundedCornerShape(24.dp)
    val xl = RoundedCornerShape(32.dp)
    val full = CircleShape
}

@Composable
fun XinistarTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val colors = if (dark) DarkXinistarColors else LightXinistarColors
    CompositionLocalProvider(LocalXinistarColors provides colors) {
        MaterialTheme(
            colorScheme = if (dark) {
                darkColorScheme(
                    primary = colors.primary, onPrimary = colors.onPrimary,
                    background = colors.surface, surface = colors.surface, onSurface = colors.onSurface
                )
            } else {
                lightColorScheme(
                    primary = colors.primary, onPrimary = colors.onPrimary,
                    background = colors.surface, surface = colors.surface, onSurface = colors.onSurface
                )
            },
            content = content
        )
    }
}
