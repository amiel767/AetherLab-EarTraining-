package com.eartraining.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eartraining.ui.theme.EarTheme

private val nodeX = listOf(0.24f, 0.52f, 0.30f, 0.64f, 0.42f)
private val nodeY = listOf(0.08f, 0.27f, 0.46f, 0.65f, 0.84f)
private val nodeLabels = listOf("Listen", "Name", "Distance", "Timbre", "Boss")

@Composable
fun LessonPath(
    completedLessons: Int,
    modifier: Modifier = Modifier,
    onCurrent: () -> Unit = {},
) {
    val colors = EarTheme.colors
    val typography = EarTheme.typography
    val current = completedLessons.coerceIn(0, nodeLabels.lastIndex)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(342.dp)
            .testTag("lesson_path"),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val points = nodeX.indices.map { index ->
                Offset(size.width * nodeX[index], size.height * nodeY[index])
            }
            fun buildPath(last: Int): Path = Path().apply {
                moveTo(points[0].x, points[0].y)
                for (i in 1..last) {
                    val a = points[i - 1]
                    val b = points[i]
                    val midY = (a.y + b.y) / 2f
                    cubicTo(a.x, midY, b.x, midY, b.x, b.y)
                }
            }
            drawPath(
                path = buildPath(points.lastIndex),
                color = colors.hairline,
                style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round),
            )
            if (current > 0) {
                drawPath(
                    path = buildPath(current),
                    color = colors.accentSage,
                    style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round),
                )
            }
        }

        repeat(nodeLabels.size) { index ->
            val state = when {
                index < current -> NodeState.Completed
                index == current -> NodeState.Current
                else -> NodeState.Locked
            }
            val isTrophy = index == nodeLabels.lastIndex
            val nodeSize = if (state == NodeState.Current) 62.dp else 54.dp
            val centerX = maxWidth * nodeX[index]
            val centerY = maxHeight * nodeY[index]

            if (state == NodeState.Current) {
                Box(
                    modifier = Modifier
                        .offset(x = centerX + nodeSize / 2 + 6.dp, y = centerY - 12.dp)
                        .width(58.dp)
                        .clip(RoundedCornerShape(50))
                        .background(colors.accentAmber)
                        .clickable(onClick = onCurrent)
                        .testTag("path_start_tooltip"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "START",
                        modifier = Modifier,
                        style = typography.monoBadge.copy(fontSize = 8.sp),
                        color = colors.onAccentAmber,
                    )
                }
            }

            Box(
                modifier = Modifier
                    .offset(x = centerX - nodeSize / 2, y = centerY - nodeSize / 2)
                    .size(nodeSize)
                    .then(
                        if (state == NodeState.Current) {
                            Modifier.border(3.dp, colors.accentAmber, CircleShape)
                        } else {
                            Modifier
                        }
                    )
                    .clip(CircleShape)
                    .background(
                        when {
                            state == NodeState.Current -> colors.accentBlue
                            state == NodeState.Completed -> colors.accentSage
                            isTrophy -> colors.accentAmber.copy(alpha = 0.35f)
                            else -> colors.surface2
                        }
                    )
                    .then(
                        if (state == NodeState.Current) {
                            Modifier.clickable(onClick = onCurrent).testTag("path_current")
                        } else {
                            Modifier.testTag("path_node_$index")
                        }
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = when {
                        state == NodeState.Completed -> "✓"
                        state == NodeState.Current -> "★"
                        isTrophy -> "♛"
                        else -> "•"
                    },
                    style = typography.titleMedium,
                    color = when {
                        state == NodeState.Current -> colors.onAccentBlue
                        state == NodeState.Completed -> colors.onAccentSage
                        isTrophy -> colors.accentAmber
                        else -> colors.textMuted
                    },
                )
            }

            Text(
                text = nodeLabels[index],
                modifier = Modifier
                    .offset(x = centerX - 35.dp, y = centerY + nodeSize / 2 + 3.dp)
                    .width(70.dp),
                style = typography.monoBadge.copy(fontSize = 8.sp),
                color = if (state == NodeState.Current) colors.textPrimary else colors.textMuted,
                textAlign = TextAlign.Center,
            )
        }
    }
}

private enum class NodeState { Completed, Current, Locked }
