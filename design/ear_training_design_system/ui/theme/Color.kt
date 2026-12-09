package com.eartraining.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class EarColorPalette(
    val isDark: Boolean,
    // 60% Canvas & 30% Tonal Surfaces (never raw #000 or #FFF)
    val bgCanvas: Color,
    val surface1: Color,
    val surface2: Color,
    val surface3: Color,
    val hairline: Color,

    // Typography
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,

    // 10% Brand & Musical Semantic Accents
    val accentBrass: Color,
    val onAccentBrass: Color,
    val accentTeal: Color,
    val onAccentTeal: Color,
    val accentCoral: Color,
    val onAccentCoral: Color,
    val accentSage: Color,
    val onAccentSage: Color,

    // Chromatic Mascot States (strictly decoupled from answer hints)
    val mascotIdle: Color,
    val mascotListening: Color,
    val mascotCurious: Color,
    val mascotCelebrate: Color,
    val mascotHesitate: Color,
)

val StudioDarkPalette = EarColorPalette(
    isDark = true,
    bgCanvas = Color(0xFF0F1115),
    surface1 = Color(0xFF161920),
    surface2 = Color(0xFF1E222B),
    surface3 = Color(0xFF272C37),
    hairline = Color(0xFF2F3542),

    textPrimary = Color(0xFFF4F1EA),
    textSecondary = Color(0xFFA8A399),
    textMuted = Color(0xFF6E6A63),

    accentBrass = Color(0xFFE59A3C),
    onAccentBrass = Color(0xFF14110B),
    accentTeal = Color(0xFF38B2A5),
    onAccentTeal = Color(0xFF081A18),
    accentCoral = Color(0xFFE06C53),
    onAccentCoral = Color(0xFF1C0C08),
    accentSage = Color(0xFF6FCF97),
    onAccentSage = Color(0xFF0A1C12),

    mascotIdle = Color(0xFF38B2A5),
    mascotListening = Color(0xFF5B8DEF),
    mascotCurious = Color(0xFFE59A3C),
    mascotCelebrate = Color(0xFF6FCF97),
    mascotHesitate = Color(0xFFD48CE0),
)

val WarmPaperLightPalette = EarColorPalette(
    isDark = false,
    bgCanvas = Color(0xFFF7F4ED),
    surface1 = Color(0xFFEFEAE0),
    surface2 = Color(0xFFFAF8F3),
    surface3 = Color(0xFFE4DDD0),
    hairline = Color(0xFFD5CCB9),

    textPrimary = Color(0xFF181A1F),
    textSecondary = Color(0xFF59554E),
    textMuted = Color(0xFF8C867B),

    accentBrass = Color(0xFFC2761A),
    onAccentBrass = Color(0xFFFAF8F3),
    accentTeal = Color(0xFF1D8A7E),
    onAccentTeal = Color(0xFFFAF8F3),
    accentCoral = Color(0xFFC84B31),
    onAccentCoral = Color(0xFFFAF8F3),
    accentSage = Color(0xFF2E8B57),
    onAccentSage = Color(0xFFFAF8F3),

    mascotIdle = Color(0xFF1D8A7E),
    mascotListening = Color(0xFF3B6FD9),
    mascotCurious = Color(0xFFC2761A),
    mascotCelebrate = Color(0xFF2E8B57),
    mascotHesitate = Color(0xFFA95CB8),
)

val LocalEarColors = staticCompositionLocalOf { StudioDarkPalette }
