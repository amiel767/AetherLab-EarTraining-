package com.eartraining.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eartraining.ui.theme.EarColorPalette
import com.eartraining.ui.theme.EarTheme
import kotlin.math.cos
import kotlin.math.sin

/** One light source, top-down: every card gets the same soft glass sheen. */
fun Modifier.cardSurface(
    colors: EarColorPalette,
    shape: RoundedCornerShape = RoundedCornerShape(24.dp),
): Modifier = this
    .shadow(
        elevation = 10.dp,
        shape = shape,
        ambientColor = colors.bgCanvasBottom,
        spotColor = colors.bgCanvasBottom,
    )
    .clip(shape)
    .background(colors.surface2.copy(alpha = 0.62f))
    .drawBehind {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.White.copy(alpha = 0.05f), Color.Transparent),
                endY = size.height * 0.34f,
            )
        )
    }

/** Compact game HUD: an icon carries the meaning, the number carries the state. */
@Composable
fun StatPill(
    @DrawableRes icon: Int,
    value: String,
    accent: Color,
    description: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(EarTheme.colors.surface1.copy(alpha = 0.72f))
            .padding(horizontal = 9.dp, vertical = 5.dp)
            .semantics { contentDescription = description },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(14.dp),
        )
        Text(value, style = EarTheme.typography.labelSmall, color = EarTheme.colors.textPrimary)
    }
}

/** Icon-only chip for direction, timbre or another binary state. */
@Composable
fun IconChip(
    @DrawableRes icon: Int,
    tint: Color,
    description: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(EarTheme.colors.surface1.copy(alpha = 0.8f))
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(icon), null, tint = tint, modifier = Modifier.size(15.dp))
    }
}

/** Level orb: the ring is the XP progress, the centre is the level. */
@Composable
fun LevelOrb(
    level: Int,
    fraction: Float,
    modifier: Modifier = Modifier,
    size: Dp = 62.dp,
) {
    val colors = EarTheme.colors
    Box(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "Level $level, ${(fraction * 100).toInt()} percent to next" },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 5.dp.toPx()
            drawArc(
                color = colors.surface3,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(stroke, cap = StrokeCap.Round),
            )
            drawArc(
                color = colors.accentBlue,
                startAngle = -90f,
                sweepAngle = 360f * fraction.coerceIn(0f, 1f),
                useCenter = false,
                style = Stroke(stroke, cap = StrokeCap.Round),
            )
        }
        Text("$level", style = EarTheme.typography.monoMetric, color = colors.textPrimary)
    }
}

/** Two notes and the semitone ladder between them: distance you can see. */
@Composable
fun IntervalGlyph(
    semitones: Int,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier) {
        val y = size.height / 2f
        val pad = size.height * 0.22f
        val x0 = pad
        val x1 = size.width - pad
        val steps = semitones.coerceIn(1, 12)
        drawLine(color.copy(alpha = 0.45f), start = androidx.compose.ui.geometry.Offset(x0, y), end = androidx.compose.ui.geometry.Offset(x1, y), strokeWidth = 1.2.dp.toPx())
        repeat(steps + 1) { i ->
            val x = x0 + (x1 - x0) * (i / steps.toFloat())
            drawLine(
                color = color.copy(alpha = if (i == 0 || i == steps) 1f else 0.55f),
                start = androidx.compose.ui.geometry.Offset(x, y - size.height * 0.12f),
                end = androidx.compose.ui.geometry.Offset(x, y + size.height * 0.12f),
                strokeWidth = if (i == 0 || i == steps) 2.dp.toPx() else 1.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }
        drawCircle(color, radius = size.height * 0.13f, center = androidx.compose.ui.geometry.Offset(x0, y))
        drawCircle(color, radius = size.height * 0.13f, center = androidx.compose.ui.geometry.Offset(x1, y))
    }
}

/** Four-axis ear radar. Values are 0..1, one axis per interval. */
@Composable
fun EarRadar(
    values: List<Float>,
    labels: List<String>,
    modifier: Modifier = Modifier,
) {
    val colors = EarTheme.colors
    Canvas(modifier) {
        val n = 4
        val cx = size.width / 2f
        val cy = size.height / 2f
        val radius = size.minDimension * 0.33f
        fun point(i: Int, r: Float): androidx.compose.ui.geometry.Offset {
            val a = (-90f + i * 90f) * (Math.PI / 180f).toFloat()
            return androidx.compose.ui.geometry.Offset(cx + cos(a) * r, cy + sin(a) * r)
        }
        for (ring in 1..3) {
            val path = Path()
            repeat(n) { i ->
                val p = point(i, radius * ring / 3f)
                if (i == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y)
            }
            path.close()
            drawPath(path, colors.hairline.copy(alpha = 0.45f), style = Stroke(1.dp.toPx()))
        }
        repeat(n) { i ->
            val p = point(i, radius)
            drawLine(colors.hairline.copy(alpha = 0.55f), androidx.compose.ui.geometry.Offset(cx, cy), p, 1.dp.toPx())
        }
        val data = Path()
        values.take(n).forEachIndexed { i, v ->
            val p = point(i, radius * v.coerceIn(0.04f, 1f))
            if (i == 0) data.moveTo(p.x, p.y) else data.lineTo(p.x, p.y)
        }
        data.close()
        drawPath(data, colors.accentBlue.copy(alpha = 0.24f))
        drawPath(data, colors.accentBlue, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))
        values.take(n).forEachIndexed { i, v ->
            drawCircle(colors.accentAmber, 3.5.dp.toPx(), point(i, radius * v.coerceIn(0.04f, 1f)))
        }
        val paint = android.graphics.Paint().apply {
            isAntiAlias = true
            color = colors.textMuted.toArgb()
            textSize = 10.sp.toPx()
            textAlign = android.graphics.Paint.Align.CENTER
        }
        labels.take(n).forEachIndexed { i, label ->
            val p = point(i, radius + 16.dp.toPx())
            drawContext.canvas.nativeCanvas.drawText(label, p.x, p.y + 3.dp.toPx(), paint)
        }
    }
}

/** Score ring with the percentage in the middle. */
@Composable
fun AccuracyRing(
    percent: Int,
    modifier: Modifier = Modifier,
    size: Dp = 96.dp,
) {
    val colors = EarTheme.colors
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 8.dp.toPx()
            drawArc(colors.surface3, -90f, 360f, false, style = Stroke(stroke, cap = StrokeCap.Round))
            drawArc(
                if (percent >= 80) colors.accentSage else colors.accentAmber,
                -90f,
                360f * (percent.coerceIn(0, 100) / 100f),
                false,
                style = Stroke(stroke, cap = StrokeCap.Round),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("$percent", style = EarTheme.typography.titleLarge, color = colors.textPrimary)
            Text("%", style = EarTheme.typography.monoBadge, color = colors.textMuted)
        }
    }
}

/** Three stars, filled by score. */
@Composable
fun StarRow(stars: Int, modifier: Modifier = Modifier, size: Dp = 28.dp) {
    val colors = EarTheme.colors
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        repeat(3) { i ->
            Icon(
                painter = painterResource(com.eartraining.R.drawable.ic_star),
                contentDescription = null,
                tint = if (i < stars) colors.accentAmber else colors.surface3,
                modifier = Modifier.size(size),
            )
        }
    }
}

/** Five-pip combo rail: the run's rhythm at a glance. */
@Composable
fun ComboRail(combo: Int, modifier: Modifier = Modifier) {
    val colors = EarTheme.colors
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(colors.surface1.copy(alpha = 0.55f))
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            painter = painterResource(com.eartraining.R.drawable.ic_flame),
            contentDescription = "Combo $combo",
            tint = if (combo >= 2) colors.accentAmber else colors.textMuted,
            modifier = Modifier.size(15.dp),
        )
        repeat(5) { i ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (i < combo) colors.accentAmber else colors.surface3),
            )
        }
        if (combo >= 2) {
            Text("x$combo", style = EarTheme.typography.labelSmall, color = colors.accentAmber)
        }
    }
}

/** One-shot radial pop on a correct answer. */
@Composable
fun StarBurst(trigger: Any?, color: Color, modifier: Modifier = Modifier) {
    val progress = remember { Animatable(1f) }
    LaunchedEffect(trigger) {
        if (trigger != null) {
            progress.snapTo(0f)
            progress.animateTo(1f, tween(520))
        }
    }
    Canvas(modifier) {
        val p = progress.value
        if (p >= 1f) return@Canvas
        val alpha = (1f - p).coerceIn(0f, 1f)
        val base = size.minDimension * 0.18f
        repeat(8) { i ->
            val a = (i * 45f) * (Math.PI / 180f).toFloat()
            val r = base + size.minDimension * 0.32f * p
            drawCircle(
                color = color.copy(alpha = alpha),
                radius = (3.2f * (1f - p * 0.5f)).dp.toPx(),
                center = androidx.compose.ui.geometry.Offset(
                    center.x + cos(a) * r,
                    center.y + sin(a) * r,
                ),
            )
        }
    }
}

/** Springy tile: the whole surface reacts to the press, no ripple. */
@Composable
fun PressTile(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(22.dp),
    content: @Composable () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.972f else 1f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMedium),
        label = "pressTile",
    )
    Box(
        modifier = modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .shadow(
                elevation = 8.dp,
                shape = shape,
                ambientColor = EarTheme.colors.bgCanvasBottom,
                spotColor = EarTheme.colors.bgCanvasBottom,
            )
            .clip(shape)
            .background(EarTheme.colors.bgCanvasBottom)
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 3.dp)
                .clip(shape)
                .background(EarTheme.colors.surface2)
                .drawBehind {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.White.copy(alpha = 0.05f), Color.Transparent),
                            endY = size.height * 0.42f,
                        )
                    )
                },
        ) { content() }
    }
}

/** Small world marker: interval, chord or scale. */
@Composable
fun WorldGlyph(@DrawableRes icon: Int, tint: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(tint.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(icon), null, tint = tint, modifier = Modifier.size(20.dp))
    }
}
