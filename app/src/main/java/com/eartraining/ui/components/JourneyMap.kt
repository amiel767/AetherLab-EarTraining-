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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eartraining.ui.home.JourneyLevel
import com.eartraining.ui.home.JourneyLevelKind
import com.eartraining.ui.theme.EarTheme

// Duolingo path geometry measured from the reference captures: 50 dp circles
// with a 4 dp bottom lip, a 64 dp vertical step, no connecting line, and a
// 4.5 dp purple ring on the current node only.
private val nodeX = listOf(0.50f, 0.65f, 0.36f, 0.58f, 0.44f)
private val nodeCenters = listOf(104.dp, 168.dp, 232.dp, 296.dp, 360.dp)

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
        val transition = rememberInfiniteTransition(label = "duoPathPulse")
        val value by transition.animateFloat(
            initialValue = 1f,
            targetValue = 1.03f,
            animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
            label = "duoPathPulseScale",
        )
        value
    }
    val sectionColor = lerp(colors.accentSage, colors.bgCanvasBottom, 0.42f)
    val sectionInset = lerp(sectionColor, colors.bgCanvasBottom, 0.28f)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(26.dp))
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
            // Duolingo path background is quiet: a few dust specks, no map furniture.
            listOf(
                0.08f to 0.14f, 0.24f to 0.30f, 0.82f to 0.18f,
                0.90f to 0.44f, 0.12f to 0.62f, 0.78f to 0.78f,
            ).forEach { (x, y) ->
                drawCircle(
                    color = colors.textPrimary.copy(alpha = 0.13f),
                    radius = 1.2.dp.toPx(),
                    center = Offset(size.width * x, size.height * y),
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp)
                .height(56.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(sectionColor)
                .padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    "SECTION 1 · UNIT 1",
                    style = typography.monoBadge.copy(fontSize = 7.5.sp),
                    color = Color.White.copy(alpha = 0.82f),
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    "Interval World",
                    style = typography.titleMedium.copy(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = Color.White,
                )
            }
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.testTag("journey_progress"),
            ) {
                Text(
                    "$completedCount/${levels.size}",
                    style = typography.monoBadge.copy(fontSize = 10.sp),
                    color = Color.White.copy(alpha = 0.92f),
                )
                Spacer(Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(sectionInset),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(Modifier.size(18.dp)) {
                        val stroke = 1.8.dp.toPx()
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.95f),
                            topLeft = Offset(1.5.dp.toPx(), 3.dp.toPx()),
                            size = Size(17.dp.toPx(), 14.dp.toPx()),
                            cornerRadius = CornerRadius(2.dp.toPx()),
                            style = Stroke(width = stroke),
                        )
                        drawLine(
                            color = Color.White.copy(alpha = 0.95f),
                            start = Offset(10.dp.toPx(), 3.dp.toPx()),
                            end = Offset(10.dp.toPx(), 17.dp.toPx()),
                            strokeWidth = stroke,
                        )
                        drawLine(
                            color = Color.White.copy(alpha = 0.55f),
                            start = Offset(4.dp.toPx(), 7.dp.toPx()),
                            end = Offset(8.dp.toPx(), 7.dp.toPx()),
                            strokeWidth = 1.dp.toPx(),
                        )
                        drawLine(
                            color = Color.White.copy(alpha = 0.55f),
                            start = Offset(12.dp.toPx(), 7.dp.toPx()),
                            end = Offset(16.dp.toPx(), 7.dp.toPx()),
                            strokeWidth = 1.dp.toPx(),
                        )
                    }
                }
            }
        }

        levels.forEachIndexed { index, level ->
            val completed = index < completedCount
            val current = index == currentIndex
            val isBoss = level.kind == JourneyLevelKind.Boss
            val faceSize = if (current) 56.dp else 50.dp
            val lip = if (current) 5.dp else 4.dp
            val outerSize = if (current) 72.dp else 58.dp
            val centerX = maxWidth * nodeX[index % nodeX.size]
            val centerY = nodeCenters[index % nodeCenters.size]

            val faceColor = when {
                completed -> colors.accentSage
                current -> colors.accentSage
                isBoss -> colors.accentAmber
                else -> colors.surface3
            }
            val lipColor = when {
                completed -> lerp(colors.accentSage, colors.bgCanvasBottom, 0.58f)
                current -> lerp(colors.accentSage, colors.bgCanvasBottom, 0.58f)
                isBoss -> lerp(colors.accentAmber, colors.bgCanvasBottom, 0.58f)
                else -> colors.bgCanvasBottom
            }
            val outline = when {
                completed -> lerp(colors.accentSage, colors.bgCanvasBottom, 0.38f)
                current -> lerp(colors.accentSage, colors.bgCanvasBottom, 0.34f)
                isBoss -> lerp(colors.accentAmber, colors.bgCanvasBottom, 0.34f)
                else -> colors.hairline
            }
            val glyph = when {
                completed -> "✓"
                current -> "★"
                isBoss -> "♛"
                else -> listOf("♪", "♫", "♬", "♩", "♛")[index % 5]
            }
            val glyphColor = when {
                completed -> Color.White
                current -> Color.White
                isBoss -> colors.onAccentAmber
                else -> colors.textMuted.copy(alpha = 0.72f)
            }
            val state = when {
                completed -> "completed"
                current -> "current"
                else -> "locked"
            }

            Box(
                modifier = Modifier
                    .offset(x = centerX - outerSize / 2, y = centerY - outerSize / 2)
                    .size(outerSize)
                    .graphicsLayer {
                        if (current) {
                            scaleX = pulse
                            scaleY = pulse
                        }
                    }
                    .clickable { onLevelClick(level) }
                    .semantics {
                        contentDescription = "${level.title}, $state. ${level.skill}."
                    }
                    .testTag("level_$index"),
                contentAlignment = Alignment.Center,
            ) {
                if (current) {
                    Canvas(Modifier.fillMaxSize()) {
                        val ringRadius = size.minDimension / 2f - 5.dp.toPx()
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
                        style = typography.titleMedium.copy(
                            fontSize = if (current) 24.sp else 21.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = glyphColor,
                    )
                }
            }
        }
    }
}
