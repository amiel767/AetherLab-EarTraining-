package com.eartraining.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.eartraining.domain.IntervalExercise
import com.eartraining.domain.Timbre
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class AndroidAudioEngine(
    private val player: AudioPlayer = AudioTrackPlayer(),
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate),
) : AudioEngine {
    private var job: Job? = null

    override fun play(exercise: IntervalExercise, onComplete: () -> Unit): AudioEngine.Playback =
        playSequence(ToneSequence.forExercise(exercise), onComplete)

    override fun playNote(midi: Int, timbre: Timbre): AudioEngine.Playback =
        playSequence(ToneSequence.single(midi, timbre))

    private fun playSequence(sequence: ToneSequence, onComplete: () -> Unit = {}): AudioEngine.Playback {
        stop()
        player.play(ToneSynth.render(sequence), ToneSynth.SAMPLE_RATE)
        job = scope.launch {
            delay(sequence.durationMs.toLong())
            player.stop()
            onComplete()
        }
        return AudioEngine.Playback { stop() }
    }

    override fun stop() {
        job?.cancel()
        job = null
        player.stop()
    }
}

class AudioTrackPlayer : AudioPlayer {
    private var track: AudioTrack? = null

    override fun play(samples: ShortArray, sampleRate: Int) {
        stop()
        val audioTrack = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(samples.size * 2)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        if (audioTrack.state != AudioTrack.STATE_INITIALIZED) {
            audioTrack.release()
            return
        }
        val written = audioTrack.write(samples, 0, samples.size)
        if (written <= 0) {
            audioTrack.release()
            return
        }
        audioTrack.play()
        track = audioTrack
    }

    override fun stop() {
        track?.let { audioTrack ->
            runCatching { audioTrack.pause() }
            runCatching { audioTrack.flush() }
            runCatching { audioTrack.release() }
        }
        track = null
    }
}
