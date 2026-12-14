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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eartraining.ui.home.JourneyChapter
import com.eartraining.ui.home.JourneyLevel
import com.eartraining.ui.home.JourneyLevelKind
import com.eartraining.ui.theme.EarTheme

private val nodeX = listOf(0.00f, 0.15f, -0.14f, 0.08f, -0.06f)

@Composable
fun JourneyChapterSection(
    chapter: JourneyChapter,
    accent: Color,
    completedCount: Int,
    currentIndex: Int,
    onLevelClick: (JourneyLevel) -> Unit,
    onStartLevel: (JourneyLevel) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = EarTheme.colors
    val chapterStart = chapter.levels.first().index
    val completedInChapter = (completedCount - chapterStart).coerceIn(0, chapter.levels.size)
    val unlocked = completedCount >= chapterStart
    val bannerColor = if (unlocked) lerp(accent, colors.bgCanvasBottom, 0.42f) else colors.surface2
    val bannerInset = lerp(bannerColor, colors.bgCanvasBottom, 0.28f)
    val bannerText = if (unlocked) Color.White else colors.textMuted

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(bannerColor)
                .padding(horizontal = 13.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    chapter.section,
                    style = EarTheme.typography.monoBadge.copy(fontSize = 8.sp),
                    color = bannerText.copy(alpha = 0.82f),
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    chapter.title,
                    style = EarTheme.typography.titleMedium.copy(
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = bannerText,
                )
            }
            Column(
                horizontalAlignment = Alignment.End,
                modifier = if (chapter.index == 0) Modifier.testTag("journey_progress") else Modifier,
            ) {
                Text(
                    "$completedInChapter/${chapter.levels.size}",
                    style = EarTheme.typography.monoBadge.copy(fontSize = 10.sp),
                    color = bannerText.copy(alpha = 0.9f),
                )
                Spacer(Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(bannerInset),
                    contentAlignment = Alignment.Center,
                ) {
                    CatChapterMark(
                        color = if (unlocked) Color.White.copy(alpha = 0.95f) else colors.textMuted,
                        eyeColor = bannerInset,
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val maxWidth = this.maxWidth
            Column(Modifier.fillMaxWidth()) {
                chapter.levels.forEachIndexed { index, level ->
                    val current = level.index == currentIndex
                    val completed = level.index < completedCount
                    val rowHeight = if (current) 88.dp else 78.dp
                    val xOffset = maxWidth * nodeX[index % nodeX.size]

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(rowHeight),
                        contentAlignment = Alignment.Center,
                    ) {
                        JourneyNode(
                            level = level,
                            completed = completed,
                            current = current,
                            accent = accent,
                            onClick = { onLevelClick(level) },
                            modifier = Modifier.offset(x = xOffset),
                        )
                        if (current) {
                            val bubbleOnRight = xOffset <= 0.dp
                            val bubbleX = if (bubbleOnRight) {
                                xOffset + 36.dp + 8.dp + 34.dp
                            } else {
                                xOffset - 36.dp - 8.dp - 34.dp
                            }
                            StartBubble(
                                onClick = { onStartLevel(level) },
                                modifier = Modifier
                                    .offset(x = bubbleX, y = (-14).dp)
                                    .testTag("start_session"),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun JourneyNode(
    level: JourneyLevel,
    completed: Boolean,
    current: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = EarTheme.colors
    val reducedMotion = EarTheme.reducedMotion
    val pulse = if (reducedMotion || !current) {
        1f
    } else {
        val transition = rememberInfiniteTransition(label = "journeyNodePulse")
        val value by transition.animateFloat(
            initialValue = 1f,
            targetValue = 1.035f,
            animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
            label = "journeyNodeScale",
        )
        value
    }
    val isBoss = level.kind == JourneyLevelKind.Boss
    val faceSize = if (current) 56.dp else 50.dp
    val lip = if (current) 5.dp else 4.dp
    val outerSize = if (current) 72.dp else 58.dp
    val faceColor = when {
        completed || current -> accent
        isBoss -> colors.accentAmber
        else -> colors.surface3
    }
    val lipColor = when {
        completed || current -> lerp(accent, colors.bgCanvasBottom, 0.58f)
        isBoss -> lerp(colors.accentAmber, colors.bgCanvasBottom, 0.58f)
        else -> colors.bgCanvasBottom
    }
    val outline = when {
        completed || current -> lerp(accent, colors.bgCanvasBottom, 0.38f)
        isBoss -> lerp(colors.accentAmber, colors.bgCanvasBottom, 0.34f)
        else -> colors.hairline
    }
    val glyph = when {
        completed -> "✓"
        current -> "★"
        isBoss -> "♛"
        else -> listOf("♪", "♫", "♬", "♩", "♛")[level.index % 5]
    }
    val glyphColor = when {
        completed || current -> Color.White
        isBoss -> colors.onAccentAmber
        else -> colors.textMuted.copy(alpha = 0.72f)
    }
    val state = when {
        completed -> "completed"
        current -> "current"
        else -> "locked"
    }

    Box(
        modifier = modifier
            .size(outerSize)
            .graphicsLayer {
                if (current) {
                    scaleX = pulse
                    scaleY = pulse
                }
            }
            .clickable { onClick() }
            .semantics {
                contentDescription = "${level.title}, $state. ${level.skill}."
            }
            .testTag("level_${level.index}"),
        contentAlignment = Alignment.Center,
    ) {
        if (current) {
            Canvas(Modifier.fillMaxSize()) {
                val ringRadius = size.minDimension / 2f - 4.dp.toPx()
                drawCircle(
                    color = colors.mascotSleepy.copy(alpha = 0.16f),
                    radius = ringRadius + 4.dp.toPx(),
                    center = center,
                )
                drawCircle(
                    color = colors.mascotSleepy.copy(alpha = 0.92f),
                    radius = ringRadius,
                    center = center,
                    style = Stroke(width = 4.5.dp.toPx()),
                )
            }
        }

        Box(
            modifier = Modifier
                .size(width = faceSize, height = faceSize + lip)
                .shadow(
                    elevation = if (current) 20.dp else 10.dp,
                    shape = CircleShape,
                    ambientColor = colors.bgCanvasBottom,
                    spotColor = colors.bgCanvasBottom,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val diameter = faceSize.toPx()
                val radius = diameter / 2f
                val faceCenter = Offset(size.width / 2f, radius)
                drawCircle(
                    color = lipColor,
                    radius = radius,
                    center = Offset(faceCenter.x, faceCenter.y + lip.toPx()),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            lerp(faceColor, Color.White, 0.18f),
                            faceColor,
                        ),
                        center = Offset(size.width * 0.34f, radius * 0.62f),
                        radius = radius * 1.15f,
                    ),
                    radius = radius,
                    center = faceCenter,
                )
                drawCircle(
                    color = outline,
                    radius = radius - 1.dp.toPx(),
                    center = faceCenter,
                    style = Stroke(width = 2.dp.toPx()),
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.12f),
                    radius = radius - 5.dp.toPx(),
                    center = faceCenter,
                    style = Stroke(width = 1.2.dp.toPx()),
                )
                drawArc(
                    color = Color.White.copy(alpha = 0.18f),
                    startAngle = 205f,
                    sweepAngle = 125f,
                    useCenter = false,
                    topLeft = Offset(6.dp.toPx(), 5.dp.toPx()),
                    size = Size(diameter - 12.dp.toPx(), diameter - 12.dp.toPx()),
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
                )
            }
            Text(
                text = glyph,
                modifier = Modifier.offset(y = -lip / 2),
                style = EarTheme.typography.titleMedium.copy(
                    fontSize = if (current) 24.sp else 21.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = glyphColor,
            )
        }
    }
}

@Composable
private fun StartBubble(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = EarTheme.colors
    Box(
        modifier = modifier
            .width(68.dp)
            .height(28.dp)
            .shadow(8.dp, RoundedCornerShape(9.dp))
            .clip(RoundedCornerShape(9.dp))
            .background(colors.textPrimary)
            .clickable { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            "START",
            style = EarTheme.typography.labelSmall.copy(
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
            ),
            color = colors.bgCanvasBottom,
        )
    }
}

@Composable
private fun CatChapterMark(
    color: Color,
    eyeColor: Color,
) {
    Canvas(Modifier.size(22.dp)) {
        val w = size.width
        val h = size.height
        val head = Path().apply {
            moveTo(w * 0.16f, h * 0.44f)
            lineTo(w * 0.24f, h * 0.16f)
            lineTo(w * 0.40f, h * 0.32f)
            quadraticTo(w * 0.50f, h * 0.26f, w * 0.60f, h * 0.32f)
            lineTo(w * 0.76f, h * 0.16f)
            lineTo(w * 0.84f, h * 0.44f)
            quadraticTo(w * 0.90f, h * 0.70f, w * 0.50f, h * 0.84f)
            quadraticTo(w * 0.10f, h * 0.70f, w * 0.16f, h * 0.44f)
            close()
        }
        drawPath(head, color)
        drawCircle(eyeColor, radius = 1.3.dp.toPx(), center = Offset(w * 0.38f, h * 0.53f))
        drawCircle(eyeColor, radius = 1.3.dp.toPx(), center = Offset(w * 0.62f, h * 0.53f))
        drawLine(
            color = eyeColor,
            start = Offset(w * 0.46f, h * 0.65f),
            end = Offset(w * 0.50f, h * 0.69f),
            strokeWidth = 1.dp.toPx(),
        )
        drawLine(
            color = eyeColor,
            start = Offset(w * 0.50f, h * 0.69f),
            end = Offset(w * 0.54f, h * 0.65f),
            strokeWidth = 1.dp.toPx(),
        )
    }
}
