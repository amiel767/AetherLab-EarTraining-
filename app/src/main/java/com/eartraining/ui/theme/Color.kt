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
    // AetherLab Slate & Soft Blue: slate surfaces, soft blue, sage, amber, rose.
    val bgCanvas: Color = Color(0xFF141B27),
    val bgCanvasBottom: Color = Color(0xFF0F141D),
    val surface1: Color = Color(0xFF1A2230),
    val surface2: Color = Color(0xFF232C3E),
    val surface3: Color = Color(0xFF2B3548),
    val well: Color = Color(0xFF0F141D),
    val hairline: Color = Color(0xFF2E3A4D),

    // Typography
    val textPrimary: Color = Color(0xFFE9EDF5),
    val textSecondary: Color = Color(0xFFA9B4C6),
    val textMuted: Color = Color(0xFF7F8A9C),

    // Brand accents: rose replaces the old teal token so the app keeps one warm signal.
    val accentBlue: Color = Color(0xFF8FB2E8),
    val onAccentBlue: Color = Color(0xFF0F1726),
    val accentAmber: Color = Color(0xFFD8A24A),
    val onAccentAmber: Color = Color(0xFF1A1208),
    val accentTeal: Color = Color(0xFFC2587A),
    val onAccentTeal: Color = Color(0xFF1F0B14),
    val accentSage: Color = Color(0xFF86A394),
    val onAccentSage: Color = Color(0xFF0F1726),
    val accentDanger: Color = Color(0xFFE8708F),
    val onAccentDanger: Color = Color(0xFF1F0A12),

    // Chromatic mascot states, decoupled from answer hints
    val mascotIdle: Color = Color(0xFF7F8A9C),
    val mascotListening: Color = Color(0xFF8FB2E8),
    val mascotCurious: Color = Color(0xFFD8A24A),
    val mascotCelebrate: Color = Color(0xFF86A394),
    val mascotHesitate: Color = Color(0xFFE8708F),
    val mascotObsidian: Color = Color(0xFF0F141D),
    val mascotSleepy: Color = Color(0xFFC2587A),
    val mascotAuraStops: List<Color> = listOf(
        Color(0xFF8FB2E8),
        Color(0xFF86A394),
        Color(0xFFC2587A),
        Color(0xFFD8A24A),
        Color(0xFFE8708F),
        Color(0xFF8FB2E8),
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
    accentTeal = Color(0xFF8A3A55),
    onAccentTeal = Color(0xFFF7FAFF),
    accentSage = Color(0xFF2F6B57),
    onAccentSage = Color(0xFFF7FAFF),
    accentDanger = Color(0xFF9A3E5C),
    onAccentDanger = Color(0xFFF7FAFF),

    mascotIdle = Color(0xFF5A667C),
    mascotListening = Color(0xFF3A6AAE),
    mascotCurious = Color(0xFF8A5A12),
    mascotCelebrate = Color(0xFF2F6B57),
    mascotHesitate = Color(0xFF9A3E5C),
    mascotObsidian = Color(0xFF141B27),
    mascotSleepy = Color(0xFF8A3A55),
    mascotAuraStops = listOf(
        Color(0xFF3A6AAE),
        Color(0xFF2F6B57),
        Color(0xFF8A3A55),
        Color(0xFF8A5A12),
        Color(0xFF9A3E5C),
        Color(0xFF3A6AAE),
    ),
)

val LocalEarColors = staticCompositionLocalOf { AetherLabDarkPalette }
