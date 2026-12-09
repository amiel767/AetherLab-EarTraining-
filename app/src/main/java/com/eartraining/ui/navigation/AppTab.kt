package com.eartraining.ui.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.eartraining.R

enum class AppTab(
    @param:DrawableRes val iconRes: Int,
    @param:StringRes val labelRes: Int,
) {
    Home(R.drawable.ic_home, R.string.tab_home),
    Training(R.drawable.ic_training, R.string.tab_training),
    Assessments(R.drawable.ic_assessments, R.string.tab_assessments),
    Library(R.drawable.ic_library, R.string.tab_library),
    Profile(R.drawable.ic_profile, R.string.tab_profile),
}
