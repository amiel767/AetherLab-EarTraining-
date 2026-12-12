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
    fun perfectSessionAdvancesProgress() {
        val next = GameProgress().afterSession(correct = 5, total = 5)
        assertEquals(185, next.xp)
        assertEquals(95, next.dailyXp)
        assertEquals(4, next.streak)
        assertEquals(3, next.completedLessons)
    }

    @Test
    fun practiceSessionDoesNotAdvanceTheJourney() {
        val next = GameProgress().afterSession(correct = 5, total = 5, advanceLesson = false)
        assertEquals(185, next.xp)
        assertEquals(2, next.completedLessons)
    }

    @Test
    fun imperfectSessionStillAdvancesTheLesson() {
        val next = GameProgress().afterSession(correct = 3, total = 5)
        assertEquals(150, next.xp)
        assertEquals(60, next.dailyXp)
        assertEquals(4, next.streak)
        assertEquals(3, next.completedLessons)
    }
}
