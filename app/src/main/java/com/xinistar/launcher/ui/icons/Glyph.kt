package com.xinistar.launcher.ui.icons

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Set ikon garis Xinistar. Setiap glyph = kumpulan path SVG pada viewBox 24×24.
 * Lingkaran/persegi dari desain sudah dikonversi menjadi path arc.
 */
enum class Glyph(vararg val paths: String) {
    // --- Ikon aplikasi (sesuai halaman "Set Icon Aplikasi") ---
    Phone("M22 16.92v3a2 2 0 0 1-2.18 2 19.79 19.79 0 0 1-8.63-3.07 19.5 19.5 0 0 1-6-6 19.79 19.79 0 0 1-3.07-8.67A2 2 0 0 1 4.11 2h3a2 2 0 0 1 2 1.72c.127.96.361 1.903.7 2.81a2 2 0 0 1-.45 2.11L8.09 9.91a16 16 0 0 0 6 6l1.27-1.27a2 2 0 0 1 2.11-.45c.907.339 1.85.573 2.81.7A2 2 0 0 1 22 16.92z"),
    Messages("M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z", "M8 10h8", "M8 14h4"),
    Browser("M3,12a9,9 0 1,0 18,0a9,9 0 1,0 -18,0", "M8.5,12a3.5,3.5 0 1,0 7,0a3.5,3.5 0 1,0 -7,0", "M12 3v5.5", "M19.8 16.5L15 13.8", "M4.2 16.5L9 13.8"),
    Gallery("M7,3 h10 a4,4 0 0 1 4,4 v10 a4,4 0 0 1 -4,4 H7 a4,4 0 0 1 -4,-4 V7 a4,4 0 0 1 4,-4 z", "M7,8.5a1.5,1.5 0 1,0 3,0a1.5,1.5 0 1,0 -3,0", "M21 15l-5-5L5 21"),
    Camera("M23 19a2 2 0 0 1-2 2H3a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2h4l2-3h6l2 3h4a2 2 0 0 1 2 2z", "M8,13a4,4 0 1,0 8,0a4,4 0 1,0 -8,0"),
    Calendar("M5,4 h14 a2,2 0 0 1 2,2 v14 a2,2 0 0 1 -2,2 H5 a2,2 0 0 1 -2,-2 V6 a2,2 0 0 1 2,-2 z", "M16 2v4", "M8 2v4", "M3 10h18"),
    Calculator("M6,2 h12 a2,2 0 0 1 2,2 v16 a2,2 0 0 1 -2,2 H6 a2,2 0 0 1 -2,-2 V4 a2,2 0 0 1 2,-2 z", "M8 6h8", "M8 14h2", "M14 14h2", "M8 18h2", "M14 18h2"),
    Music("M9 18V5l12-2v13", "M3,18a3,3 0 1,0 6,0a3,3 0 1,0 -6,0", "M15,16a3,3 0 1,0 6,0a3,3 0 1,0 -6,0"),
    Maps("M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z", "M9,10a3,3 0 1,0 6,0a3,3 0 1,0 -6,0"),
    Settings(
        "M9,12a3,3 0 1,0 6,0a3,3 0 1,0 -6,0",
        "M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 1 1-2.83 2.83l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 0 1-4 0v-.09A1.65 1.65 0 0 0 9 19.4a1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 1 1-2.83-2.83l.06-.06a1.65 1.65 0 0 0 .33-1.82 1.65 1.65 0 0 0-1.51-1H3a2 2 0 0 1 0-4h.09A1.65 1.65 0 0 0 4.6 9a1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 1 1 2.83-2.83l.06.06a1.65 1.65 0 0 0 1.82.33H9a1.65 1.65 0 0 0 1-1.51V3a2 2 0 0 1 4 0v.09a1.65 1.65 0 0 0 1 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 1 1 2.83 2.83l-.06.06a1.65 1.65 0 0 0-.33 1.82V9c.26.604.852.997 1.51 1H21a2 2 0 0 1 0 4h-.09a1.65 1.65 0 0 0-1.51 1z"
    ),
    Clock("M3,12a9,9 0 1,0 18,0a9,9 0 1,0 -18,0", "M12 7v5l3 2"),
    Files("M22 19a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h5l2 3h9a2 2 0 0 1 2 2z"),
    Wallet("M4,6 h16 a2,2 0 0 1 2,2 v10 a2,2 0 0 1 -2,2 H4 a2,2 0 0 1 -2,-2 V8 a2,2 0 0 1 2,-2 z", "M16 13h2", "M2 10h20"),
    Notes("M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z", "M14 2v6h6", "M8 13h8", "M8 17h5"),
    Video("M5 3L19 12L5 21Z"),
    Weather("M8,12a4,4 0 1,0 8,0a4,4 0 1,0 -8,0", "M12 2v2", "M12 20v2", "M4.93 4.93l1.41 1.41", "M17.66 17.66l1.41 1.41", "M2 12h2", "M20 12h2", "M17.66 6.34l1.41-1.41", "M4.93 19.07l1.41-1.41"),

    // --- Ikon antarmuka ---
    Search("M3,11a8,8 0 1,0 16,0a8,8 0 1,0 -16,0", "M21 21l-4.35-4.35"),
    Close("M18 6L6 18", "M6 6l12 12"),
    Tune("M4 21v-7", "M4 10V3", "M12 21v-9", "M12 8V3", "M20 21v-5", "M20 12V3", "M1 14h6", "M9 8h6", "M17 16h6"),
    Bolt("M13 2L3 14h9l-1 8 10-12h-9l1-8z"),
    Apps("M3 3h7v7H3z", "M14 3h7v7h-7z", "M14 14h7v7h-7z", "M3 14h7v7H3z"),
    Pin("M12 17v5", "M9 10.76a2 2 0 0 1-1.11 1.79l-1.78.9A2 2 0 0 0 5 15.24V16a1 1 0 0 0 1 1h12a1 1 0 0 0 1-1v-.76a2 2 0 0 0-1.11-1.79l-1.78-.9A2 2 0 0 1 15 10.76V7a1 1 0 0 1 1-1 2 2 0 0 0 0-4H8a2 2 0 0 0 0 4 1 1 0 0 1 1 1z"),
    EyeOff("M17.94 17.94A10.07 10.07 0 0 1 12 20c-7 0-11-8-11-8a18.45 18.45 0 0 1 5.06-5.94M9.9 4.24A9.12 9.12 0 0 1 12 4c7 0 11 8 11 8a18.5 18.5 0 0 1-2.16 3.19m-6.72-1.07a3 3 0 1 1-4.24-4.24", "M1 1l22 22"),
    Eye("M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z", "M9,12a3,3 0 1,0 6,0a3,3 0 1,0 -6,0"),
    Info("M2,12a10,10 0 1,0 20,0a10,10 0 1,0 -20,0", "M12 16v-4", "M12 8h.01"),
    ArrowLeft("M19 12H5", "M12 19l-7-7 7-7"),
    ArrowRight("M5 12h14", "M12 5l7 7-7 7")
}

/** Ikon yang memakai warna aksen kuning (sesuai desain: Musik, Catatan, Cuaca, Peramban). */
val Glyph.isAccent: Boolean
    get() = this == Glyph.Music || this == Glyph.Notes || this == Glyph.Weather || this == Glyph.Browser

/** Menggambar glyph dengan stroke 1.75 (skala viewBox 24) ber-cap & join bulat. */
@Composable
fun LineIcon(
    glyph: Glyph,
    tint: Color,
    modifier: Modifier = Modifier,
    iconSize: Dp = 24.dp,
    strokeWidth: Float = 1.75f
) {
    val paths = remember(glyph) { glyph.paths.map { PathParser().parsePathString(it).toPath() } }
    Canvas(modifier.size(iconSize)) {
        scale(scale = size.minDimension / 24f, pivot = Offset.Zero) {
            val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
            paths.forEach { drawPath(it, tint, style = stroke) }
        }
    }
}
