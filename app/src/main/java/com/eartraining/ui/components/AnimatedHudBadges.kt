package com.eartraining.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.eartraining.ui.theme.EarTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Refined tonal HUD pill matching the v3 preview:
 * surface1 face + solid 3.dp bottom shadow lip + subtle top specular edge.
 */
@Composable
fun HudStatPill(
    modifier: Modifier = Modifier,
    enableSweep: Boolean = false,
    content: @Composable RowScope.() -> Unit,
) {
    val colors = EarTheme.colors
    val reducedMotion = EarTheme.reducedMotion
    val shape = RoundedCornerShape(14.dp)

    val sweepProgress = if (enableSweep && !reducedMotion) {
        val infinite = rememberInfiniteTransition(label = "hudSweep")
        val value by infinite.animateFloat(
            initialValue = -0.6f,
            targetValue = 1.6f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "sweepX",
        )
        value
    } else {
        -1f
    }

    Box(modifier = modifier) {
        // 3.dp lip
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(top = 3.dp)
                .clip(shape)
                .background(if (colors.isDark) Color(0xFF0A0E16) else Color(0xFFC4CFE0)),
        )
        Row(
            modifier = Modifier
                .padding(bottom = 3.dp)
                .clip(shape)
                .background(if (colors.isDark) colors.surface1 else colors.surface2)
                .drawWithContent {
                    drawContent()
                    if (enableSweep && sweepProgress in -0.5f..1.5f) {
                        val bandWidth = size.width * 0.42f
                        val startX = sweepProgress * size.width - bandWidth * 0.5f
                        drawRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFFE9F4FF).copy(alpha = 0f),
                                    Color(0xFFE9F4FF).copy(alpha = 0.24f),
                                    Color(0xFFE9F4FF).copy(alpha = 0f),
                                ),
                                startX = startX,
                                endX = startX + bandWidth,
                            ),
                        )
                    }
                    // Top rim sheen
                    drawLine(
                        color = Color(0xFFE9EDF5).copy(alpha = if (colors.isDark) 0.08f else 0.55f),
                        start = Offset(10f, 1f),
                        end = Offset(size.width - 10f, 1f),
                        strokeWidth = 1.5f,
                    )
                }
                .padding(horizontal = 9.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            content = content,
        )
    }
}

/**
 * Animated Flame icon: waving outer gradient flame + out-of-phase inner core
 * + two rising ember sparks fading upward.
 */
@Composable
fun AnimatedFlameBadge(
    modifier: Modifier = Modifier,
    size: Dp = 19.dp,
    reducedMotion: Boolean = EarTheme.reducedMotion,
) {
    val infinite = rememberInfiniteTransition(label = "flame")
    val wavePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing)),
        label = "flameWave",
    )
    val ember1 by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing)),
        label = "ember1",
    )
    val ember2 by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1700, delayMillis = 550, easing = FastOutSlowInEasing)),
        label = "ember2",
    )

    val outerPath = remember { Path() }
    val corePath = remember { Path() }

    Canvas(modifier = modifier.size(size)) {
        val sx = this.size.width / 24f
        val sy = this.size.height / 24f

        val wave = if (reducedMotion) 0f else sin(wavePhase)
        val coreWave = if (reducedMotion) 0f else sin(wavePhase * 1.3f + 0.8f)

        // Rising embers
        if (!reducedMotion) {
            val e1Alpha = if (ember1 < 0.25f) ember1 * 4f else (1f - ember1).coerceAtLeast(0f)
            drawCircle(
                color = Color(0xFFFDE68A).copy(alpha = e1Alpha),
                radius = (1.1f - ember1 * 0.65f) * sx,
                center = Offset((8f - ember1 * 4f) * sx, (11f - ember1 * 11f) * sy),
            )
            val e2Alpha = if (ember2 < 0.30f) ember2 * 3.3f else (1f - ember2).coerceAtLeast(0f)
            drawCircle(
                color = Color(0xFFFBBF24).copy(alpha = e2Alpha),
                radius = (0.95f - ember2 * 0.55f) * sx,
                center = Offset((16f + ember2 * 5f) * sx, (10f - ember2 * 12f) * sy),
            )
        }

        // Outer flame body
        outerPath.reset()
        outerPath.moveTo(12f * sx, 2.2f * sy)
        outerPath.cubicTo(12.4f * sx, 6.3f * sy, 16.6f * sx, 8.4f * sy, 16.6f * sx, 13.4f * sy)
        outerPath.cubicTo(16.6f * sx, 16.0f * sy, 14.5f * sx, 18.0f * sy, 12f * sx, 18.0f * sy)
        outerPath.cubicTo(9.5f * sx, 18.0f * sy, 7.4f * sx, 16.0f * sy, 7.4f * sx, 13.4f * sy)
        outerPath.cubicTo(7.4f * sx, 11.5f * sy, 8.2f * sx, 10.0f * sy, 9.1f * sx, 8.7f * sy)
        outerPath.cubicTo(9.0f * sx, 10.3f * sy, 9.8f * sx, 11.3f * sy, 10.6f * sx, 11.3f * sy)
        outerPath.cubicTo(11.5f * sx, 11.3f * sy, 12.0f * sx, 9.8f * sy, 12.0f * sx, 8.0f * sy)
        outerPath.close()

        withTransform({
            scale(
                scaleX = 1f + 0.05f * wave,
                scaleY = 1f - 0.08f * wave,
                pivot = Offset(12f * sx, 18.5f * sy),
            )
            rotate(degrees = 4.5f * wave, pivot = Offset(12f * sx, 18.5f * sy))
        }) {
            drawPath(
                path = outerPath,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFFFE082), Color(0xFFF0AC3E), Color(0xFFC86D14)),
                    startY = 2.2f * sy,
                    endY = 18.2f * sy,
                ),
            )
        }

        // Inner golden-white dancing core
        corePath.reset()
        corePath.moveTo(12f * sx, 12.0f * sy)
        corePath.cubicTo(13.2f * sx, 13.2f * sy, 14.3f * sx, 14.3f * sy, 14.3f * sx, 15.7f * sy)
        corePath.cubicTo(14.3f * sx, 17.0f * sy, 13.3f * sx, 18.0f * sy, 12f * sx, 18.0f * sy)
        corePath.cubicTo(10.7f * sx, 18.0f * sy, 9.7f * sx, 17.0f * sy, 9.7f * sx, 15.7f * sy)
        corePath.cubicTo(9.7f * sx, 14.3f * sy, 10.8f * sx, 13.2f * sy, 12f * sx, 12.0f * sy)
        corePath.close()

        withTransform({
            scale(
                scaleX = 1f - 0.10f * coreWave,
                scaleY = 1f + 0.14f * coreWave,
                pivot = Offset(12f * sx, 18f * sy),
            )
        }) {
            drawPath(
                path = corePath,
                color = Color(0xFFFFF7D6).copy(alpha = 0.92f),
            )
        }
    }
}

/**
 * Animated faceted XP Gem: subtle bob/tilt, alternating facet shimmer,
 * and two twinkling corner 4-point sparkles.
 */
@Composable
fun AnimatedGemBadge(
    modifier: Modifier = Modifier,
    size: Dp = 19.dp,
    reducedMotion: Boolean = EarTheme.reducedMotion,
) {
    val infinite = rememberInfiniteTransition(label = "gem")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(2100, easing = LinearEasing)),
        label = "gemPhase",
    )
    val twinkle1 by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            keyframes {
                durationMillis = 2000
                0f at 0
                0f at 1100
                1f at 1480
                0f at 1850
                0f at 2000
            }
        ),
        label = "twinkle1",
    )
    val twinkle2 by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            keyframes {
                durationMillis = 2400
                0f at 0
                0f at 1500
                1f at 1900
                0f at 2300
                0f at 2400
            }
        ),
        label = "twinkle2",
    )

    val bodyPath = remember { Path() }
    val facetLeftTop = remember { Path() }
    val facetRightTop = remember { Path() }
    val facetCenterTop = remember { Path() }
    val facetLeftBot = remember { Path() }
    val starPath = remember { Path() }

    Canvas(modifier = modifier.size(size)) {
        val sx = this.size.width / 24f
        val sy = this.size.height / 24f

        val bob = if (reducedMotion) 0f else sin(phase)
        val facetA = if (reducedMotion) 0.45f else 0.25f + 0.60f * ((sin(phase * 1.4f) + 1f) / 2f)
        val facetB = if (reducedMotion) 0.35f else 0.18f + 0.56f * ((sin(phase * 1.4f + 1.8f) + 1f) / 2f)

        withTransform({
            translate(top = -1.8f * sy * bob)
            rotate(degrees = 4f * bob, pivot = Offset(12f * sx, 12f * sy))
        }) {
            bodyPath.reset()
            bodyPath.moveTo(6f * sx, 4.5f * sy)
            bodyPath.lineTo(18f * sx, 4.5f * sy)
            bodyPath.lineTo(21.5f * sx, 9.5f * sy)
            bodyPath.lineTo(12f * sx, 20.5f * sy)
            bodyPath.lineTo(2.5f * sx, 9.5f * sy)
            bodyPath.close()

            drawPath(
                path = bodyPath,
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFA5D4FF), Color(0xFF4A9BFF), Color(0xFF1E5EB8)),
                    start = Offset(2.5f * sx, 4.5f * sy),
                    end = Offset(21.5f * sx, 20.5f * sy),
                ),
            )

            facetLeftTop.reset()
            facetLeftTop.moveTo(6f * sx, 4.5f * sy)
            facetLeftTop.lineTo(12f * sx, 9.5f * sy)
            facetLeftTop.lineTo(2.5f * sx, 9.5f * sy)
            facetLeftTop.close()
            drawPath(facetLeftTop, Color(0xFFE0F2FE).copy(alpha = facetA))

            facetRightTop.reset()
            facetRightTop.moveTo(18f * sx, 4.5f * sy)
            facetRightTop.lineTo(21.5f * sx, 9.5f * sy)
            facetRightTop.lineTo(12f * sx, 9.5f * sy)
            facetRightTop.close()
            drawPath(facetRightTop, Color(0xFF1E3A8A).copy(alpha = facetB))

            facetCenterTop.reset()
            facetCenterTop.moveTo(12f * sx, 9.5f * sy)
            facetCenterTop.lineTo(18f * sx, 4.5f * sy)
            facetCenterTop.lineTo(6f * sx, 4.5f * sy)
            facetCenterTop.close()
            drawPath(facetCenterTop, Color(0xFFF0F9FF).copy(alpha = facetB))

            facetLeftBot.reset()
            facetLeftBot.moveTo(12f * sx, 20.5f * sy)
            facetLeftBot.lineTo(2.5f * sx, 9.5f * sy)
            facetLeftBot.lineTo(12f * sx, 9.5f * sy)
            facetLeftBot.close()
            drawPath(facetLeftBot, Color(0xFF60A5FA).copy(alpha = facetA * 0.55f))
        }

        if (!reducedMotion) {
            fun drawSparkle(cx: Float, cy: Float, radius: Float, alpha: Float, color: Color) {
                if (alpha <= 0.02f) return
                starPath.reset()
                starPath.moveTo(cx, cy - radius)
                starPath.lineTo(cx + radius * 0.28f, cy - radius * 0.28f)
                starPath.lineTo(cx + radius, cy)
                starPath.lineTo(cx + radius * 0.28f, cy + radius * 0.28f)
                starPath.lineTo(cx, cy + radius)
                starPath.lineTo(cx - radius * 0.28f, cy + radius * 0.28f)
                starPath.lineTo(cx - radius, cy)
                starPath.lineTo(cx - radius * 0.28f, cy - radius * 0.28f)
                starPath.close()
                rotate(degrees = 45f * alpha, pivot = Offset(cx, cy)) {
                    drawPath(starPath, color.copy(alpha = alpha))
                }
            }
            drawSparkle(4f * sx, 5f * sy, 2.8f * sx * twinkle1, twinkle1, Color(0xFFE0F2FE))
            drawSparkle(20f * sx, 5.7f * sy, 2.4f * sx * twinkle2, twinkle2, Color(0xFFBAE6FD))
        }
    }
}

/**
 * Animated Heart icon: unmistakable double-beat (lub-dub) every 1.45s,
 * subtle expanding aura pulse, specular gloss arc, and optional shake when lost.
 */
@Composable
fun AnimatedHeartBadge(
    modifier: Modifier = Modifier,
    size: Dp = 19.dp,
    lostShake: Boolean = false,
    reducedMotion: Boolean = EarTheme.reducedMotion,
) {
    val infinite = rememberInfiniteTransition(label = "heart")
    val beatScale by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            keyframes {
                durationMillis = 1450
                1.00f at 0
                1.24f at 145
                0.95f at 290
                1.16f at 465
                1.00f at 640
                1.00f at 1450
            }
        ),
        label = "lubDub",
    )
    val auraAlpha by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            keyframes {
                durationMillis = 1450
                0.00f at 0
                0.55f at 230
                0.00f at 620
                0.00f at 1450
            }
        ),
        label = "auraAlpha",
    )
    val auraScale by infinite.animateFloat(
        initialValue = 0.8f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            keyframes {
                durationMillis = 1450
                0.80f at 0
                1.38f at 230
                1.65f at 620
                0.80f at 1450
            }
        ),
        label = "auraScale",
    )
    val shakeOffset by animateFloatAsState(
        targetValue = if (lostShake && !reducedMotion) -3.5f else 0f,
        animationSpec = if (reducedMotion) snap() else spring(dampingRatio = 0.25f, stiffness = 700f),
        label = "heartShake",
    )

    val heartPath = remember { Path() }

    Canvas(modifier = modifier.size(size)) {
        val sx = this.size.width / 24f
        val sy = this.size.height / 24f
        val s = if (reducedMotion) 1f else beatScale

        if (!reducedMotion && auraAlpha > 0.01f) {
            drawCircle(
                color = Color(0xFFEE6C8A).copy(alpha = auraAlpha),
                radius = 7f * sx * auraScale,
                center = Offset(12f * sx, 12f * sy),
            )
        }

        heartPath.reset()
        heartPath.moveTo(12f * sx, 20.4f * sy)
        heartPath.cubicTo(4.6f * sx, 15.8f * sy, 2.9f * sx, 11.4f * sy, 2.9f * sx, 11.4f * sy)
        heartPath.cubicTo(1.8f * sx, 8.2f * sy, 3.8f * sx, 4.9f * sy, 7.1f * sx, 4.9f * sy)
        heartPath.cubicTo(9.1f * sx, 4.9f * sy, 10.5f * sx, 6.0f * sy, 12f * sx, 7.8f * sy)
        heartPath.cubicTo(13.5f * sx, 6.0f * sy, 14.9f * sx, 4.9f * sy, 16.9f * sx, 4.9f * sy)
        heartPath.cubicTo(20.2f * sx, 4.9f * sy, 22.2f * sx, 8.2f * sy, 21.1f * sx, 11.4f * sy)
        heartPath.cubicTo(19.4f * sx, 15.8f * sy, 12f * sx, 20.4f * sy, 12f * sx, 20.4f * sy)
        heartPath.close()

        withTransform({
            translate(left = shakeOffset * sx)
            scale(scaleX = s, scaleY = s, pivot = Offset(12f * sx, 12.5f * sy))
        }) {
            drawPath(
                path = heartPath,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFFF85A1), Color(0xFFC83458)),
                    startY = 4.9f * sy,
                    endY = 20.4f * sy,
                ),
            )
            // Specular gloss highlight
            drawArc(
                color = Color(0xFFFFE4EC).copy(alpha = 0.78f),
                startAngle = 195f,
                sweepAngle = 70f,
                useCenter = false,
                topLeft = Offset(5.6f * sx, 7.2f * sy),
                size = Size(3.6f * sx, 2.8f * sy),
                style = Stroke(width = 1.6f * sx, cap = StrokeCap.Round),
            )
        }
    }
}

/**
 * Layered precision circular progress ring with animated gradient arc
 * and a mathematically placed luminous tip orb at the exact arc endpoint.
 */
@Composable
fun PrecisionProgressRing(
    progress: Float,
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
    strokeWidth: Dp = 3.2.dp,
    trackColor: Color = EarTheme.colors.surface3,
    reducedMotion: Boolean = EarTheme.reducedMotion,
    centerContent: @Composable (() -> Unit)? = null,
) {
    val clamped = progress.coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = clamped,
        animationSpec = if (reducedMotion) {
            snap()
        } else {
            spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow)
        },
        label = "ringProgress",
    )

    val tipHaloScale = if (!reducedMotion && animatedProgress > 0f) {
        val infinite = rememberInfiniteTransition(label = "ringTip")
        val value by infinite.animateFloat(
            initialValue = 1.0f,
            targetValue = 1.48f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "tipPulse",
        )
        value
    } else {
        1f
    }

    val done = clamped >= 1f
    val colorA = if (done) Color(0xFF46CFA0) else Color(0xFF58A6FF)
    val colorB = if (done) Color(0xFF9DF2D1) else Color(0xFF46CFA0)

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx + 2.dp.toPx()
            val diameter = this.size.minDimension - inset * 2f
            val radius = (diameter / 2f).coerceAtLeast(1f)
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val topLeft = Offset(center.x - radius, center.y - radius)
            val arcSize = Size(diameter, diameter)

            drawCircle(
                color = trackColor,
                radius = radius,
                center = center,
                style = Stroke(width = strokePx),
            )

            if (animatedProgress > 0.002f) {
                val sweep = animatedProgress * 360f
                drawArc(
                    brush = Brush.linearGradient(
                        colors = listOf(colorA, colorB),
                        start = Offset(topLeft.x, topLeft.y),
                        end = Offset(topLeft.x + diameter, topLeft.y + diameter),
                    ),
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round),
                )

                // Exact leading tip orb
                val rad = (sweep - 90f) * (PI / 180.0)
                val tip = Offset(
                    x = center.x + (radius * cos(rad)).toFloat(),
                    y = center.y + (radius * sin(rad)).toFloat(),
                )
                drawCircle(
                    color = colorB.copy(alpha = 0.45f),
                    radius = strokePx * 1.15f * tipHaloScale,
                    center = tip,
                )
                drawCircle(
                    color = Color(0xFFF5FAFF),
                    radius = strokePx * 0.58f,
                    center = tip,
                )
            }
        }
        if (centerContent != null) {
            centerContent()
        }
    }
}
