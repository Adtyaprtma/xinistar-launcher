package com.glasslauncher.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

/** Spacing token: gutter-* / section / page-margin. */
object Gutter {
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 24.dp
    val section = 32.dp
    val pageMargin = 20.dp
}

/** Radius token: sm 8 · DEFAULT 12 · md 16 · lg 24 · xl 32 · full. */
object SuryaShapes {
    val sm = RoundedCornerShape(8.dp)
    val default = RoundedCornerShape(12.dp)
    val md = RoundedCornerShape(16.dp)
    val lg = RoundedCornerShape(24.dp)
    val xl = RoundedCornerShape(32.dp)
    val full = RoundedCornerShape(percent = 50)
    val sheet = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
}

/** Motion token: state-change 100ms · surface-enter 250ms · surface-exit 150ms. */
object Motion {
    const val StateChangeMs = 100
    const val SurfaceEnterMs = 250
    const val SurfaceExitMs = 150
    val StateChange = CubicBezierEasing(0f, 0f, 0.58f, 1f)
    val SurfaceEnter = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    val SurfaceExit = CubicBezierEasing(0.3f, 0f, 1f, 1f)
}
