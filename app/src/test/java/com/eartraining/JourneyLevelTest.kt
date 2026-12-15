package com.eartraining

import com.eartraining.domain.TrainingState
import com.eartraining.ui.home.journeyLevels
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class JourneyLevelTest {

    @Test
    fun everyCircleCarriesThreeToFiveExercises() {
        assertTrue(journeyLevels.all { it.exerciseCount in 3..5 })
        assertEquals(listOf(3, 4, 5), journeyLevels.map { it.exerciseCount }.distinct().sorted())
    }

    @Test
    fun lessonStateUsesTheCircleExerciseCount() {
        assertEquals(3, TrainingState.new(seed = 7L, count = 3).total)
        assertEquals(4, TrainingState.new(seed = 7L, count = 4).total)
        assertEquals(5, TrainingState.new(seed = 7L, count = 5).total)
    }
}
