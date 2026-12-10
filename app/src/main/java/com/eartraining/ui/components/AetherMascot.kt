package com.eartraining.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import com.eartraining.ui.theme.EarTheme
import kotlin.math.PI
import kotlin.math.sin

enum class MascotMood { Listening, Curious, Proud, Happy, Sleepy }

enum class MascotBodyForm {
    BlobAura,    // Compact obsidian blob-cat with iridescent aura
    SoulFluid,   // Translucent Soul-inspired chromatic spirit
    CatCurious,  // Sleek black cat with huge expressive white-rimmed eyes
    Rocker,      // Energetic guitarist / celebratory leap
    SleepyNeon,  // Cozy neon-outline cat with floating Zzz
}

@Composable
fun AetherMascot(
    mood: MascotMood = MascotMood.Happy,
    modifier: Modifier = Modifier,
    bodyForm: MascotBodyForm = defaultFormForMood(mood),
    isAudioActive: Boolean = false,
    reducedMotion: Boolean = false,
) {
    val colors = EarTheme.colors
    val infinite = rememberInfiniteTransition(label = "mascotChoreo")

    val breathPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isAudioActive) 900 else 2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "breathPhase"
    )
    val auraRotation by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "auraRotation"
    )
    val bounceOffset by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = when (mood) {
                    MascotMood.Proud -> 520
                    MascotMood.Listening -> 700
                    else -> 1800
                },
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bounce"
    )

    val tiltTarget = when (mood) {
        MascotMood.Curious -> -7f
        MascotMood.Proud -> 5f * sin(breathPhase)
        MascotMood.Listening -> 2.5f * sin(breathPhase)
        else -> 0f
    }
    val animatedTilt by animateFloatAsState(
        targetValue = if (reducedMotion) 0f else tiltTarget,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
        label = "tilt"
    )

    val primaryGlow by animateColorAsState(
        targetValue = when (mood) {
            MascotMood.Listening -> colors.mascotListening
            MascotMood.Curious -> colors.mascotCurious
            MascotMood.Proud -> colors.mascotCelebrate
            MascotMood.Sleepy -> colors.mascotSleepy
            MascotMood.Happy -> colors.accentBlue
        },
        animationSpec = tween(durationMillis = 360),
        label = "primaryGlow"
    )

    // Pre-allocate Paths outside DrawScope to avoid per-frame allocations
    val bodyPath = remember { Path() }
    val earPath = remember { Path() }
    val tailPath = remember { Path() }
    val guitarPath = remember { Path() }

    val squashX = if (reducedMotion) 1f else 1f + 0.035f * sin(breathPhase)
    val squashY = if (reducedMotion) 1f else 1f - 0.035f * sin(breathPhase)
    val floatY = if (reducedMotion) 0f else when (mood) {
        MascotMood.Proud -> -8f * bounceOffset
        MascotMood.Listening -> -3f * bounceOffset
        else -> -2f * sin(breathPhase)
    }

    Canvas(
        modifier = modifier
            .testTag("aether_mascot")
            .graphicsLayer {
                scaleX = squashX
                scaleY = squashY
                translationY = floatY
                rotationZ = animatedTilt
            }
    ) {
        val w = size.width
        val h = size.height

        when (bodyForm) {
            MascotBodyForm.BlobAura -> drawBlobAuraCat(
                w = w,
                h = h,
                mood = mood,
                obsidian = colors.mascotObsidian,
                auraStops = colors.mascotAuraStops,
                auraRotation = if (reducedMotion) 0f else auraRotation,
                pulse = if (isAudioActive && !reducedMotion) 0.5f + 0.5f * sin(breathPhase * 2f) else 0.25f,
                bodyPath = bodyPath,
            )

            MascotBodyForm.SoulFluid -> drawSoulFluidCat(
                w = w,
                h = h,
                primaryGlow = primaryGlow,
                secondaryGlow = colors.accentBlue,
                phase = if (reducedMotion) 0f else breathPhase,
                bodyPath = bodyPath,
                tailPath = tailPath,
            )

            MascotBodyForm.CatCurious -> drawCuriousBlackCat(
                w = w,
                h = h,
                obsidian = colors.mascotObsidian,
                accentGlow = primaryGlow,
                phase = if (reducedMotion) 0f else breathPhase,
                bodyPath = bodyPath,
                tailPath = tailPath,
            )

            MascotBodyForm.Rocker -> drawRockerCat(
                w = w,
                h = h,
                obsidian = colors.mascotObsidian,
                accent = primaryGlow,
                phase = if (reducedMotion) 0f else breathPhase,
                bodyPath = bodyPath,
                guitarPath = guitarPath,
                earPath = earPath,
            )

            MascotBodyForm.SleepyNeon -> drawSleepyNeonCat(
                w = w,
                h = h,
                neonColor = colors.mascotSleepy,
                phase = if (reducedMotion) 0f else breathPhase,
                bodyPath = bodyPath,
            )
        }
    }
}

private fun defaultFormForMood(mood: MascotMood): MascotBodyForm = when (mood) {
    MascotMood.Happy -> MascotBodyForm.BlobAura
    MascotMood.Listening -> MascotBodyForm.SoulFluid
    MascotMood.Curious -> MascotBodyForm.CatCurious
    MascotMood.Proud -> MascotBodyForm.Rocker
    MascotMood.Sleepy -> MascotBodyForm.SleepyNeon
}

private fun DrawScope.drawBlobAuraCat(
    w: Float,
    h: Float,
    mood: MascotMood,
    obsidian: Color,
    auraStops: List<Color>,
    auraRotation: Float,
    pulse: Float,
    bodyPath: Path,
) {
    val cx = w * 0.5f
    val baseY = h * 0.84f

    // Floor reflection glow
    drawOval(
        brush = Brush.horizontalGradient(
            listOf(Color.Transparent, auraStops[0].copy(alpha = 0.45f), auraStops[2].copy(alpha = 0.45f), Color.Transparent)
        ),
        topLeft = Offset(w * 0.14f, baseY - h * 0.02f),
        size = Size(w * 0.72f, h * 0.07f),
    )

    bodyPath.reset()
    bodyPath.apply {
        moveTo(w * 0.22f, baseY)
        cubicTo(w * 0.16f, h * 0.62f, w * 0.20f, h * 0.40f, w * 0.26f, h * 0.34f)
        // Left ear
        lineTo(w * 0.24f, h * 0.16f)
        quadraticTo(w * 0.34f, h * 0.20f, w * 0.41f, h * 0.27f)
        // Head top
        quadraticTo(cx, h * 0.24f, w * 0.59f, h * 0.27f)
        // Right ear
        quadraticTo(w * 0.66f, h * 0.20f, w * 0.76f, h * 0.16f)
        lineTo(w * 0.74f, h * 0.34f)
        cubicTo(w * 0.80f, h * 0.40f, w * 0.84f, h * 0.62f, w * 0.78f, baseY)
        quadraticTo(cx, baseY + h * 0.03f, w * 0.22f, baseY)
        close()
    }

    // Soft outer iridescent halo
    rotate(auraRotation, pivot = Offset(cx, h * 0.52f)) {
        drawPath(
            path = bodyPath,
            brush = Brush.sweepGradient(auraStops, center = Offset(cx, h * 0.52f)),
            alpha = 0.35f + 0.25f * pulse,
            style = Stroke(width = w * 0.075f, join = StrokeJoin.Round, cap = StrokeCap.Round),
        )
    }

    // Obsidian body
    drawPath(path = bodyPath, color = obsidian)

    // Crisp luminous rim
    rotate(auraRotation, pivot = Offset(cx, h * 0.52f)) {
        drawPath(
            path = bodyPath,
            brush = Brush.sweepGradient(auraStops, center = Offset(cx, h * 0.52f)),
            style = Stroke(width = w * 0.028f, join = StrokeJoin.Round, cap = StrokeCap.Round),
        )
    }

    // Whiskers
    val whiskerColor = Color.White.copy(alpha = 0.55f)
    listOf(-1f, 1f).forEach { dir ->
        val startX = cx + dir * w * 0.24f
        drawLine(whiskerColor, Offset(startX, h * 0.50f), Offset(startX + dir * w * 0.14f, h * 0.47f), strokeWidth = 1.6f)
        drawLine(whiskerColor, Offset(startX, h * 0.54f), Offset(startX + dir * w * 0.15f, h * 0.54f), strokeWidth = 1.6f)
    }

    // Glowing dot eyes & ":3" mouth
    val eyeY = h * 0.46f
    if (mood == MascotMood.Listening) {
        drawArc(Color.White, 195f, 150f, false, Offset(w * 0.31f, eyeY - w * 0.03f), Size(w * 0.10f, w * 0.07f), style = Stroke(w * 0.025f, cap = StrokeCap.Round))
        drawArc(Color.White, 195f, 150f, false, Offset(w * 0.59f, eyeY - w * 0.03f), Size(w * 0.10f, w * 0.07f), style = Stroke(w * 0.025f, cap = StrokeCap.Round))
    } else {
        drawCircle(Color.White, radius = w * 0.042f, center = Offset(w * 0.37f, eyeY))
        drawCircle(Color.White, radius = w * 0.042f, center = Offset(w * 0.63f, eyeY))
    }
    // Cute 'w' mouth
    drawArc(Color.White, 0f, 180f, false, Offset(cx - w * 0.05f, h * 0.49f), Size(w * 0.05f, h * 0.04f), style = Stroke(w * 0.022f, cap = StrokeCap.Round))
    drawArc(Color.White, 0f, 180f, false, Offset(cx, h * 0.49f), Size(w * 0.05f, h * 0.04f), style = Stroke(w * 0.022f, cap = StrokeCap.Round))
}

private fun DrawScope.drawSoulFluidCat(
    w: Float,
    h: Float,
    primaryGlow: Color,
    secondaryGlow: Color,
    phase: Float,
    bodyPath: Path,
    tailPath: Path,
) {
    val sway = sin(phase) * w * 0.03f
    bodyPath.reset()
    bodyPath.apply {
        // Tail rising on the left
        moveTo(w * 0.24f, h * 0.62f)
        cubicTo(w * 0.10f + sway, h * 0.52f, w * 0.10f - sway, h * 0.28f, w * 0.18f + sway, h * 0.24f)
        cubicTo(w * 0.24f + sway, h * 0.23f, w * 0.24f, h * 0.45f, w * 0.32f, h * 0.46f)
        // Back & head
        quadraticTo(w * 0.48f, h * 0.42f, w * 0.56f, h * 0.36f)
        // Ears
        lineTo(w * 0.58f, h * 0.20f)
        lineTo(w * 0.66f, h * 0.30f)
        lineTo(w * 0.74f, h * 0.30f)
        lineTo(w * 0.80f, h * 0.20f)
        lineTo(w * 0.83f, h * 0.40f)
        // Front chest & paws
        cubicTo(w * 0.86f, h * 0.52f, w * 0.78f, h * 0.60f, w * 0.74f, h * 0.78f)
        cubicTo(w * 0.73f, h * 0.84f, w * 0.65f, h * 0.84f, w * 0.64f, h * 0.76f)
        lineTo(w * 0.62f, h * 0.66f)
        // Inner leg
        cubicTo(w * 0.58f, h * 0.84f, w * 0.50f, h * 0.84f, w * 0.50f, h * 0.72f)
        quadraticTo(w * 0.42f, h * 0.68f, w * 0.34f, h * 0.76f)
        cubicTo(w * 0.32f, h * 0.84f, w * 0.24f, h * 0.84f, w * 0.24f, h * 0.62f)
        close()
    }

    drawPath(
        path = bodyPath,
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF0D131F), secondaryGlow.copy(alpha = 0.85f), primaryGlow),
            center = Offset(w * 0.52f, h * 0.54f),
            radius = w * 0.46f,
        ),
    )
    drawPath(
        path = bodyPath,
        color = primaryGlow.copy(alpha = 0.45f),
        style = Stroke(width = w * 0.03f, join = StrokeJoin.Round),
    )
}

private fun DrawScope.drawCuriousBlackCat(
    w: Float,
    h: Float,
    obsidian: Color,
    accentGlow: Color,
    phase: Float,
    bodyPath: Path,
    tailPath: Path,
) {
    // Expressive curled tail
    tailPath.reset()
    tailPath.apply {
        moveTo(w * 0.58f, h * 0.70f)
        cubicTo(w * 0.86f, h * 0.66f, w * 0.88f, h * 0.90f, w * 0.50f + sin(phase) * w * 0.03f, h * 0.88f)
    }
    drawPath(
        path = tailPath,
        color = obsidian,
        style = Stroke(width = w * 0.10f, cap = StrokeCap.Round),
    )

    // Compact body + big tilted head
    drawOval(obsidian, topLeft = Offset(w * 0.28f, h * 0.54f), size = Size(w * 0.38f, h * 0.28f))
    withTransform({ rotate(-8f, pivot = Offset(w * 0.44f, h * 0.38f)) }) {
        bodyPath.reset()
        bodyPath.apply {
            moveTo(w * 0.24f, h * 0.32f)
            lineTo(w * 0.26f, h * 0.12f)
            lineTo(w * 0.40f, h * 0.24f)
            quadraticTo(w * 0.50f, h * 0.22f, w * 0.58f, h * 0.25f)
            lineTo(w * 0.72f, h * 0.18f)
            lineTo(w * 0.68f, h * 0.38f)
            close()
        }
        drawPath(bodyPath, obsidian)
        drawOval(obsidian, topLeft = Offset(w * 0.20f, h * 0.22f), size = Size(w * 0.50f, h * 0.38f))

        // Huge white-rimmed expressive eyes
        listOf(w * 0.33f to w * 0.095f, w * 0.53f to w * 0.105f).forEach { (ex, er) ->
            drawCircle(Color.White, radius = er, center = Offset(ex, h * 0.41f))
            drawCircle(obsidian, radius = er * 0.58f, center = Offset(ex + w * 0.01f, h * 0.41f))
            drawCircle(accentGlow, radius = er * 0.22f, center = Offset(ex - er * 0.2f, h * 0.39f))
        }
    }
}

private fun DrawScope.drawRockerCat(
    w: Float,
    h: Float,
    obsidian: Color,
    accent: Color,
    phase: Float,
    bodyPath: Path,
    guitarPath: Path,
    earPath: Path,
) {
    // Dynamic angular energy shards around the rocker cat
    val shardOffset = sin(phase) * w * 0.025f
    earPath.reset()
    earPath.apply {
        moveTo(w * 0.14f, h * 0.34f + shardOffset)
        lineTo(w * 0.22f, h * 0.30f + shardOffset)
        lineTo(w * 0.18f, h * 0.40f + shardOffset)
        close()
        moveTo(w * 0.84f, h * 0.52f - shardOffset)
        lineTo(w * 0.92f, h * 0.46f - shardOffset)
        lineTo(w * 0.86f, h * 0.60f - shardOffset)
        close()
    }
    drawPath(earPath, accent.copy(alpha = 0.75f))

    // Cat silhouette with raised paw
    bodyPath.reset()
    bodyPath.apply {
        moveTo(w * 0.30f, h * 0.82f)
        lineTo(w * 0.32f, h * 0.46f)
        lineTo(w * 0.20f, h * 0.26f) // raised paw
        lineTo(w * 0.28f, h * 0.22f)
        lineTo(w * 0.36f, h * 0.36f)
        lineTo(w * 0.36f, h * 0.16f) // left ear
        lineTo(w * 0.46f, h * 0.26f)
        lineTo(w * 0.56f, h * 0.26f)
        lineTo(w * 0.64f, h * 0.14f) // right ear
        lineTo(w * 0.66f, h * 0.40f)
        lineTo(w * 0.74f, h * 0.82f)
        close()
    }
    drawPath(bodyPath, obsidian)
    drawPath(
        path = bodyPath,
        color = accent.copy(alpha = 0.55f),
        style = Stroke(width = w * 0.03f, join = StrokeJoin.Round, cap = StrokeCap.Round),
    )

    // Electric guitar silhouette
    guitarPath.reset()
    guitarPath.apply {
        moveTo(w * 0.26f, h * 0.62f)
        cubicTo(w * 0.22f, h * 0.50f, w * 0.42f, h * 0.48f, w * 0.48f, h * 0.56f)
        lineTo(w * 0.84f, h * 0.32f)
        lineTo(w * 0.87f, h * 0.36f)
        lineTo(w * 0.50f, h * 0.62f)
        cubicTo(w * 0.48f, h * 0.74f, w * 0.28f, h * 0.76f, w * 0.26f, h * 0.62f)
        close()
    }
    drawPath(guitarPath, accent)

    // Confident eyes
    drawCircle(Color.White, radius = w * 0.045f, center = Offset(w * 0.44f, h * 0.34f))
    drawCircle(Color.White, radius = w * 0.045f, center = Offset(w * 0.56f, h * 0.34f))
}

private fun DrawScope.drawSleepyNeonCat(
    w: Float,
    h: Float,
    neonColor: Color,
    phase: Float,
    bodyPath: Path,
) {
    bodyPath.reset()
    bodyPath.apply {
        moveTo(w * 0.22f, h * 0.70f)
        lineTo(w * 0.14f, h * 0.66f) // tail
        lineTo(w * 0.26f, h * 0.62f)
        lineTo(w * 0.36f, h * 0.42f) // left ear
        lineTo(w * 0.46f, h * 0.50f)
        lineTo(w * 0.56f, h * 0.50f)
        lineTo(w * 0.64f, h * 0.40f) // right ear
        cubicTo(w * 0.78f, h * 0.48f, w * 0.78f, h * 0.70f, w * 0.66f, h * 0.72f)
        lineTo(w * 0.22f, h * 0.70f)
        close()
    }
    drawPath(
        path = bodyPath,
        color = neonColor.copy(alpha = 0.28f),
        style = Stroke(width = w * 0.07f, join = StrokeJoin.Round, cap = StrokeCap.Round),
    )
    drawPath(
        path = bodyPath,
        color = neonColor,
        style = Stroke(width = w * 0.025f, join = StrokeJoin.Round, cap = StrokeCap.Round),
    )
    // Closed sleepy dash eyes
    drawLine(neonColor, Offset(w * 0.42f, h * 0.62f), Offset(w * 0.49f, h * 0.62f), strokeWidth = w * 0.025f, cap = StrokeCap.Round)
    drawLine(neonColor, Offset(w * 0.57f, h * 0.62f), Offset(w * 0.64f, h * 0.62f), strokeWidth = w * 0.025f, cap = StrokeCap.Round)

    // Floating Zzz indicators
    val drift = sin(phase) * h * 0.03f
    drawRoundRect(
        color = neonColor.copy(alpha = 0.8f),
        topLeft = Offset(w * 0.74f, h * 0.32f + drift),
        size = Size(w * 0.08f, h * 0.025f),
        cornerRadius = CornerRadius(4f, 4f),
    )
    drawRoundRect(
        color = neonColor.copy(alpha = 0.55f),
        topLeft = Offset(w * 0.82f, h * 0.22f - drift),
        size = Size(w * 0.06f, h * 0.02f),
        cornerRadius = CornerRadius(4f, 4f),
    )
}
