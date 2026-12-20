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
import androidx.compose.ui.graphics.luminance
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

/** Preset tema warna aplikasi yang bisa dipilih pengguna di Setelan Launcher. */
enum class XinistarColorTheme(
    val label: String,
    val primaryDark: Color,
    val onPrimaryDark: Color,
    val primaryLight: Color,
    val onPrimaryLight: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color
) {
    Kuning(
        label = "Kuning",
        primaryDark = Color(0xFFFFD47C),
        onPrimaryDark = Color(0xFF402D00),
        primaryLight = Color(0xFF7A5900),
        onPrimaryLight = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFF0B418),
        onPrimaryContainer = Color(0xFF261900)
    ),
    Monokrom(
        label = "Monokrom",
        primaryDark = Color(0xFFE6E6E6),
        onPrimaryDark = Color(0xFF1F1F1F),
        primaryLight = Color(0xFF2E2E2E),
        onPrimaryLight = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFD9D9D9),
        onPrimaryContainer = Color(0xFF1A1A1A)
    ),
    Biru(
        label = "Biru",
        primaryDark = Color(0xFF9ACBFF),
        onPrimaryDark = Color(0xFF00325A),
        primaryLight = Color(0xFF005FAE),
        onPrimaryLight = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFF4C9BFF),
        onPrimaryContainer = Color(0xFF001C38)
    ),
    Hijau(
        label = "Hijau",
        primaryDark = Color(0xFF8CD9A3),
        onPrimaryDark = Color(0xFF00391B),
        primaryLight = Color(0xFF1F6E3D),
        onPrimaryLight = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFF52B778),
        onPrimaryContainer = Color(0xFF002110)
    ),
    Ungu(
        label = "Ungu",
        primaryDark = Color(0xFFD4BBFF),
        onPrimaryDark = Color(0xFF3A1E70),
        primaryLight = Color(0xFF6746A8),
        onPrimaryLight = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFB38CFF),
        onPrimaryContainer = Color(0xFF21005D)
    ),
    Merah(
        label = "Koral",
        primaryDark = Color(0xFFFFB4AB),
        onPrimaryDark = Color(0xFF690005),
        primaryLight = Color(0xFFBA1A1A),
        onPrimaryLight = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFFF6B6B),
        onPrimaryContainer = Color(0xFF410002)
    ),
    Teal(
        label = "Teal",
        primaryDark = Color(0xFF7FD9D2),
        onPrimaryDark = Color(0xFF003733),
        primaryLight = Color(0xFF006A64),
        onPrimaryLight = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFF38B2AC),
        onPrimaryContainer = Color(0xFF00201E)
    ),
    Oranye(
        label = "Oranye",
        primaryDark = Color(0xFFFFB77C),
        onPrimaryDark = Color(0xFF4C2700),
        primaryLight = Color(0xFFA65200),
        onPrimaryLight = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFFF8C42),
        onPrimaryContainer = Color(0xFF2D1500)
    ),
    Pink(
        label = "Pink",
        primaryDark = Color(0xFFFFB0C8),
        onPrimaryDark = Color(0xFF5E1133),
        primaryLight = Color(0xFFA63462),
        onPrimaryLight = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFF06292),
        onPrimaryContainer = Color(0xFF3B071C)
    ),
    Indigo(
        label = "Indigo",
        primaryDark = Color(0xFFB8C3FF),
        onPrimaryDark = Color(0xFF1F2B6B),
        primaryLight = Color(0xFF3F51B5),
        onPrimaryLight = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFF5C6BC0),
        onPrimaryContainer = Color(0xFFFFFFFF)
    ),
    Lime(
        label = "Lime",
        primaryDark = Color(0xFFC5E86C),
        onPrimaryDark = Color(0xFF2B3B00),
        primaryLight = Color(0xFF556B00),
        onPrimaryLight = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFA3CB38),
        onPrimaryContainer = Color(0xFF1E2900)
    ),
    Bronze(
        label = "Bronze",
        primaryDark = Color(0xFFD8B899),
        onPrimaryDark = Color(0xFF3E2A16),
        primaryLight = Color(0xFF795548),
        onPrimaryLight = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFA1887F),
        onPrimaryContainer = Color(0xFF261812)
    ),
    Navy(
        label = "Navy",
        primaryDark = Color(0xFF9BB8E8),
        onPrimaryDark = Color(0xFF0E2547),
        primaryLight = Color(0xFF1E3A5F),
        onPrimaryLight = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFF2B4C7E),
        onPrimaryContainer = Color(0xFFFFFFFF)
    )
}

/** Mengubah string hex (`#RRGGBB`, `RRGGBB`, atau `#AARRGGBB`) menjadi [Color]. Return null jika tidak valid. */
fun parseHexColor(input: String): Color? {
    val clean = input.trim().removePrefix("#")
    val argb = when (clean.length) {
        6 -> clean.toLongOrNull(16)?.or(0xFF000000L)
        8 -> clean.toLongOrNull(16)
        else -> null
    } ?: return null
    return Color(argb.toInt())
}

/** Menghasilkan warna teks kontras (hitam/putih) terhadap warna latar [background]. */
fun contrastOn(background: Color): Color =
    if (background.luminance() > 0.45f) Color(0xFF1A1A1A) else Color(0xFFFFFFFF)

@Composable
fun XinistarTheme(
    colorTheme: XinistarColorTheme = XinistarColorTheme.Kuning,
    customHexColor: String? = null,
    content: @Composable () -> Unit
) {
    val dark = isSystemInDarkTheme()
    val base = if (dark) DarkXinistarColors else LightXinistarColors
    val customColor = customHexColor?.let(::parseHexColor)

    val colors = if (customColor != null) {
        val onCustom = contrastOn(customColor)
        base.copy(
            primary = if (dark && customColor.luminance() < 0.25f) Color(0xFFFFFFFF) else customColor,
            onPrimary = onCustom,
            primaryContainer = customColor,
            onPrimaryContainer = onCustom
        )
    } else if (dark) {
        base.copy(
            primary = colorTheme.primaryDark,
            onPrimary = colorTheme.onPrimaryDark,
            primaryContainer = colorTheme.primaryContainer,
            onPrimaryContainer = colorTheme.onPrimaryContainer
        )
    } else {
        base.copy(
            primary = colorTheme.primaryLight,
            onPrimary = colorTheme.onPrimaryLight,
            primaryContainer = colorTheme.primaryContainer,
            onPrimaryContainer = colorTheme.onPrimaryContainer
        )
    }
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
