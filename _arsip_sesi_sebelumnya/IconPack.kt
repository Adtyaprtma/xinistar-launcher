package com.glasslauncher.data

import android.content.pm.ApplicationInfo

enum class AppCategory { PRODUCTIVITY, SOCIAL, MEDIA, OTHER }

private fun p(vararg d: String): List<String> = d.toList()

private fun circle(cx: Float, cy: Float, r: Float) =
    "M${cx - r} $cy a$r $r 0 1 0 ${2 * r} 0 a$r $r 0 1 0 ${-2 * r} 0"

private fun rrect(x: Float, y: Float, w: Float, h: Float, r: Float) =
    "M${x + r} $y h${w - 2 * r} a$r $r 0 0 1 $r $r v${h - 2 * r} a$r $r 0 0 1 ${-r} $r " +
        "h${-(w - 2 * r)} a$r $r 0 0 1 ${-r} ${-r} v${-(h - 2 * r)} a$r $r 0 0 1 $r ${-r} z"

/**
 * Paket ikon garis Surya (viewBox 24×24, stroke 1.75, ujung bulat).
 * Entri pertama adalah ikon aplikasi; sisanya adalah glyph UI.
 */
enum class LineIcon(
    val paths: List<String>,
    val accent: Boolean = false,        // ikon berwarna primary
    val accentBorder: Boolean = false   // kotak ikon berbingkai primary
) {
    PHONE(p("M22 16.92v3a2 2 0 0 1-2.18 2 19.79 19.79 0 0 1-8.63-3.07 19.5 19.5 0 0 1-6-6 19.79 19.79 0 0 1-3.07-8.67A2 2 0 0 1 4.11 2h3a2 2 0 0 1 2 1.72c.127.96.361 1.903.7 2.81a2 2 0 0 1-.45 2.11L8.09 9.91a16 16 0 0 0 6 6l1.27-1.27a2 2 0 0 1 2.11-.45c.907.339 1.85.573 2.81.7A2 2 0 0 1 22 16.92z")),
    MESSAGE(p("M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z", "M8 10h8", "M8 14h4")),
    BROWSER(
        p(circle(12f, 12f, 9f), circle(12f, 12f, 3.5f), "M12 3v5.5", "M19.8 16.5L15 13.8", "M4.2 16.5L9 13.8"),
        accent = true, accentBorder = true
    ),
    GALLERY(p(rrect(3f, 3f, 18f, 18f, 4f), circle(8.5f, 8.5f, 1.5f), "M21 15l-5-5L5 21")),
    CAMERA(p("M23 19a2 2 0 0 1-2 2H3a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2h4l2-3h6l2 3h4a2 2 0 0 1 2 2z", circle(12f, 13f, 4f))),
    CLOCK(p(circle(12f, 12f, 9f), "M12 7v5l3 2")),
    CALENDAR(p(rrect(3f, 4f, 18f, 18f, 2f), "M16 2v4", "M8 2v4", "M3 10h18")),
    CALCULATOR(p(rrect(4f, 2f, 16f, 20f, 2f), "M8 6h8", "M8 14h2", "M14 14h2", "M8 18h2", "M14 18h2")),
    MUSIC(p("M9 18V5l12-2v13", circle(6f, 18f, 3f), circle(18f, 16f, 3f)), accent = true),
    MAP(p("M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z", circle(12f, 10f, 3f))),
    SETTINGS(p(circle(12f, 12f, 3f), "M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 1 1-2.83 2.83l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 0 1-4 0v-.09A1.65 1.65 0 0 0 9 19.4a1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 1 1-2.83-2.83l.06-.06a1.65 1.65 0 0 0 .33-1.82 1.65 1.65 0 0 0-1.51-1H3a2 2 0 0 1 0-4h.09A1.65 1.65 0 0 0 4.6 9a1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 1 1 2.83-2.83l.06.06a1.65 1.65 0 0 0 1.82.33H9a1.65 1.65 0 0 0 1-1.51V3a2 2 0 0 1 4 0v.09a1.65 1.65 0 0 0 1 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 1 1 2.83 2.83l-.06.06a1.65 1.65 0 0 0-.33 1.82V9c.26.604.852.997 1.51 1H21a2 2 0 0 1 0 4h-.09a1.65 1.65 0 0 0-1.51 1z")),
    WALLET(p(rrect(2f, 6f, 20f, 14f, 2f), "M16 13h2", "M2 10h20")),
    FILES(p("M22 19a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h5l2 3h9a2 2 0 0 1 2 2z")),
    NOTE(p("M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z", "M14 2v6h6", "M8 13h8", "M8 17h5"), accent = true),
    WEATHER(
        p(circle(12f, 12f, 4f), "M12 2v2", "M12 20v2", "M4.93 4.93l1.41 1.41", "M17.66 17.66l1.41 1.41",
            "M2 12h2", "M20 12h2", "M19.07 4.93l-1.41 1.41", "M6.34 17.66l-1.41 1.41"),
        accent = true
    ),
    VIDEO(p("M5 3l14 9-14 9V3z")),

    // ---- glyph UI (tidak dipakai sebagai ikon aplikasi) ----
    SEARCH(p(circle(11f, 11f, 8f), "M21 21l-4.35-4.35")),
    TUNE(p("M4 21v-7", "M4 10V3", "M12 21v-9", "M12 8V3", "M20 21v-5", "M20 12V3", "M1 14h6", "M9 8h6", "M17 16h6")),
    BOLT(p("M13 2L3 14h9l-1 8 10-12h-9l1-8z")),
    PLAY(p("M5 3l14 9-14 9V3z")),
    PAUSE(p("M6 4h4v16H6z", "M14 4h4v16h-4z")),
    SKIP_PREVIOUS(p("M19 20L9 12l10-8v16z", "M5 19V5")),
    SKIP_NEXT(p("M5 4l10 8-10 8V4z", "M19 5v14")),
    CLOSE(p("M18 6L6 18", "M6 6l12 12"))
}

/** Memetakan aplikasi ke ikon garis & kategori berdasarkan nama paket / kategori sistem. */
object IconPack {

    private val rules: List<Pair<List<String>, LineIcon>> = listOf(
        listOf("dialer", "incallui", "android.phone", "telecom") to LineIcon.PHONE,
        listOf("messaging", ".mms", "message", ".sms") to LineIcon.MESSAGE,
        listOf("chrome", "browser", "firefox", "brave", "opera", "vivaldi", "duckduckgo") to LineIcon.BROWSER,
        listOf("camera") to LineIcon.CAMERA,
        listOf("gallery", "photos") to LineIcon.GALLERY,
        listOf("deskclock", "clock") to LineIcon.CLOCK,
        listOf("calendar") to LineIcon.CALENDAR,
        listOf("calculator") to LineIcon.CALCULATOR,
        listOf("weather") to LineIcon.WEATHER,
        listOf("maps") to LineIcon.MAP,
        listOf("settings") to LineIcon.SETTINGS,
        listOf("music", "spotify") to LineIcon.MUSIC,
        listOf("notes", "memo", "notepad", "android.keep") to LineIcon.NOTE,
        listOf("documentsui", "filemanager", "myfiles", "files") to LineIcon.FILES,
        listOf("wallet") to LineIcon.WALLET,
        listOf("youtube", "video", "vlc") to LineIcon.VIDEO
    )

    fun resolve(packageName: String): LineIcon? {
        val name = packageName.lowercase()
        return rules.firstOrNull { (keys, _) -> keys.any { it in name } }?.second
    }

    fun categoryOf(systemCategory: Int, icon: LineIcon?): AppCategory {
        when (systemCategory) {
            ApplicationInfo.CATEGORY_SOCIAL -> return AppCategory.SOCIAL
            ApplicationInfo.CATEGORY_AUDIO,
            ApplicationInfo.CATEGORY_VIDEO,
            ApplicationInfo.CATEGORY_IMAGE,
            ApplicationInfo.CATEGORY_GAME -> return AppCategory.MEDIA
            ApplicationInfo.CATEGORY_PRODUCTIVITY,
            ApplicationInfo.CATEGORY_MAPS,
            ApplicationInfo.CATEGORY_NEWS -> return AppCategory.PRODUCTIVITY
        }
        return when (icon) {
            LineIcon.PHONE, LineIcon.MESSAGE, LineIcon.BROWSER -> AppCategory.SOCIAL
            LineIcon.GALLERY, LineIcon.CAMERA, LineIcon.MUSIC, LineIcon.VIDEO -> AppCategory.MEDIA
            LineIcon.CLOCK, LineIcon.CALENDAR, LineIcon.CALCULATOR, LineIcon.MAP, LineIcon.SETTINGS,
            LineIcon.WALLET, LineIcon.FILES, LineIcon.NOTE, LineIcon.WEATHER -> AppCategory.PRODUCTIVITY
            else -> AppCategory.OTHER
        }
    }
}
