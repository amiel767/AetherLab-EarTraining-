package com.eartraining.domain

import kotlin.math.pow

enum class Interval(
    val semitones: Int,
    val displayName: String,
    val shortName: String,
) {
    MajorThird(4, "Major 3rd", "M3"),
    MinorThird(3, "Minor 3rd", "m3"),
    PerfectFifth(7, "Perfect 5th", "P5"),
    Octave(12, "Octave", "P8"),
}

enum class IntervalDirection(val label: String) {
    Ascending("Ascending"),
    Descending("Descending"),
    Harmonic("Harmonic"),
}

object Pitch {
    private val sharpNames = arrayOf(
        "C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B",
    )

    fun midiToFrequency(midi: Int): Double = 440.0 * 2.0.pow((midi - 69) / 12.0)

    fun pitchClass(midi: Int): Int = ((midi % 12) + 12) % 12

    fun name(midi: Int): String = "${sharpNames[pitchClass(midi)]}${midi / 12 - 1}"
}
