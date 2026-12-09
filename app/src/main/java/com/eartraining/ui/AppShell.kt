package com.eartraining.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.eartraining.ui.navigation.AetherTabRow
import com.eartraining.ui.navigation.AppTab
import com.eartraining.ui.navigation.SettingsButton
import com.eartraining.ui.theme.EarTheme

@Composable
fun AppShell(
    modifier: Modifier = Modifier,
    onSettingsClick: () -> Unit = {},
) {
    var selectedTab by rememberSaveable { mutableStateOf(AppTab.Home) }
    val spacing = EarTheme.spacing

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(EarTheme.colors.bgCanvas)
            .statusBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(spacing.minTouchTarget)
                    .padding(start = spacing.xxs, end = spacing.sm),
                horizontalAlignment = Alignment.Start,
            ) {
                SettingsButton(onClick = onSettingsClick)
            }
            AetherTabRow(
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it },
            )
        }
        EmptyThemeScreen(modifier = Modifier.weight(1f))
    }
}
