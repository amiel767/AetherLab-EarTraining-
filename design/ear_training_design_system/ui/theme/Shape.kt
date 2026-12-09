package com.eartraining.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class EarSpacing(
    val xxs: Dp = 4.dp,
    val xs: Dp = 8.dp,
    val sm: Dp = 12.dp,
    val md: Dp = 16.dp,
    val lg: Dp = 24.dp,
    val xl: Dp = 32.dp,
    val xxl: Dp = 48.dp,
    val minTouchTarget: Dp = 48.dp
)

@Immutable
data class EarShapes(
    val containerLarge: RoundedCornerShape = RoundedCornerShape(24.dp),
    val cardMedium: RoundedCornerShape = RoundedCornerShape(16.dp),
    val controlSmall: RoundedCornerShape = RoundedCornerShape(12.dp),
    val pill: RoundedCornerShape = RoundedCornerShape(50),
)

/**
 * Nested radius math: R_inner = max(0, R_outer - padding)
 * Prevents awkward visual gaps inside padded containers.
 */
fun nestedCornerRadius(outerRadius: Dp, padding: Dp): Dp =
    (outerRadius - padding).coerceAtLeast(0.dp)

fun EarShapes.toMaterialShapes(): Shapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = controlSmall,
    medium = cardMedium,
    large = containerLarge,
    extraLarge = RoundedCornerShape(28.dp)
)

val LocalEarSpacing = staticCompositionLocalOf { EarSpacing() }
val LocalEarShapes = staticCompositionLocalOf { EarShapes() }
