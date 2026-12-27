#!/usr/bin/env python3
"""Finds the keys in which the eight bells can play a tune.

    fit_key.py "E5 D#5 E5 D#5 E5 B4 D5 C5 A4"

Give the notes as printed on the sheet, each with its octave (middle C is C4). For every shift that is among the best,
this prints the bells to play, with ? where the bells lack the note.
"""
import re
import sys

STEPS = {"C": 0, "D": 2, "E": 4, "F": 5, "G": 7, "A": 9, "B": 11}
BELLS = {60: "C", 62: "D", 64: "E", 65: "F", 67: "G", 69: "A", 71: "B", 72: "c"}


def pitch(token):
    match = re.fullmatch(r"([A-G])([#b]?)(\d)", token)
    if not match:
        sys.exit(f'"{token}" is not a note with an octave, such as F#4')
    step, accidental, octave = match.groups()
    return 12 * (int(octave) + 1) + STEPS[step] + {"#": 1, "b": -1, "": 0}[accidental]


if len(sys.argv) != 2 or not sys.argv[1].split():
    sys.exit(__doc__)
pitches = [pitch(token) for token in sys.argv[1].split()]
shifts = range(60 - max(pitches), 72 - min(pitches) + 1)
missing = {shift: sum(p + shift not in BELLS for p in pitches) for shift in shifts}
best = sorted(shifts, key=lambda shift: (missing[shift], abs(shift)))[:4]
for shift in best:
    bells = " ".join(BELLS.get(p + shift, "?") for p in pitches)
    print(f"{shift:+d} semitones, {missing[shift]} of {len(pitches)} notes missing: {bells}")
