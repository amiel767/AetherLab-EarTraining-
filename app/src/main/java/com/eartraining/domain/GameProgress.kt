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
        val earned = correct * 10 + if (correct == total) 15 else 0
        val sameDay = lastActiveDay == todayEpochDay
        val baseDaily = if (sameDay) dailyXp else 0
        val nextDaily = baseDaily + earned
        val nextXp = xp + earned
        return copy(
            xp = nextXp,
            dailyXp = nextDaily,
            streak = if (!sameDay && nextDaily >= dailyGoal) streak + 1 else streak,
            level = 1 + nextXp / 100,
            completedLessons = if (advanceLesson) {
                (completedLessons + 1).coerceAtMost(totalLessons)
            } else {
                completedLessons
            },
            lastActiveDay = todayEpochDay,
        )
    }

    fun reset(): GameProgress = GameProgress()
}
