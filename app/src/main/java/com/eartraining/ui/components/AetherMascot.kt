package com.eartraining.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.eartraining.ui.theme.EarTheme

enum class MascotMood { Listening, Curious, Proud, Happy }

@Composable
fun AetherMascot(
    mood: MascotMood = MascotMood.Happy,
    modifier: Modifier = Modifier,
) {
    val colors = EarTheme.colors
    val body = when (mood) {
        MascotMood.Listening -> colors.mascotListening
        MascotMood.Curious -> colors.mascotCurious
        MascotMood.Proud -> colors.mascotCelebrate
        MascotMood.Happy -> colors.accentBlue
    }
    val ink = colors.bgCanvasBottom

    Canvas(modifier = modifier.testTag("aether_mascot")) {
        val w = size.width
        val h = size.height
        val center = Offset(w * 0.5f, h * 0.55f)

        drawCircle(body.copy(alpha = 0.12f), radius = w * 0.48f, center = center)

        val ears = Path().apply {
            moveTo(w * 0.22f, h * 0.42f)
            lineTo(w * 0.13f, h * 0.08f)
            lineTo(w * 0.43f, h * 0.24f)
            close()
            moveTo(w * 0.78f, h * 0.42f)
            lineTo(w * 0.87f, h * 0.08f)
            lineTo(w * 0.57f, h * 0.24f)
            close()
        }
        drawPath(ears, body)

        drawOval(
            color = body,
            topLeft = Offset(w * 0.18f, h * 0.22f),
            size = Size(w * 0.64f, h * 0.64f),
        )

        // Headphone band and cups: the "listening" signature.
        drawArc(
            color = ink,
            startAngle = 200f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(w * 0.20f, h * 0.14f),
            size = Size(w * 0.60f, h * 0.52f),
            style = Stroke(width = w * 0.035f, cap = StrokeCap.Round),
        )
        drawCircle(ink, radius = w * 0.075f, center = Offset(w * 0.21f, h * 0.45f))
        drawCircle(ink, radius = w * 0.075f, center = Offset(w * 0.79f, h * 0.45f))

        val eyeY = h * 0.48f
        val eyeR = w * 0.105f
        if (mood == MascotMood.Listening) {
            drawArc(
                color = Color.White,
                startAngle = 200f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(w * 0.27f, eyeY - eyeR),
                size = Size(eyeR * 2, eyeR * 2),
                style = Stroke(width = w * 0.035f, cap = StrokeCap.Round),
            )
            drawArc(
                color = Color.White,
                startAngle = 200f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(w * 0.52f, eyeY - eyeR),
                size = Size(eyeR * 2, eyeR * 2),
                style = Stroke(width = w * 0.035f, cap = StrokeCap.Round),
            )
        } else {
            listOf(w * 0.35f, w * 0.65f).forEach { x ->
                drawCircle(Color.White, radius = eyeR, center = Offset(x, eyeY))
                drawCircle(ink, radius = eyeR * 0.48f, center = Offset(x + w * 0.015f, eyeY + h * 0.01f))
                drawCircle(Color.White, radius = eyeR * 0.15f, center = Offset(x - w * 0.02f, eyeY - h * 0.03f))
            }
        }

        val smileWidth = if (mood == MascotMood.Proud) w * 0.30f else w * 0.22f
        drawArc(
            color = ink,
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(center.x - smileWidth / 2, h * 0.58f),
            size = Size(smileWidth, h * 0.18f),
            style = Stroke(width = w * 0.035f, cap = StrokeCap.Round),
        )

        drawCircle(body, radius = w * 0.075f, center = Offset(w * 0.34f, h * 0.88f))
        drawCircle(body, radius = w * 0.075f, center = Offset(w * 0.66f, h * 0.88f))
    }
}
