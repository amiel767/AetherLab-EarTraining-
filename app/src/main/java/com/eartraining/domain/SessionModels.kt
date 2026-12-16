package com.eartraining.domain

enum class SessionMode(val label: String) {
    Lesson("Lesson"),
    Practice("Practice"),
    Assessment("Checkpoint"),
}

data class PracticeConfig(
    val title: String = "Interval distance",
    val questionCount: Int = 5,
    val direction: IntervalDirection? = null,
    val timbre: Timbre? = null,
) {
    val subtitle: String
        get() = buildList {
            add("$questionCount questions")
            add(direction?.label ?: "Mixed")
            add(timbre?.label ?: "Any timbre")
        }.joinToString(" · ")
}

data class SessionRecord(
    val mode: SessionMode,
    val title: String,
    val correct: Int,
    val total: Int,
    val answers: List<TrainingAnswer>,
    val atMillis: Long = System.currentTimeMillis(),
) {
    val percent: Int get() = if (total == 0) 0 else (correct * 100) / total
}
