---
name: add-song
description: Adds a song to TuneSchool, from picking the key for the eight bells to checking it in the app. Use when asked to add, transcribe or import a song, tune or classical piece, to add a song from sheet music, MIDI or an MP3, or to fix a song's notes, timing, length or recording.
---

# Add a song

A song is a list of bell strikes with something playing behind it. First decide which kind it is.

| | Bundled song | Private song |
|---|---|---|
| Use for | Tunes in the public domain | Anything under copyright, including the recording |
| Behind the bells | Backing generated from chords | The real recording |
| Lives in | `model/.../model/Songs.kt` or `model/.../model/songs/` | `shared/src/commonMain/composeResources/files/private/` |
| In git | Yes | **Never** |

The repository is public. A private song's title, notes and audio must not appear in a commit, commit message, test,
README or this skill. If you are unsure whether a tune is in the public domain, treat it as private. A public domain
tune can still have a copyrighted arrangement or recording.

## 1. Get the notes

Work from a score, not from memory or audio. Notes detected from a recording come out with gaps, doubles and harmony
notes in them.

- **Public domain:** find a score online and read the melody line. If part of a tune has to come from memory, say
  which part when you report back.
- **Private:** ask for a simple piano arrangement as a picture or MIDI file, and for the recording. Do not download
  copyrighted audio.

Copy repeated notes exactly as the sheet has them. They matter to how the tune feels.

## 2. Fit it to the bells

The bells are C D E F G A B c: one octave from middle C, with no sharps or flats.

```bash
python3 .claude/skills/add-song/scripts/fit_key.py "E5 D#5 E5 D#5 E5 B4 D5 C5 A4"
```

This lists the shifts that lose the fewest notes. For the notes that are still missing:

- Use a nearby note from the chord being played.
- Do not move a single note up or down an octave if that makes a leap the tune does not have. It sounds wrong at once.
- Leave out accompaniment that falls outside the bells and hold the melody note instead.

If a child already knows the tune on certain bells, use those bells, whatever this script suggests.

Aim for 30 to 45 seconds that end on a finished phrase. Slow down quick tunes: the players are small children striking
one bell at a time.

## 3a. Write a bundled song

Add a `parseSong` call to the file for its collection, such as `songs/ClassicalPieces.kt` for classical music
or `songs/Hymns.kt` for hymns. Songs in those lists go into their own sections by themselves. Other songs belong in the `favorites` list in
`Songs.kt`, or in a new list there if they share a source. Songs sort themselves by scale and difficulty.

```kotlin
parseSong(
    title = "Hot Cross Buns",
    beatsPerMinute = 90,
    melody =
        """
        E D C2 E D C2
        C0.5 C0.5 C0.5 C0.5 D0.5 D0.5 D0.5 D0.5
        E D C2
        """,
    meter = Meter.FourFour,
    chords = "C C C.G7 C",
)
```

- **Melody:** a bell letter and its length in beats, which is 1 when left out. `c` is high C and `-` is a rest. A beat
  is always a quarter note, also in `ThreeEight` and `SixEight`. Write one phrase on each line.
- **Chords:** one for each measure. `C.G7` splits a measure in half and `C7+0.5` holds it for extra beats. Only
  major, minor (`Am`) and seventh (`G7`) chords exist, and flats (`Bb`) but no sharps. Move the chords by the same
  number of semitones as the melody.
- **Pickup:** the beats before the first full measure, as in `pickup = 1.0`.

Check that the beats in the melody equal the pickup plus the measures of the chords. A tune that starts with a pickup
usually has a shorter last measure. The tests catch a backing track that stops early, but not one that is out of step.

Update the song counts in `README.md`, credit a new source there, and update the number of classical pieces or
hymns in `SongsTest.kt` if it changed.

## 3b. Write a private song

Keep the original recording in the git-ignored `private/` folder at the root of the repository.

1. **Choose the cut.** Leave about 3 seconds of music before the first bell and end on a finished phrase.
2. **Make the recording.** Shift it by the same number of semitones as the notes, plus or minus 12 if that is closer
   to the original. The script takes out the delay that shifting adds and matches the loudness of the other songs.

   ```bash
   python3 -m venv build/song-tools
   ```

   ```bash
   build/song-tools/bin/pip install "numpy<2" librosa soundfile pedalboard
   ```

   ```bash
   build/song-tools/bin/python .claude/skills/add-song/scripts/prepare_recording.py private/my-song.mp3 shared/src/commonMain/composeResources/files/private/my-song.m4a --start 38.2 --length 36.8 --semitones -5
   ```

3. **Time the notes.** Find the tempo and the first downbeat of the cut from its attacks, for example with librosa's
   `onset_detect`. Then place each note of the sheet on that grid: `downbeat + beats * 60 / tempo`. Do not snap notes
   to detected attacks one by one. If the recording has no steady tempo, fit the grid one phrase at a time.
4. **Write `my-song.song`** next to the recording. Each note is its time in seconds into the cut, then its bell:

   ```
   title: My Song
   recording: my-song.m4a
   length: 36.8
   3.021 E  3.255 E  3.490 G
   ```

5. **List it.** Add `my-song.song` to `songs.txt` and its exact title to `popular.txt`. Every private song goes in the
   Popular row.

## 4. Check it

Run the project's checks:

```bash
./gradlew spotlessApply spotlessCheck detekt jvmTest
```

Then build the app, play the song from start to finish in the iOS Simulator, and compare the bells with the notes. Set
Speed and Bell volume to 100% and Backing volume to 50% first, and run this just after the song ends:

```bash
python3 .claude/skills/add-song/scripts/check_timing.py booted path/to/ClassicalPieces.kt "Für Elise"
```

For a private song, give the path of its `.song` file and no title. Timing is all this proves. You cannot hear the
song, so say so, and ask the person to listen for wrong notes, a backing track that is too loud, and awkward pauses.

## 5. Commit

- **Bundled:** commit and push it. Leave out `iosApp/Configuration/Config.xcconfig`, which holds a local signing team.
- **Private:** there is nothing to commit. Run `git status` and make sure that none of it shows up.

Before any commit, check that no staged file is audio, is a `.song` file or is in a `private` folder, and that no
private title is in the diff.

When you report back, name every note you changed to fit the bells and every part that was not checked against a score.
