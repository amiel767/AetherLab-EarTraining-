package com.eartraining.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import com.eartraining.ui.theme.EarTheme

enum class EarButtonTone { PrimaryBrass, SecondaryTeal, SubtleSurface }

@Composable
fun EarTactileButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tone: EarButtonTone = EarButtonTone.PrimaryBrass,
    enabled: Boolean = true,
    isPlaying: Boolean = false,
) {
    val colors = EarTheme.colors
    val motion = EarTheme.motion
    val reducedMotion = EarTheme.reducedMotion
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val targetScale = when {
        !enabled || reducedMotion -> 1f
        isPressed -> motion.pressScale
        else -> 1f
    }
    val scale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = motion.snappySpec(motion.tactilePressMs),
        label = "tactileScale"
    )

    val containerColor by animateColorAsState(
        targetValue = when {
            !enabled -> colors.surface2
            isPlaying -> colors.accentTeal
            tone == EarButtonTone.PrimaryBrass -> colors.accentBrass
            tone == EarButtonTone.SecondaryTeal -> colors.accentTeal
            else -> colors.surface3
        },
        animationSpec = motion.snappySpec(),
        label = "buttonBg"
    )

    val contentColor = when {
        !enabled -> colors.textMuted
        isPlaying -> colors.onAccentTeal
        tone == EarButtonTone.PrimaryBrass -> colors.onAccentBrass
        tone == EarButtonTone.SecondaryTeal -> colors.onAccentTeal
        else -> colors.textPrimary
    }

    Row(
        modifier = modifier
            .defaultMinSize(minHeight = EarTheme.spacing.minTouchTarget)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(EarTheme.shapes.controlSmall)
            .background(containerColor)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = interactionSource,
                indication = null
            ) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(horizontal = EarTheme.spacing.lg, vertical = EarTheme.spacing.sm),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = EarTheme.typography.labelLarge,
            color = contentColor
        )
    }
}
