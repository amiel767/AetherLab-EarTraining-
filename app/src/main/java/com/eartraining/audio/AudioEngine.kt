package com.eartraining.audio

import com.eartraining.domain.IntervalExercise
import com.eartraining.domain.Timbre

interface AudioEngine {
    fun play(exercise: IntervalExercise, onComplete: () -> Unit = {}): Playback
    fun playNote(midi: Int, timbre: Timbre = Timbre.Warm): Playback = Playback {}
    fun stop()

    fun interface Playback {
        fun stop()
    }
}

interface AudioPlayer {
    fun play(samples: ShortArray, sampleRate: Int)
    fun stop()
}
