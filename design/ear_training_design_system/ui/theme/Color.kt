package com.eartraining.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * EarTraining reuses the AetherLab visual theme (AppColors.kt / StudioPalette).
 *
 * Source values: bg #141B27, panel #232C3E / #1A2230, well #0F141D,
 * ink #E9EDF5, soft #DCE2EE, mute #8690A4, dim #6F7A90, accent #8FB2E8,
 * amber #D8A24A, rose #C2587A, sage #86A394, danger #E8708F.
 *
 * Derived values keep the same hue family and only move luminance:
 * - surface3 = panel + one 4% tonal lift
 * - textSecondary / textMuted = AetherLab mute lifted to WCAG AA on panels
 * - Paper accents = AetherLab accents darkened for AA on paper
 */
@Immutable
data class EarColorPalette(
    val isDark: Boolean,
    // 60% Canvas & 30% Tonal Surfaces (never raw #000 or #FFF)
    val bgCanvas: Color,
    val bgCanvasBottom: Color,
    val surface1: Color,
    val surface2: Color,
    val surface3: Color,
    val well: Color,
    val hairline: Color,

    // Typography
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,

    // 10% Brand & Musical Semantic Accents
    val accentBlue: Color,
    val onAccentBlue: Color,
    val accentSage: Color,
    val onAccentSage: Color,
    val accentAmber: Color,
    val onAccentAmber: Color,
    val accentDanger: Color,
    val onAccentDanger: Color,

    // Chromatic Mascot States (strictly decoupled from answer hints)
    val mascotIdle: Color,
    val mascotListening: Color,
    val mascotCurious: Color,
    val mascotCelebrate: Color,
    val mascotHesitate: Color,
)

val AetherLabDarkPalette = EarColorPalette(
    isDark = true,
    bgCanvas = Color(0xFF141B27),
    bgCanvasBottom = Color(0xFF0F141D),
    surface1 = Color(0xFF1A2230),
    surface2 = Color(0xFF232C3E),
    surface3 = Color(0xFF2B3548),
    well = Color(0xFF0F141D),
    hairline = Color(0xFF2E3A4D),

    textPrimary = Color(0xFFE9EDF5),
    textSecondary = Color(0xFF9AA6B9),
    textMuted = Color(0xFF8893A7),

    accentBlue = Color(0xFF8FB2E8),
    onAccentBlue = Color(0xFF0F1726),
    accentSage = Color(0xFF86A394),
    onAccentSage = Color(0xFF141B27),
    accentAmber = Color(0xFFD8A24A),
    onAccentAmber = Color(0xFF141B27),
    accentDanger = Color(0xFFE8708F),
    onAccentDanger = Color(0xFF141B27),

    mascotIdle = Color(0xFF8893A7),
    mascotListening = Color(0xFF8FB2E8),
    mascotCurious = Color(0xFFD8A24A),
    mascotCelebrate = Color(0xFF86A394),
    mascotHesitate = Color(0xFFC2587A),
)

val AetherPaperLightPalette = EarColorPalette(
    isDark = false,
    bgCanvas = Color(0xFFE9EDF5),
    bgCanvasBottom = Color(0xFFDCE2EE),
    surface1 = Color(0xFFDCE2EE),
    surface2 = Color(0xFFF1F4F9),
    surface3 = Color(0xFFCFD8E6),
    well = Color(0xFFD4DCEA),
    hairline = Color(0xFFB9C4D6),

    textPrimary = Color(0xFF141B27),
    textSecondary = Color(0xFF3E4A60),
    textMuted = Color(0xFF5A667C),

    accentBlue = Color(0xFF3A6AAE),
    onAccentBlue = Color(0xFFF7FAFF),
    accentSage = Color(0xFF2F6B57),
    onAccentSage = Color(0xFFF7FAFF),
    accentAmber = Color(0xFF8A5A12),
    onAccentAmber = Color(0xFFF7FAFF),
    accentDanger = Color(0xFF9A3E5C),
    onAccentDanger = Color(0xFFF7FAFF),

    mascotIdle = Color(0xFF5A667C),
    mascotListening = Color(0xFF3A6AAE),
    mascotCurious = Color(0xFF8A5A12),
    mascotCelebrate = Color(0xFF2F6B57),
    mascotHesitate = Color(0xFF9A3E5C),
)

val LocalEarColors = staticCompositionLocalOf { AetherLabDarkPalette }
