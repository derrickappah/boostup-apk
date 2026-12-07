package com.example.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer

/**
 * Emil Kowalski-inspired motion tokens for BoostUp GH.
 * - Strong ease-out for entrances & exits (never ease-in)
 * - Strong ease-in-out for on-screen morphs / tab indicators
 * - Drawer curve for bottom sheets & modals
 * - Tactile press feedback at 120ms (0.97f scale)
 */
object BoostUpMotion {
    val EaseOutStrong = CubicBezierEasing(0.23f, 1f, 0.32f, 1f)
    val EaseInOutStrong = CubicBezierEasing(0.77f, 0f, 0.175f, 1f)
    val EaseDrawer = CubicBezierEasing(0.32f, 0.72f, 0f, 1f)

    const val DURATION_PRESS_MS = 120
    const val DURATION_FAST_MS = 180
    const val DURATION_STANDARD_MS = 220
    const val DURATION_SHEET_MS = 280

    fun <T> easeOutTween(durationMillis: Int = DURATION_FAST_MS) =
        tween<T>(durationMillis = durationMillis, easing = EaseOutStrong)

    fun <T> easeInOutTween(durationMillis: Int = DURATION_STANDARD_MS) =
        tween<T>(durationMillis = durationMillis, easing = EaseInOutStrong)

    fun <T> tactileSpring() = spring<T>(
        dampingRatio = 0.78f,
        stiffness = 420f
    )
}

/**
 * Subtle, GPU-composited press feedback (scale 0.97f, 120ms ease-out).
 */
fun Modifier.tactilePress(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.97f
): Modifier = composed {
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = tween(
            durationMillis = BoostUpMotion.DURATION_PRESS_MS,
            easing = BoostUpMotion.EaseOutStrong
        ),
        label = "tactile_press_scale"
    )
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}
