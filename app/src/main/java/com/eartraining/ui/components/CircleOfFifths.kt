package com.eartraining.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

enum class CircleDisplayMode { LETTERS, ROMAN, NASHVILLE, MIXED }

enum class CirclePalette(val colors: List<Color>) {
    FULL(
        listOf(
            Color(0xFFE8C547), Color(0xFFE89E3C), Color(0xFFE3773B), Color(0xFFD95B4F),
            Color(0xFFCC4F74), Color(0xFFAE569B), Color(0xFF7E60B8), Color(0xFF5172C4),
            Color(0xFF3D8EC2), Color(0xFF35A8A3), Color(0xFF47B57E), Color(0xFF95C253),
        ),
    ),
    SOFT(
        listOf(
            Color(0xFFD9C273), Color(0xFFD9A66A), Color(0xFFD48C66), Color(0xFFC9756E),
            Color(0xFFBA6B84), Color(0xFFA16D98), Color(0xFF8371A8), Color(0xFF687DB0),
            Color(0xFF5C91AD), Color(0xFF5BA09C), Color(0xFF69A889), Color(0xFF99B370),
        ),
    ),
    MONO(
        listOf(
            Color(0xFF6E9BE8), Color(0xFF6492DE), Color(0xFF5B88D3), Color(0xFF527EC8),
            Color(0xFF4C73BA), Color(0xFF4F6AB0), Color(0xFF5864A8), Color(0xFF5E6FA8),
            Color(0xFF567FA8), Color(0xFF4F8EA8), Color(0xFF539A9E), Color(0xFF5D988E),
        ),
    ),
}

data class CirclePosition(
    val major: String,
    val minor: String,
    val diminished: String,
    val signature: String,
    val majorRootPc: Int,
    val minorRootPc: Int,
    val dimRootPc: Int,
)

data class CircleChordSelection(
    val keyIndex: Int,
    val ring: Int, // 0 = major, 1 = minor, 2 = diminished
    val label: String,
    val rootPc: Int,
    val quality: String, // "maj", "min", "dim"
)

private val FIFTHS_DATA = listOf(
    CirclePosition("C", "Am", "B°", "0", 0, 9, 11),
    CirclePosition("G", "Em", "F♯°", "1♯", 7, 4, 6),
    CirclePosition("D", "Bm", "C♯°", "2♯", 2, 11, 1),
    CirclePosition("A", "F♯m", "G♯°", "3♯", 9, 6, 8),
    CirclePosition("E", "C♯m", "D♯°", "4♯", 4, 1, 3),
    CirclePosition("B", "G♯m", "A♯°", "5♯", 11, 8, 10),
    CirclePosition("G♭/F♯", "E♭m/D♯m", "F°", "6♭/6♯", 6, 3, 5),
    CirclePosition("D♭", "B♭m", "C°", "5♭", 1, 10, 0),
    CirclePosition("A♭", "Fm", "G°", "4♭", 8, 5, 7),
    CirclePosition("E♭", "Cm", "D°", "3♭", 3, 0, 2),
    CirclePosition("B♭", "Gm", "A°", "2♭", 10, 7, 9),
    CirclePosition("F", "Dm", "E°", "1♭", 5, 2, 4),
)

private const val STEP_RAD = (2.0 * PI / 12.0).toFloat()
private const val TOP_RAD = (-PI / 2.0).toFloat()
private const val STEP_DEG = 30f
private const val TOP_DEG = -90f

private class TilePopState(var pos: Float = -0.9f, var vel: Float = 4.5f)
private class WedgeEcho(val idx: Int, val ring: Int, val color: Color, var life: Float = 1f)

/**
 * Flat dark-theme Circle of Fifths for ÆtheLab ear training.
 *
 * - Complete 3-ring flat chromatic wheel (`Major` / `Minor` / `Diminished vii°`).
 * - Spring-animated T-shaped diatonic selection frame (`IV–I–V / ii–iii–vi / vii°`)
 *   with magnetic lock flash and key-colored flat aura.
 * - Geometry-matched wedge echo + detent bounce + harmonic radial vector (no generic circle ripples).
 * - Switchable display modes: [CircleDisplayMode.LETTERS], [CircleDisplayMode.ROMAN],
 *   [CircleDisplayMode.NASHVILLE], [CircleDisplayMode.MIXED].
 * - Supports tap & smooth drag-to-glide turntable interaction.
 */
@Composable
fun CircleOfFifths(
    selectedKeyIndex: Int = 0,
    onKeySelected: (Int) -> Unit = {},
    onChordPlayed: (CircleChordSelection) -> Unit = {},
    onHubClicked: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
    displayMode: CircleDisplayMode = CircleDisplayMode.LETTERS,
    palette: CirclePalette = CirclePalette.FULL,
    backgroundColor: Color = Color(0xFF0D121B),
    hubColor: Color = Color(0xFF121926),
) {
    val haptic = LocalHapticFeedback.current
    val safeSelectedKey = mod12(selectedKeyIndex)

    var bracketAngle by remember { mutableFloatStateOf(safeSelectedKey * STEP_RAD) }
    var bracketVel by remember { mutableFloatStateOf(0f) }
    var bracketFlash by remember { mutableFloatStateOf(0f) }
    var activeIdx by remember { mutableIntStateOf(-1) }
    var activeRing by remember { mutableIntStateOf(-1) }
    var activeLife by remember { mutableFloatStateOf(0f) }
    var frameTick by remember { mutableLongStateOf(0L) }
    var lastNanos by remember { mutableLongStateOf(0L) }
    var animationRequested by remember { mutableStateOf(false) }

    val pulses = remember { mutableMapOf<Int, Float>() }
    val pops = remember { mutableMapOf<Int, TilePopState>() }
    val echoes = remember { mutableListOf<WedgeEcho>() }
    val reusablePath = remember { Path() }

    val mainPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
    }
    val subPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }
    }

    var previousKey by remember { mutableIntStateOf(safeSelectedKey) }
    LaunchedEffect(safeSelectedKey) {
        if (safeSelectedKey != previousKey) {
            previousKey = safeSelectedKey
            bracketFlash = 1f
            animationRequested = true
        }
    }

    LaunchedEffect(safeSelectedKey, palette, animationRequested) {
        if (!animationRequested) return@LaunchedEffect
        lastNanos = 0L
        while (animationRequested) {
            var animating = false
            withFrameNanos { nanos ->
                val dt = if (lastNanos == 0L) 0.016f
                else ((nanos - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.032f)
                lastNanos = nanos
                val targetAng = safeSelectedKey * STEP_RAD
                var diff = targetAng - bracketAngle
                while (diff > PI.toFloat()) diff -= (2.0 * PI).toFloat()
                while (diff < -PI.toFloat()) diff += (2.0 * PI).toFloat()

                bracketVel = (bracketVel + diff * 210f * dt) * max(0f, 1f - 15f * dt)
                bracketAngle += bracketVel * dt
                if (abs(diff) > 0.001f || abs(bracketVel) > 0.001f) animating = true

                if (bracketFlash > 0f) {
                    bracketFlash = max(0f, bracketFlash - dt * 2.8f)
                    animating = true
                }

                val popIter = pops.entries.iterator()
                while (popIter.hasNext()) {
                    val (_, st) = popIter.next()
                    val force = -st.pos * 260f
                    st.vel = (st.vel + force * dt) * max(0f, 1f - 16f * dt)
                    st.pos += st.vel * dt
                    if (abs(st.pos) < 0.002f && abs(st.vel) < 0.01f) popIter.remove()
                    else animating = true
                }

                val pulseIter = pulses.entries.iterator()
                while (pulseIter.hasNext()) {
                    val entry = pulseIter.next()
                    val nv = entry.value - dt * 1.9f
                    if (nv <= 0f) pulseIter.remove()
                    else {
                        entry.setValue(nv)
                        animating = true
                    }
                }

                for (i in echoes.indices.reversed()) {
                    echoes[i].life -= dt * 2.4f
                    if (echoes[i].life <= 0f) echoes.removeAt(i) else animating = true
                }

                if (activeLife > 0f) {
                    activeLife = max(0f, activeLife - dt * 1.4f)
                    animating = true
                }

                if (animating) frameTick = nanos
            }
            if (!animating) animationRequested = false
        }
    }

    fun triggerCell(idx: Int, ring: Int) {
        val data = FIFTHS_DATA[idx]
        val quality = when (ring) {
            0 -> "maj"
            1 -> "min"
            else -> "dim"
        }
        val pc = when (ring) {
            0 -> data.majorRootPc
            1 -> data.minorRootPc
            else -> data.dimRootPc
        }
        val label = when (ring) {
            0 -> data.major
            1 -> data.minor
            else -> data.diminished
        }
        animationRequested = true
        val cellId = ring * 12 + idx
        pulses[cellId] = 1f
        pops[cellId] = TilePopState(pos = -0.9f, vel = 4.5f)
        echoes.add(WedgeEcho(idx, ring, palette.colors[idx]))
        activeIdx = idx
        activeRing = ring
        activeLife = 1f
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        if (ring == 0 && idx != safeSelectedKey) {
            bracketFlash = 1f
            onKeySelected(idx)
        }
        onChordPlayed(CircleChordSelection(idx, ring, label, pc, quality))
        frameTick++
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .testTag("circle_of_fifths")
            .semantics {
                contentDescription = "Circle of Fifths, selected key ${FIFTHS_DATA[safeSelectedKey].major} Major"
            }
            .pointerInput(safeSelectedKey, palette) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val cx = size.width * 0.5f
                    val cy = size.height * 0.5f
                    val rMax = min(size.width, size.height) * 0.49f
                    val rr = wheelRadii(rMax)

                    fun hitCell(pos: Offset): Pair<Int, Int>? {
                        val dx = pos.x - cx
                        val dy = pos.y - cy
                        val dist = hypot(dx, dy)
                        if (dist < rr.hub) return Pair(-1, -1) // hub
                        val ring = when {
                            dist in rr.majIn..rr.majOut -> 0
                            dist in rr.minIn..rr.minOut -> 1
                            dist in rr.dimIn..rr.dimOut -> 2
                            else -> return null
                        }
                        var ang = atan2(dy, dx) - (TOP_RAD - STEP_RAD * 0.5f)
                        while (ang < 0f) ang += (2.0 * PI).toFloat()
                        val idx = floor(ang / STEP_RAD).toInt() % 12
                        return Pair(ring, idx)
                    }

                    val first = hitCell(down.position) ?: return@awaitEachGesture
                    if (first.first == -1) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onHubClicked(safeSelectedKey)
                        return@awaitEachGesture
                    }
                    down.consume()
                    var lastIdx = first.second
                    triggerCell(first.second, first.first)

                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) break
                        val cur = hitCell(change.position)
                        if (cur != null && cur.first >= 0 && cur.second != lastIdx) {
                            lastIdx = cur.second
                            triggerCell(cur.second, cur.first)
                            change.consume()
                        }
                    }
                }
            },
    ) {
        if (frameTick == Long.MIN_VALUE) return@Canvas

        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val rMax = min(size.width, size.height) * 0.49f
        val rr = wheelRadii(rMax)
        val pal = palette.colors
        val gapDeg = 0.7f

        // Subtle outer circle frame
        drawCircle(color = backgroundColor, radius = rr.dimOut + 5f, center = Offset(cx, cy))
        drawCircle(
            color = Color.White.copy(alpha = 0.08f),
            radius = rr.dimOut + 5f,
            center = Offset(cx, cy),
            style = Stroke(width = 1f),
        )

        val ringSpecs = arrayOf(
            Triple(2, rr.dimIn to rr.dimOut, 0.14f to rMax * 0.056f),
            Triple(1, rr.minIn to rr.minOut, 0.07f to rMax * 0.070f),
            Triple(0, rr.majIn to rr.majOut, 0.00f to rMax * 0.088f),
        )

        for ((rIdx, rBounds, stylePair) in ringSpecs) {
            val (rIn, rOut) = rBounds
            val (darken, baseFs) = stylePair
            for (i in 0 until 12) {
                val cellId = rIdx * 12 + i
                val info = degreeInfo(i, rIdx, safeSelectedKey)
                val pulse = pulses[cellId] ?: 0f
                val pop = pops[cellId]?.pos ?: 0f
                val popRad = pop * rMax * 0.015f
                val baseColor = pal[i]

                var fill = if (info.inKey) {
                    lerp(baseColor, backgroundColor, darken)
                } else {
                    lerp(baseColor, Color(0xFF161E2B), 0.48f + rIdx * 0.05f)
                }
                if (pulse > 0.02f) fill = lerp(fill, Color.White, 0.35f * pulse)

                val startDeg = TOP_DEG + i * STEP_DEG - STEP_DEG * 0.5f + gapDeg - pop * 0.45f
                val sweepDeg = STEP_DEG - gapDeg * 2f + pop * 0.9f
                buildWedgePath(reusablePath, cx, cy, rIn - popRad * 0.35f, rOut + popRad, startDeg, sweepDeg)
                drawPath(reusablePath, fill)

                if (pulse > 0.05f) {
                    drawPath(reusablePath, Color.White.copy(alpha = (0.75f * pulse).coerceIn(0f, 1f)), style = Stroke(width = 1.6f))
                }

                // Centered upright typography with luminance-aware ink
                val aMid = TOP_RAD + i * STEP_RAD
                val rCenter = (rIn + rOut) * 0.5f
                val tx = cx + cos(aMid) * rCenter
                val ty = cy + sin(aMid) * rCenter
                val lum = luminance(fill)
                val ink = if (info.inKey) {
                    if (lum > 0.46f) Color(0xFF0C1119) else Color(0xFFF8FAFC)
                } else {
                    if (lum > 0.46f) Color(0xDB0C1119) else Color(0xD1F0F5FC)
                }

                val letter = when (rIdx) {
                    0 -> FIFTHS_DATA[i].major
                    1 -> FIFTHS_DATA[i].minor
                    else -> FIFTHS_DATA[i].diminished
                }
                val (mainText, subText) = formatText(letter, info, displayMode)
                mainPaint.color = ink.toArgb()
                if (subText != null) {
                    mainPaint.textSize = baseFs * 0.94f
                    drawContext.canvas.nativeCanvas.drawText(mainText, tx, ty - baseFs * 0.10f, mainPaint)
                    subPaint.textSize = baseFs * 0.56f
                    subPaint.color = (if (lum > 0.46f) Color(0xC70C1119) else Color(0xC2F0F5FC)).toArgb()
                    drawContext.canvas.nativeCanvas.drawText(subText, tx, ty + baseFs * 0.56f, subPaint)
                } else {
                    mainPaint.textSize = when {
                        mainText.length > 4 -> baseFs * 0.64f
                        mainText.length > 2 -> baseFs * 0.80f
                        else -> baseFs
                    }
                    drawContext.canvas.nativeCanvas.drawText(mainText, tx, ty + mainPaint.textSize * 0.34f, mainPaint)
                }
            }
        }

        // Key signature ring around inner collar
        for (i in 0 until 12) {
            val aMid = TOP_RAD + i * STEP_RAD
            val sx = cx + cos(aMid) * rr.sigRing
            val sy = cy + sin(aMid) * rr.sigRing
            val isSel = i == safeSelectedKey
            mainPaint.textSize = rMax * (if (isSel) 0.036f else 0.030f)
            mainPaint.color = (if (isSel) pal[i] else Color(0x9EC8D4E6)).toArgb()
            drawContext.canvas.nativeCanvas.drawText(FIFTHS_DATA[i].signature, sx, sy + mainPaint.textSize * 0.34f, mainPaint)
        }

        // Geometry-matched expanding wedge echo outlines
        echoes.forEach { ec ->
            val rInBase = when (ec.ring) {
                0 -> rr.majIn
                1 -> rr.minIn
                else -> rr.dimIn
            }
            val rOutBase = when (ec.ring) {
                0 -> rr.majOut
                1 -> rr.minOut
                else -> rr.dimOut
            }
            val progress = 1f - ec.life
            val expand = progress * rMax * 0.030f
            val sDeg = TOP_DEG + ec.idx * STEP_DEG - STEP_DEG * 0.5f + gapDeg - progress * 0.68f
            val swDeg = STEP_DEG - gapDeg * 2f + progress * 1.36f
            buildWedgePath(reusablePath, cx, cy, rInBase - expand * 0.45f, rOutBase + expand, sDeg, swDeg)
            drawPath(reusablePath, ec.color.copy(alpha = (ec.life * 0.72f).coerceIn(0f, 1f)), style = Stroke(width = max(1.2f, 2.8f * ec.life)))
            drawPath(reusablePath, Color.White.copy(alpha = (ec.life * 0.55f).coerceIn(0f, 1f)), style = Stroke(width = max(0.8f, 1.2f * ec.life)))
        }

        // Harmonic radial vector connecting hub to currently played chord
        if (activeLife > 0.05f && activeIdx >= 0 && activeRing >= 0) {
            val aPlay = TOP_RAD + activeIdx * STEP_RAD
            val rTarget = when (activeRing) {
                0 -> rr.majIn
                1 -> rr.minIn
                else -> rr.dimIn
            }
            drawLine(
                color = pal[activeIdx].copy(alpha = (activeLife * 0.65f).coerceIn(0f, 1f)),
                start = Offset(cx + cos(aPlay) * (rr.hub + 3f), cy + sin(aPlay) * (rr.hub + 3f)),
                end = Offset(cx + cos(aPlay) * (rTarget - 2f), cy + sin(aPlay) * (rTarget - 2f)),
                strokeWidth = 2f,
                cap = StrokeCap.Round,
            )
        }

        // Rotating flat T-shaped diatonic selection frame
        val expand = bracketFlash * 2.8f
        val centerDeg = TOP_DEG + Math.toDegrees(bracketAngle.toDouble()).toFloat()
        val aL3 = centerDeg - STEP_DEG * 1.5f + 0.25f
        val aL1 = centerDeg - STEP_DEG * 0.5f + 0.25f
        val r0 = rr.majIn - 2.2f - expand * 0.4f
        val rMid = rr.minOut + 2.8f + expand * 0.6f
        val rTop = rr.dimOut + 2.5f + expand

        reusablePath.reset()
        reusablePath.arcTo(Rect(cx - r0, cy - r0, cx + r0, cy + r0), aL3 + STEP_DEG * 3f - 0.5f, -(STEP_DEG * 3f - 0.5f), true)
        reusablePath.arcTo(Rect(cx - rMid, cy - rMid, cx + rMid, cy + rMid), aL3, STEP_DEG - 0.25f, false)
        reusablePath.arcTo(Rect(cx - rTop, cy - rTop, cx + rTop, cy + rTop), aL1, STEP_DEG - 0.5f, false)
        reusablePath.arcTo(Rect(cx - rMid, cy - rMid, cx + rMid, cy + rMid), aL1 + STEP_DEG - 0.25f, STEP_DEG - 0.25f, false)
        reusablePath.close()

        drawPath(
            reusablePath,
            color = pal[safeSelectedKey].copy(alpha = (0.34f + bracketFlash * 0.42f).coerceIn(0f, 0.85f)),
            style = Stroke(width = max(8f, rTop * 0.036f), join = StrokeJoin.Round),
        )
        drawPath(
            reusablePath,
            color = Color.White.copy(alpha = 0.96f),
            style = Stroke(width = max(2.6f, rTop * 0.0115f), join = StrokeJoin.Round),
        )

        // Flat dark center hub
        drawCircle(color = hubColor, radius = rr.hub, center = Offset(cx, cy))
        drawCircle(color = Color.White.copy(alpha = 0.10f), radius = rr.hub, center = Offset(cx, cy), style = Stroke(width = 1f))

        val sel = FIFTHS_DATA[safeSelectedKey]
        mainPaint.textSize = rMax * 0.125f
        mainPaint.color = Color(0xFFEEF2F8).toArgb()
        drawContext.canvas.nativeCanvas.drawText(sel.major, cx, cy - rr.hub * 0.34f, mainPaint)

        subPaint.textSize = rMax * 0.042f
        subPaint.color = Color(0xFF8E9CB3).toArgb()
        val sigText = if (sel.signature == "0") "0 alt." else sel.signature
        drawContext.canvas.nativeCanvas.drawText("$sigText · ${sel.minor}", cx, cy - rr.hub * 0.08f, subPaint)

        // Synced mini T-map inside hub
        val playDeg = if (activeLife > 0.05f && activeIdx >= 0 && activeRing >= 0) {
            degreeInfo(activeIdx, activeRing, safeSelectedKey).roman
        } else {
            ""
        }
        val mw = rr.hub * 0.33f
        val mh = rr.hub * 0.20f
        val mg = rr.hub * 0.045f
        val y0 = cy + rr.hub * 0.14f
        val cells = arrayOf(
            Triple(cx - mw * 1.5f - mg, y0 + mh + mg, "IV"),
            Triple(cx - mw * 0.5f, y0 + mh + mg, "I"),
            Triple(cx + mw * 0.5f + mg, y0 + mh + mg, "V"),
            Triple(cx - mw * 1.5f - mg, y0, "ii"),
            Triple(cx - mw * 0.5f, y0, "iii"),
            Triple(cx + mw * 0.5f + mg, y0, "vi"),
            Triple(cx - mw * 0.5f, y0 - mh - mg, "vii°"),
        )
        cells.forEach { (bx, by, label) ->
            val isLit = if (playDeg.isEmpty()) label == "I" else label == playDeg
            drawRoundRect(
                color = if (isLit) pal[safeSelectedKey] else Color.White.copy(alpha = 0.08f),
                topLeft = Offset(bx, by),
                size = Size(mw, mh),
                cornerRadius = CornerRadius(3f, 3f),
            )
            mainPaint.textSize = rr.hub * 0.11f
            mainPaint.color = (if (isLit) {
                if (luminance(pal[safeSelectedKey]) > 0.45f) Color(0xFF0D121B) else Color.White
            } else {
                Color(0xC7E8EEF6)
            }).toArgb()
            drawContext.canvas.nativeCanvas.drawText(label, bx + mw * 0.5f, by + mh * 0.53f + mainPaint.textSize * 0.32f, mainPaint)
        }
    }
}

private data class WheelRadii(
    val dimOut: Float,
    val dimIn: Float,
    val minOut: Float,
    val minIn: Float,
    val majOut: Float,
    val majIn: Float,
    val sigRing: Float,
    val hub: Float,
)

private fun wheelRadii(r: Float) = WheelRadii(
    dimOut = r * 0.96f,
    dimIn = r * 0.80f,
    minOut = r * 0.785f,
    minIn = r * 0.59f,
    majOut = r * 0.575f,
    majIn = r * 0.36f,
    sigRing = r * 0.308f,
    hub = r * 0.258f,
)

private data class DegreeInfo(val inKey: Boolean, val roman: String = "", val nashville: String = "")

private fun degreeInfo(idx: Int, ring: Int, sel: Int): DegreeInfo {
    val off = mod12(idx - sel)
    return when (ring) {
        0 -> when (off) {
            0 -> DegreeInfo(true, "I", "1")
            1 -> DegreeInfo(true, "V", "5")
            11 -> DegreeInfo(true, "IV", "4")
            else -> DegreeInfo(false)
        }
        1 -> when (off) {
            11 -> DegreeInfo(true, "ii", "2m")
            0 -> DegreeInfo(true, "vi", "6m")
            1 -> DegreeInfo(true, "iii", "3m")
            else -> DegreeInfo(false)
        }
        2 -> if (off == 0) DegreeInfo(true, "vii°", "7°") else DegreeInfo(false)
        else -> DegreeInfo(false)
    }
}

private fun formatText(letter: String, info: DegreeInfo, mode: CircleDisplayMode): Pair<String, String?> =
    when (mode) {
        CircleDisplayMode.LETTERS -> Pair(letter, null)
        CircleDisplayMode.ROMAN -> Pair(if (info.inKey) info.roman else letter, null)
        CircleDisplayMode.NASHVILLE -> Pair(if (info.inKey) info.nashville else letter, null)
        CircleDisplayMode.MIXED -> if (info.inKey) Pair(info.roman, letter) else Pair(letter, null)
    }

private fun buildWedgePath(path: Path, cx: Float, cy: Float, rIn: Float, rOut: Float, startDeg: Float, sweepDeg: Float) {
    path.reset()
    path.arcTo(Rect(cx - rOut, cy - rOut, cx + rOut, cy + rOut), startDeg, sweepDeg, true)
    path.arcTo(Rect(cx - rIn, cy - rIn, cx + rIn, cy + rIn), startDeg + sweepDeg, -sweepDeg, false)
    path.close()
}

private fun mod12(n: Int): Int = ((n % 12) + 12) % 12

private fun luminance(color: Color): Float = 0.2126f * color.red + 0.7152f * color.green + 0.0722f * color.blue

// Small key-name helpers used by Practice and the music-map tests.
private val circleMajorKeys = listOf("C", "G", "D", "A", "E", "B", "F#", "Db", "Ab", "Eb", "Bb", "F")
private val circleMinorKeys = listOf("Am", "Em", "Bm", "F#m", "C#m", "G#m", "D#m", "Bbm", "Fm", "Cm", "Gm", "Dm")
private val circlePitchClasses = listOf(0, 7, 2, 9, 4, 11, 6, 1, 8, 3, 10, 5)

fun circleIndexForPitchClass(pitchClass: Int): Int =
    circlePitchClasses.indexOf(((pitchClass % 12) + 12) % 12).coerceAtLeast(0)

fun circleKeyName(pitchClass: Int): String = circleMajorKeys[circleIndexForPitchClass(pitchClass)]

fun circleRelativeMinor(pitchClass: Int): String = circleMinorKeys[circleIndexForPitchClass(pitchClass)]

fun circleSignature(pitchClass: Int): String {
    val sharps = listOf(0, 1, 2, 3, 4, 5, 6, 5, 4, 3, 2, 1)
    val flats = listOf(0, 0, 0, 0, 0, 0, 0, 5, 4, 3, 2, 1)
    val index = circleIndexForPitchClass(pitchClass)
    val count = if (index <= 6) sharps[index] else flats[index]
    return when {
        count == 0 -> "0 sharps"
        count == 1 -> if (index <= 6) "1 sharp" else "1 flat"
        index <= 6 -> "$count sharps"
        else -> "$count flats"
    }
}
