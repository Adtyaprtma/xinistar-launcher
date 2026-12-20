package com.xinistar.launcher.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** Kecepatan (fraksi layar / detik) di atas ini dianggap fling. */
private const val FLING_VELOCITY = 1.2f

/**
 * Posisi App Drawer: 0f = tertutup, 1f = terbuka penuh.
 * `progress` hanya dibaca di fase layout/draw (offset, graphicsLayer, drawBehind)
 * sehingga drag tidak memicu recomposition per frame.
 */
@Stable
class DrawerState(private val scope: CoroutineScope) {
    var progress by mutableFloatStateOf(0f)
        private set

    private var job: Job? = null

    /** delta dalam fraksi layar; positif = membuka. */
    fun dragBy(delta: Float) {
        job?.cancel()
        progress = (progress + delta).coerceIn(0f, 1f)
    }

    /** velocity dalam fraksi layar / detik; positif = membuka. */
    fun settle(velocity: Float = 0f) {
        val target = when {
            velocity > FLING_VELOCITY -> 1f
            velocity < -FLING_VELOCITY -> 0f
            progress > 0.5f -> 1f
            else -> 0f
        }
        animateTo(target, velocity)
    }

    fun open() = animateTo(1f)
    fun close() = animateTo(0f)

    private fun animateTo(target: Float, velocity: Float = 0f) {
        job?.cancel()
        job = scope.launch {
            animate(
                initialValue = progress,
                targetValue = target,
                initialVelocity = velocity,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            ) { value, _ -> progress = value.coerceIn(0f, 1f) }
        }
    }
}

@Composable
fun rememberDrawerState(): DrawerState {
    val scope = rememberCoroutineScope()
    return remember { DrawerState(scope) }
}
