#!/usr/bin/env python3
"""Independent pitch/level audit of the interval WAVs rendered by ToneSynthTest."""
import argparse
import math
import struct
import sys
import wave
from pathlib import Path

INTERVAL_SEMITONES = {
    "MajorThird": 4,
    "MinorThird": 3,
    "PerfectFifth": 7,
    "Octave": 12,
}
ROOT_MIDI = 60
EXPECTED_FILES = 24


def midi_to_frequency(midi: int) -> float:
    return 440.0 * (2.0 ** ((midi - 69) / 12.0))


def cents(from_hz: float, to_hz: float) -> float:
    return 1200.0 * math.log(to_hz / from_hz, 2.0)


def read_wav(path: Path) -> tuple[int, list[float]]:
    with wave.open(str(path), "rb") as source:
        if source.getnchannels() != 1 or source.getsampwidth() != 2:
            raise ValueError(f"{path.name}: expected mono 16-bit PCM")
        rate = source.getframerate()
        frames = source.getnframes()
        raw = source.readframes(frames)
        values = struct.unpack(f"<{frames}h", raw)
        return rate, [value / 32768.0 for value in values]


def goertzel(samples: list[float], rate: int, frequency: float, start: int, end: int) -> float:
    length = end - start
    if length < 2:
        return 0.0
    coefficient = 2.0 * math.cos(2.0 * math.pi * frequency / rate)
    s0 = s1 = s2 = 0.0
    for index in range(length):
        window = 0.5 - 0.5 * math.cos(2.0 * math.pi * index / (length - 1))
        s0 = samples[start + index] * window + coefficient * s1 - s2
        s2, s1 = s1, s0
    return math.sqrt(max(0.0, s1 * s1 + s2 * s2 - coefficient * s1 * s2))


def measure_near(samples: list[float], rate: int, expected: float, start_s: float, end_s: float) -> float:
    start = max(0, min(len(samples) - 2, int(start_s * rate)))
    end = max(start + 2, min(len(samples), int(end_s * rate)))
    best_frequency = expected
    best_magnitude = -1.0
    frequency = expected - 8.0
    while frequency <= expected + 8.0:
        magnitude = goertzel(samples, rate, frequency, start, end)
        if magnitude > best_magnitude:
            best_magnitude = magnitude
            best_frequency = frequency
        frequency += 0.5
    return best_frequency


def windows_for(direction: str, root: float, high: float):
    if direction == "Ascending":
        return ((root, 0.05, 0.55), (high, 0.78, 1.30))
    if direction == "Descending":
        return ((high, 0.05, 0.55), (root, 0.78, 1.30))
    return ((root, 0.10, 0.80), (high, 0.10, 0.80))


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--dir", default="app/build/test-audio")
    args = parser.parse_args()
    directory = Path(args.dir)
    files = sorted(directory.glob("*.wav"))
    errors: list[str] = []
    rows: list[tuple[str, float, float, float]] = []

    if len(files) != EXPECTED_FILES:
        errors.append(f"expected {EXPECTED_FILES} WAV files, found {len(files)}")

    for path in files:
        parts = path.stem.split("_")
        if len(parts) != 3:
            errors.append(f"{path.name}: unexpected filename")
            continue
        interval_name, direction, timbre = parts
        if interval_name not in INTERVAL_SEMITONES:
            errors.append(f"{path.name}: unknown interval")
            continue
        if direction not in ("Ascending", "Descending", "Harmonic"):
            errors.append(f"{path.name}: unknown direction")
            continue
        if timbre not in ("Pure", "Warm"):
            errors.append(f"{path.name}: unknown timbre")
            continue

        rate, samples = read_wav(path)
        if not samples:
            errors.append(f"{path.name}: empty audio")
            continue
        peak = max(abs(value) for value in samples)
        duration = len(samples) / rate
        if peak > 0.95:
            errors.append(f"{path.name}: clipping peak={peak:.3f}")
        if peak < 0.05:
            errors.append(f"{path.name}: near-silent peak={peak:.3f}")
        if duration < 0.80:
            errors.append(f"{path.name}: short duration={duration:.3f}s")

        root = midi_to_frequency(ROOT_MIDI)
        high = midi_to_frequency(ROOT_MIDI + INTERVAL_SEMITONES[interval_name])
        for expected, start_s, end_s in windows_for(direction, root, high):
            measured = measure_near(samples, rate, expected, start_s, end_s)
            error = abs(cents(expected, measured))
            rows.append((path.name, expected, measured, error))
            if error > 15.0:
                errors.append(f"{path.name}: {expected:.1f} Hz -> {measured:.1f} Hz ({error:.1f} cents)")

    print(f"{'file':42} {'expected':>10} {'measured':>10} {'cents':>8}")
    for name, expected, measured, error in rows:
        print(f"{name:42} {expected:10.3f} {measured:10.3f} {error:8.3f}")

    max_error = max((row[3] for row in rows), default=float("inf"))
    print(f"\n{len(rows)} pitch measurements; max error {max_error:.3f} cents")
    if errors:
        print("\nFAIL")
        for error in errors:
            print(f"  - {error}")
        return 1
    print("PASS: every interval, direction and timbre is in tune and non-silent.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
