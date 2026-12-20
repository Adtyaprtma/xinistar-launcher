package com.xinistar.launcher.data

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.ImageBitmap
import com.xinistar.launcher.ui.icons.Glyph

/** Kategori untuk chip filter di App Drawer. */
enum class AppCategory { Produktivitas, Sosial, Media }

/**
 * Satu aplikasi yang bisa diluncurkan.
 * [glyph] != null berarti aplikasi ini punya padanan ikon garis Xinistar; selain itu ikon aslinya dipakai.
 */
@Immutable
data class AppInfo(
    val packageName: String,
    val label: String,
    val icon: ImageBitmap,
    val glyph: Glyph? = null,
    val category: AppCategory? = null
)
