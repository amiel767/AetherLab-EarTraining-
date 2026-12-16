package com.eartraining

import com.eartraining.data.ProgressSnapshot
import com.eartraining.data.ProgressStore
import com.eartraining.domain.GameProgress
import java.time.LocalDate

class InMemoryProgressStore(
    initial: ProgressSnapshot = ProgressSnapshot(),
) : ProgressStore {
    var snapshot: ProgressSnapshot = initial
        private set

    override fun load(): ProgressSnapshot = snapshot

    override fun save(snapshot: ProgressSnapshot) {
        this.snapshot = snapshot
    }

    override fun clear() {
        snapshot = ProgressSnapshot()
    }
}

fun demoSnapshot(completedLessons: Int = 2): ProgressSnapshot = ProgressSnapshot(
    progress = GameProgress(
        streak = 3,
        xp = 120,
        level = 2,
        dailyXp = 30,
        completedLessons = completedLessons,
        totalLessons = 15,
        lastActiveDay = LocalDate.now().toEpochDay(),
    ),
)

fun demoEarProfile(): com.eartraining.domain.EarProfile {
    var profile = com.eartraining.domain.EarProfile()
    fun record(interval: com.eartraining.domain.Interval, selected: com.eartraining.domain.Interval = interval, latency: Long = 1100) {
        profile = profile.record(
            com.eartraining.domain.EvidenceEvent(
                skill = interval.name,
                selected = selected.name,
                correct = selected == interval,
                direction = "Ascending",
                timbre = "Warm",
                latencyMs = latency,
                atMillis = 1000,
            )
        )
    }
    repeat(6) { record(com.eartraining.domain.Interval.MajorThird) }
    record(com.eartraining.domain.Interval.MajorThird, com.eartraining.domain.Interval.MinorThird)
    repeat(2) { record(com.eartraining.domain.Interval.MinorThird) }
    repeat(4) { record(com.eartraining.domain.Interval.MinorThird, com.eartraining.domain.Interval.MajorThird) }
    repeat(5) { record(com.eartraining.domain.Interval.PerfectFifth) }
    record(com.eartraining.domain.Interval.Octave)
    repeat(2) { record(com.eartraining.domain.Interval.Octave, com.eartraining.domain.Interval.PerfectFifth) }
    return profile
}

fun demoHistory(): List<com.eartraining.domain.SessionRecord> = listOf(
    com.eartraining.domain.SessionRecord(
        mode = com.eartraining.domain.SessionMode.Lesson,
        title = "Interval distance",
        correct = 3,
        total = 5,
        atMillis = 1000,
        answers = emptyList(),
    )
)
