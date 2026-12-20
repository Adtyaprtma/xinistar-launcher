package com.xinistar.launcher.data

import android.content.pm.ApplicationInfo
import com.xinistar.launcher.ui.icons.Glyph

/**
 * Heuristik berbasis nama paket untuk memilih ikon garis & kategori.
 * Aplikasi yang tidak cocok tetap tampil dengan ikon aslinya. Urutan aturan penting
 * (mis. "youtube.music" harus jadi Musik sebelum Video).
 */
object AppClassifier {

    private val rules: List<Pair<Glyph, List<String>>> = listOf(
        Glyph.Phone to listOf(".dialer"),
        Glyph.Messages to listOf("messaging", ".mms", ".sms"),
        Glyph.Maps to listOf("maps"),
        Glyph.Music to listOf("music", "spotify", "soundcloud"),
        Glyph.Video to listOf("youtube", "netflix", "vlc", "video"),
        Glyph.Browser to listOf("chrome", "browser", "firefox", "brave", "opera", "vivaldi", "duckduckgo"),
        Glyph.Gallery to listOf("gallery", "photos"),
        Glyph.Camera to listOf("camera"),
        Glyph.Calendar to listOf("calendar"),
        Glyph.Calculator to listOf("calculator"),
        Glyph.Settings to listOf("android.settings"),
        Glyph.Clock to listOf("deskclock", "clock", "alarm"),
        Glyph.Files to listOf("documentsui", "files", "filemanager", "myfiles"),
        Glyph.Wallet to listOf("wallet"),
        Glyph.Notes to listOf("notes", "android.keep"),
        Glyph.Weather to listOf("weather")
    )

    fun glyphFor(packageName: String): Glyph? {
        val p = packageName.lowercase()
        return rules.firstOrNull { (_, keys) -> keys.any { it in p } }?.first
    }

    /** Pengelompokan mengikuti desain; fallback ke kategori resmi yang dideklarasikan aplikasi. */
    @Suppress("DEPRECATION")
    fun categoryFor(glyph: Glyph?, systemCategory: Int): AppCategory? = when (glyph) {
        Glyph.Phone, Glyph.Messages, Glyph.Browser -> AppCategory.Sosial
        Glyph.Gallery, Glyph.Camera, Glyph.Music, Glyph.Video -> AppCategory.Media
        null -> when (systemCategory) {
            ApplicationInfo.CATEGORY_SOCIAL -> AppCategory.Sosial
            ApplicationInfo.CATEGORY_AUDIO, ApplicationInfo.CATEGORY_VIDEO, ApplicationInfo.CATEGORY_IMAGE -> AppCategory.Media
            ApplicationInfo.CATEGORY_PRODUCTIVITY, ApplicationInfo.CATEGORY_MAPS -> AppCategory.Produktivitas
            else -> null
        }
        else -> AppCategory.Produktivitas
    }
}
