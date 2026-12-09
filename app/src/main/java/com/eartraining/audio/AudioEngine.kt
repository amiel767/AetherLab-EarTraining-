package com.eartraining.audio

import com.eartraining.domain.IntervalExercise

interface AudioEngine {
    fun play(exercise: IntervalExercise, onComplete: () -> Unit = {}): Playback
    fun stop()

    fun interface Playback {
        fun stop()
    }
}

interface AudioPlayer {
    fun play(samples: ShortArray, sampleRate: Int)
    fun stop()
}
