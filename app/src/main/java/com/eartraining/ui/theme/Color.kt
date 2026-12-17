package com.eartraining.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * AetherLab Studio Arcade palette (v3).
 *
 * Keeps every existing EarColorPalette property name so untouched components
 * (PianoKeyboard, CircleOfFifths, AetherMascot, etc.) continue to compile
 * without changes, while adding refined 3D lip and dock tokens.
 *
 * Rule: no pure #000000 or #FFFFFF on primary surfaces.
 */
@Immutable
data class EarColorPalette(
    val isDark: Boolean = true,

    // Tonal slate surfaces (60 / 30 / 10 depth by luminance)
    val bgCanvas: Color = Color(0xFF141B27),
    val bgCanvasBottom: Color = Color(0xFF0F141D),
    val surface1: Color = Color(0xFF1A2230),
    val surface2: Color = Color(0xFF232C3E),
    val surface3: Color = Color(0xFF2B3548),
    val well: Color = Color(0xFF0F141D),
    val hairline: Color = Color(0xFF2E3A4D),

    // Typography
    val textPrimary: Color = Color(0xFFE9EDF5),
    val textSecondary: Color = Color(0xFF9AA6B9),
    val textMuted: Color = Color(0xFF808CA1),

    // Core semantic accents (1 role per accent)
    val accentBlue: Color = Color(0xFF58A6FF),
    val accentBlueLip: Color = Color(0xFF2664B3),
    val onAccentBlue: Color = Color(0xFF0C1829),

    val accentAmber: Color = Color(0xFFF0AC3E),
    val accentAmberLip: Color = Color(0xFFB87514),
    val onAccentAmber: Color = Color(0xFF221604),

    // Preserved token name mapped cleanly to mint/emerald for success & stability
    val accentTeal: Color = Color(0xFF46CFA0),
    val accentTealLip: Color = Color(0xFF21916B),
    val onAccentTeal: Color = Color(0xFF072017),

    val accentSage: Color = Color(0xFF46CFA0),
    val accentSageLip: Color = Color(0xFF21916B),
    val onAccentSage: Color = Color(0xFF072017),

    val accentDanger: Color = Color(0xFFEE6C8A),
    val accentDangerLip: Color = Color(0xFFB33856),
    val onAccentDanger: Color = Color(0xFF240910),

    val accentViolet: Color = Color(0xFF9B82F3),
    val accentVioletLip: Color = Color(0xFF654CC2),
    val onAccentViolet: Color = Color(0xFF120B2E),

    // Unit 1 banner gradient stops
    val unitBannerStart: Color = Color(0xFF214F96),
    val unitBannerEnd: Color = Color(0xFF3F84E0),
    val unitBannerLip: Color = Color(0xFF173A70),

    // Floating smoked-glass dock tokens
    val dockBg: Color = Color(0xE00F141D),
    val dockBorder: Color = Color(0x1FE9EDF5),
    val dockPill: Color = Color(0xFF232C3E),
    val dockPillEdge: Color = Color(0x7358A6FF),

    // Training feedback tray backgrounds
    val feedbackSuccessBg: Color = Color(0xFF102920),
    val feedbackErrorBg: Color = Color(0xFF31151E),

    // Chromatic mascot states (expressive only, never pre-answer hints)
    val mascotIdle: Color = Color(0xFF8893A7),
    val mascotListening: Color = Color(0xFF58A6FF),
    val mascotCurious: Color = Color(0xFFF0AC3E),
    val mascotCelebrate: Color = Color(0xFF46CFA0),
    val mascotHesitate: Color = Color(0xFFEE6C8A),
    val mascotObsidian: Color = Color(0xFF0D131F),
    val mascotSleepy: Color = Color(0xFF9B82F3),
    val mascotAuraStops: List<Color> = listOf(
        Color(0xFF58A6FF),
        Color(0xFF46CFA0),
        Color(0xFF9B82F3),
        Color(0xFFF0AC3E),
        Color(0xFFEE6C8A),
        Color(0xFF58A6FF),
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
    accentBlueLip = Color(0xFF23477B),
    onAccentBlue = Color(0xFFF4F7FC),

    accentAmber = Color(0xFFD68D1E),
    accentAmberLip = Color(0xFF99600A),
    onAccentAmber = Color(0xFF221604),

    accentTeal = Color(0xFF2F8F6F),
    accentTealLip = Color(0xFF1D624B),
    onAccentTeal = Color(0xFFF4F7FC),

    accentSage = Color(0xFF2F8F6F),
    accentSageLip = Color(0xFF1D624B),
    onAccentSage = Color(0xFFF4F7FC),

    accentDanger = Color(0xFFC24365),
    accentDangerLip = Color(0xFF8C2A44),
    onAccentDanger = Color(0xFFF4F7FC),

    accentViolet = Color(0xFF6B53C9),
    accentVioletLip = Color(0xFF473594),
    onAccentViolet = Color(0xFFF4F7FC),

    unitBannerStart = Color(0xFF214F96),
    unitBannerEnd = Color(0xFF3F84E0),
    unitBannerLip = Color(0xFF173A70),

    dockBg = Color(0xEBF1F4F9),
    dockBorder = Color(0x1F141B27),
    dockPill = Color(0xFFE4ECFA),
    dockPillEdge = Color(0x663A6AAE),

    feedbackSuccessBg = Color(0xFFDDF5EC),
    feedbackErrorBg = Color(0xFFFCE4EB),

    mascotIdle = Color(0xFF5A667C),
    mascotListening = Color(0xFF3A6AAE),
    mascotCurious = Color(0xFF8A5A12),
    mascotCelebrate = Color(0xFF2F6B57),
    mascotHesitate = Color(0xFF9A3E5C),
    mascotObsidian = Color(0xFF141B27),
    mascotSleepy = Color(0xFF6B53C9),
    mascotAuraStops = listOf(
        Color(0xFF3A6AAE),
        Color(0xFF2F6B57),
        Color(0xFF6B53C9),
        Color(0xFF8A5A12),
        Color(0xFF9A3E5C),
        Color(0xFF3A6AAE),
    ),
)

val LocalEarColors = staticCompositionLocalOf { AetherLabDarkPalette }
