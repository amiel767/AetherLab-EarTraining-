package com.eartraining.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eartraining.ui.home.JourneyLevel
import com.eartraining.ui.home.JourneyLevelKind
import com.eartraining.ui.theme.EarTheme

private val nodeX = listOf(0.26f, 0.62f, 0.34f, 0.68f, 0.46f)
private val nodeY = listOf(0.10f, 0.28f, 0.48f, 0.68f, 0.87f)

@Composable
fun JourneyMap(
    levels: List<JourneyLevel>,
    completedCount: Int,
    currentIndex: Int,
    onLevelClick: (JourneyLevel) -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 390.dp,
) {
    val colors = EarTheme.colors
    val typography = EarTheme.typography
    val density = LocalDensity.current.density
    val reducedMotion = EarTheme.reducedMotion
    val pulse = if (reducedMotion) {
        1f
    } else {
        val transition = rememberInfiniteTransition(label = "journeyPulse")
        val value by transition.animateFloat(
            initialValue = 1f,
            targetValue = 1.035f,
            animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
            label = "journeyPulseScale",
        )
        value
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.verticalGradient(
                    listOf(colors.surface1, colors.well),
                )
            )
            .testTag("journey_map"),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(colors.surface1, colors.bgCanvasBottom),
                    startY = 0f,
                    endY = size.height,
                )
            )
            val horizon = size.height * 0.16f
            val vanish = Offset(size.width * 0.5f, horizon)
            for (i in 0..6) {
                val x = size.width * i / 6f
                drawLine(
                    color = colors.hairline.copy(alpha = 0.18f),
                    start = Offset(x, size.height),
                    end = vanish,
                    strokeWidth = 1.dp.toPx(),
                )
            }
            for (i in 0..5) {
                val y = horizon + (size.height - horizon) * (i / 5f).let { it * it }
                drawLine(
                    color = colors.hairline.copy(alpha = 0.14f),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx(),
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    rotationX = 12f
                    cameraDistance = 22f * density
                    transformOrigin = TransformOrigin(0.5f, 0.52f)
                },
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val points = levels.mapIndexed { index, _ ->
                    Offset(
                        size.width * nodeX[index % nodeX.size],
                        size.height * nodeY[index % nodeY.size],
                    )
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
                val last = points.lastIndex
                drawPath(
                    path = buildPath(last),
                    color = colors.bgCanvasBottom.copy(alpha = 0.9f),
                    style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round),
                )
                drawPath(
                    path = buildPath(last),
                    color = colors.hairline,
                    style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round),
                )
                if (completedCount > 0) {
                    drawPath(
                        path = buildPath((completedCount - 1).coerceIn(0, last)),
                        color = colors.accentSage,
                        style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round),
                    )
                }
                points.forEachIndexed { index, point ->
                    if (index == currentIndex) {
                        drawCircle(
                            color = colors.accentAmber.copy(alpha = 0.12f),
                            radius = 48.dp.toPx(),
                            center = point,
                        )
                    }
                    drawOval(
                        color = colors.bgCanvasBottom.copy(alpha = 0.55f),
                        topLeft = Offset(point.x - 34.dp.toPx(), point.y + 22.dp.toPx()),
                        size = Size(68.dp.toPx(), 18.dp.toPx()),
                    )
                    drawRoundRect(
                        color = colors.surface2.copy(alpha = if (index > currentIndex) 0.55f else 0.95f),
                        topLeft = Offset(point.x - 38.dp.toPx(), point.y + 18.dp.toPx()),
                        size = Size(76.dp.toPx(), 12.dp.toPx()),
                        cornerRadius = CornerRadius(8.dp.toPx()),
                    )
                }
            }

            levels.forEachIndexed { index, level ->
                val completed = index < completedCount
                val current = index == currentIndex
                val locked = !completed && !current
                val isBoss = level.kind == JourneyLevelKind.Boss
                val nodeSize = when {
                    current -> 68.dp
                    isBoss -> 64.dp
                    else -> 56.dp
                }
                val centerX = this@BoxWithConstraints.maxWidth * nodeX[index % nodeX.size]
                val centerY = this@BoxWithConstraints.maxHeight * nodeY[index % nodeY.size]

                if (current) {
                    Box(
                        modifier = Modifier
                            .offset(x = centerX + nodeSize / 2 + 6.dp, y = centerY - 14.dp)
                            .width(62.dp)
                            .clip(RoundedCornerShape(50))
                            .background(colors.accentAmber)
                            .clickable { onLevelClick(level) }
                            .testTag("level_start_chip"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            "START",
                            style = typography.monoBadge.copy(fontSize = 8.sp),
                            color = colors.onAccentAmber,
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .offset(x = centerX - nodeSize / 2, y = centerY - nodeSize / 2)
                        .size(nodeSize)
                        .graphicsLayer {
                            if (current) {
                                scaleX = pulse
                                scaleY = pulse
                            }
                        }
                        .shadow(
                            elevation = if (current) 18.dp else 8.dp,
                            shape = CircleShape,
                            ambientColor = colors.bgCanvasBottom,
                            spotColor = colors.bgCanvasBottom,
                        )
                        .clip(CircleShape)
                        .background(
                            when {
                                completed -> colors.accentSage
                                current -> colors.accentBlue
                                isBoss -> colors.accentAmber.copy(alpha = 0.38f)
                                else -> colors.surface2
                            }
                        )
                        .clickable { onLevelClick(level) }
                        .testTag("level_$index"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = when {
                            completed -> "✓"
                            current -> "★"
                            isBoss -> "♛"
                            else -> "•"
                        },
                        style = typography.titleMedium,
                        color = when {
                            completed -> colors.onAccentSage
                            current -> colors.onAccentBlue
                            isBoss -> colors.accentAmber
                            else -> colors.textMuted
                        },
                    )
                }

                Text(
                    text = level.title,
                    modifier = Modifier
                        .offset(x = centerX - 40.dp, y = centerY + nodeSize / 2 + 4.dp)
                        .width(80.dp),
                    style = typography.monoBadge.copy(fontSize = 9.sp),
                    color = when {
                        current -> colors.textPrimary
                        locked -> colors.textMuted.copy(alpha = 0.72f)
                        else -> colors.textSecondary
                    },
                    textAlign = TextAlign.Center,
                )
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 16.dp, bottom = 14.dp)
                .clip(RoundedCornerShape(50))
                .background(colors.bgCanvas.copy(alpha = 0.55f))
                .padding(horizontal = 10.dp, vertical = 5.dp),
        ) {
            Text("INTERVAL WORLD", style = typography.monoBadge.copy(fontSize = 9.sp), color = colors.accentAmber)
        }
    }
}
