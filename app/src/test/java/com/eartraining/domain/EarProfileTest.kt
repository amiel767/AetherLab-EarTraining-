package com.eartraining.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class EarProfileTest {

    private fun event(
        interval: Interval,
        selected: Interval = interval,
        correct: Boolean = selected == interval,
        latency: Long = 1200,
    ) = EvidenceEvent(
        skill = interval.name,
        selected = selected.name,
        correct = correct,
        direction = "Ascending",
        timbre = "Warm",
        latencyMs = latency,
        atMillis = 1000,
    )

    @Test
    fun threeAttemptsAreLearningNotMastery() {
        var profile = EarProfile()
        repeat(3) { profile = profile.record(event(Interval.MajorThird)) }
        assertEquals(SkillState.Learning, profile.stat(Interval.MajorThird).state)
        assertEquals(3, profile.stat(Interval.MajorThird).attempts)
    }

    @Test
    fun fiveCorrectAttemptsBecomeStable() {
        var profile = EarProfile()
        repeat(5) { profile = profile.record(event(Interval.PerfectFifth)) }
        val stat = profile.stat(Interval.PerfectFifth)
        assertEquals(5, stat.attempts)
        assertEquals(1f, stat.accuracy)
        assertEquals(SkillState.Stable, stat.state)
    }

    @Test
    fun repeatedConfusionIsRecorded() {
        var profile = EarProfile()
        repeat(3) {
            profile = profile.record(
                event(Interval.MajorThird, selected = Interval.MinorThird, correct = false)
            )
        }
        val stat = profile.stat(Interval.MajorThird)
        assertEquals(SkillState.Fragile, stat.state)
        assertEquals(3, stat.confusions[Interval.MinorThird.name])
    }

    @Test
    fun latencyIsAveragedPerSkill() {
        var profile = EarProfile()
        profile = profile.record(event(Interval.Octave, latency = 800))
        profile = profile.record(event(Interval.Octave, latency = 1200))
        assertEquals(1000, profile.stat(Interval.Octave).averageLatencyMs)
    }

    @Test
    fun recentLedgerIsBounded() {
        var profile = EarProfile()
        repeat(250) { profile = profile.record(event(Interval.MinorThird)) }
        assertEquals(200, profile.recent.size)
        assertEquals(250, profile.stat(Interval.MinorThird).attempts)
    }
}
