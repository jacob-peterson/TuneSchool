#!/usr/bin/env python3
"""Cuts a recording, moves it to the bells' key and saves it as a quiet, small M4A.

    prepare_recording.py song.mp3 out.m4a --start 38.2 --length 36.8 --semitones -5

Needs macOS, ffmpeg, and a Python environment with: numpy<2 librosa soundfile pedalboard
"""
import argparse
import subprocess
import tempfile
from pathlib import Path

import librosa
import numpy as np
import pedalboard
import soundfile

RATE = 44100
MARGIN = 2
LOUDNESS = -14.0
HOP = 32
FRAMES = RATE / 2 / HOP


def attacks(audio):
    mono = librosa.resample(audio.mean(0), orig_sr=RATE, target_sr=RATE // 2)
    return librosa.onset.onset_strength(y=mono, sr=RATE // 2, hop_length=HOP, n_fft=1024)


def lags(original, moved, length):
    """How many seconds later each six-second stretch of the moved audio is than the original."""
    reach = 55
    found = []
    for start in np.arange(1, length - 4, 6):
        first, last = int(start * FRAMES) + reach, int(min(start + 6, length - 1) * FRAMES) - reach
        part = original[first:last]
        scores = [np.corrcoef(part, moved[first + k : last + k])[0, 1] for k in range(-reach, reach + 1)]
        found.append((int(np.argmax(scores)) - reach) / FRAMES)
    return np.array(found)


def shifted(audio, semitones, length):
    """Moves the pitch, choosing the stretch that drifts least and taking out the delay it adds."""
    head = MARGIN * RATE
    size = round(length * RATE)
    original = attacks(audio[:, head : head + size])
    best = None
    for stretch in (1.0, 0.9995, 1.0005, 0.999, 1.001):
        moved = pedalboard.time_stretch(audio, RATE, stretch, semitones, high_quality=True)
        late = lags(original, attacks(moved[:, head : head + size]), length)
        if best is None or np.ptp(late) < best[0]:
            best = (np.ptp(late), moved, float(np.median(late)))
    _, moved, delay = best
    begin = head + round(delay * RATE)
    result = moved[:, begin : begin + size]
    left = lags(original, attacks(result), length) * 1000
    print(f"Timing against the original: {left.min():+.0f} to {left.max():+.0f} ms (want within 15)")
    return result


def loudness_of(path):
    report = subprocess.run(
        ["ffmpeg", "-hide_banner", "-i", str(path), "-af", "ebur128", "-f", "null", "-"],
        capture_output=True, text=True, check=True,
    ).stderr
    return float(report.split("I:")[-1].split("LUFS")[0])


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("source", type=Path)
    parser.add_argument("output", type=Path)
    parser.add_argument("--start", type=float, default=0.0, help="seconds into the source")
    parser.add_argument("--length", type=float, required=True, help="seconds to keep")
    parser.add_argument("--semitones", type=float, default=0.0)
    parser.add_argument("--fade", type=float, default=0.4, help="seconds of fade at the end")
    parser.add_argument("--loudness", type=float, default=LOUDNESS, help="in LUFS")
    args = parser.parse_args()

    with tempfile.TemporaryDirectory() as folder:
        wav = Path(folder) / "song.wav"
        subprocess.run(["ffmpeg", "-v", "error", "-y", "-i", args.source, "-ar", str(RATE), "-ac", "2", wav], check=True)
        audio = soundfile.read(wav, dtype="float32")[0].T
        if args.start + args.length > audio.shape[1] / RATE:
            parser.error(f"the source is only {audio.shape[1] / RATE:.1f} seconds long")
        audio = np.pad(audio, ((0, 0), (MARGIN * RATE, MARGIN * RATE)))
        begin = round(args.start * RATE)
        size = round(args.length * RATE)
        audio = audio[:, begin : begin + size + 2 * MARGIN * RATE]
        if args.semitones:
            audio = shifted(audio, args.semitones, args.length)
        else:
            audio = audio[:, MARGIN * RATE : MARGIN * RATE + size]

        audio = pedalboard.Pedalboard([pedalboard.Limiter(threshold_db=-8, release_ms=120)])(audio, RATE)
        fade = round(args.fade * RATE)
        if fade:
            audio[:, -fade:] *= np.cos(np.linspace(0, np.pi / 2, fade))
        rise = round(0.015 * RATE)
        audio[:, :rise] *= np.linspace(0, 1, rise)

        soundfile.write(wav, audio.T, RATE, subtype="FLOAT")
        audio *= 10 ** ((args.loudness - loudness_of(wav)) / 20)
        soundfile.write(wav, audio.T, RATE, subtype="PCM_16")
        subprocess.run(["afconvert", "-f", "m4af", "-d", "aac", "-b", "128000", "-q", "127", wav, args.output], check=True)

    print(f"{args.output}: {args.length} s, {loudness_of(args.output)} LUFS, {args.output.stat().st_size // 1000} kB")


main()
