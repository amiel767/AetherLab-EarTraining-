package com.eartraining.ui.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.eartraining.R

enum class AppTab(
    @param:DrawableRes val iconRes: Int,
    @param:StringRes val labelRes: Int,
) {
    Home(R.drawable.ic_home, R.string.tab_home),
    Practice(R.drawable.ic_training, R.string.tab_practice),
    Progress(R.drawable.ic_progress, R.string.tab_progress),
    Profile(R.drawable.ic_profile, R.string.tab_profile),
}
