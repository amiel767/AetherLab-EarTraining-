package com.eartraining.data

import com.eartraining.domain.EarProfile
import com.eartraining.domain.GameProgress
import com.eartraining.domain.SessionRecord
import com.eartraining.domain.SessionSummary

/** Everything that must survive an app restart. */
data class ProgressSnapshot(
    val progress: GameProgress = GameProgress(),
    val history: List<SessionRecord> = emptyList(),
    val lastSession: SessionSummary? = null,
    val earProfile: EarProfile = EarProfile(),
)
