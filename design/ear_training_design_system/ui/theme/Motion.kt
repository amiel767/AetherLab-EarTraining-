package com.eartraining.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp

@Immutable
data class EarMotion(
    // Emil Kowalski rule: never use ease-in for UI; use punchy ease-out
    val snappyEaseOut: CubicBezierEasing = CubicBezierEasing(0.23f, 1f, 0.32f, 1f),
    val tactilePressMs: Int = 80,
    val microInteractionMs: Int = 140,
    val stateTransitionMs: Int = 180,
    val pressScale: Float = 0.965f,
) {
    fun <T> snappySpec(durationMs: Int = microInteractionMs): FiniteAnimationSpec<T> =
        tween(durationMillis = durationMs, easing = snappyEaseOut)

    // Signature organic bubble spring for tab bar & mascot morphing (Section 40.2)
    fun <T> organicBubbleSpring(): FiniteAnimationSpec<T> =
        spring(
            dampingRatio = 0.78f,
            stiffness = 420f
        )

    fun dpBubbleSpring(): FiniteAnimationSpec<Dp> =
        spring(
            dampingRatio = 0.76f,
            stiffness = Spring.StiffnessMediumLow
        )
}

val LocalEarMotion = staticCompositionLocalOf { EarMotion() }
val LocalReducedMotion = staticCompositionLocalOf { false }
