package com.eartraining.domain

data class TrainingQuestion(
    val exercise: IntervalExercise,
    val options: List<Interval> = Interval.entries,
)

data class TrainingAnswer(
    val selected: Interval,
    val correctInterval: Interval,
    val isCorrect: Boolean,
    val latencyMs: Long = 0,
)

data class TrainingState(
    val questions: List<TrainingQuestion>,
    val index: Int = 0,
    val correct: Int = 0,
    val answer: TrainingAnswer? = null,
    val answers: List<TrainingAnswer> = emptyList(),
) {
    val current: TrainingQuestion? get() = questions.getOrNull(index)
    val total: Int get() = questions.size
    val isFinished: Boolean get() = index >= questions.size
    val isLastQuestion: Boolean get() = index == questions.lastIndex

    fun select(interval: Interval, latencyMs: Long = 0): TrainingState {
        val question = current ?: return this
        if (answer != null) return this
        val isCorrect = interval == question.exercise.interval
        val nextAnswer = TrainingAnswer(interval, question.exercise.interval, isCorrect, latencyMs)
        return copy(
            answer = nextAnswer,
            correct = correct + if (isCorrect) 1 else 0,
            answers = answers + nextAnswer,
        )
    }

    fun next(): TrainingState {
        if (answer == null || isFinished) return this
        return copy(index = index + 1, answer = null)
    }

    companion object {
        fun new(
            seed: Long,
            count: Int = 5,
            direction: IntervalDirection? = null,
            timbre: Timbre? = null,
        ): TrainingState = TrainingState(
            IntervalExerciseFactory.session(seed, count, direction, timbre).map(::TrainingQuestion)
        )
    }
}

data class SessionSummary(val correct: Int, val total: Int) {
    val percent: Int get() = if (total == 0) 0 else (correct * 100) / total
}
