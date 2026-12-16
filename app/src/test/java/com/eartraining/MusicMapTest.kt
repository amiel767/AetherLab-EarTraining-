package com.eartraining

import com.eartraining.domain.GameProgress
import com.eartraining.ui.components.circleIndexForPitchClass
import com.eartraining.ui.components.circleKeyName
import com.eartraining.ui.components.circleRelativeMinor
import com.eartraining.ui.components.circleSignature
import org.junit.Assert.assertEquals
import org.junit.Test

class MusicMapTest {

    @Test
    fun circleOfFifthsMapsPitchClasses() {
        assertEquals(0, circleIndexForPitchClass(0))
        assertEquals(1, circleIndexForPitchClass(7))
        assertEquals(2, circleIndexForPitchClass(2))
        assertEquals(11, circleIndexForPitchClass(5))
        assertEquals("C", circleKeyName(0))
        assertEquals("G", circleKeyName(7))
        assertEquals("F", circleKeyName(5))
        assertEquals("Am", circleRelativeMinor(0))
        assertEquals("Em", circleRelativeMinor(7))
    }

    @Test
    fun keySignaturesUseSingularWording() {
        assertEquals("0 sharps", circleSignature(0))
        assertEquals("1 sharp", circleSignature(7))
        assertEquals("2 sharps", circleSignature(2))
        assertEquals("1 flat", circleSignature(5))
        assertEquals("5 flats", circleSignature(1))
    }

    @Test
    fun newPlayerStartsWithNoFakeProgress() {
        val progress = GameProgress()
        assertEquals(0, progress.xp)
        assertEquals(0, progress.streak)
        assertEquals(0, progress.completedLessons)
        assertEquals(1, progress.level)
    }

    @Test
    fun perfectSessionAdvancesProgress() {
        val next = GameProgress().afterSession(correct = 5, total = 5, todayEpochDay = 100)
        assertEquals(65, next.xp)
        assertEquals(65, next.dailyXp)
        assertEquals(1, next.streak)
        assertEquals(1, next.completedLessons)
        assertEquals(1, next.level)
    }

    @Test
    fun practiceSessionDoesNotAdvanceTheJourney() {
        val next = GameProgress().afterSession(
            correct = 5,
            total = 5,
            advanceLesson = false,
            todayEpochDay = 100,
        )
        assertEquals(65, next.xp)
        assertEquals(0, next.completedLessons)
    }

    @Test
    fun imperfectSessionStillAdvancesTheLesson() {
        val next = GameProgress().afterSession(correct = 3, total = 5, todayEpochDay = 100)
        assertEquals(30, next.xp)
        assertEquals(30, next.dailyXp)
        assertEquals(0, next.streak)
        assertEquals(1, next.completedLessons)
    }

    @Test
    fun secondSessionSameDayDoesNotFarmStreak() {
        val first = GameProgress().afterSession(correct = 5, total = 5, todayEpochDay = 100)
        val second = first.afterSession(correct = 5, total = 5, todayEpochDay = 100)
        assertEquals(1, second.streak)
        assertEquals(130, second.dailyXp)
        assertEquals(2, second.completedLessons)
        assertEquals(2, second.level)
    }

    @Test
    fun newDayResetsDailyXpAndCanAdvanceStreak() {
        val first = GameProgress().afterSession(correct = 5, total = 5, todayEpochDay = 100)
        val second = first.afterSession(correct = 5, total = 5, todayEpochDay = 101)
        assertEquals(2, second.streak)
        assertEquals(65, second.dailyXp)
    }
}
