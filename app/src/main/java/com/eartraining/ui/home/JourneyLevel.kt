package com.eartraining.ui.home

enum class JourneyLevelKind { Lesson, Checkpoint, Boss }

data class JourneyLevel(
    val index: Int,
    val title: String,
    val skill: String,
    val detail: String,
    val kind: JourneyLevelKind = JourneyLevelKind.Lesson,
    val exerciseCount: Int = 5,
)

data class JourneyChapter(
    val index: Int,
    val section: String,
    val title: String,
    val levels: List<JourneyLevel>,
)

private val intervalWorld = listOf(
    JourneyLevel(0, "Listen", "Hear the shape", "Ascending, descending or harmonic", exerciseCount = 5),
    JourneyLevel(1, "Name", "Name the interval", "Major 3rd · Minor 3rd · Perfect 5th · Octave", exerciseCount = 4),
    JourneyLevel(2, "Distance", "Feel the distance", "Same interval, new roots", exerciseCount = 5),
    JourneyLevel(3, "Timbre", "Same distance, new colour", "Pure and warm tones", exerciseCount = 3),
    JourneyLevel(4, "Boss", "Interval checkpoint", "Five questions, no hints", JourneyLevelKind.Boss, exerciseCount = 5),
)

private val chordGarden = listOf(
    JourneyLevel(5, "Major", "Major colours", "Root · third · fifth", exerciseCount = 5),
    JourneyLevel(6, "Minor", "Minor colours", "Root · flat third · fifth", exerciseCount = 4),
    JourneyLevel(7, "Suspend", "Suspended", "Second or fourth instead of third", exerciseCount = 3),
    JourneyLevel(8, "Invert", "Turn it over", "Same notes, new bass", exerciseCount = 4),
    JourneyLevel(9, "Boss", "Chord checkpoint", "Five chords, no hints", JourneyLevelKind.Boss, exerciseCount = 5),
)

private val scaleForest = listOf(
    JourneyLevel(10, "Major scale", "Seven steps", "Whole · whole · half · whole · whole · whole", exerciseCount = 4),
    JourneyLevel(11, "Minor scale", "A darker colour", "Natural minor, then harmonic", exerciseCount = 4),
    JourneyLevel(12, "Modes", "Same notes, new home", "Dorian · Phrygian · Lydian", exerciseCount = 3),
    JourneyLevel(13, "Cadence", "Hear the ending", "Authentic · plagal · deceptive", exerciseCount = 4),
    JourneyLevel(14, "Boss", "Scale checkpoint", "Five scales, no hints", JourneyLevelKind.Boss, exerciseCount = 5),
)

val journeyChapters = listOf(
    JourneyChapter(0, "SECTION 1 · UNIT 1", "Interval World", intervalWorld),
    JourneyChapter(1, "SECTION 2 · UNIT 2", "Chord Garden", chordGarden),
    JourneyChapter(2, "SECTION 3 · UNIT 3", "Scale Forest", scaleForest),
)

val journeyLevels = journeyChapters.flatMap { it.levels }
