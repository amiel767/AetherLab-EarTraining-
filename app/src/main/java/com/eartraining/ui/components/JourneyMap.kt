package com.eartraining.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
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

private val nodeX = listOf(0.28f, 0.64f, 0.36f, 0.68f, 0.42f)
private val nodeY = listOf(0.11f, 0.28f, 0.47f, 0.65f, 0.82f)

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
            .background(Brush.verticalGradient(listOf(colors.surface1, colors.well)))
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

            listOf(
                0.07f to 0.10f, 0.19f to 0.18f, 0.39f to 0.07f, 0.55f to 0.14f,
                0.77f to 0.08f, 0.91f to 0.20f, 0.14f to 0.34f, 0.86f to 0.36f,
            ).forEach { (x, y) ->
                drawCircle(
                    color = colors.textPrimary.copy(alpha = 0.22f),
                    radius = 1.2.dp.toPx(),
                    center = Offset(size.width * x, size.height * y),
                )
            }

            val ridge = Path().apply {
                moveTo(0f, size.height * 0.34f)
                lineTo(size.width * 0.12f, size.height * 0.26f)
                lineTo(size.width * 0.22f, size.height * 0.32f)
                lineTo(size.width * 0.38f, size.height * 0.21f)
                lineTo(size.width * 0.52f, size.height * 0.30f)
                lineTo(size.width * 0.68f, size.height * 0.23f)
                lineTo(size.width * 0.82f, size.height * 0.31f)
                lineTo(size.width, size.height * 0.24f)
                lineTo(size.width, size.height * 0.39f)
                lineTo(0f, size.height * 0.39f)
                close()
            }
            drawPath(ridge, colors.surface2.copy(alpha = 0.24f))

            val horizon = size.height * 0.18f
            val vanish = Offset(size.width * 0.5f, horizon)
            for (i in 0..6) {
                drawLine(
                    color = colors.hairline.copy(alpha = 0.16f),
                    start = Offset(size.width * i / 6f, size.height),
                    end = vanish,
                    strokeWidth = 1.dp.toPx(),
                )
            }
            for (i in 0..5) {
                val t = i / 5f
                val y = horizon + (size.height - horizon) * t * t
                val curve = Path().apply {
                    moveTo(0f, y)
                    quadraticTo(size.width / 2f, y - 8.dp.toPx() * (1f - t), size.width, y)
                }
                drawPath(
                    path = curve,
                    color = colors.hairline.copy(alpha = 0.12f),
                    style = Stroke(width = 1.dp.toPx()),
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    rotationX = 10f
                    cameraDistance = 22f * density
                    transformOrigin = TransformOrigin(0.5f, 0.5f)
                },
        ) {
            Canvas(Modifier.fillMaxSize()) {
                fun nodeSize(index: Int): Dp = when {
                    index == currentIndex -> 64.dp
                    levels[index].kind == JourneyLevelKind.Boss -> 58.dp
                    else -> 52.dp
                }

                val points = levels.mapIndexed { index, _ ->
                    Offset(
                        size.width * nodeX[index % nodeX.size],
                        size.height * nodeY[index % nodeY.size],
                    )
                }
                fun buildPath(last: Int): Path = Path().apply {
                    if (last <= 0) return@apply
                    moveTo(points[0].x, points[0].y)
                    for (i in 1..last) {
                        val a = points[i - 1]
                        val b = points[i]
                        val midY = (a.y + b.y) / 2f
                        cubicTo(a.x, midY, b.x, midY, b.x, b.y)
                    }
                }
                val last = points.lastIndex
                val allPath = buildPath(last)

                // Route: a deep base, a raised surface, then a dashed future track.
                drawPath(
                    path = allPath,
                    color = colors.bgCanvasBottom.copy(alpha = 0.88f),
                    style = Stroke(width = 26.dp.toPx(), cap = StrokeCap.Round),
                )
                drawPath(
                    path = allPath,
                    color = colors.surface2,
                    style = Stroke(width = 19.dp.toPx(), cap = StrokeCap.Round),
                )
                drawPath(
                    path = allPath,
                    color = colors.hairline,
                    style = Stroke(width = 9.dp.toPx(), cap = StrokeCap.Round),
                )
                drawPath(
                    path = allPath,
                    color = colors.textMuted.copy(alpha = 0.5f),
                    style = Stroke(
                        width = 2.dp.toPx(),
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(
                            floatArrayOf(8.dp.toPx(), 9.dp.toPx())
                        ),
                    ),
                )
                if (completedCount >= 2) {
                    val completedPath = buildPath((completedCount - 1).coerceIn(1, last))
                    drawPath(
                        path = completedPath,
                        color = colors.accentSage.copy(alpha = 0.2f),
                        style = Stroke(width = 20.dp.toPx(), cap = StrokeCap.Round),
                    )
                    drawPath(
                        path = completedPath,
                        color = colors.accentSage,
                        style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round),
                    )
                }

                points.forEachIndexed { index, point ->
                    val sizeDp = nodeSize(index)
                    val radius = sizeDp.toPx() / 2f
                    val platformWidth = 100.dp.toPx()
                    val platformHeight = 22.dp.toPx()
                    val platformTop = point.y + radius + 3.dp.toPx()
                    val left = point.x - platformWidth / 2f
                    val completed = index < completedCount
                    val current = index == currentIndex
                    val boss = levels[index].kind == JourneyLevelKind.Boss
                    val rim = when {
                        completed -> colors.accentSage.copy(alpha = 0.7f)
                        current -> colors.accentAmber.copy(alpha = 0.9f)
                        boss -> colors.accentAmber.copy(alpha = 0.55f)
                        else -> colors.hairline.copy(alpha = 0.7f)
                    }

                    if (current) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    colors.accentAmber.copy(alpha = 0.24f),
                                    colors.accentAmber.copy(alpha = 0f),
                                ),
                                center = point,
                                radius = 78.dp.toPx(),
                            ),
                            radius = 78.dp.toPx(),
                            center = point,
                        )
                    }

                    drawOval(
                        color = Color.Black.copy(alpha = 0.35f),
                        topLeft = Offset(left + 7.dp.toPx(), platformTop + 12.dp.toPx()),
                        size = Size(platformWidth, platformHeight),
                    )
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            listOf(colors.surface2, colors.surface1),
                            startY = platformTop,
                            endY = platformTop + platformHeight + 10.dp.toPx(),
                        ),
                        topLeft = Offset(left, platformTop + 5.dp.toPx()),
                        size = Size(platformWidth, platformHeight + 10.dp.toPx()),
                        cornerRadius = CornerRadius(platformHeight / 2f),
                    )
                    drawOval(
                        brush = Brush.verticalGradient(
                            listOf(colors.surface3, colors.surface2),
                            startY = platformTop,
                            endY = platformTop + platformHeight,
                        ),
                        topLeft = Offset(left, platformTop),
                        size = Size(platformWidth, platformHeight),
                    )
                    drawOval(
                        color = rim,
                        topLeft = Offset(left, platformTop),
                        size = Size(platformWidth, platformHeight),
                        style = Stroke(width = 1.4.dp.toPx()),
                    )
                }
            }

            levels.forEachIndexed { index, level ->
                val completed = index < completedCount
                val current = index == currentIndex
                val locked = !completed && !current
                val isBoss = level.kind == JourneyLevelKind.Boss
                val sizeDp = when {
                    current -> 64.dp
                    isBoss -> 58.dp
                    else -> 52.dp
                }
                val centerX = this@BoxWithConstraints.maxWidth * nodeX[index % nodeX.size]
                val centerY = this@BoxWithConstraints.maxHeight * nodeY[index % nodeY.size]
                val rim = when {
                    completed -> colors.onAccentSage.copy(alpha = 0.4f)
                    current -> colors.onAccentBlue.copy(alpha = 0.5f)
                    isBoss -> colors.accentAmber.copy(alpha = 0.7f)
                    else -> colors.hairline
                }
                val brush = when {
                    completed -> Brush.radialGradient(
                        listOf(colors.accentSage, colors.accentSage.copy(alpha = 0.68f)),
                    )
                    current -> Brush.radialGradient(
                        listOf(colors.accentBlue, colors.accentTeal.copy(alpha = 0.8f)),
                    )
                    isBoss -> Brush.radialGradient(
                        listOf(colors.accentAmber.copy(alpha = 0.6f), colors.surface2),
                    )
                    else -> Brush.radialGradient(
                        listOf(colors.surface2, colors.surface1),
                    )
                }

                if (current) {
                    Box(
                        modifier = Modifier
                            .offset(x = centerX + sizeDp / 2 + 5.dp, y = centerY - 15.dp)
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
                        .offset(x = centerX - sizeDp / 2, y = centerY - sizeDp / 2)
                        .size(sizeDp)
                        .graphicsLayer {
                            if (current) {
                                scaleX = pulse
                                scaleY = pulse
                                rotationZ = -2f
                            }
                        }
                        .shadow(
                            elevation = if (current) 20.dp else 10.dp,
                            shape = CircleShape,
                            ambientColor = colors.bgCanvasBottom,
                            spotColor = colors.bgCanvasBottom,
                        )
                        .clip(CircleShape)
                        .background(brush = brush, shape = CircleShape)
                        .border(1.5.dp, rim, CircleShape)
                        .clickable { onLevelClick(level) }
                        .testTag("level_$index"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = when {
                            completed -> "✓"
                            current -> "★"
                            isBoss -> "♛"
                            else -> "◇"
                        },
                        style = typography.titleMedium.copy(
                            fontSize = if (current) 27.sp else 21.sp,
                        ),
                        color = when {
                            completed -> colors.onAccentSage
                            current -> colors.onAccentBlue
                            isBoss -> colors.onAccentAmber
                            else -> colors.textMuted.copy(alpha = 0.8f)
                        },
                    )
                }

                Text(
                    text = level.title,
                    modifier = Modifier
                        .offset(x = centerX - 50.dp, y = centerY + sizeDp / 2 + 6.dp)
                        .width(100.dp),
                    style = typography.monoBadge.copy(fontSize = 9.sp),
                    color = when {
                        current -> colors.textPrimary
                        completed -> colors.accentSage
                        locked -> colors.textMuted.copy(alpha = 0.72f)
                        else -> colors.textSecondary
                    },
                    textAlign = TextAlign.Center,
                )
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 14.dp, end = 14.dp)
                .clip(RoundedCornerShape(50))
                .background(colors.bgCanvas.copy(alpha = 0.5f))
                .padding(horizontal = 10.dp, vertical = 6.dp)
                .testTag("journey_progress"),
        ) {
            Column(horizontalAlignment = Alignment.End) {
                Text("JOURNEY", style = typography.monoBadge.copy(fontSize = 8.sp), color = colors.textMuted)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "$completedCount",
                        style = typography.titleMedium,
                        color = colors.accentSage,
                    )
                    Text(
                        " / ${levels.size}",
                        style = typography.bodyMedium,
                        color = colors.textSecondary,
                    )
                }
            }
        }
    }
}
