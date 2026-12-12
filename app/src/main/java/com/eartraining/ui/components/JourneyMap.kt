package com.eartraining.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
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
    val reducedMotion = EarTheme.reducedMotion
    val pulse = if (reducedMotion) {
        1f
    } else {
        val transition = rememberInfiniteTransition(label = "journeyPulse")
        val value by transition.animateFloat(
            initialValue = 1f,
            targetValue = 1.04f,
            animationSpec = infiniteRepeatable(tween(1000), RepeatMode.Reverse),
            label = "journeyPulseScale",
        )
        value
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.verticalGradient(listOf(colors.surface1, colors.bgCanvasBottom)))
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
                0.06f to 0.09f, 0.18f to 0.20f, 0.37f to 0.06f, 0.57f to 0.13f,
                0.78f to 0.08f, 0.92f to 0.22f, 0.13f to 0.37f, 0.87f to 0.40f,
            ).forEach { (x, y) ->
                drawCircle(
                    color = colors.textPrimary.copy(alpha = 0.18f),
                    radius = 1.3.dp.toPx(),
                    center = Offset(size.width * x, size.height * y),
                )
            }

        }

        Canvas(Modifier.fillMaxSize()) {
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

            // Glossy trail: dark lip, raised body, light top edge.
            drawPath(
                path = allPath,
                color = colors.bgCanvasBottom.copy(alpha = 0.9f),
                style = Stroke(width = 24.dp.toPx(), cap = StrokeCap.Round),
            )
            drawPath(
                path = allPath,
                color = colors.textSecondary.copy(alpha = 0.58f),
                style = Stroke(width = 17.dp.toPx(), cap = StrokeCap.Round),
            )
            drawPath(
                path = allPath,
                color = colors.textPrimary.copy(alpha = 0.30f),
                style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round),
            )
            if (completedCount >= 2) {
                val completedPath = buildPath((completedCount - 1).coerceIn(1, last))
                drawPath(
                    path = completedPath,
                    color = colors.accentSage.copy(alpha = 0.22f),
                    style = Stroke(width = 22.dp.toPx(), cap = StrokeCap.Round),
                )
                drawPath(
                    path = completedPath,
                    color = colors.accentSage,
                    style = Stroke(width = 9.dp.toPx(), cap = StrokeCap.Round),
                )
                drawPath(
                    path = completedPath,
                    color = Color.White.copy(alpha = 0.20f),
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
                )
            }

            // Piano-roll ticks: the trail reads as keys, not a generic dashed line.
            fun pointOnSegment(a: Offset, b: Offset, t: Float): Offset {
                val midY = (a.y + b.y) / 2f
                val mt = 1f - t
                val x = a.x + (b.x - a.x) * (3f * t * t - 2f * t * t * t)
                val y = mt * mt * mt * a.y + 3f * mt * mt * t * midY +
                    3f * mt * t * t * midY + t * t * t * b.y
                return Offset(x, y)
            }
            for (i in 1..last) {
                val a = points[i - 1]
                val b = points[i]
                for (step in 1..5) {
                    val t = step / 6f
                    val p = pointOnSegment(a, b, t)
                    val q = pointOnSegment(a, b, (t + 0.01f).coerceAtMost(1f))
                    val dx = q.x - p.x
                    val dy = q.y - p.y
                    val len = kotlin.math.hypot(dx, dy).coerceAtLeast(0.001f)
                    val nx = -dy / len
                    val ny = dx / len
                    val half = 7.dp.toPx()
                    drawLine(
                        color = colors.bgCanvasBottom.copy(alpha = 0.32f),
                        start = Offset(p.x + nx * half, p.y + ny * half),
                        end = Offset(p.x - nx * half, p.y - ny * half),
                        strokeWidth = 1.2.dp.toPx(),
                    )
                }
            }

            // A compact 2.5D keyboard pedestal under the boss key.
            val keyboardWidth = 160.dp.toPx()
            val keyboardHeight = 38.dp.toPx()
            val keyboardLeft = size.width * 0.42f - keyboardWidth / 2f
            val keyboardTop = size.height * 0.80f
            val whiteKeyWidth = keyboardWidth / 5f
            drawRoundRect(
                color = colors.bgCanvasBottom.copy(alpha = 0.92f),
                topLeft = Offset(keyboardLeft, keyboardTop + 5.dp.toPx()),
                size = Size(keyboardWidth, keyboardHeight),
                cornerRadius = CornerRadius(6.dp.toPx()),
            )
            for (i in 0 until 5) {
                val left = keyboardLeft + i * whiteKeyWidth
                drawRoundRect(
                    color = colors.textPrimary.copy(alpha = 0.72f),
                    topLeft = Offset(left + 1.dp.toPx(), keyboardTop),
                    size = Size(whiteKeyWidth - 2.dp.toPx(), keyboardHeight - 5.dp.toPx()),
                    cornerRadius = CornerRadius(4.dp.toPx()),
                )
                drawRoundRect(
                    color = colors.bgCanvasBottom.copy(alpha = 0.7f),
                    topLeft = Offset(left + 1.dp.toPx(), keyboardTop),
                    size = Size(whiteKeyWidth - 2.dp.toPx(), keyboardHeight - 5.dp.toPx()),
                    cornerRadius = CornerRadius(4.dp.toPx()),
                    style = Stroke(width = 1.dp.toPx()),
                )
            }
            for (i in 1 until 5) {
                val centerX = keyboardLeft + i * whiteKeyWidth
                drawRoundRect(
                    color = colors.bgCanvasBottom,
                    topLeft = Offset(centerX - 9.dp.toPx(), keyboardTop),
                    size = Size(18.dp.toPx(), keyboardHeight * 0.56f),
                    cornerRadius = CornerRadius(3.dp.toPx()),
                )
                drawRoundRect(
                    color = colors.bgCanvasBottom.copy(alpha = 0.8f),
                    topLeft = Offset(centerX - 9.dp.toPx(), keyboardTop),
                    size = Size(18.dp.toPx(), keyboardHeight * 0.56f),
                    cornerRadius = CornerRadius(3.dp.toPx()),
                    style = Stroke(width = 1.dp.toPx()),
                )
            }

            if (currentIndex in points.indices) {
                val point = points[currentIndex]
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            colors.accentBlue.copy(alpha = 0.22f),
                            Color.Transparent,
                        ),
                        center = point,
                        radius = 92.dp.toPx(),
                    ),
                    radius = 92.dp.toPx(),
                    center = point,
                )
            }

            // Small four-point sparkles keep the stage alive without a generic grid.
            listOf(
                0.15f to 0.56f, 0.82f to 0.60f, 0.72f to 0.35f,
            ).forEach { (x, y) ->
                val c = Offset(size.width * x, size.height * y)
                val r = 5.dp.toPx()
                drawLine(colors.accentTeal.copy(alpha = 0.35f), Offset(c.x - r, c.y), Offset(c.x + r, c.y), 1.dp.toPx())
                drawLine(colors.accentTeal.copy(alpha = 0.35f), Offset(c.x, c.y - r), Offset(c.x, c.y + r), 1.dp.toPx())
            }
        }

        levels.forEachIndexed { index, level ->
            val completed = index < completedCount
            val current = index == currentIndex
            val locked = !completed && !current
            val isBoss = level.kind == JourneyLevelKind.Boss
            val sizeDp = when {
                current -> 64.dp
                isBoss -> 62.dp
                else -> 56.dp
            }
            val keyHeight = sizeDp + 12.dp
            val centerX = this@BoxWithConstraints.maxWidth * nodeX[index % nodeX.size]
            val centerY = this@BoxWithConstraints.maxHeight * nodeY[index % nodeY.size]
            val lip = 10.dp
            val topHeight = keyHeight - lip
            val face = when {
                completed -> Brush.verticalGradient(
                    listOf(lerp(colors.accentSage, Color.White, 0.20f), colors.accentSage),
                )
                current -> Brush.verticalGradient(
                    listOf(lerp(colors.accentBlue, Color.White, 0.24f), colors.accentTeal),
                )
                isBoss -> Brush.verticalGradient(
                    listOf(lerp(colors.accentAmber, Color.White, 0.18f), colors.accentAmber),
                )
                else -> Brush.verticalGradient(listOf(colors.surface3, colors.surface2))
            }
            val lipColor = when {
                completed -> lerp(colors.accentSage, colors.bgCanvasBottom, 0.58f)
                current -> lerp(colors.accentTeal, colors.bgCanvasBottom, 0.58f)
                isBoss -> lerp(colors.accentAmber, colors.bgCanvasBottom, 0.58f)
                else -> colors.surface1
            }
            val outline = when {
                completed -> lerp(colors.accentSage, colors.bgCanvasBottom, 0.42f)
                current -> lerp(colors.accentBlue, colors.bgCanvasBottom, 0.35f)
                isBoss -> lerp(colors.accentAmber, colors.bgCanvasBottom, 0.35f)
                else -> colors.hairline
            }
            val glyph = when {
                completed -> "✓"
                current -> "★"
                isBoss -> "♛"
                else -> listOf("♪", "♫", "♬", "♩", "♛")[index % 5]
            }
            val glyphColor = when {
                completed -> colors.onAccentSage
                current -> colors.onAccentBlue
                isBoss -> colors.onAccentAmber
                else -> colors.textMuted.copy(alpha = 0.8f)
            }

            if (current) {
                Box(
                    modifier = Modifier
                        .offset(x = centerX + sizeDp / 2 + 8.dp, y = centerY - 16.dp)
                        .width(70.dp)
                        .height(30.dp)
                        .shadow(8.dp, RoundedCornerShape(10.dp))
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.textPrimary)
                        .clickable { onLevelClick(level) }
                        .testTag("level_start_chip"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "START",
                        style = typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = colors.bgCanvasBottom,
                    )
                }
            }

            Box(
                modifier = Modifier
                    .offset(x = centerX - sizeDp / 2, y = centerY - keyHeight / 2)
                    .width(sizeDp)
                    .height(keyHeight)
                    .graphicsLayer {
                        if (current) {
                            scaleX = pulse
                            scaleY = pulse
                        }
                    }
                    .shadow(
                        elevation = if (current) 24.dp else 12.dp,
                        shape = RoundedCornerShape(18.dp),
                        ambientColor = colors.bgCanvasBottom,
                        spotColor = colors.bgCanvasBottom,
                    )
                    .clickable { onLevelClick(level) }
                    .testTag("level_$index"),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val lipPx = lip.toPx()
                    val radius = CornerRadius(18.dp.toPx(), 18.dp.toPx())
                    drawRoundRect(
                        color = lipColor,
                        topLeft = Offset(0f, lipPx),
                        size = Size(w, h - lipPx),
                        cornerRadius = radius,
                    )
                    drawRoundRect(
                        brush = face,
                        topLeft = Offset(0f, 0f),
                        size = Size(w, topHeight.toPx()),
                        cornerRadius = radius,
                    )
                    drawRoundRect(
                        color = outline,
                        topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
                        size = Size(w - 2.dp.toPx(), topHeight.toPx() - 2.dp.toPx()),
                        cornerRadius = radius,
                        style = Stroke(width = 2.dp.toPx()),
                    )
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.16f),
                        topLeft = Offset(5.dp.toPx(), 4.dp.toPx()),
                        size = Size(w - 10.dp.toPx(), topHeight.toPx() * 0.28f),
                        cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
                    )
                    drawOval(
                        color = Color.White.copy(alpha = 0.10f),
                        topLeft = Offset(9.dp.toPx(), 6.dp.toPx()),
                        size = Size(w * 0.36f, 8.dp.toPx()),
                    )
                    if (current) {
                        drawRoundRect(
                            color = colors.textPrimary.copy(alpha = 0.42f),
                            topLeft = Offset(-3.dp.toPx(), -3.dp.toPx()),
                            size = Size(w + 6.dp.toPx(), topHeight.toPx() + 6.dp.toPx()),
                            cornerRadius = CornerRadius(21.dp.toPx(), 21.dp.toPx()),
                            style = Stroke(width = 2.5.dp.toPx()),
                        )
                    }
                }
                Text(
                    text = glyph,
                    modifier = Modifier.offset(y = (-4).dp),
                    style = typography.titleMedium.copy(fontSize = if (current) 28.sp else 23.sp),
                    color = glyphColor,
                )
            }

            Text(
                text = level.title,
                modifier = Modifier
                    .offset(x = centerX - 50.dp, y = centerY + keyHeight / 2 + 5.dp)
                    .width(100.dp),
                style = typography.labelSmall.copy(
                    fontSize = 11.sp,
                    shadow = Shadow(
                        color = colors.bgCanvas.copy(alpha = 0.9f),
                        offset = Offset(0f, 1f),
                        blurRadius = 4f,
                    ),
                ),
                color = when {
                    current -> colors.textPrimary
                    completed -> colors.textPrimary.copy(alpha = 0.9f)
                    locked -> colors.textSecondary.copy(alpha = 0.75f)
                    else -> colors.textSecondary
                },
                textAlign = TextAlign.Center,
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 14.dp, end = 14.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(colors.bgCanvas.copy(alpha = 0.55f))
                .padding(horizontal = 10.dp, vertical = 7.dp)
                .testTag("journey_progress"),
        ) {
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    "JOURNEY",
                    style = typography.monoBadge.copy(fontSize = 8.sp),
                    color = colors.textMuted,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    repeat(levels.size) { i ->
                        Box(
                            Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        i < completedCount -> colors.accentSage
                                        i == currentIndex -> colors.accentBlue
                                        else -> colors.surface3
                                    }
                                )
                        )
                    }
                    Text(
                        "$completedCount/${levels.size}",
                        style = typography.monoBadge.copy(fontSize = 9.sp),
                        color = colors.textSecondary,
                    )
                }
            }
        }
    }
}
