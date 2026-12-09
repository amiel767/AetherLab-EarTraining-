package com.eartraining.audio

import com.eartraining.domain.Interval
import com.eartraining.domain.IntervalDirection
import com.eartraining.domain.IntervalExercise
import com.eartraining.domain.Pitch
import com.eartraining.domain.Timbre
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.sqrt

class ToneSynthTest {

    @Test
    fun midiToFrequencyMatchesConcertPitch() {
        assertEquals(440.0, ToneSynth.midiToFrequency(69), 0.001)
        assertEquals(220.0, ToneSynth.midiToFrequency(57), 0.001)
        assertEquals(261.6256, ToneSynth.midiToFrequency(60), 0.01)
    }

    @Test
    fun pureToneHasExpectedPitch() {
        val samples = ToneSynth.renderFloat(
            ToneSequence(listOf(Tone(69, startMs = 0, durationMs = 1_000, timbre = Timbre.Pure)))
        )
        val measured = measureNear(samples, 440.0, 0.10, 0.80)
        assertEquals(440.0, measured, 1.0)
    }

    @Test
    fun majorThirdIsFourSemitones() {
        val exercise = IntervalExercise(
            rootMidi = 60,
            interval = Interval.MajorThird,
            direction = IntervalDirection.Ascending,
            timbre = Timbre.Pure,
        )
        val samples = ToneSynth.renderFloat(ToneSequence.forExercise(exercise))
        val root = measureNear(samples, Pitch.midiToFrequency(60), 0.05, 0.55)
        val third = measureNear(samples, Pitch.midiToFrequency(64), 0.78, 1.30)
        assertEquals(400.0, cents(root, third), 12.0)
    }

    @Test
    fun harmonicFifthContainsBothFundamentals() {
        val exercise = IntervalExercise(
            rootMidi = 60,
            interval = Interval.PerfectFifth,
            direction = IntervalDirection.Harmonic,
            timbre = Timbre.Warm,
        )
        val samples = ToneSynth.renderFloat(ToneSequence.forExercise(exercise))
        val root = goertzel(samples, Pitch.midiToFrequency(60), 0.10, 0.80)
        val fifth = goertzel(samples, Pitch.midiToFrequency(67), 0.10, 0.80)
        val unrelatedThird = goertzel(samples, Pitch.midiToFrequency(64), 0.10, 0.80)
        assertTrue("root=$root fifth=$fifth third=$unrelatedThird", root > unrelatedThird * 2)
        assertTrue("root=$root fifth=$fifth third=$unrelatedThird", fifth > unrelatedThird * 2)
    }

    @Test
    fun toneStartsAndEndsAtSilence() {
        val samples = ToneSynth.renderFloat(
            ToneSequence(listOf(Tone(60, 0, 800, Timbre.Warm)))
        )
        assertTrue(abs(samples.first()) < 1e-4f)
        assertTrue(abs(samples.last()) < 1e-4f)
        val peak = samples.maxOf { abs(it) }
        assertTrue("peak=$peak", peak in 0.10f..0.95f)
    }

    @Test
    fun noClicksAtToneBoundaries() {
        val exercise = IntervalExercise(60, Interval.Octave, IntervalDirection.Ascending, Timbre.Warm)
        val samples = ToneSynth.renderFloat(ToneSequence.forExercise(exercise))
        var maxDelta = 0f
        for (i in 1 until samples.size) {
            maxDelta = max(maxDelta, abs(samples[i] - samples[i - 1]))
        }
        assertTrue("max sample delta=$maxDelta", maxDelta < 0.35f)
    }

    @Test
    fun wavHeaderIsLittleEndianPcm16() {
        val wav = ToneSynth.wavBytes(
            ToneSequence(listOf(Tone(69, 0, 200, Timbre.Pure)))
        )
        assertEquals("RIFF", String(wav, 0, 4, Charsets.US_ASCII))
        assertEquals("WAVE", String(wav, 8, 4, Charsets.US_ASCII))
        val buffer = ByteBuffer.wrap(wav).order(ByteOrder.LITTLE_ENDIAN)
        assertEquals(1, buffer.getShort(20).toInt())
        assertEquals(1, buffer.getShort(22).toInt())
        assertEquals(ToneSynth.SAMPLE_RATE, buffer.getInt(24))
        assertEquals(16, buffer.getShort(34).toInt())
        assertEquals(wav.size - 44, buffer.getInt(40))
    }

    @Test
    fun rendersEveryIntervalDirectionAndTimbreToWav() {
        val directory = File("build/test-audio").apply { mkdirs() }
        directory.listFiles()?.filter { it.extension == "wav" }?.forEach { it.delete() }
        val report = StringBuilder("file,expectedHz,measuredHz,errorCents\n")
        var maxErrorCents = 0.0
        var files = 0

        Interval.entries.forEach { interval ->
            IntervalDirection.entries.forEach { direction ->
                Timbre.entries.forEach { timbre ->
                    val exercise = IntervalExercise(60, interval, direction, timbre)
                    val sequence = ToneSequence.forExercise(exercise)
                    val samples = ToneSynth.renderFloat(sequence)
                    val file = File(directory, "${interval.name}_${direction.name}_${timbre.name}.wav")
                    file.writeBytes(ToneSynth.wavBytes(sequence))
                    files++

                    val root = Pitch.midiToFrequency(60)
                    val high = Pitch.midiToFrequency(60 + interval.semitones)
                    val measurements = when (direction) {
                        IntervalDirection.Ascending -> listOf(
                            Triple(root, 0.05, 0.55),
                            Triple(high, 0.78, 1.30),
                        )
                        IntervalDirection.Descending -> listOf(
                            Triple(high, 0.05, 0.55),
                            Triple(root, 0.78, 1.30),
                        )
                        IntervalDirection.Harmonic -> listOf(
                            Triple(root, 0.10, 0.80),
                            Triple(high, 0.10, 0.80),
                        )
                    }
                    measurements.forEach { (expected, start, end) ->
                        val measured = measureNear(samples, expected, start, end)
                        val error = abs(cents(expected, measured))
                        maxErrorCents = max(maxErrorCents, error)
                        report.append(
                            "${file.name},${format(expected)},${format(measured)},${format(error)}\n"
                        )
                    }
                }
            }
        }

        File(directory, "report.csv").writeText(report.toString())
        assertEquals(24, files)
        assertTrue("max pitch error=$maxErrorCents cents", maxErrorCents < 15.0)
    }

    private fun measureNear(samples: FloatArray, expected: Double, startSeconds: Double, endSeconds: Double): Double {
        val start = (startSeconds * ToneSynth.SAMPLE_RATE).toInt().coerceIn(0, samples.size - 2)
        val end = (endSeconds * ToneSynth.SAMPLE_RATE).toInt().coerceIn(start + 2, samples.size)
        var bestFrequency = expected
        var bestMagnitude = -1.0
        var frequency = expected - 8.0
        while (frequency <= expected + 8.0) {
            val magnitude = goertzel(samples, frequency, start, end)
            if (magnitude > bestMagnitude) {
                bestMagnitude = magnitude
                bestFrequency = frequency
            }
            frequency += 0.5
        }
        return bestFrequency
    }

    private fun goertzel(
        samples: FloatArray,
        frequency: Double,
        startSeconds: Double,
        endSeconds: Double,
    ): Double {
        val start = (startSeconds * ToneSynth.SAMPLE_RATE).toInt().coerceIn(0, samples.size - 2)
        val end = (endSeconds * ToneSynth.SAMPLE_RATE).toInt().coerceIn(start + 2, samples.size)
        return goertzel(samples, frequency, start, end)
    }

    private fun goertzel(samples: FloatArray, frequency: Double, start: Int, end: Int): Double {
        val length = end - start
        if (length < 2) return 0.0
        val coefficient = 2.0 * cos(2.0 * PI * frequency / ToneSynth.SAMPLE_RATE)
        var s0 = 0.0
        var s1 = 0.0
        var s2 = 0.0
        for (i in 0 until length) {
            val window = 0.5 - 0.5 * cos(2.0 * PI * i / (length - 1))
            s0 = samples[start + i] * window + coefficient * s1 - s2
            s2 = s1
            s1 = s0
        }
        return sqrt(s1 * s1 + s2 * s2 - coefficient * s1 * s2)
    }

    private fun cents(from: Double, to: Double): Double = 1200.0 * ln(to / from) / ln(2.0)

    private fun format(value: Double): String = String.format(Locale.US, "%.3f", value)
}
