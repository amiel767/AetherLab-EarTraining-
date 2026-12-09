package com.eartraining.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.eartraining.ui.theme.EarTheme

/**
 * The base shell: the AetherLab canvas with no UI elements yet.
 */
@Composable
fun EmptyThemeScreen(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(EarTheme.colors.bgCanvas)
    )
}
