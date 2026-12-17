package com.eartraining.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * 2-family typography system per design/DESIGN_SYSTEM.md:
 * - EarDisplayFont: Plus Jakarta Sans (display, titles, UI body)
 * - EarMonoFont: JetBrains Mono (tabular numbers for XP, %, BPM, Hz, intervals)
 *
 * When font .ttf files are added under res/font/, swap these two constants:
 *   val EarDisplayFont = FontFamily(
 *       Font(R.font.plus_jakarta_sans_medium, FontWeight.Medium),
 *       Font(R.font.plus_jakarta_sans_semibold, FontWeight.SemiBold),
 *       Font(R.font.plus_jakarta_sans_bold, FontWeight.Bold),
 *       Font(R.font.plus_jakarta_sans_extrabold, FontWeight.ExtraBold),
 *   )
 */
val EarDisplayFont = FontFamily.SansSerif
val EarMonoFont = FontFamily.Monospace

@Immutable
data class EarTypography(
    val displayLarge: TextStyle = TextStyle(
        fontFamily = EarDisplayFont,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.6).sp,
    ),
    val titleLarge: TextStyle = TextStyle(
        fontFamily = EarDisplayFont,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.3).sp,
    ),
    val titleMedium: TextStyle = TextStyle(
        fontFamily = EarDisplayFont,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
    ),
    val bodyLarge: TextStyle = TextStyle(
        fontFamily = EarDisplayFont,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
    ),
    val bodyMedium: TextStyle = TextStyle(
        fontFamily = EarDisplayFont,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    val labelLarge: TextStyle = TextStyle(
        fontFamily = EarDisplayFont,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.15.sp,
    ),
    val labelSmall: TextStyle = TextStyle(
        fontFamily = EarDisplayFont,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.4.sp,
    ),
    val monoMetric: TextStyle = TextStyle(
        fontFamily = EarMonoFont,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        fontFeatureSettings = "tnum",
    ),
    val monoBadge: TextStyle = TextStyle(
        fontFamily = EarMonoFont,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        fontFeatureSettings = "tnum",
    ),
)

fun EarTypography.toMaterialTypography(): Typography = Typography(
    displayLarge = displayLarge,
    displayMedium = displayLarge.copy(fontSize = 26.sp, lineHeight = 32.sp),
    displaySmall = titleLarge,
    headlineLarge = displayLarge.copy(fontSize = 26.sp, lineHeight = 32.sp),
    headlineMedium = titleLarge,
    headlineSmall = titleMedium.copy(fontSize = 18.sp),
    titleLarge = titleLarge,
    titleMedium = titleMedium,
    titleSmall = labelLarge,
    bodyLarge = bodyLarge,
    bodyMedium = bodyMedium,
    bodySmall = labelSmall.copy(fontWeight = FontWeight.Normal),
    labelLarge = labelLarge,
    labelMedium = labelSmall.copy(fontSize = 12.sp),
    labelSmall = labelSmall,
)

val LocalEarTypography = staticCompositionLocalOf { EarTypography() }
