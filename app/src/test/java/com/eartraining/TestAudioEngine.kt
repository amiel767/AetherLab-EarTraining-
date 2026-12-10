package com.eartraining

import com.eartraining.audio.AudioEngine
import com.eartraining.domain.IntervalExercise
import com.eartraining.domain.Timbre

class TestAudioEngine : AudioEngine {
    val played = mutableListOf<IntervalExercise>()
    val notes = mutableListOf<Int>()
    var stops = 0

    override fun play(exercise: IntervalExercise, onComplete: () -> Unit): AudioEngine.Playback {
        played += exercise
        onComplete()
        return AudioEngine.Playback { stops++ }
    }

    override fun playNote(midi: Int, timbre: Timbre): AudioEngine.Playback {
        notes += midi
        return AudioEngine.Playback { stops++ }
    }

    override fun stop() {
        stops++
    }
}
