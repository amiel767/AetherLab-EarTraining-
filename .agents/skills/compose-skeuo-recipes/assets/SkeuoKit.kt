package com.eartraining.skeuo

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.LinearGradientShader
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath

/**
 * Kit de rendu skeuomorphe pilote par une spec chiffree (issue de `ui-spec-extract`).
 * Toutes les longueurs sont des fractions (0..1) du composant : le rendu garde ses
 * proportions a toute taille. Compile et verifie par `SkeuoCylinderCaptureTest`.
 */
data class WheelSpec(
    val aspectWOverH: Float,
    val cornerFrac: Float,
    val slotColor: Color = Color.Black,
    val slotInsetFrac: Float = 0f,
    val edgeColor: Color,
    val centerColor: Color,
    val edgeStop: Float = 0.18f,
    /** Remplace edge/center quand la reference n'est pas symetrique (stops mesures). */
    val bodyStops: List<Pair<Float, Color>>? = null,
    val ridgeCount: Int,
    val ridgeStartFrac: Float = 0f,
    val ridgeEndFrac: Float = 1f,
    val ridgeHighlight: Color = Color.White,
    val ridgeShadow: Color = Color.Black,
    val ridgeHighlightAlpha: Float = 0.30f,
    val ridgeShadowAlpha: Float = 0.45f,
    val ridgeLineFrac: Float = 0.18f,
    /** Stries en dents de scie tillees (6 stops par periode) : forme exacte d'une molette nervuree. */
    val ribStops: List<Pair<Float, Color>>? = null,
    val capShadeTopAlpha: Float = 0.35f,
    val capShadeBottomAlpha: Float = 0.45f,
    val capShadeSpan: Float = 0.12f,
    /** Le haut d'un cylindre recoit un reflet clair ; une ombre noire ecrase le volume. */
    val capTopColor: Color = Color.Black,
    val capBottomColor: Color = Color.Black,
    val specularXFrac: Float = 0.30f,
    val specularWidthFrac: Float = 0.10f,
    val specularColor: Color = Color.White,
    val specularAlpha: Float = 0.10f,
    /** Le reflet d'une molette ne couvre pas toute la hauteur (30 %-70 % dans la reference). */
    val specularStartFrac: Float = 0f,
    val specularEndFrac: Float = 1f,
    val bevelColor: Color = Color.White,
    val bevelAlpha: Float = 0.10f,
    val ledColor: Color? = null,
    val ledRect: Rect? = null,
)

private fun Rect.inflateBy(d: Float) = Rect(left - d, top - d, right + d, bottom + d)

/** Couche 1 : creux sombre + ombre interne en couches (pas de blur : rendu identique en test JVM). */
fun DrawScope.slotLayer(r: Rect, corner: Float, color: Color, depthPx: Float) {
    drawRoundRect(color, r.topLeft, r.size, CornerRadius(corner))
    val steps = depthPx.toInt().coerceAtLeast(2)
    for (i in 0 until steps) {
        val a = 0.5f * (1f - i / steps.toFloat())
        drawRoundRect(
            Color.Black.copy(alpha = a), Offset(r.left + i, r.top + i),
            Size(r.width - 2 * i, r.height - 2 * i), CornerRadius((corner - i).coerceAtLeast(0f)),
            style = Stroke(width = 1f)
        )
    }
}

/** Couche 2 : corps cylindrique, degrade en travers. */
fun DrawScope.cylinderBody(r: Rect, corner: Float, stops: List<Pair<Float, Color>>) {
    val brush = Brush.horizontalGradient(
        *stops.toTypedArray(), startX = r.left, endX = r.right
    )
    drawRoundRect(brush, r.topLeft, r.size, CornerRadius(corner))
}

/** Couche 2 bis : cylindre symetrique (raccourci de la recette). */
fun DrawScope.cylinderBody(r: Rect, corner: Float, edge: Color, center: Color, edgeStop: Float) =
    cylinderBody(r, corner, listOf(0f to edge, edgeStop to center, 1f - edgeStop to center, 1f to edge))

/** Couche 3 : stries, 1 trait clair + 1 trait sombre par periode, clippees au corps. */
fun DrawScope.ridges(
    body: Rect, corner: Float, zoneTop: Float, zoneBottom: Float, count: Int,
    highlight: Color, shadow: Color, hlAlpha: Float, shAlpha: Float, lineFrac: Float
) {
    if (count <= 0 || zoneBottom <= zoneTop) return
    val clip = Path().apply { addRoundRect(RoundRect(body, CornerRadius(corner))) }
    val period = (zoneBottom - zoneTop) / count
    val t = (period * lineFrac).coerceAtLeast(1f)
    clipPath(clip) {
        for (i in 0 until count) {
            val y = zoneTop + i * period
            drawRect(highlight.copy(alpha = hlAlpha), Offset(body.left, y), Size(body.width, t))
            drawRect(shadow.copy(alpha = shAlpha), Offset(body.left, y + t), Size(body.width, t * 1.5f))
        }
    }
}

/** Couche 3 bis : stries en shader repete (profil de reference : 1 pic clair, 1 creux large). */
fun DrawScope.ribbedBand(
    body: Rect, corner: Float, zoneTop: Float, zoneBottom: Float, periodPx: Float,
    stops: List<Pair<Float, Color>>
) {
    if (periodPx <= 0f || zoneBottom <= zoneTop) return
    val shader = LinearGradientShader(
        from = Offset(0f, zoneTop), to = Offset(0f, zoneTop + periodPx),
        colors = stops.map { it.second },
        colorStops = stops.map { it.first },
        tileMode = TileMode.Repeated
    )
    val clip = Path().apply { addRoundRect(RoundRect(body, CornerRadius(corner))) }
    clipPath(clip) {
        drawRect(ShaderBrush(shader), topLeft = Offset(body.left, zoneTop),
            size = Size(body.width, zoneBottom - zoneTop))
    }
}

/** Couche 4 : roll-off, le cylindre s'assombrit vers ses extremites. */
fun DrawScope.capShade(
    r: Rect, corner: Float, topA: Float, botA: Float, span: Float,
    topColor: Color = Color.Black, bottomColor: Color = Color.Black
) {
    val brush = Brush.verticalGradient(
        0f to topColor.copy(alpha = topA), span to Color.Transparent,
        1f - span to Color.Transparent, 1f to bottomColor.copy(alpha = botA),
        startY = r.top, endY = r.bottom
    )
    drawRoundRect(brush, r.topLeft, r.size, CornerRadius(corner))
}

/** Couche 5 : reflet vertical fin. */
fun DrawScope.specular(
    r: Rect, xFrac: Float, wFrac: Float, color: Color, alpha: Float,
    startFrac: Float = 0f, endFrac: Float = 1f
) {
    val w = r.width * wFrac
    val cx = r.left + r.width * xFrac
    val top = r.top + r.height * startFrac
    val brush = Brush.horizontalGradient(
        0f to Color.Transparent, 0.5f to color.copy(alpha = alpha), 1f to Color.Transparent,
        startX = cx - w / 2, endX = cx + w / 2
    )
    drawRect(brush, Offset(cx - w / 2, top), Size(w, r.height * (endFrac - startFrac)))
}

/** Couche 6 : arete claire. */
fun DrawScope.bevel(r: Rect, corner: Float, color: Color, alpha: Float) {
    drawRoundRect(color.copy(alpha = alpha), r.topLeft, r.size, CornerRadius(corner), style = Stroke(1f))
}

/** Couche 7 : LED, coeur + halo en 3 couches. */
fun DrawScope.led(r: Rect, color: Color) {
    for ((grow, a) in listOf(6f to 0.10f, 3f to 0.22f, 0f to 1f)) {
        val rr = r.inflateBy(grow)
        drawRoundRect(color.copy(alpha = a), rr.topLeft, rr.size, CornerRadius(rr.width / 2))
    }
}

/** Cylindre strie complet, couche par couche dans l'ordre de la recette. */
@Composable
fun SkeuoWheel(spec: WheelSpec, modifier: Modifier = Modifier) {
    Canvas(modifier.aspectRatio(spec.aspectWOverH)) {
        val full = Rect(Offset.Zero, size)
        val corner = spec.cornerFrac * minOf(size.width, size.height)
        if (spec.slotInsetFrac > 0f) {
            slotLayer(full, corner, spec.slotColor, depthPx = size.width * 0.06f)
        }
        val inset = size.width * spec.slotInsetFrac
        val body = Rect(full.left + inset, full.top + inset, full.right - inset, full.bottom - inset)
        val stops = spec.bodyStops
            ?: listOf(0f to spec.edgeColor, spec.edgeStop to spec.centerColor,
                1f - spec.edgeStop to spec.centerColor, 1f to spec.edgeColor)
        cylinderBody(body, corner, stops)
        val zoneTop = body.top + body.height * spec.ridgeStartFrac
        val zoneBottom = body.top + body.height * spec.ridgeEndFrac
        val ribStops = spec.ribStops
        if (ribStops != null && spec.ridgeCount > 0) {
            ribbedBand(body, corner, zoneTop, zoneBottom, (zoneBottom - zoneTop) / spec.ridgeCount, ribStops)
        } else {
            ridges(
                body, corner, zoneTop = zoneTop, zoneBottom = zoneBottom,
                count = spec.ridgeCount, highlight = spec.ridgeHighlight, shadow = spec.ridgeShadow,
                hlAlpha = spec.ridgeHighlightAlpha, shAlpha = spec.ridgeShadowAlpha, lineFrac = spec.ridgeLineFrac
            )
        }
        capShade(body, corner, spec.capShadeTopAlpha, spec.capShadeBottomAlpha, spec.capShadeSpan,
            spec.capTopColor, spec.capBottomColor)
        specular(body, spec.specularXFrac, spec.specularWidthFrac, spec.specularColor, spec.specularAlpha,
            spec.specularStartFrac, spec.specularEndFrac)
        bevel(body, corner, spec.bevelColor, spec.bevelAlpha)
        val c = spec.ledColor
        val lr = spec.ledRect
        if (c != null && lr != null) {
            led(
                Rect(full.left + full.width * lr.left, full.top + full.height * lr.top,
                    full.left + full.width * lr.right, full.top + full.height * lr.bottom), c
            )
        }
    }
}

/**
 * Preset mesure sur la molette pitch reelle (`training_keyboard_open.png`, corps 124x152 px).
 * Source de verite du code d'origine : VirtualKeyboard.kt `PitchBendStrip`.
 */
val PITCH_WHEEL_SPEC = WheelSpec(
    aspectWOverH = 0.8158f,
    cornerFrac = 0.26f,
    edgeColor = Color(0xFF14181E),
    centerColor = Color(0xFF262E38),
    // Couleurs MEDIANES mesurees colonne par colonne sur la capture (spec, pas le code d'origine :
    // le rendu capture n'a pas le stop clair a 5 % que decrit l'ancien wheelBrush).
    bodyStops = listOf(
        0.00f to Color(0xFF2A2F37), 0.10f to Color(0xFF2B323B), 0.20f to Color(0xFF2C323B),
        0.40f to Color(0xFF282D36), 0.60f to Color(0xFF242A31), 0.80f to Color(0xFF1E2329),
        0.95f to Color(0xFF151920), 1.00f to Color(0xFF0A0D12)
    ),
    ridgeCount = 19,
    ribStops = listOf(
        0f to Color.White.copy(alpha = 0.30f), 0.16f to Color.White.copy(alpha = 0.03f),
        0.33f to Color.Black.copy(alpha = 0.12f), 0.50f to Color.Black.copy(alpha = 0.62f),
        0.66f to Color.Black.copy(alpha = 0.10f), 1f to Color.White.copy(alpha = 0.30f)
    ),
    ridgeHighlight = Color.White,
    ridgeShadow = Color.Black,
    ridgeHighlightAlpha = 0.15f,
    ridgeShadowAlpha = 0.30f,
    ridgeLineFrac = 0.25f,
    capShadeTopAlpha = 0.10f,
    capShadeBottomAlpha = 0.38f,
    capShadeSpan = 0.35f,
    capTopColor = Color.White,
    capBottomColor = Color.Black,
    specularXFrac = 0.02f,
    specularWidthFrac = 0.035f,
    specularColor = Color(0xFFA2B0C0),
    specularAlpha = 0.55f,
    specularStartFrac = 0.30f,
    specularEndFrac = 0.70f,
    bevelColor = Color(0xFF38414C),
    bevelAlpha = 0.0f,
)
