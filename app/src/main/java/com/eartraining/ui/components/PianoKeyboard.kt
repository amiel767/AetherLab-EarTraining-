package com.eartraining.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.eartraining.domain.Pitch
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

private val whiteOffsets = intArrayOf(0, 2, 4, 5, 7, 9, 11)
private val blackOffsets = intArrayOf(1, 3, 6, 8, 10)
private val blackAnchors = intArrayOf(0, 1, 3, 4, 5)
private val blackOpticalOffsets = floatArrayOf(-0.055f, 0.055f, -0.075f, 0.0f, 0.075f)

// Definitive locked perspective angle (54° max tilt)
private const val CAMERA_ELEVATION_DEG = 54f
private const val KEY_LENGTH = 3.55f
private const val WHITE_THICKNESS = 0.56f
private const val BLACK_HEIGHT = 0.48f

enum class PianoTheme(
    val displayName: String,
    val isLight: Boolean,
    val chassisTop: List<Color>,
    val fallFace: List<Color>,
    val cheekTop: List<Color>,
    val cheekWallLeft: Color,
    val cheekWallRight: Color,
    val cheekFront: List<Color>,
    val lipFront: List<Color>,
    val felt: List<Color>,
    val wellFloor: Color,
    val whiteTop: List<Color>,
    val whiteFront: List<Color>,
    val whiteSide: List<Color>,
    val blackTop: List<Color>,
    val blackFront: List<Color>,
    val blackLeft: List<Color>,
    val blackRight: List<Color>,
    val blackSpecularAlpha: Float,
    val shadowTint: Color,
    val cLabel: Color,
    val accentBlue: Color,
    val accentSage: Color,
    val accentGold: Color,
) {
    /** Default: crisp off-white & matte studio slate grey keys. */
    SLATE(
        displayName = "Ardoise",
        isLight = false,
        chassisTop = listOf(Color(0xFF2E394C), Color(0xFF1F2838), Color(0xFF141B27)),
        fallFace = listOf(Color(0xFF273244), Color(0xFF18202F), Color(0xFF0F1520), Color(0xFF090D14)),
        cheekTop = listOf(Color(0xFF334056), Color(0xFF222C3E), Color(0xFF18202E)),
        cheekWallLeft = Color(0xFF0E131D),
        cheekWallRight = Color(0xFF0B0F18),
        cheekFront = listOf(Color(0xFF2A3447), Color(0xFF18202E), Color(0xFF0D121B)),
        lipFront = listOf(Color(0xFF283346), Color(0xFF161E2C), Color(0xFF0A0E16)),
        felt = listOf(Color(0xFF2B3342), Color(0xFF64728A), Color(0xFF3B4557)),
        wellFloor = Color(0xFF070A10),
        whiteTop = listOf(Color(0xFFE2E7EE), Color(0xFFF4F7FA), Color(0xFFFCFDFE), Color(0xFFDCE2EA)),
        whiteFront = listOf(Color(0xFFCBD3DE), Color(0xFFE6EBF2), Color(0xFF9FAAB9), Color(0xFF616B7A)),
        whiteSide = listOf(Color(0xFFC4CCD7), Color(0xFF6B7686)),
        blackTop = listOf(Color(0xFF414A59), Color(0xFF5B6678), Color(0xFF707C91)),
        blackFront = listOf(Color(0xFF7D899E), Color(0xFF485263), Color(0xFF232A36)),
        blackLeft = listOf(Color(0xFF1B212B), Color(0xFF485263)),
        blackRight = listOf(Color(0xFF7B879B), Color(0xFF28303E)),
        blackSpecularAlpha = 0.50f,
        shadowTint = Color(0xFF0D131E),
        cLabel = Color(0xB81E2632),
        accentBlue = Color(0xFF6E9BE8),
        accentSage = Color(0xFF86A394),
        accentGold = Color(0xFFE4BD74),
    ),

    /** Classic concert grand ebony & ivory with crimson baize felt. */
    NOCTURNE(
        displayName = "Ébène",
        isLight = false,
        chassisTop = listOf(Color(0xFF263042), Color(0xFF192130), Color(0xFF111722)),
        fallFace = listOf(Color(0xFF222B3C), Color(0xFF131924), Color(0xFF0A0E16), Color(0xFF06080D)),
        cheekTop = listOf(Color(0xFF2B3548), Color(0xFF1D2535), Color(0xFF141B27)),
        cheekWallLeft = Color(0xFF0B0F17),
        cheekWallRight = Color(0xFF090C12),
        cheekFront = listOf(Color(0xFF242E40), Color(0xFF151C28), Color(0xFF090D14)),
        lipFront = listOf(Color(0xFF222C3E), Color(0xFF141B26), Color(0xFF070A10)),
        felt = listOf(Color(0xFF3C0E15), Color(0xFF9F2634), Color(0xFF58131B)),
        wellFloor = Color(0xFF05070B),
        whiteTop = listOf(Color(0xFFDED6C5), Color(0xFFF4EFE4), Color(0xFFFCF9F2), Color(0xFFE0D8C6)),
        whiteFront = listOf(Color(0xFFCCC3AF), Color(0xFFE5DEC9), Color(0xFF9E9580), Color(0xFF5A5345)),
        whiteSide = listOf(Color(0xFFC7BFA9), Color(0xFF6F6857)),
        blackTop = listOf(Color(0xFF171C24), Color(0xFF262D3A), Color(0xFF394354)),
        blackFront = listOf(Color(0xFF4B566B), Color(0xFF1B212C), Color(0xFF080A0F)),
        blackLeft = listOf(Color(0xFF07090D), Color(0xFF2A3342)),
        blackRight = listOf(Color(0xFF414B5E), Color(0xFF0B0E14)),
        blackSpecularAlpha = 0.44f,
        shadowTint = Color(0xFF0B0D14),
        cLabel = Color(0xB820242C),
        accentBlue = Color(0xFF6E9BE8),
        accentSage = Color(0xFF86A394),
        accentGold = Color(0xFFE4BD74),
    ),

    /** Minimalist bright daylight studio deck. */
    LIGHT(
        displayName = "Clair",
        isLight = true,
        chassisTop = listOf(Color(0xFFDFE5EE), Color(0xFFCBD3DF), Color(0xFFB8C2D1)),
        fallFace = listOf(Color(0xFFD4DCE8), Color(0xFFBEC8D6), Color(0xFFA7B3C4), Color(0xFF8D9AAE)),
        cheekTop = listOf(Color(0xFFE6ECF4), Color(0xFFCFD7E3), Color(0xFFBCC6D5)),
        cheekWallLeft = Color(0xFF9AA6B8),
        cheekWallRight = Color(0xFF929FB2),
        cheekFront = listOf(Color(0xFFD6DEE9), Color(0xFFBAC4D4), Color(0xFF8E9BB0)),
        lipFront = listOf(Color(0xFFCFD7E4), Color(0xFFAEB9CA), Color(0xFF7F8CA0)),
        felt = listOf(Color(0xFF4B586E), Color(0xFF7D8DA6), Color(0xFF56647B)),
        wellFloor = Color(0xFF6A7586),
        whiteTop = listOf(Color(0xFFEAEEF4), Color(0xFFF8FAFC), Color(0xFFFFFFFF), Color(0xFFE5EAF1)),
        whiteFront = listOf(Color(0xFFD5DCE6), Color(0xFFEEF2F7), Color(0xFFB3BCCB), Color(0xFF7F8A9C)),
        whiteSide = listOf(Color(0xFFCDD5E0), Color(0xFF8C97A8)),
        blackTop = listOf(Color(0xFF4F5B6E), Color(0xFF677489), Color(0xFF7D8B9F)),
        blackFront = listOf(Color(0xFF8D9BB0), Color(0xFF546073), Color(0xFF2E3645)),
        blackLeft = listOf(Color(0xFF2C3442), Color(0xFF5A677B)),
        blackRight = listOf(Color(0xFF8C99AE), Color(0xFF3B4454)),
        blackSpecularAlpha = 0.56f,
        shadowTint = Color(0xFF1D2736),
        cLabel = Color(0xAD1E2838),
        accentBlue = Color(0xFF4C7BD1),
        accentSage = Color(0xFF5E8873),
        accentGold = Color(0xFFCF9E3E),
    ),

    /** Vintage warm walnut chassis with deep espresso keys. */
    WALNUT(
        displayName = "Noyer",
        isLight = false,
        chassisTop = listOf(Color(0xFF5B3B28), Color(0xFF3F271A), Color(0xFF2B1910)),
        fallFace = listOf(Color(0xFF4A2E1E), Color(0xFF311D13), Color(0xFF1E110B), Color(0xFF120A06)),
        cheekTop = listOf(Color(0xFF66432D), Color(0xFF472C1C), Color(0xFF301C12)),
        cheekWallLeft = Color(0xFF24150E),
        cheekWallRight = Color(0xFF1D100A),
        cheekFront = listOf(Color(0xFF543523), Color(0xFF362014), Color(0xFF1C1009)),
        lipFront = listOf(Color(0xFF4E3120), Color(0xFF2E1B11), Color(0xFF170D08)),
        felt = listOf(Color(0xFF591219), Color(0xFFA82633), Color(0xFF61131B)),
        wellFloor = Color(0xFF0F0805),
        whiteTop = listOf(Color(0xFFE4D9C5), Color(0xFFF4EBDA), Color(0xFFFBF6EC), Color(0xFFE3D7C0)),
        whiteFront = listOf(Color(0xFFCFC2A8), Color(0xFFE7DCC4), Color(0xFFA2947A), Color(0xFF5F5442)),
        whiteSide = listOf(Color(0xFFCABBA1), Color(0xFF70634E)),
        blackTop = listOf(Color(0xFF241B17), Color(0xFF382922), Color(0xFF4D3930)),
        blackFront = listOf(Color(0xFF61483D), Color(0xFF2D201A), Color(0xFF110C09)),
        blackLeft = listOf(Color(0xFF120C09), Color(0xFF3D2D25)),
        blackRight = listOf(Color(0xFF5A4439), Color(0xFF1A120E)),
        blackSpecularAlpha = 0.42f,
        shadowTint = Color(0xFF140C07),
        cLabel = Color(0xB836281C),
        accentBlue = Color(0xFF6E9BE8),
        accentSage = Color(0xFF86A394),
        accentGold = Color(0xFFE4BD74),
    ),
}

private data class Vec3(val x: Float, val y: Float, val z: Float)
private data class ProjPt(val x: Float, val y: Float, val scale: Float)

private class KeySpringState {
    var pos: Float = 0f
    var vel: Float = 0f
    var target: Float = 0f
    var glow: Float = 0f
}

private class BeamParticle(
    val x: Float,
    val z: Float,
    val width: Float,
    val color: Color,
    var life: Float = 1f,
)

private class SparkParticle(
    var x: Float,
    var y: Float,
    var z: Float,
    val vx: Float,
    var vy: Float,
    val vz: Float,
    val radius: Float,
    val color: Color,
    var life: Float,
)

private data class BlackKeySpec(
    val midi: Int,
    val anchorWhiteIndex: Int,
    val patternIndex: Int,
)

private data class HitPoly(
    val midi: Int,
    val isBlack: Boolean,
    val points: List<Offset>,
)

private class PerspCamera(
    w: Float,
    h: Float,
    totalKeyW: Float,
    keyLen: Float,
) {
    private val camY: Float
    private val camZ: Float
    private val fx: Float
    private val fy: Float
    private val fz: Float
    private val ux: Float
    private val uy: Float
    private val uz: Float
    private val fov: Float
    private val cx: Float
    private val cy: Float

    init {
        val elev = Math.toRadians(CAMERA_ELEVATION_DEG.toDouble()).toFloat()
        val dist = max(totalKeyW * 0.82f, 10.6f)
        camY = sin(elev) * dist * 0.92f
        camZ = cos(elev) * dist * 1.05f + keyLen * 0.05f

        val rawFx = 0f
        val rawFy = -0.18f - camY
        val rawFz = 0.05f - camZ
        val fl = hypot(rawFx, hypot(rawFy, rawFz))
        fx = rawFx / fl
        fy = rawFy / fl
        fz = rawFz / fl

        // right = (1, 0, 0), up = cross(right, forward)
        ux = 0f
        uy = -fz
        uz = fy

        fov = min(w * 0.96f, h * 2.45f)
        cx = w * 0.5f
        cy = h * 0.56f
    }

    fun project(x: Float, y: Float, z: Float): ProjPt {
        val dy = y - camY
        val dz = z - camZ
        val py = dy * uy + dz * uz
        val pz = (x * fx + dy * fy + dz * fz).coerceAtLeast(0.25f)
        val scale = fov / pz
        return ProjPt(cx + x * scale, cy - py * scale, scale)
    }

    fun project(v: Vec3): ProjPt = project(v.x, v.y, v.z)
}

/**
 * True 3D perspective virtual piano keyboard for ÆtheLab ear training.
 *
 * - Definitive locked 54° camera elevation.
 * - Physical rear-hinge rotation with visible side walls and chamfered ebony/slate sharp keys.
 * - Realistic multi-layer soft cast shadows (penumbra + contact AO + neighbor shadow).
 * - Luminous subsurface glow on pressed/active keys + optional rising harmonic beams/sparks.
 * - Labels rendered strictly on `C` keys only.
 * - Multi-touch & glissando with independent per-key spring physics.
 */
@Composable
fun PianoKeyboard(
    startMidi: Int = 60,
    octaves: Int = 2,
    rootMidi: Int? = null,
    targetMidi: Int? = null,
    onKey: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
    height: Dp = 156.dp,
    showLabels: Boolean = true,
    theme: PianoTheme = PianoTheme.NOCTURNE,
    showGameAura: Boolean = true,
) {
    val haptic = LocalHapticFeedback.current

    val whiteMidi = remember(startMidi, octaves) {
        buildList {
            repeat(octaves) { oct ->
                whiteOffsets.forEach { add(startMidi + oct * 12 + it) }
            }
        }
    }
    val blackKeys = remember(startMidi, octaves) {
        buildList {
            repeat(octaves) { oct ->
                blackOffsets.forEachIndexed { pi, off ->
                    add(BlackKeySpec(startMidi + oct * 12 + off, oct * 7 + blackAnchors[pi], pi))
                }
            }
        }
    }

    val keyStates = remember(startMidi, octaves) {
        mutableMapOf<Int, KeySpringState>().apply {
            whiteMidi.forEach { put(it, KeySpringState()) }
            blackKeys.forEach { put(it.midi, KeySpringState()) }
        }
    }
    val activePointers = remember(startMidi, octaves) { mutableMapOf<PointerId, Int>() }
    val beams = remember { mutableListOf<BeamParticle>() }
    val sparks = remember { mutableListOf<SparkParticle>() }
    val hitPolys = remember { mutableListOf<HitPoly>() }

    // Single frame tick counter read exclusively inside DrawScope -> zero recompositions!
    var frameTick by remember { mutableLongStateOf(0L) }
    var lastFrameNanos by remember { mutableLongStateOf(0L) }
    var animationRequested by remember { mutableStateOf(false) }

    val labelPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
    }
    val reusablePath = remember { Path() }

    LaunchedEffect(startMidi, octaves, showGameAura, animationRequested) {
        if (!animationRequested) return@LaunchedEffect
        lastFrameNanos = 0L
        while (animationRequested) {
            var anyAnimating = false
            withFrameNanos { nanos ->
                val dt = if (lastFrameNanos == 0L) 0.016f
                else ((nanos - lastFrameNanos) / 1_000_000_000f).coerceIn(0.001f, 0.032f)
                lastFrameNanos = nanos
                keyStates.values.forEach { st ->
                    val k = if (st.target > st.pos) 460f else 210f
                    val damp = if (st.target > st.pos) 24f else 18f
                    val force = (st.target - st.pos) * k
                    st.vel = (st.vel + force * dt) * max(0f, 1f - damp * dt)
                    st.pos += st.vel * dt
                    if (abs(st.target - st.pos) < 0.001f && abs(st.vel) < 0.001f) {
                        st.pos = st.target
                        st.vel = 0f
                    } else {
                        anyAnimating = true
                    }
                    st.pos = st.pos.coerceIn(-0.08f, 1.06f)

                    if (st.target > 0f) {
                        st.glow = min(1f, st.glow + dt * 6f)
                        anyAnimating = true
                    } else if (st.glow > 0.001f) {
                        st.glow = max(0f, st.glow - dt * 1.65f)
                        anyAnimating = true
                    }
                }

                for (i in beams.indices.reversed()) {
                    val b = beams[i]
                    b.life -= dt * 2.1f
                    if (b.life <= 0f) beams.removeAt(i) else anyAnimating = true
                }
                for (i in sparks.indices.reversed()) {
                    val sp = sparks[i]
                    sp.life -= dt * 1.45f
                    if (sp.life <= 0f) {
                        sparks.removeAt(i)
                    } else {
                        sp.x += sp.vx * dt
                        sp.y += sp.vy * dt
                        sp.z += sp.vz * dt
                        sp.vy *= 0.96f
                        anyAnimating = true
                    }
                }

                if (anyAnimating) frameTick = nanos
            }
            if (!anyAnimating) animationRequested = false
        }
    }

    fun spawnHitFx(midi: Int) {
        if (!showGameAura) return
        val keyW = if (octaves >= 3) 0.50f else 0.72f
        val xStart = -whiteMidi.size * keyW * 0.5f
        val zRear = -KEY_LENGTH * 0.5f
        val col = when (midi) {
            rootMidi -> theme.accentBlue
            targetMidi -> theme.accentSage
            else -> theme.accentGold
        }

        val wIdx = whiteMidi.indexOf(midi)
        val (cx, zPos, width) = if (wIdx >= 0) {
            Triple(xStart + (wIdx + 0.5f) * keyW, zRear + 0.08f, keyW)
        } else {
            val bk = blackKeys.firstOrNull { it.midi == midi } ?: return
            val bx = xStart + (bk.anchorWhiteIndex + 1 + blackOpticalOffsets[bk.patternIndex]) * keyW
            Triple(bx, zRear + 0.14f, keyW * 0.62f)
        }

        beams.add(BeamParticle(cx, zPos, width * 0.88f, col))
        repeat(6) {
            sparks.add(
                SparkParticle(
                    x = cx + (Random.nextFloat() - 0.5f) * width * 0.72f,
                    y = 0.02f + Random.nextFloat() * 0.12f,
                    z = zPos + (Random.nextFloat() - 0.5f) * 0.18f,
                    vx = (Random.nextFloat() - 0.5f) * 0.45f,
                    vy = 1.35f + Random.nextFloat() * 1.3f,
                    vz = (Random.nextFloat() - 0.5f) * 0.32f,
                    radius = 1.8f + Random.nextFloat() * 2.0f,
                    color = col,
                    life = 0.72f + Random.nextFloat() * 0.32f,
                ),
            )
        }
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .testTag("piano_keyboard")
            .semantics {
                contentDescription =
                    "3D Piano keyboard, ${Pitch.name(startMidi)} to ${Pitch.name(startMidi + octaves * 12 - 1)}"
            }
            .pointerInput(startMidi, octaves, theme, showGameAura) {
                fun hitKey(x: Float, y: Float): Int? {
                    for (i in hitPolys.indices.reversed()) {
                        val hp = hitPolys[i]
                        if (hp.isBlack && pointInPoly(x, y, hp.points)) return hp.midi
                    }
                    for (i in hitPolys.indices.reversed()) {
                        val hp = hitPolys[i]
                        if (!hp.isBlack && pointInPoly(x, y, hp.points)) return hp.midi
                    }
                    return null
                }

                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        val previousHeld = activePointers.values.toSet()
                        val nextMap = mutableMapOf<PointerId, Int>()

                        event.changes.forEach { change ->
                            if (change.pressed) {
                                val midi = hitKey(change.position.x, change.position.y)
                                if (midi != null) {
                                    nextMap[change.id] = midi
                                    change.consume()
                                }
                            }
                        }

                        if (nextMap != activePointers) {
                            animationRequested = true
                            activePointers.clear()
                            activePointers.putAll(nextMap)
                            val nextHeld = nextMap.values.toSet()

                            keyStates.forEach { (midi, st) ->
                                st.target = if (midi in nextHeld) 1f else 0f
                            }
                            (nextHeld - previousHeld).forEach { midi ->
                                keyStates[midi]?.let {
                                    it.target = 1f
                                    it.glow = 1f
                                }
                                spawnHitFx(midi)
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onKey(midi)
                            }
                            frameTick++
                        }
                    }
                }
            },
    ) {
        // Subscribe draw phase to spring ticker without causing recompositions
        if (frameTick == Long.MIN_VALUE) return@Canvas

        val w = size.width
        val h = size.height
        val whiteCount = whiteMidi.size
        val keyW = if (octaves >= 3) 0.50f else 0.72f
        val keyGap = keyW * 0.055f
        val zRear = -KEY_LENGTH * 0.5f
        val zFront = KEY_LENGTH * 0.5f
        val totalW = whiteCount * keyW
        val xStart = -totalW * 0.5f

        val cam = PerspCamera(w, h, totalW, KEY_LENGTH)
        fun p(x: Float, y: Float, z: Float): ProjPt = cam.project(x, y, z)
        fun pHinge(x: Float, y: Float, z: Float, angle: Float): ProjPt =
            cam.project(hingeRotate(x, y, z, zRear, angle))

        val cheekW = 0.50f
        val chTopY = 0.52f
        val chFallTopY = 1.05f
        val chBaseY = -WHITE_THICKNESS - 0.44f
        val chFrontZ = zFront + 0.34f
        val chBackZ = zRear - 1.05f
        val chFallFrontZ = zRear - 0.06f

        // 0. Soft diffused floor shadow beneath instrument
        val shFL = p(xStart - 0.72f, -WHITE_THICKNESS - 0.58f, zFront + 0.62f)
        val shFR = p(xStart + totalW + 0.72f, -WHITE_THICKNESS - 0.58f, zFront + 0.62f)
        val shRL = p(xStart - 0.72f, -WHITE_THICKNESS - 0.58f, zRear - 1.35f)
        val shRR = p(xStart + totalW + 0.72f, -WHITE_THICKNESS - 0.58f, zRear - 1.35f)
        drawQuad(
            reusablePath,
            shRL, shRR, shFR, shFL,
            color = if (theme.isLight) Color(0xFF1C2636).copy(alpha = 0.24f) else Color.Black.copy(alpha = 0.56f),
        )

        // 1. Rear fallboard deck
        val fbBL = p(xStart - cheekW, chFallTopY, chBackZ)
        val fbBR = p(xStart + totalW + cheekW, chFallTopY, chBackZ)
        val fbFL = p(xStart - cheekW, chFallTopY, chFallFrontZ)
        val fbFR = p(xStart + totalW + cheekW, chFallTopY, chFallFrontZ)
        drawQuad(
            reusablePath,
            fbBL, fbBR, fbFR, fbFL,
            brush = Brush.verticalGradient(theme.chassisTop, startY = fbBL.y, endY = fbFL.y),
            strokeColor = Color.White.copy(alpha = if (theme.isLight) 0.45f else 0.08f),
            strokeWidth = 0.9f,
        )

        // Fallboard glossy vertical face
        val ffTL = p(xStart - cheekW, chFallTopY, chFallFrontZ)
        val ffTR = p(xStart + totalW + cheekW, chFallTopY, chFallFrontZ)
        val ffBL = p(xStart - cheekW, -0.02f, chFallFrontZ)
        val ffBR = p(xStart + totalW + cheekW, -0.02f, chFallFrontZ)
        drawQuad(
            reusablePath,
            ffTL, ffTR, ffBR, ffBL,
            brush = Brush.verticalGradient(theme.fallFace, startY = ffTL.y, endY = ffBL.y),
        )
        drawLine(
            color = Color.White.copy(alpha = if (theme.isLight) 0.55f else 0.18f),
            start = Offset(ffTL.x + 2f, ffTL.y),
            end = Offset(ffTR.x - 2f, ffTR.y),
            strokeWidth = 1.2f,
        )

        // Plush felt strip tucked along rear hinge
        val feltTL = p(xStart, 0.14f, chFallFrontZ + 0.01f)
        val feltTR = p(xStart + totalW, 0.14f, chFallFrontZ + 0.01f)
        val feltBL = p(xStart, 0.01f, zRear + 0.03f)
        val feltBR = p(xStart + totalW, 0.01f, zRear + 0.03f)
        drawQuad(
            reusablePath,
            feltTL, feltTR, feltBR, feltBL,
            brush = Brush.verticalGradient(theme.felt, startY = feltTL.y, endY = feltBL.y),
        )

        // Colored reflection on fallboard from active keys
        if (showGameAura) {
            whiteMidi.forEachIndexed { idx, midi ->
                val st = keyStates[midi] ?: return@forEachIndexed
                val intensity = max(
                    st.glow,
                    when (midi) {
                        rootMidi, targetMidi -> 0.30f
                        else -> 0f
                    },
                )
                if (intensity <= 0.02f) return@forEachIndexed
                val col = when (midi) {
                    rootMidi -> theme.accentBlue
                    targetMidi -> theme.accentSage
                    else -> theme.accentGold
                }
                val pRef = p(xStart + (idx + 0.5f) * keyW, 0.18f, chFallFrontZ + 0.02f)
                val rad = keyW * pRef.scale * 1.15f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(col.copy(alpha = (if (theme.isLight) 0.22f else 0.32f) * intensity), col.copy(alpha = 0f)),
                        center = Offset(pRef.x, pRef.y),
                        radius = rad,
                    ),
                    radius = rad,
                    center = Offset(pRef.x, pRef.y),
                )
            }
        }

        // Recessed keybed floor
        drawQuad(
            reusablePath,
            p(xStart, -WHITE_THICKNESS - 0.06f, zRear),
            p(xStart + totalW, -WHITE_THICKNESS - 0.06f, zRear),
            p(xStart + totalW, -WHITE_THICKNESS - 0.06f, chFrontZ),
            p(xStart, -WHITE_THICKNESS - 0.06f, chFrontZ),
            color = theme.wellFloor,
        )

        // Side cheek blocks
        fun drawCheekBlock(isLeft: Boolean) {
            val xL = if (isLeft) xStart - cheekW else xStart + totalW + 0.02f
            val xR = if (isLeft) xStart - 0.02f else xStart + totalW + cheekW
            val tTop = p(xL, chTopY, chFallFrontZ)
            val tBot = p(xL, 0.20f, chFrontZ)
            drawQuad(
                reusablePath,
                tTop, p(xR, chTopY, chFallFrontZ), p(xR, 0.20f, chFrontZ), tBot,
                brush = Brush.verticalGradient(theme.cheekTop, startY = tTop.y, endY = tBot.y),
                strokeColor = Color.White.copy(alpha = if (theme.isLight) 0.45f else 0.08f),
                strokeWidth = 0.8f,
            )
            val wallX = if (isLeft) xR else xL
            drawQuad(
                reusablePath,
                p(wallX, chTopY, chFallFrontZ),
                p(wallX, 0.20f, chFrontZ),
                p(wallX, chBaseY, chFrontZ),
                p(wallX, chBaseY, chFallFrontZ),
                color = if (isLeft) theme.cheekWallLeft else theme.cheekWallRight,
            )
            val fTop = p(xL, 0.20f, chFrontZ)
            val fBot = p(xL, chBaseY, chFrontZ)
            drawQuad(
                reusablePath,
                fTop, p(xR, 0.20f, chFrontZ), p(xR, chBaseY, chFrontZ), fBot,
                brush = Brush.verticalGradient(theme.cheekFront, startY = fTop.y, endY = fBot.y),
                strokeColor = Color.White.copy(alpha = 0.06f),
                strokeWidth = 0.8f,
            )
        }
        drawCheekBlock(isLeft = true)
        drawCheekBlock(isLeft = false)

        // 2. Volumetric 3D white keys (outside -> center draw order)
        hitPolys.clear()
        val whiteOrder = whiteMidi.indices.sortedByDescending { abs((it + 0.5f) - whiteCount * 0.5f) }

        for (idx in whiteOrder) {
            val midi = whiteMidi[idx]
            val st = keyStates[midi] ?: continue
            val depth = st.pos
            val glowAmt = max(st.glow, depth).coerceIn(0f, 1.05f)
            val angle = depth * 0.095f
            val xL = xStart + idx * keyW + keyGap * 0.5f
            val xR = xStart + (idx + 1) * keyW - keyGap * 0.5f
            val isRoot = midi == rootMidi
            val isTarget = midi == targetMidi
            val marker = when {
                isRoot -> theme.accentBlue
                isTarget -> theme.accentSage
                else -> null
            }
            val activeColor = marker ?: if (glowAmt > 0.03f) theme.accentGold else null

            val tRL = pHinge(xL, 0f, zRear, angle)
            val tRR = pHinge(xR, 0f, zRear, angle)
            val tFL = pHinge(xL, 0f, zFront, angle)
            val tFR = pHinge(xR, 0f, zFront, angle)
            val bFL = pHinge(xL, -WHITE_THICKNESS, zFront, angle)
            val bFR = pHinge(xR, -WHITE_THICKNESS, zFront, angle)
            val bRL = pHinge(xL, -WHITE_THICKNESS, zRear, angle)
            val bRR = pHinge(xR, -WHITE_THICKNESS, zRear, angle)

            // Visible perspective side wall
            val centerX = (xL + xR) * 0.5f
            if (centerX < -0.05f) {
                drawQuad(
                    reusablePath,
                    tRR, tFR, bFR, bRR,
                    brush = Brush.verticalGradient(
                        listOf(
                            lerp(theme.whiteSide[0], Color.Black, 0.14f + depth * 0.24f),
                            lerp(theme.whiteSide[1], Color.Black, 0.26f),
                        ),
                        startY = tFR.y,
                        endY = bFR.y,
                    ),
                )
            } else if (centerX > 0.05f) {
                drawQuad(
                    reusablePath,
                    tRL, tFL, bFL, bRL,
                    brush = Brush.verticalGradient(
                        listOf(
                            lerp(theme.whiteSide[0], Color.Black, 0.18f + depth * 0.24f),
                            lerp(theme.whiteSide[1], Color.Black, 0.30f),
                        ),
                        startY = tFL.y,
                        endY = bFL.y,
                    ),
                )
            }

            // Key top playing surface with luminous subsurface glow
            val topBrush = if (activeColor != null && (glowAmt > 0.02f || marker != null)) {
                val boost = glowAmt * 0.52f
                val baseT = if (marker != null) 0.14f + boost * 0.85f else boost
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.00f to lerp(theme.whiteTop[0], activeColor, min(0.86f, baseT * 1.15f)),
                        0.35f to lerp(theme.whiteTop[1], activeColor, min(0.76f, baseT * 0.90f)),
                        0.78f to lerp(Color.White, activeColor, min(0.62f, baseT * 0.55f)),
                        1.00f to lerp(theme.whiteTop[3], activeColor, min(0.88f, baseT * 0.95f)),
                    ),
                    startY = tRL.y,
                    endY = tFL.y,
                )
            } else {
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.00f to theme.whiteTop[0],
                        0.30f to theme.whiteTop[1],
                        0.86f to theme.whiteTop[2],
                        1.00f to theme.whiteTop[3],
                    ),
                    startY = tRL.y,
                    endY = tFL.y,
                )
            }
            drawQuad(
                reusablePath,
                tRL, tRR, tFR, tFL,
                brush = topBrush,
                strokeColor = if (activeColor != null && glowAmt > 0.04f) {
                    lerp(Color.White, activeColor, 0.25f).copy(alpha = 0.88f)
                } else {
                    Color.White.copy(alpha = 0.42f)
                },
                strokeWidth = if (activeColor != null && glowAmt > 0.04f) 1.15f else 0.55f,
            )

            // Internal radiant bloom inside pressed white key
            if (activeColor != null && glowAmt > 0.04f) {
                reusablePath.reset()
                reusablePath.moveTo(tRL.x, tRL.y)
                reusablePath.lineTo(tRR.x, tRR.y)
                reusablePath.lineTo(tFR.x, tFR.y)
                reusablePath.lineTo(tFL.x, tFL.y)
                reusablePath.close()
                val bx = (tRL.x + tFR.x) * 0.5f
                val by = tRL.y * 0.38f + tFL.y * 0.62f
                val br = max(18f, abs(tFR.x - tFL.x) * 1.35f)
                clipPath(reusablePath) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colorStops = arrayOf(
                                0.0f to lerp(Color.White, activeColor, 0.35f).copy(alpha = (0.42f * glowAmt).coerceAtMost(0.55f)),
                                0.55f to activeColor.copy(alpha = (0.28f * glowAmt).coerceAtMost(0.38f)),
                                1.0f to activeColor.copy(alpha = 0f),
                            ),
                            center = Offset(bx, by),
                            radius = br,
                        ),
                        radius = br,
                        center = Offset(bx, by),
                    )
                }
            }

            // Neighbor-press shadow on white key edge
            val leftN = if (idx > 0) keyStates[whiteMidi[idx - 1]]?.pos ?: 0f else 0f
            val rightN = if (idx < whiteCount - 1) keyStates[whiteMidi[idx + 1]]?.pos ?: 0f else 0f
            if (depth > leftN + 0.04f) {
                val pMidL = pHinge(xL + keyW * 0.22f, 0f, zFront, angle)
                val pMidRL = pHinge(xL + keyW * 0.22f, 0f, zRear, angle)
                drawQuad(
                    reusablePath,
                    tRL, pMidRL, pMidL, tFL,
                    brush = Brush.horizontalGradient(
                        listOf(theme.shadowTint.copy(alpha = (0.28f * (depth - leftN)).coerceIn(0f, 0.4f)), theme.shadowTint.copy(alpha = 0f)),
                        startX = tFL.x,
                        endX = pMidL.x,
                    ),
                )
            }
            if (depth > rightN + 0.04f) {
                val pMidR = pHinge(xR - keyW * 0.22f, 0f, zFront, angle)
                val pMidRR = pHinge(xR - keyW * 0.22f, 0f, zRear, angle)
                drawQuad(
                    reusablePath,
                    pMidRR, tRR, tFR, pMidR,
                    brush = Brush.horizontalGradient(
                        listOf(theme.shadowTint.copy(alpha = (0.28f * (depth - rightN)).coerceIn(0f, 0.4f)), theme.shadowTint.copy(alpha = 0f)),
                        startX = tFR.x,
                        endX = pMidR.x,
                    ),
                )
            }

            // Rear fallboard contact AO
            val shBackL = pHinge(xL, 0f, zRear + 0.72f, angle)
            val shBackR = pHinge(xR, 0f, zRear + 0.72f, angle)
            drawQuad(
                reusablePath,
                tRL, tRR, shBackR, shBackL,
                brush = Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.00f to theme.shadowTint.copy(alpha = ((if (theme.isLight) 0.30f else 0.44f) + depth * 0.14f).coerceAtMost(0.65f)),
                        0.55f to theme.shadowTint.copy(alpha = 0.10f),
                        1.00f to theme.shadowTint.copy(alpha = 0f),
                    ),
                    startY = tRL.y,
                    endY = shBackL.y,
                ),
            )

            // Under-key luminous spill onto dark keybed floor
            if (activeColor != null && glowAmt > 0.05f) {
                val spX = (bFL.x + bFR.x) * 0.5f
                val spY = (bFL.y + bFR.y) * 0.5f + 3f
                val spR = max(14f, (bFR.x - bFL.x) * 1.15f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colorStops = arrayOf(
                            0.0f to activeColor.copy(alpha = (0.52f * glowAmt).coerceAtMost(0.65f)),
                            0.55f to activeColor.copy(alpha = (0.16f * glowAmt).coerceAtMost(0.25f)),
                            1.0f to activeColor.copy(alpha = 0f),
                        ),
                        center = Offset(spX, spY),
                        radius = spR,
                    ),
                    radius = spR,
                    center = Offset(spX, spY),
                )
            }

            // Front vertical apron
            val apronBrush = if (activeColor != null && (glowAmt > 0.02f || marker != null)) {
                val t = if (marker != null) 0.36f + glowAmt * 0.44f else glowAmt * 0.72f
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.00f to lerp(Color.White, activeColor, min(0.65f, t * 0.78f)),
                        0.24f to lerp(theme.whiteFront[1], activeColor, min(0.88f, t)),
                        0.86f to lerp(theme.whiteFront[2], activeColor, min(0.75f, t * 0.78f)),
                        1.00f to lerp(theme.whiteFront[3], activeColor, min(0.42f, t * 0.42f)),
                    ),
                    startY = tFL.y,
                    endY = bFL.y,
                )
            } else {
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.00f to theme.whiteFront[0],
                        0.18f to theme.whiteFront[1],
                        0.88f to theme.whiteFront[2],
                        1.00f to theme.whiteFront[3],
                    ),
                    startY = tFL.y,
                    endY = bFL.y,
                )
            }
            drawQuad(
                reusablePath,
                tFL, tFR, bFR, bFL,
                brush = apronBrush,
                strokeColor = Color.Black.copy(alpha = 0.22f),
                strokeWidth = 0.5f,
            )

            // Crisp luminous bevel separating top face & front apron
            drawLine(
                color = if (activeColor != null) {
                    lerp(Color.White, activeColor, 0.22f).copy(alpha = min(1f, 0.65f + glowAmt * 0.35f))
                } else {
                    Color.White.copy(alpha = 0.65f)
                },
                start = Offset(tFL.x + 1f, tFL.y),
                end = Offset(tFR.x - 1f, tFR.y),
                strokeWidth = if (activeColor != null && glowAmt > 0.05f) 1.55f else 1.0f,
                cap = StrokeCap.Round,
            )

            // Embedded 3D LED jewel bar (Root / Target / Pressed)
            if (marker != null || (showGameAura && glowAmt > 0.06f)) {
                val ledCol = marker ?: theme.accentGold
                val intensity = if (marker != null) 0.85f + glowAmt * 0.35f else glowAmt * 0.92f
                val padX = (xR - xL) * 0.16f
                val lFL = pHinge(xL + padX, -0.05f, zFront - 0.18f, angle)
                val lFR = pHinge(xR - padX, -0.05f, zFront - 0.18f, angle)
                val lBL = pHinge(xL + padX, -0.05f, zFront - 0.36f, angle)
                val lBR = pHinge(xR - padX, -0.05f, zFront - 0.36f, angle)

                val lcx = (lFL.x + lFR.x) * 0.5f
                val lcy = (lFL.y + lBL.y) * 0.5f
                val lr = max(8f, abs(lFR.x - lFL.x) * 0.92f)
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(ledCol.copy(alpha = (0.50f * intensity).coerceAtMost(0.75f)), ledCol.copy(alpha = 0f)),
                        center = Offset(lcx, lcy),
                        radius = lr,
                    ),
                    radius = lr,
                    center = Offset(lcx, lcy),
                )
                drawQuad(
                    reusablePath,
                    lBL, lBR, lFR, lFL,
                    color = lerp(ledCol, Color.White, 0.36f).copy(alpha = intensity.coerceIn(0f, 1f)),
                )
                drawQuad(
                    reusablePath,
                    pHinge(xL + padX, -0.12f, zFront + 0.002f, angle),
                    pHinge(xR - padX, -0.12f, zFront + 0.002f, angle),
                    pHinge(xR - padX, -0.22f, zFront + 0.002f, angle),
                    pHinge(xL + padX, -0.22f, zFront + 0.002f, angle),
                    color = lerp(ledCol, Color.White, 0.25f).copy(alpha = (intensity * 0.9f).coerceIn(0f, 0.95f)),
                )
            }

            // ONLY label C keys!
            if (showLabels && midi % 12 == 0) {
                val lp = pHinge((xL + xR) * 0.5f, 0.002f, zFront - if (marker != null) 0.58f else 0.34f, angle)
                val fontSize = ((tFR.x - tFL.x) * 0.31f).coerceIn(8.5.dp.toPx() * 0.7f, 14.dp.toPx() * 0.85f)
                labelPaint.textSize = fontSize
                labelPaint.color = (marker?.let { lerp(it, Color(0xFF0A0F18), 0.62f) } ?: theme.cLabel).toArgb()
                drawContext.canvas.nativeCanvas.drawText(Pitch.name(midi), lp.x, lp.y + fontSize * 0.32f, labelPaint)
            }

            hitPolys.add(HitPoly(midi, isBlack = false, listOf(Offset(tRL.x, tRL.y), Offset(tRR.x, tRR.y), Offset(bFR.x, bFR.y), Offset(bFL.x, bFL.y))))
        }

        // 3. Soft multi-layer realistic shadows from black/grey keys onto white keys
        val blackLen = KEY_LENGTH * 0.61f
        val blackW = keyW * 0.60f
        val zBlackFront = zRear + blackLen

        blackKeys.forEach { bk ->
            val st = keyStates[bk.midi] ?: return@forEach
            val cx = xStart + (bk.anchorWhiteIndex + 1 + blackOpticalOffsets[bk.patternIndex]) * keyW
            drawRealisticBlackKeyShadow(
                path = reusablePath,
                cam = cam,
                xL = cx - blackW * 0.5f,
                xR = cx + blackW * 0.5f,
                zRear = zRear,
                zFront = zBlackFront,
                depth = st.pos,
                whitePlaneY = 0.003f,
                shadowTint = theme.shadowTint,
            )
        }

        // 4. Volumetric 3D beveled black/grey keys
        val blackOrder = blackKeys.sortedByDescending { abs(it.anchorWhiteIndex + 1 - whiteCount * 0.5f) }
        for (bk in blackOrder) {
            val st = keyStates[bk.midi] ?: continue
            val depth = st.pos
            val bGlow = max(st.glow, depth).coerceIn(0f, 1.05f)
            val angle = depth * 0.088f
            val cx = xStart + (bk.anchorWhiteIndex + 1 + blackOpticalOffsets[bk.patternIndex]) * keyW
            val xL = cx - blackW * 0.5f
            val xR = cx + blackW * 0.5f
            val isRoot = bk.midi == rootMidi
            val isTarget = bk.midi == targetMidi
            val marker = when {
                isRoot -> theme.accentBlue
                isTarget -> theme.accentSage
                else -> null
            }
            val activeColor = marker ?: if (bGlow > 0.03f) theme.accentGold else null

            val insetX = blackW * 0.14f
            val frontSlopeZ = zBlackFront - 0.30f
            val pRL = pHinge(xL + insetX, BLACK_HEIGHT, zRear, angle)
            val pRR = pHinge(xR - insetX, BLACK_HEIGHT, zRear, angle)
            val pFL = pHinge(xL + insetX, BLACK_HEIGHT, frontSlopeZ, angle)
            val pFR = pHinge(xR - insetX, BLACK_HEIGHT, frontSlopeZ, angle)
            val bRL = pHinge(xL, -0.02f, zRear, angle)
            val bRR = pHinge(xR, -0.02f, zRear, angle)
            val bFL = pHinge(xL, -0.02f, zBlackFront, angle)
            val bFR = pHinge(xR, -0.02f, zBlackFront, angle)

            // Ambient halo around pressed black key
            if (activeColor != null && bGlow > 0.04f) {
                val hcx = (pFL.x + pFR.x) * 0.5f
                val hcy = (pRL.y + bFL.y) * 0.52f
                val hR = max(16f, (bFR.x - bFL.x) * 1.45f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colorStops = arrayOf(
                            0.0f to activeColor.copy(alpha = (0.34f * bGlow).coerceAtMost(0.45f)),
                            0.6f to activeColor.copy(alpha = (0.12f * bGlow).coerceAtMost(0.18f)),
                            1.0f to activeColor.copy(alpha = 0f),
                        ),
                        center = Offset(hcx, hcy),
                        radius = hR,
                    ),
                    radius = hR,
                    center = Offset(hcx, hcy),
                )
            }

            // Left & right beveled walls
            drawQuad(
                reusablePath, bRL, pRL, pFL, bFL,
                brush = Brush.horizontalGradient(theme.blackLeft, startX = bFL.x, endX = pFL.x),
            )
            drawQuad(
                reusablePath, pRR, bRR, bFR, pFR,
                brush = Brush.horizontalGradient(theme.blackRight, startX = pFR.x, endX = bFR.x),
            )

            // Front sloped nose
            val noseBrush = if (activeColor != null && (bGlow > 0.02f || marker != null)) {
                val t = if (marker != null) 0.40f + bGlow * 0.42f else bGlow * 0.72f
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.00f to lerp(Color.White, activeColor, min(0.62f, t * 0.72f)),
                        0.42f to lerp(theme.blackFront[1], activeColor, min(0.88f, t)),
                        1.00f to lerp(theme.blackFront[2], activeColor, min(0.35f, t * 0.35f)),
                    ),
                    startY = pFL.y,
                    endY = bFL.y,
                )
            } else {
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.00f to theme.blackFront[0],
                        0.45f to theme.blackFront[1],
                        1.00f to theme.blackFront[2],
                    ),
                    startY = pFL.y,
                    endY = bFL.y,
                )
            }
            drawQuad(reusablePath, pFL, pFR, bFR, bFL, brush = noseBrush)

            // Top plateau
            val platBrush = if (activeColor != null && (bGlow > 0.02f || marker != null)) {
                val t = if (marker != null) 0.28f + bGlow * 0.46f else bGlow * 0.68f
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.00f to lerp(theme.blackTop[0], activeColor, min(0.82f, t * 0.85f)),
                        0.55f to lerp(theme.blackTop[1], activeColor, min(0.92f, t * 1.05f)),
                        1.00f to lerp(Color.White, activeColor, min(0.55f, t * 0.72f)),
                    ),
                    startY = pRL.y,
                    endY = pFL.y,
                )
            } else {
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.00f to theme.blackTop[0],
                        0.55f to theme.blackTop[1],
                        1.00f to theme.blackTop[2],
                    ),
                    startY = pRL.y,
                    endY = pFL.y,
                )
            }
            drawQuad(
                reusablePath, pRL, pRR, pFR, pFL,
                brush = platBrush,
                strokeColor = if (activeColor != null && bGlow > 0.04f) {
                    lerp(Color.White, activeColor, 0.25f).copy(alpha = 0.90f)
                } else {
                    null
                },
                strokeWidth = 1.15f,
            )

            // Rear felt shadow on black key
            val bShEndL = pHinge(xL + insetX, BLACK_HEIGHT, zRear + 0.42f, angle)
            val bShEndR = pHinge(xR - insetX, BLACK_HEIGHT, zRear + 0.42f, angle)
            drawQuad(
                reusablePath, pRL, pRR, bShEndR, bShEndL,
                brush = Brush.verticalGradient(
                    listOf(theme.shadowTint.copy(alpha = 0.36f), theme.shadowTint.copy(alpha = 0f)),
                    startY = pRL.y,
                    endY = bShEndL.y,
                ),
            )

            // Specular highlight across front nose ridge
            drawLine(
                color = if (activeColor != null) {
                    lerp(Color.White, activeColor, 0.35f).copy(alpha = 0.72f)
                } else {
                    Color.White.copy(alpha = theme.blackSpecularAlpha)
                },
                start = Offset(pFL.x + 1f, pFL.y),
                end = Offset(pFR.x - 1f, pFR.y),
                strokeWidth = 1.0f,
                cap = StrokeCap.Round,
            )

            // Embedded LED bar on black key plateau
            if (marker != null || (showGameAura && bGlow > 0.06f)) {
                val ledCol = marker ?: theme.accentGold
                val intensity = if (marker != null) 0.95f + bGlow * 0.3f else bGlow
                val px = blackW * 0.22f
                val l1 = pHinge(xL + px, BLACK_HEIGHT + 0.005f, frontSlopeZ - 0.14f, angle)
                val r1 = pHinge(xR - px, BLACK_HEIGHT + 0.005f, frontSlopeZ - 0.14f, angle)
                val l2 = pHinge(xL + px, BLACK_HEIGHT + 0.005f, frontSlopeZ - 0.34f, angle)
                val r2 = pHinge(xR - px, BLACK_HEIGHT + 0.005f, frontSlopeZ - 0.34f, angle)
                val lcx = (l1.x + r1.x) * 0.5f
                val lcy = (l1.y + l2.y) * 0.5f
                val lr = max(8f, abs(r1.x - l1.x) * 1.15f)
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(ledCol.copy(alpha = (0.62f * intensity).coerceAtMost(0.80f)), ledCol.copy(alpha = 0f)),
                        center = Offset(lcx, lcy),
                        radius = lr,
                    ),
                    radius = lr,
                    center = Offset(lcx, lcy),
                )
                drawQuad(
                    reusablePath, l2, r2, r1, l1,
                    color = lerp(ledCol, Color.White, 0.42f).copy(alpha = intensity.coerceIn(0f, 1f)),
                )
            }

            hitPolys.add(HitPoly(bk.midi, isBlack = true, listOf(Offset(pRL.x, pRL.y), Offset(pRR.x, pRR.y), Offset(bFR.x, bFR.y), Offset(bFL.x, bFL.y))))
        }

        // 5. Front chassis lip rail
        val lipTL = p(xStart - cheekW, -WHITE_THICKNESS - 0.02f, chFrontZ)
        val lipTR = p(xStart + totalW + cheekW, -WHITE_THICKNESS - 0.02f, chFrontZ)
        val lipBL = p(xStart - cheekW, chBaseY, chFrontZ)
        val lipBR = p(xStart + totalW + cheekW, chBaseY, chFrontZ)
        drawQuad(
            reusablePath, lipTL, lipTR, lipBR, lipBL,
            brush = Brush.verticalGradient(theme.lipFront, startY = lipTL.y, endY = lipBL.y),
        )
        drawLine(
            color = Color.White.copy(alpha = if (theme.isLight) 0.52f else 0.14f),
            start = Offset(lipTL.x + 2f, lipTL.y),
            end = Offset(lipTR.x - 2f, lipTR.y),
            strokeWidth = 1.0f,
        )

        // 6. Rising harmonic beams & sparks (Game Aura)
        if (showGameAura) {
            beams.forEach { bm ->
                val hBeam = 1.35f + (1f - bm.life) * 0.65f
                val b1 = p(bm.x - bm.width * 0.5f, 0.02f, bm.z)
                val b2 = p(bm.x + bm.width * 0.5f, 0.02f, bm.z)
                val t1 = p(bm.x - bm.width * 0.5f, hBeam, bm.z)
                val t2 = p(bm.x + bm.width * 0.5f, hBeam, bm.z)
                drawQuad(
                    reusablePath, t1, t2, b2, b1,
                    brush = Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.00f to bm.color.copy(alpha = 0f),
                            0.45f to bm.color.copy(alpha = 0.14f * bm.life),
                            1.00f to bm.color.copy(alpha = 0.42f * bm.life),
                        ),
                        startY = t1.y,
                        endY = b1.y,
                    ),
                )
            }
            sparks.forEach { sp ->
                val pt = p(sp.x, sp.y, sp.z)
                drawCircle(
                    color = sp.color.copy(alpha = (sp.life * 0.9f).coerceIn(0f, 1f)),
                    radius = sp.radius * sp.life,
                    center = Offset(pt.x, pt.y),
                )
            }
        }
    }
}

private fun DrawScope.drawRealisticBlackKeyShadow(
    path: Path,
    cam: PerspCamera,
    xL: Float,
    xR: Float,
    zRear: Float,
    zFront: Float,
    depth: Float,
    whitePlaneY: Float,
    shadowTint: Color,
) {
    val lift = 1f - depth * 0.62f

    // 1. Directional soft penumbra (3 layered passes)
    val layers = arrayOf(
        floatArrayOf(0.04f, 0.30f, 0.24f, 0.065f * lift),
        floatArrayOf(0.02f, 0.21f, 0.16f, 0.095f * lift),
        floatArrayOf(0.01f, 0.13f, 0.09f, 0.130f * lift),
    )
    for (l in layers) {
        val pL = l[0] * lift
        val pR = l[1] * lift
        val pF = l[2] * lift
        val a = l[3]
        val pt0 = cam.project(xL - pL, whitePlaneY, zRear + 0.02f)
        val pt1 = cam.project(xR + pR, whitePlaneY, zRear + 0.02f)
        val pt2 = cam.project(xR + pR, whitePlaneY, zFront + pF)
        val pt3 = cam.project(xL - pL, whitePlaneY, zFront + pF)
        drawQuad(
            path, pt0, pt1, pt2, pt3,
            brush = Brush.linearGradient(
                colorStops = arrayOf(
                    0.00f to shadowTint.copy(alpha = a * 0.92f),
                    0.72f to shadowTint.copy(alpha = a),
                    1.00f to shadowTint.copy(alpha = a * 0.12f),
                ),
                start = Offset(pt0.x, pt0.y),
                end = Offset(pt2.x, pt2.y),
            ),
        )
    }

    // 2. Tight contact AO around left, right, and front base edges
    val aoR = 0.065f * (0.7f + 0.3f * lift)
    val aoF = 0.075f * (0.7f + 0.3f * lift)

    val r0 = cam.project(xR - 0.01f, whitePlaneY, zRear)
    val r1 = cam.project(xR + aoR * 1.45f, whitePlaneY, zRear)
    val r2 = cam.project(xR + aoR * 1.45f, whitePlaneY, zFront + aoF * 0.8f)
    val r3 = cam.project(xR - 0.01f, whitePlaneY, zFront + aoF * 0.3f)
    drawQuad(
        path, r0, r1, r2, r3,
        brush = Brush.horizontalGradient(
            colorStops = arrayOf(
                0.00f to shadowTint.copy(alpha = 0.38f),
                0.45f to shadowTint.copy(alpha = 0.16f),
                1.00f to shadowTint.copy(alpha = 0f),
            ),
            startX = r0.x,
            endX = r1.x,
        ),
    )

    val l0 = cam.project(xL - aoR * 0.95f, whitePlaneY, zRear)
    val l1 = cam.project(xL + 0.01f, whitePlaneY, zRear)
    val l2 = cam.project(xL + 0.01f, whitePlaneY, zFront + aoF * 0.3f)
    val l3 = cam.project(xL - aoR * 0.95f, whitePlaneY, zFront + aoF * 0.5f)
    drawQuad(
        path, l0, l1, l2, l3,
        brush = Brush.horizontalGradient(
            listOf(shadowTint.copy(alpha = 0.28f), shadowTint.copy(alpha = 0f)),
            startX = l1.x,
            endX = l0.x,
        ),
    )

    val f0 = cam.project(xL - aoR * 0.3f, whitePlaneY, zFront - 0.02f)
    val f1 = cam.project(xR + aoR * 0.7f, whitePlaneY, zFront - 0.02f)
    val f2 = cam.project(xR + aoR * 0.85f, whitePlaneY, zFront + aoF * 1.6f)
    val f3 = cam.project(xL - aoR * 0.3f, whitePlaneY, zFront + aoF * 1.45f)
    drawQuad(
        path, f0, f1, f2, f3,
        brush = Brush.verticalGradient(
            colorStops = arrayOf(
                0.00f to shadowTint.copy(alpha = 0.44f * (0.78f + 0.22f * (1f - lift))),
                0.48f to shadowTint.copy(alpha = 0.18f),
                1.00f to shadowTint.copy(alpha = 0f),
            ),
            startY = f0.y,
            endY = f2.y,
        ),
    )
}

private fun hingeRotate(x: Float, y: Float, z: Float, zHinge: Float, angleRad: Float): Vec3 {
    val dz = z - zHinge
    val c = cos(angleRad)
    val s = sin(angleRad)
    return Vec3(x, y * c - dz * s, zHinge + y * s + dz * c)
}

private fun DrawScope.drawQuad(
    path: Path,
    p0: ProjPt,
    p1: ProjPt,
    p2: ProjPt,
    p3: ProjPt,
    color: Color? = null,
    brush: Brush? = null,
    strokeColor: Color? = null,
    strokeWidth: Float = 0.6f,
) {
    path.reset()
    path.moveTo(p0.x, p0.y)
    path.lineTo(p1.x, p1.y)
    path.lineTo(p2.x, p2.y)
    path.lineTo(p3.x, p3.y)
    path.close()
    if (brush != null) drawPath(path, brush)
    else if (color != null) drawPath(path, color)
    if (strokeColor != null) drawPath(path, strokeColor, style = Stroke(width = strokeWidth))
}

private fun pointInPoly(px: Float, py: Float, pts: List<Offset>): Boolean {
    var inside = false
    var j = pts.lastIndex
    for (i in pts.indices) {
        val xi = pts[i].x
        val yi = pts[i].y
        val xj = pts[j].x
        val yj = pts[j].y
        val denom = if (abs(yj - yi) < 1e-6f) 1e-6f else (yj - yi)
        if ((yi > py) != (yj > py) && px < (xj - xi) * (py - yi) / denom + xi) {
            inside = !inside
        }
        j = i
    }
    return inside
}
