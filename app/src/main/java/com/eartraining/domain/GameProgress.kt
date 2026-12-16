package com.eartraining.domain

data class GameProgress(
    val streak: Int = 3,
    val xp: Int = 120,
    val hearts: Int = 5,
    val level: Int = 2,
    val dailyXp: Int = 30,
    val dailyGoal: Int = 50,
    val completedLessons: Int = 2,
    val totalLessons: Int = 5,
) {
    val dailyFraction: Float
        get() = (dailyXp.toFloat() / dailyGoal.coerceAtLeast(1)).coerceIn(0f, 1f)

    /** XP inside the current level, for the HUD ring. */
    val levelFraction: Float
        get() = ((xp % 100).toFloat() / 100f).coerceIn(0f, 1f)

    fun afterSession(correct: Int, total: Int, advanceLesson: Boolean = true): GameProgress {
        val earned = correct * 10 + if (correct == total) 15 else 0
        val nextDaily = dailyXp + earned
        return copy(
            xp = xp + earned,
            dailyXp = nextDaily,
            streak = if (nextDaily >= dailyGoal) streak + 1 else streak,
            completedLessons = if (advanceLesson) {
                (completedLessons + 1).coerceAtMost(totalLessons)
            } else {
                completedLessons
            },
        )
    }

    fun reset(): GameProgress = GameProgress()
}
