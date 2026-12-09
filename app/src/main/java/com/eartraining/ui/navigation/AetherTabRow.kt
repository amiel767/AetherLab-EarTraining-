package com.eartraining.ui.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eartraining.ui.theme.EarTheme

@Composable
fun AetherTabRow(
    selectedTab: AppTab,
    onTabSelected: (AppTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = EarTheme.colors
    val spacing = EarTheme.spacing
    val motion = EarTheme.motion
    val horizontalPadding = spacing.xs
    val indicatorWidth = spacing.lg
    val indicatorHeight = 2.dp

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(spacing.xxl)
    ) {
        val tabWidth = (maxWidth - horizontalPadding * 2) / AppTab.entries.size.toFloat()
        val indicatorTarget = horizontalPadding +
            tabWidth * selectedTab.ordinal +
            (tabWidth - indicatorWidth) / 2
        val indicatorOffset by animateDpAsState(
            targetValue = indicatorTarget,
            animationSpec = if (EarTheme.reducedMotion) {
                snap()
            } else {
                motion.organicBubbleSpring()
            },
            label = "tabIndicator",
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = horizontalPadding)
        ) {
            AppTab.entries.forEach { tab ->
                key(tab) {
                    val selected = tab == selectedTab
                    val labelColor by animateColorAsState(
                        targetValue = if (selected) colors.textPrimary else colors.textMuted,
                        animationSpec = motion.snappySpec(motion.stateTransitionMs),
                        label = "tabLabel",
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .testTag("tab_${tab.name}")
                            .selectable(
                                selected = selected,
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                role = Role.Tab,
                                onClick = { onTabSelected(tab) },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = tab.label,
                            color = labelColor,
                            style = EarTheme.typography.labelSmall.copy(letterSpacing = 0.sp),
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .height(1.dp)
                .background(colors.hairline)
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = indicatorOffset)
                .width(indicatorWidth)
                .height(indicatorHeight)
                .background(colors.accentBlue, RoundedCornerShape(1.dp))
        )
    }
}
