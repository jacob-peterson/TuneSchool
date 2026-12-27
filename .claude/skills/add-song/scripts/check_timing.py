#!/usr/bin/env python3
"""Compares when the bells rang in the iOS Simulator with when the song says they should.

    check_timing.py DEVICE path/to/file.song
    check_timing.py DEVICE path/to/Songs.kt "Song Title"

Run it soon after the song has played once from the start at 100% speed, with Bell volume at 100% and Backing volume
below 100%, which is how the log tells bells from backing.
"""
import re
import subprocess
import sys
from datetime import datetime, timedelta


def bundled(source, title):
    entry = source[source.index(f'"{title}"') :]
    tempo = int(re.search(r"beatsPerMinute = (\d+)", entry).group(1))
    melody = re.search(r'melody =\s*("""|")(.*?)\1', entry, re.DOTALL).group(2)
    starts, beats = [], 0.0
    for token in melody.split():
        if token[0] != "-":
            starts.append(beats * 60 / tempo)
        beats += float(token[1:] or 1)
    return starts, beats * 60 / tempo


def recorded(source):
    starts = [float(at) for at, _ in re.findall(r"(\d+(?:\.\d+)?) ([A-Gc])\b", source)]
    return starts, float(re.search(r"length:\s*(\S+)", source).group(1))


def volume_changes(device, seconds):
    log = subprocess.run(
        ["xcrun", "simctl", "spawn", device, "log", "show", "--last", f"{seconds}s", "--style", "compact",
         "--predicate", 'process == "TuneSchool"'],
        capture_output=True, text=True, check=True,
    ).stdout
    for line in log.splitlines():
        volume = re.search(r"ApplyParam.*volume (\d\.\d+)", line)
        if volume:
            yield datetime.strptime(line[:23], "%Y-%m-%d %H:%M:%S.%f"), float(volume.group(1))


if len(sys.argv) not in (3, 4):
    sys.exit(__doc__)
device, path = sys.argv[1:3]
text = open(path, encoding="utf-8").read()
is_recorded = path.endswith(".song")
wanted, length = recorded(text) if is_recorded else bundled(text, sys.argv[3])

changes = list(volume_changes(device, round(length) + 60))
bells = [at for at, volume in changes if volume == 1.0]
if len(bells) < len(wanted):
    sys.exit(f"Only {len(bells)} of {len(wanted)} bells rang. Was the song played to the end, with Bell volume at 100%?")
bells = bells[-len(wanted) :]
begin = bells[0] - timedelta(seconds=wanted[0])
if is_recorded:
    begin = max((at for at, volume in changes if volume != 1.0 and at < bells[0]), default=begin)
offsets = [((at - begin).total_seconds() - due) * 1000 for at, due in zip(bells, wanted)]
print(f"{len(wanted)} bells rang {min(offsets):+.0f} to {max(offsets):+.0f} ms from when they were due (want within 20)")
