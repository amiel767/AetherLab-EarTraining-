package com.eartraining.domain

import kotlin.random.Random

data class IntervalExercise(
    val rootMidi: Int,
    val interval: Interval,
    val direction: IntervalDirection = IntervalDirection.Ascending,
    val timbre: Timbre = Timbre.Warm,
) {
    val rootFrequency: Double get() = Pitch.midiToFrequency(rootMidi)
    val intervalFrequency: Double get() = Pitch.midiToFrequency(rootMidi + interval.semitones)
}

object IntervalExerciseFactory {
    fun session(
        seed: Long,
        count: Int = 5,
        direction: IntervalDirection? = null,
        timbre: Timbre? = null,
    ): List<IntervalExercise> {
        val random = Random(seed)
        val intervalOrder = Interval.entries.shuffled(random)
        return List(count) { index ->
            IntervalExercise(
                rootMidi = 57 + random.nextInt(13),
                interval = intervalOrder[index % intervalOrder.size],
                direction = direction
                    ?: IntervalDirection.entries[random.nextInt(IntervalDirection.entries.size)],
                timbre = timbre ?: if (random.nextBoolean()) Timbre.Pure else Timbre.Warm,
            )
        }
    }
}
