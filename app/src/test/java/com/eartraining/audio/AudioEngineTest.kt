package com.eartraining.audio

import com.eartraining.domain.Interval
import com.eartraining.domain.IntervalDirection
import com.eartraining.domain.IntervalExercise
import com.eartraining.domain.Timbre
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AudioEngineTest {

    @Test
    fun engineRendersRealSamplesAndCompletes() = runBlocking {
        val player = RecordingAudioPlayer()
        val engine = AndroidAudioEngine(player, this)
        val completed = CompletableDeferred<Unit>()
        val exercise = IntervalExercise(60, Interval.MajorThird, IntervalDirection.Ascending, Timbre.Warm)

        engine.play(exercise) { completed.complete(Unit) }
        withTimeout(5_000) { completed.await() }

        val samples = player.samples
        assertNotNull(samples)
        assertEquals(ToneSynth.SAMPLE_RATE, player.sampleRate)
        assertTrue("sample count=${samples!!.size}", samples.size > ToneSynth.SAMPLE_RATE)
        assertTrue("stop calls=${player.stops}", player.stops >= 1)
    }

    private class RecordingAudioPlayer : AudioPlayer {
        var samples: ShortArray? = null
        var sampleRate: Int = 0
        var stops: Int = 0

        override fun play(samples: ShortArray, sampleRate: Int) {
            this.samples = samples
            this.sampleRate = sampleRate
        }

        override fun stop() {
            stops++
        }
    }
}
