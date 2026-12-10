package com.eartraining.audio

import com.eartraining.domain.IntervalDirection
import com.eartraining.domain.IntervalExercise
import com.eartraining.domain.Pitch
import com.eartraining.domain.Timbre
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.sin

data class Tone(
    val midi: Int,
    val startMs: Int,
    val durationMs: Int,
    val timbre: Timbre = Timbre.Warm,
    val amplitude: Float = 0.55f,
)

data class ToneSequence(val tones: List<Tone>) {
    val durationMs: Int get() = (tones.maxOfOrNull { it.startMs + it.durationMs } ?: 0) + 40

    companion object {
        private const val NOTE_MS = 620
        private const val GAP_MS = 140
        private const val HARMONIC_MS = 900

        fun single(midi: Int, timbre: Timbre = Timbre.Warm, durationMs: Int = 420): ToneSequence =
            ToneSequence(listOf(Tone(midi, 0, durationMs, timbre)))

        fun forExercise(exercise: IntervalExercise): ToneSequence {
            val root = exercise.rootMidi
            val high = exercise.rootMidi + exercise.interval.semitones
            return when (exercise.direction) {
                IntervalDirection.Ascending -> ToneSequence(
                    listOf(
                        Tone(root, 0, NOTE_MS, exercise.timbre),
                        Tone(high, NOTE_MS + GAP_MS, NOTE_MS, exercise.timbre),
                    )
                )
                IntervalDirection.Descending -> ToneSequence(
                    listOf(
                        Tone(high, 0, NOTE_MS, exercise.timbre),
                        Tone(root, NOTE_MS + GAP_MS, NOTE_MS, exercise.timbre),
                    )
                )
                IntervalDirection.Harmonic -> ToneSequence(
                    listOf(
                        Tone(root, 0, HARMONIC_MS, exercise.timbre),
                        Tone(high, 0, HARMONIC_MS, exercise.timbre),
                    )
                )
            }
        }
    }
}

object ToneSynth {
    const val SAMPLE_RATE = 44_100
    private const val ATTACK_MS = 12.0
    private const val RELEASE_MS = 90.0

    fun midiToFrequency(midi: Int): Double = Pitch.midiToFrequency(midi)

    fun render(sequence: ToneSequence): ShortArray {
        val floats = renderFloat(sequence)
        return ShortArray(floats.size) { index ->
            (floats[index].coerceIn(-1f, 1f) * Short.MAX_VALUE).toInt().toShort()
        }
    }

    fun renderFloat(sequence: ToneSequence): FloatArray {
        val totalSamples = max(1, sequence.durationMs * SAMPLE_RATE / 1000)
        val buffer = FloatArray(totalSamples)
        sequence.tones.forEach { tone ->
            val start = tone.startMs * SAMPLE_RATE / 1000
            val length = tone.durationMs * SAMPLE_RATE / 1000
            val frequency = midiToFrequency(tone.midi)
            val attack = (ATTACK_MS * SAMPLE_RATE / 1000).toInt().coerceAtLeast(1)
            val release = (RELEASE_MS * SAMPLE_RATE / 1000).toInt().coerceAtLeast(1)
            for (i in 0 until length) {
                val index = start + i
                if (index >= buffer.size) break
                val phase = 2.0 * PI * frequency * i / SAMPLE_RATE
                val envelope = envelope(i, length, attack, release)
                val wave = when (tone.timbre) {
                    Timbre.Pure -> sin(phase)
                    Timbre.Warm -> 0.74 * sin(phase) + 0.20 * sin(2 * phase) + 0.06 * sin(3 * phase)
                }
                buffer[index] += (tone.amplitude * envelope * wave).toFloat()
            }
        }
        val peak = buffer.maxOfOrNull { abs(it) } ?: 0f
        if (peak > 0.92f) {
            val gain = 0.92f / peak
            for (i in buffer.indices) buffer[i] *= gain
        }
        applyEdgeFade(buffer, 6)
        return buffer
    }

    fun waveform(exercise: IntervalExercise, bars: Int = 56): FloatArray =
        downsamplePeaks(renderFloat(ToneSequence.forExercise(exercise)), bars)

    fun waveformPreview(exercise: IntervalExercise, bars: Int = 56): FloatArray = waveform(exercise, bars)

    fun wavBytes(sequence: ToneSequence): ByteArray = WavWriter.encode(render(sequence), SAMPLE_RATE)

    private fun envelope(i: Int, length: Int, attack: Int, release: Int): Double {
        val attackEnvelope = (i.toDouble() / attack).coerceIn(0.0, 1.0)
        val releaseStart = length - release
        val releaseEnvelope = if (i >= releaseStart) {
            ((length - i).toDouble() / release).coerceIn(0.0, 1.0)
        } else {
            1.0
        }
        return minOf(attackEnvelope, releaseEnvelope)
    }

    private fun applyEdgeFade(buffer: FloatArray, ms: Int) {
        val count = (ms * SAMPLE_RATE / 1000).coerceAtMost(buffer.size / 2)
        if (count <= 1) return
        for (i in 0 until count) {
            val gain = i.toFloat() / (count - 1)
            buffer[i] *= gain
            buffer[buffer.size - 1 - i] *= gain
        }
    }

    private fun downsamplePeaks(samples: FloatArray, bars: Int): FloatArray {
        val count = bars.coerceAtLeast(1)
        val result = FloatArray(count)
        val step = max(1, samples.size / count)
        for (i in 0 until count) {
            val start = i * step
            val end = minOf(samples.size, start + step)
            var peak = 0f
            for (j in start until end) peak = max(peak, abs(samples[j]))
            result[i] = peak
        }
        return result
    }
}
