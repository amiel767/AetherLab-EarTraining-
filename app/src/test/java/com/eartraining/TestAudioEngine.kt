package com.eartraining

import com.eartraining.audio.AudioEngine
import com.eartraining.domain.IntervalExercise

class TestAudioEngine : AudioEngine {
    val played = mutableListOf<IntervalExercise>()
    var stops = 0

    override fun play(exercise: IntervalExercise, onComplete: () -> Unit): AudioEngine.Playback {
        played += exercise
        onComplete()
        return AudioEngine.Playback { stops++ }
    }

    override fun stop() {
        stops++
    }
}
