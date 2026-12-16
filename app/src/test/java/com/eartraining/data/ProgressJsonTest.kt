package com.eartraining.data

import com.eartraining.domain.EarProfile
import com.eartraining.domain.EvidenceEvent
import com.eartraining.domain.GameProgress
import com.eartraining.domain.Interval
import com.eartraining.domain.SessionMode
import com.eartraining.domain.SessionRecord
import com.eartraining.domain.SessionSummary
import com.eartraining.domain.TrainingAnswer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ProgressJsonTest {

    @Test
    fun roundTripKeepsEverything() {
        val snapshot = ProgressSnapshot(
            progress = GameProgress(streak = 4, xp = 130, dailyXp = 65, completedLessons = 2, level = 2),
            history = listOf(
                SessionRecord(
                    mode = SessionMode.Assessment,
                    title = "Interval checkpoint",
                    correct = 4,
                    total = 5,
                    atMillis = 1234,
                    answers = listOf(
                        TrainingAnswer(Interval.MajorThird, Interval.MajorThird, true, 900),
                        TrainingAnswer(Interval.Octave, Interval.PerfectFifth, false, 1800),
                    ),
                )
            ),
            lastSession = SessionSummary(4, 5),
            earProfile = EarProfile().record(
                EvidenceEvent(
                    skill = Interval.MajorThird.name,
                    selected = Interval.MajorThird.name,
                    correct = true,
                    direction = "Ascending",
                    timbre = "Warm",
                    latencyMs = 900,
                    atMillis = 1234,
                )
            ),
        )

        val decoded = ProgressJson.decode(ProgressJson.encode(snapshot))

        assertEquals(snapshot.progress, decoded.progress)
        assertEquals(1, decoded.history.size)
        assertEquals(SessionMode.Assessment, decoded.history[0].mode)
        assertEquals(2, decoded.history[0].answers.size)
        assertEquals(900, decoded.history[0].answers[0].latencyMs)
        assertEquals(snapshot.lastSession, decoded.lastSession)
        assertEquals(1, decoded.earProfile.stat(Interval.MajorThird).attempts)
    }

    @Test
    fun corruptHistoryDoesNotEraseProgress() {
        val raw = """{"version":1,"progress":{"xp":77,"streak":2},"history":"broken","earProfile":{}}"""
        val decoded = ProgressJson.decode(raw)
        assertEquals(77, decoded.progress.xp)
        assertEquals(2, decoded.progress.streak)
        assertTrue(decoded.history.isEmpty())
    }

    @Test
    fun corruptBlobFallsBackToEmpty() {
        val decoded = ProgressJson.decode("{not json")
        assertEquals(GameProgress(), decoded.progress)
        assertTrue(decoded.history.isEmpty())
        assertNotNull(decoded.earProfile)
    }
}
