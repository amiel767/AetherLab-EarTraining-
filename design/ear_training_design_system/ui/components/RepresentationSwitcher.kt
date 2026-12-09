package com.eartraining.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.eartraining.ui.theme.EarTheme

/**
 * Customizable musical representations (Section 21).
 * Switching does not reset or alter the active exercise stimulus.
 */
enum class MusicalRepresentation(val label: String) {
    NOTE_CIRCLE("Note circle"),
    KEYBOARD("Keyboard"),
    NOTE_NAMES("Names"),
    STAFF("Staff"),
    DEGREES("Degrees"),
    INTERVALS("Intervals")
}

@Composable
fun RepresentationSwitcher(
    selected: MusicalRepresentation,
    available: List<MusicalRepresentation> = MusicalRepresentation.entries,
    onSelect: (MusicalRepresentation) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = EarTheme.colors
    val motion = EarTheme.motion

    Row(
        modifier = modifier
            .clip(EarTheme.shapes.pill)
            .background(colors.surface1)
            .horizontalScroll(rememberScrollState())
            .padding(EarTheme.spacing.xxs),
        horizontalArrangement = Arrangement.spacedBy(EarTheme.spacing.xxs),
        verticalAlignment = Alignment.CenterVertically
    ) {
        available.forEach { rep ->
            val isSelected = rep == selected
            val bgColor by animateColorAsState(
                targetValue = if (isSelected) colors.accentSage else colors.surface1,
                animationSpec = motion.snappySpec(),
                label = "repBg"
            )
            val textColor = if (isSelected) colors.onAccentSage else colors.textSecondary

            Box(
                modifier = Modifier
                    .defaultMinSize(minHeight = 36.dp)
                    .clip(EarTheme.shapes.pill)
                    .background(bgColor)
                    .clickable(role = Role.RadioButton) { onSelect(rep) }
                    .padding(horizontal = EarTheme.spacing.sm, vertical = EarTheme.spacing.xs),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = rep.label,
                    style = EarTheme.typography.labelSmall,
                    color = textColor
                )
            }
        }
    }
}
