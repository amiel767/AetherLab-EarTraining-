package com.eartraining.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * AetherLab dark palette, v2.
 *
 * The dark surfaces move to a deeper studio navy while the semantic accents stay
 * warm and musical. Text colours keep the AetherLab paper/ink relationship.
 */
@Immutable
data class EarColorPalette(
    val isDark: Boolean = true,
    // 60% canvas and 30% tonal surfaces, never raw #000 or #FFF
    val bgCanvas: Color = Color(0xFF0D0F14),
    val bgCanvasBottom: Color = Color(0xFF090B0F),
    val surface1: Color = Color(0xFF151821),
    val surface2: Color = Color(0xFF1C202B),
    val surface3: Color = Color(0xFF252A38),
    val well: Color = Color(0xFF11141B),
    val hairline: Color = Color(0xFF2A3040),

    // Typography
    val textPrimary: Color = Color(0xFFF4F1EA),
    val textSecondary: Color = Color(0xFFA8A399),
    val textMuted: Color = Color(0xFF918B80),

    // 10% brand and musical semantic accents
    val accentBlue: Color = Color(0xFF5B8DEF),
    val onAccentBlue: Color = Color(0xFF081226),
    val accentAmber: Color = Color(0xFFE59A3C),
    val onAccentAmber: Color = Color(0xFF14110B),
    val accentTeal: Color = Color(0xFF38B2A5),
    val onAccentTeal: Color = Color(0xFF081A18),
    val accentSage: Color = Color(0xFF6FCF97),
    val onAccentSage: Color = Color(0xFF0A1C12),
    val accentDanger: Color = Color(0xFFE06C53),
    val onAccentDanger: Color = Color(0xFF1C0C08),

    // Chromatic mascot states, decoupled from answer hints
    val mascotIdle: Color = Color(0xFF6E6A63),
    val mascotListening: Color = Color(0xFF4ECDC4),
    val mascotCurious: Color = Color(0xFFE59A3C),
    val mascotCelebrate: Color = Color(0xFF6FCF97),
    val mascotHesitate: Color = Color(0xFFE06C53),
    val mascotObsidian: Color = Color(0xFF0B0D12),
    val mascotSleepy: Color = Color(0xFFA78BFA),
    val mascotAuraStops: List<Color> = listOf(
        Color(0xFF38B2A5),
        Color(0xFF5B8DEF),
        Color(0xFFA78BFA),
        Color(0xFFE06C53),
        Color(0xFFE59A3C),
        Color(0xFF38B2A5),
    ),
)

val AetherLabDarkPalette = EarColorPalette()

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
    accentAmber = Color(0xFF8A5A12),
    onAccentAmber = Color(0xFFF7FAFF),
    accentTeal = Color(0xFF2F6B62),
    onAccentTeal = Color(0xFFF7FAFF),
    accentSage = Color(0xFF2F6B57),
    onAccentSage = Color(0xFFF7FAFF),
    accentDanger = Color(0xFF9A3E5C),
    onAccentDanger = Color(0xFFF7FAFF),

    mascotIdle = Color(0xFF5A667C),
    mascotListening = Color(0xFF2F6B62),
    mascotCurious = Color(0xFF8A5A12),
    mascotCelebrate = Color(0xFF2F6B57),
    mascotHesitate = Color(0xFF9A3E5C),
    mascotObsidian = Color(0xFF141B27),
    mascotSleepy = Color(0xFF5B3FA0),
    mascotAuraStops = listOf(
        Color(0xFF2F6B62),
        Color(0xFF3A6AAE),
        Color(0xFF5B3FA0),
        Color(0xFF9A3E5C),
        Color(0xFF8A5A12),
        Color(0xFF2F6B62),
    ),
)

val LocalEarColors = staticCompositionLocalOf { AetherLabDarkPalette }
