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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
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

private val nodeX = listOf(0.00f, 0.28f, 0.12f, -0.24f, 0.00f)

private fun readableOn(color: Color): Color =
    if (color.luminance() > 0.38f) Color(0xFF11140A) else Color.White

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
    val unlocked = chapter.available && completedCount >= chapterStart
    val bannerColor = if (unlocked) lerp(accent, colors.bgCanvasBottom, 0.28f) else colors.surface2
    val bannerInset = lerp(bannerColor, colors.bgCanvasBottom, 0.28f)
    val bannerText = when {
        !unlocked -> colors.textMuted
        bannerColor.luminance() > 0.24f -> colors.bgCanvasBottom
        else -> Color.White
    }

    Column(modifier = modifier.fillMaxWidth()) {
        val bannerShape = RoundedCornerShape(18.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(88.dp)
                .shadow(
                    elevation = 12.dp,
                    shape = bannerShape,
                    ambientColor = colors.bgCanvasBottom,
                    spotColor = colors.bgCanvasBottom,
                ),
        ) {
            // Duolingo-style extruded base: a darker lip sits under the card.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .offset(y = 6.dp)
                    .clip(bannerShape)
                    .background(lerp(bannerColor, colors.bgCanvasBottom, 0.52f)),
            )
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(bannerShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                lerp(bannerColor, Color.White, 0.07f),
                                bannerColor,
                                lerp(bannerColor, colors.bgCanvasBottom, 0.18f),
                            )
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        chapter.section,
                        style = EarTheme.typography.monoBadge.copy(fontSize = 9.sp),
                        color = bannerText.copy(alpha = 0.82f),
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        chapter.title,
                        style = EarTheme.typography.titleMedium.copy(
                            fontSize = 20.sp,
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
                        if (chapter.available) "$completedInChapter/${chapter.levels.size}" else "SOON",
                        style = EarTheme.typography.monoBadge.copy(fontSize = 11.sp),
                        color = bannerText.copy(alpha = 0.9f),
                    )
                    Spacer(Modifier.height(5.dp))
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(bannerInset),
                        contentAlignment = Alignment.Center,
                    ) {
                        CatChapterMark(
                            color = bannerText.copy(alpha = 0.95f),
                            eyeColor = bannerInset,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val maxWidth = this.maxWidth
            val rowHeights = chapter.levels.map { level ->
                if (level.index == currentIndex) 122.dp else 108.dp
            }
            val totalHeight = rowHeights.fold(0.dp) { total, row -> total + row }

            Canvas(
                Modifier
                    .fillMaxWidth()
                    .height(totalHeight),
            ) {
                val path = Path()
                var cursorY = 0f
                rowHeights.forEachIndexed { index, rowHeight ->
                    val x = size.width / 2f + size.width * nodeX[index % nodeX.size]
                    val y = cursorY + rowHeight.toPx() / 2f
                    if (index == 0) path.moveTo(x, y) else {
                        val previousY = cursorY - rowHeights[index - 1].toPx() / 2f
                        val midY = (previousY + y) / 2f
                        val previousX = size.width / 2f + size.width * nodeX[(index - 1) % nodeX.size]
                        path.cubicTo(previousX, midY, x, midY, x, y)
                    }
                    cursorY += rowHeight.toPx()
                }
                drawPath(
                    path = path,
                    color = colors.surface2,
                    style = Stroke(
                        width = 7.dp.toPx(),
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(
                            floatArrayOf(2.dp.toPx(), 13.dp.toPx()),
                        ),
                    ),
                )
            }

            Column(Modifier.fillMaxWidth()) {
                chapter.levels.forEachIndexed { index, level ->
                    val current = chapter.available && level.index == currentIndex
                    val completed = chapter.available && level.index < completedCount
                    val rowHeight = rowHeights[index]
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
                            available = chapter.available,
                            accent = accent,
                            onClick = { onLevelClick(level) },
                            modifier = Modifier.offset(x = xOffset),
                        )
                        if (current) {
                            val bubbleX = xOffset + 47.dp + 8.dp + 42.dp
                            StartBubble(
                                onClick = { onStartLevel(level) },
                                modifier = Modifier
                                    .offset(x = bubbleX, y = (-12).dp)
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
    available: Boolean,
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
    val isBossKind = level.kind == JourneyLevelKind.Boss
    val isBoss = available && isBossKind && (completed || current)
    val faceSize = if (current) 80.dp else 72.dp
    val lip = if (current) 9.dp else 7.dp
    val outerSize = if (current) 94.dp else 84.dp
    val faceColor = when {
        !available -> colors.surface3
        completed || current -> accent
        isBoss -> colors.accentAmber
        else -> colors.surface3
    }
    val lipColor = when {
        !available -> colors.bgCanvasBottom
        completed || current -> lerp(accent, colors.bgCanvasBottom, 0.58f)
        isBoss -> lerp(colors.accentAmber, colors.bgCanvasBottom, 0.58f)
        else -> colors.bgCanvasBottom
    }
    val outline = when {
        !available -> colors.hairline
        completed || current -> lerp(accent, colors.bgCanvasBottom, 0.38f)
        isBoss -> lerp(colors.accentAmber, colors.bgCanvasBottom, 0.34f)
        else -> colors.hairline
    }
    val glyph = when {
        completed -> "✓"
        current -> "★"
        isBossKind -> "♛"
        else -> listOf("♪", "♫", "♬", "♩", "♛")[level.index % 5]
    }
    val glyphColor = when {
        completed || current -> readableOn(accent)
        isBoss -> colors.onAccentAmber
        else -> colors.textMuted.copy(alpha = 0.72f)
    }
    val state = when {
        !available -> "coming soon"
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
                    color = colors.textPrimary.copy(alpha = 0.14f),
                    radius = ringRadius + 4.dp.toPx(),
                    center = center,
                )
                drawCircle(
                    color = colors.textPrimary.copy(alpha = 0.88f),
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
                    elevation = if (current) 24.dp else 14.dp,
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
                    fontSize = if (current) 30.sp else 26.sp,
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
    val shape = RoundedCornerShape(11.dp)
    Box(
        modifier = modifier
            .width(84.dp)
            .height(36.dp)
            .shadow(9.dp, shape),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(32.dp)
                .offset(y = 4.dp)
                .clip(shape)
                .background(lerp(colors.textPrimary, colors.bgCanvasBottom, 0.42f)),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(32.dp)
                .clip(shape)
                .background(colors.textPrimary)
                .clickable { onClick() },
            contentAlignment = Alignment.Center,
        ) {
            Text(
                "START",
                style = EarTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = colors.bgCanvasBottom,
            )
        }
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
