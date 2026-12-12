package com.eartraining.ui.home

enum class JourneyLevelKind { Lesson, Checkpoint, Boss }

data class JourneyLevel(
    val index: Int,
    val title: String,
    val skill: String,
    val detail: String,
    val kind: JourneyLevelKind = JourneyLevelKind.Lesson,
)

val journeyLevels = listOf(
    JourneyLevel(0, "Listen", "Hear the shape", "Ascending, descending or harmonic"),
    JourneyLevel(1, "Name", "Name the interval", "Major 3rd · Minor 3rd · Perfect 5th · Octave"),
    JourneyLevel(2, "Distance", "Feel the distance", "Same interval, new roots"),
    JourneyLevel(3, "Timbre", "Same distance, new colour", "Pure and warm tones"),
    JourneyLevel(4, "Boss", "Interval checkpoint", "Five questions, no hints", JourneyLevelKind.Boss),
)
