package com.eartraining.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable

object EarTheme {
    val colors: EarColorPalette
        @Composable
        @ReadOnlyComposable
        get() = LocalEarColors.current

    val typography: EarTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalEarTypography.current

    val spacing: EarSpacing
        @Composable
        @ReadOnlyComposable
        get() = LocalEarSpacing.current

    val shapes: EarShapes
        @Composable
        @ReadOnlyComposable
        get() = LocalEarShapes.current

    val motion: EarMotion
        @Composable
        @ReadOnlyComposable
        get() = LocalEarMotion.current

    val reducedMotion: Boolean
        @Composable
        @ReadOnlyComposable
        get() = LocalReducedMotion.current
}

/**
 * AetherLab is dark-first; the paper palette is the optional reading mode.
 */
@Composable
fun EarTrainingTheme(
    darkTheme: Boolean = true,
    reducedMotion: Boolean = false,
    content: @Composable () -> Unit
) {
    val palette = if (darkTheme) AetherLabDarkPalette else AetherPaperLightPalette
    val typography = EarTypography()
    val spacing = EarSpacing()
    val shapes = EarShapes()
    val motion = EarMotion()

    val m3Scheme = if (darkTheme) {
        darkColorScheme(
            primary = palette.accentBlue,
            onPrimary = palette.onAccentBlue,
            secondary = palette.accentSage,
            onSecondary = palette.onAccentSage,
            tertiary = palette.accentAmber,
            onTertiary = palette.onAccentAmber,
            background = palette.bgCanvas,
            onBackground = palette.textPrimary,
            surface = palette.surface1,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.surface2,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.hairline,
            error = palette.accentDanger,
            onError = palette.onAccentDanger
        )
    } else {
        lightColorScheme(
            primary = palette.accentBlue,
            onPrimary = palette.onAccentBlue,
            secondary = palette.accentSage,
            onSecondary = palette.onAccentSage,
            tertiary = palette.accentAmber,
            onTertiary = palette.onAccentAmber,
            background = palette.bgCanvas,
            onBackground = palette.textPrimary,
            surface = palette.surface1,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.surface2,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.hairline,
            error = palette.accentDanger,
            onError = palette.onAccentDanger
        )
    }

    CompositionLocalProvider(
        LocalEarColors provides palette,
        LocalEarTypography provides typography,
        LocalEarSpacing provides spacing,
        LocalEarShapes provides shapes,
        LocalEarMotion provides motion,
        LocalReducedMotion provides reducedMotion,
    ) {
        MaterialTheme(
            colorScheme = m3Scheme,
            typography = typography.toMaterialTypography(),
            shapes = shapes.toMaterialShapes(),
            content = content
        )
    }
}
