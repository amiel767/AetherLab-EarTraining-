package com.eartraining.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eartraining.ui.theme.EarTheme

private val DockHeight = 64.dp
private val DockInset = 6.dp
private val ActiveWidth = 108.dp

@Composable
fun AetherBottomBar(
    selectedTab: AppTab,
    onTabSelected: (AppTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = EarTheme.colors
    val spacing = EarTheme.spacing
    val motion = EarTheme.motion
    val dockShape = RoundedCornerShape(24.dp)
    val capsuleShape = RoundedCornerShape(50)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = spacing.md, vertical = spacing.xs)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(DockHeight)
                .clip(dockShape)
                .background(colors.surface1)
                .border(1.dp, colors.hairline, dockShape)
                .testTag("bottom_bar")
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(DockInset)
            ) {
                val otherWidth = ((maxWidth - ActiveWidth) /
                    (AppTab.entries.size - 1)).coerceAtLeast(0.dp)
                val widthSpec: FiniteAnimationSpec<Dp> = if (EarTheme.reducedMotion) {
                    snap()
                } else {
                    spring(dampingRatio = 0.88f, stiffness = 320f)
                }
                val targetWidths = AppTab.entries.map { tab ->
                    if (tab == selectedTab) ActiveWidth else otherWidth
                }
                val widths = AppTab.entries.mapIndexed { index, tab ->
                    animateDpAsState(
                        targetValue = targetWidths[index],
                        animationSpec = widthSpec,
                        label = "tabWidth_${tab.name}",
                    )
                }
                val capsuleOffset by animateDpAsState(
                    targetValue = targetWidths
                        .take(selectedTab.ordinal)
                        .fold(0.dp) { offset, width -> offset + width },
                    animationSpec = widthSpec,
                    label = "capsuleOffset",
                )
                val capsuleWidth by animateDpAsState(
                    targetValue = targetWidths[selectedTab.ordinal],
                    animationSpec = widthSpec,
                    label = "capsuleWidth",
                )

                Box(
                    modifier = Modifier
                        .offset(x = capsuleOffset)
                        .width(capsuleWidth)
                        .fillMaxHeight()
                        .clip(capsuleShape)
                        .background(colors.accentBlue)
                        .testTag("tab_capsule")
                )

                Row(modifier = Modifier.fillMaxSize()) {
                    AppTab.entries.forEachIndexed { index, tab ->
                        val selected = tab == selectedTab
                        val label = stringResource(tab.labelRes)
                        val tint by animateColorAsState(
                            targetValue = if (selected) colors.onAccentBlue else colors.textMuted,
                            animationSpec = motion.snappySpec(motion.microInteractionMs),
                            label = "tabTint_${tab.name}",
                        )

                        Row(
                            modifier = Modifier
                                .width(widths[index].value)
                                .fillMaxHeight()
                                .clipToBounds()
                                .testTag("tab_${tab.name}")
                                .selectable(
                                    selected = selected,
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    role = Role.Tab,
                                    onClick = { onTabSelected(tab) },
                                )
                                .semantics { contentDescription = label },
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                painter = painterResource(tab.iconRes),
                                contentDescription = null,
                                tint = tint,
                                modifier = Modifier.size(20.dp),
                            )
                            AnimatedVisibility(
                                visible = selected,
                                enter = fadeIn(tween(120)) + expandHorizontally(
                                    animationSpec = tween(180, easing = motion.snappyEaseOut),
                                    expandFrom = Alignment.Start,
                                ),
                                exit = fadeOut(tween(80)) + shrinkHorizontally(
                                    animationSpec = tween(120, easing = motion.snappyEaseOut),
                                    shrinkTowards = Alignment.Start,
                                ),
                            ) {
                                Text(
                                    text = label,
                                    color = tint,
                                    style = EarTheme.typography.labelSmall.copy(
                                        letterSpacing = 0.sp,
                                        fontSize = 11.sp,
                                    ),
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(start = 6.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
