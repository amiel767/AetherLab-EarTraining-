package com.eartraining.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TrainingStateTest {

    @Test
    fun sessionHasFiveQuestionsAndEveryIntervalAppears() {
        val state = TrainingState.new(seed = 7L)
        assertEquals(5, state.total)
        assertEquals(5, state.questions.size)
        assertEquals(Interval.entries.toSet(), state.questions.map { it.exercise.interval }.toSet())
        assertEquals(Interval.entries, state.current!!.options)
    }

    @Test
    fun correctAnswerScoresAndIsImmutable() {
        val state = TrainingState.new(seed = 7L)
        val correctInterval = state.current!!.exercise.interval
        val answered = state.select(correctInterval)

        assertTrue(answered.answer!!.isCorrect)
        assertEquals(1, answered.correct)
        assertEquals(1, answered.answers.size)
        assertEquals(0, state.correct)
        assertNull(state.answer)

        val answeredTwice = answered.select(Interval.entries.first { it != correctInterval })
        assertEquals(answered, answeredTwice)
        assertEquals(1, answeredTwice.correct)
    }

    @Test
    fun wrongAnswerKeepsScoreAndRevealsCorrectInterval() {
        val state = TrainingState.new(seed = 11L)
        val correctInterval = state.current!!.exercise.interval
        val wrongInterval = Interval.entries.first { it != correctInterval }
        val answered = state.select(wrongInterval)

        assertFalse(answered.answer!!.isCorrect)
        assertEquals(correctInterval, answered.answer!!.correctInterval)
        assertEquals(0, answered.correct)
        assertEquals(1, answered.answers.size)
    }

    @Test
    fun nextMovesForwardOnlyAfterAnswer() {
        val state = TrainingState.new(seed = 7L)
        assertEquals(state, state.next())

        val answered = state.select(state.current!!.exercise.interval)
        val next = answered.next()
        assertEquals(1, next.index)
        assertNull(next.answer)
        assertEquals(1, next.answers.size)
        assertEquals(1, next.correct)
    }

    @Test
    fun fiveCorrectAnswersFinishTheSession() {
        var state = TrainingState.new(seed = 7L)
        repeat(5) {
            state = state.select(state.current!!.exercise.interval)
            assertTrue(state.answer!!.isCorrect)
            state = state.next()
        }

        assertTrue(state.isFinished)
        assertEquals(5, state.correct)
        assertEquals(5, state.total)
        assertNull(state.current)
        assertEquals(5, state.answers.size)
    }
}
