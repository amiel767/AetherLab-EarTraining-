package com.eartraining.domain

import java.time.LocalDate

data class GameProgress(
    val streak: Int = 0,
    val xp: Int = 0,
    val hearts: Int = 5,
    val level: Int = 1,
    val dailyXp: Int = 0,
    val dailyGoal: Int = 50,
    val completedLessons: Int = 0,
    val totalLessons: Int = 15,
    val lastActiveDay: Long = 0,
) {
    val dailyFraction: Float
        get() = (dailyXp.toFloat() / dailyGoal.coerceAtLeast(1)).coerceIn(0f, 1f)

    /** XP inside the current level, for the HUD ring. */
    val levelFraction: Float
        get() = ((xp % 100).toFloat() / 100f).coerceIn(0f, 1f)

    fun afterSession(
        correct: Int,
        total: Int,
        advanceLesson: Boolean = true,
        todayEpochDay: Long = LocalDate.now().toEpochDay(),
    ): GameProgress {
        val earned = correct * 10 + if (total > 0 && correct == total) 15 else 0
        val sameDay = lastActiveDay == todayEpochDay
        val wasYesterday = lastActiveDay == todayEpochDay - 1L
        val baseDaily = if (sameDay) dailyXp else 0
        val nextDaily = baseDaily + earned
        val nextXp = xp + earned

        val crossedGoalNow = baseDaily < dailyGoal && nextDaily >= dailyGoal
        val nextStreak = when {
            crossedGoalNow && (wasYesterday || lastActiveDay == 0L || (sameDay && streak == 0)) -> streak + 1
            crossedGoalNow && sameDay -> streak + 1
            crossedGoalNow -> 1
            !sameDay && !wasYesterday && lastActiveDay != 0L -> 0
            else -> streak
        }

        val passed = total > 0 && correct * 5 >= total * 3 // >= 60% required to advance
        val nextCompleted = if (advanceLesson && passed) {
            (completedLessons + 1).coerceAtMost(totalLessons)
        } else {
            completedLessons
        }

        return copy(
            xp = nextXp,
            dailyXp = nextDaily,
            streak = nextStreak,
            level = 1 + nextXp / 100,
            completedLessons = nextCompleted,
            lastActiveDay = todayEpochDay,
        )
    }

    fun reset(): GameProgress = GameProgress()
}
