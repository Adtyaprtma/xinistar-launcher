package com.xinistar.launcher.ui.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.xinistar.launcher.R

/*
 * Desain memakai: Red Hat Text (headline), Instrument Sans (body/label), Source Code Pro (mono).
 * Font kustom untuk jam dan persentase baterai menggunakan batmfa.ttf (res/font/batmfa.ttf).
 */
val HeadlineFont: FontFamily = FontFamily.SansSerif
val BodyFont: FontFamily = FontFamily.SansSerif
val MonoFont: FontFamily = FontFamily.Monospace
val BatmfaFont: FontFamily = FontFamily(Font(R.font.batmfa))

private const val TABULAR = "tnum"

/** Skala tipografi persis seperti tailwind-config desain. */
object XinistarType {
    val displayLgMobile = TextStyle(fontFamily = HeadlineFont, fontSize = 32.sp, lineHeight = 36.sp, letterSpacing = (-0.5).sp, fontWeight = FontWeight.SemiBold, fontFeatureSettings = TABULAR)
    val displayMdMobile = TextStyle(fontFamily = HeadlineFont, fontSize = 28.sp, lineHeight = 32.sp, letterSpacing = (-0.5).sp, fontWeight = FontWeight.SemiBold, fontFeatureSettings = TABULAR)
    val headlineLgMobile = TextStyle(fontFamily = HeadlineFont, fontSize = 24.sp, lineHeight = 30.sp, letterSpacing = (-0.25).sp, fontWeight = FontWeight.SemiBold)
    val titleMd = TextStyle(fontFamily = BodyFont, fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold)
    val bodyMd = TextStyle(fontFamily = BodyFont, fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Normal)
    val labelLg = TextStyle(fontFamily = BodyFont, fontSize = 13.sp, lineHeight = 18.sp, letterSpacing = 0.1.sp, fontWeight = FontWeight.Medium)
    val labelMd = TextStyle(fontFamily = BodyFont, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.1.sp, fontWeight = FontWeight.Medium)
    val labelSm = TextStyle(fontFamily = BodyFont, fontSize = 12.sp, lineHeight = 14.sp, letterSpacing = 0.2.sp, fontWeight = FontWeight.Medium)
    val monoSm = TextStyle(fontFamily = MonoFont, fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.SemiBold, fontFeatureSettings = TABULAR)
}
