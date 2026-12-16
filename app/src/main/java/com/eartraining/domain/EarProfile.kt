package com.eartraining.domain

/** Operational skill state, not a psychological judgement. */
enum class SkillState(val label: String) {
    NotAssessed("NEW"),
    Learning("LEARNING"),
    Fragile("FRAGILE"),
    Stable("STABLE"),
}

/** One valid attempt, kept so a later decision can be traced to its evidence. */
data class EvidenceEvent(
    val skill: String,
    val selected: String,
    val correct: Boolean,
    val direction: String,
    val timbre: String,
    val latencyMs: Long,
    val atMillis: Long = System.currentTimeMillis(),
)

data class SkillStat(
    val attempts: Int = 0,
    val correct: Int = 0,
    val totalLatencyMs: Long = 0,
    val lastSeenMillis: Long = 0,
    val confusions: Map<String, Int> = emptyMap(),
) {
    val accuracy: Float
        get() = if (attempts == 0) 0f else correct.toFloat() / attempts

    val averageLatencyMs: Long
        get() = if (attempts == 0) 0 else totalLatencyMs / attempts

    /**
     * Conservative on purpose: fewer than five attempts never reads as stable.
     * The 60/80% bands are product heuristics to calibrate later, not science.
     */
    val state: SkillState
        get() = when {
            attempts == 0 -> SkillState.NotAssessed
            attempts < 3 -> SkillState.Learning
            accuracy < 0.6f -> SkillState.Fragile
            accuracy >= 0.8f && attempts >= 5 -> SkillState.Stable
            else -> SkillState.Learning
        }
}

data class EarProfile(
    val skills: Map<String, SkillStat> = emptyMap(),
    val recent: List<EvidenceEvent> = emptyList(),
) {
    fun record(event: EvidenceEvent): EarProfile {
        val current = skills[event.skill] ?: SkillStat()
        val next = current.copy(
            attempts = current.attempts + 1,
            correct = current.correct + if (event.correct) 1 else 0,
            totalLatencyMs = current.totalLatencyMs + event.latencyMs.coerceAtLeast(0),
            lastSeenMillis = maxOf(current.lastSeenMillis, event.atMillis),
            confusions = if (event.correct) {
                current.confusions
            } else {
                current.confusions + (event.selected to (current.confusions[event.selected] ?: 0) + 1)
            },
        )
        return copy(
            skills = skills + (event.skill to next),
            recent = (listOf(event) + recent).take(MAX_RECENT),
        )
    }

    fun stat(interval: Interval): SkillStat = skills[interval.name] ?: SkillStat()

    val attempts: Int get() = skills.values.sumOf { it.attempts }
    val correct: Int get() = skills.values.sumOf { it.correct }
    val accuracy: Float get() = if (attempts == 0) 0f else correct.toFloat() / attempts

    fun weakest(): Interval? = Interval.entries
        .filter { stat(it).attempts > 0 }
        .minByOrNull { stat(it).accuracy }

    private companion object {
        const val MAX_RECENT = 200
    }
}
