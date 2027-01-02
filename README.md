# TuneSchool

A falling-bells tutorial for children with a set of eight colored desk bells.

Bells fall down the screen in the colors of the bells on the table. When one
lands on the bottom row, it is time to ring it. Put it on the TV with AirPlay
and the phone becomes the remote.

It is a Kotlin Multiplatform app with one Compose Multiplatform UI for Android
and iOS.

## Status

An early prototype. It has a home feed of 11 classical pieces,
16 hymns, 5 Christmas songs and 64 traditional songs grouped by scale, all searchable, and
plays each at half to full speed with a small band behind the bells. The notes
fall as bells or move along a staff, in the color and with the letter of their bell. The feed
starts with recent and favorite songs.
The Lessons tab has 200 lessons in three books, from a single bell up to all eight and then reading music. Each group of five teaches one idea
and ends with a song. Lessons are at full speed, and hitting 75% of the notes passes one and opens the next.
An animal on each card shows how hard the song is: frog, elephant, chick, fox or
dragon, from easiest to hardest.
A button beside the search sorts and filters the songs.
The plus button opens a screen to ring or tap the bells, record a tune and save it
under My Songs, with a backing made to fit. Beginners can start
with a quarter, half or three quarters of the notes.
Every song is bundled, so the app works offline.

Everyone who plays can have a profile with a name and an animal. Each keeps its own
stars, scores, favorites, recent songs and settings, all on the device. The songs under
My Songs and the sound of the bells are shared.

Picking a song outside the lessons asks how to play it. In Practice the app plays the bells, and
a slider and 5-second buttons go to any point in the song. In Perform the app's
bells are silent, and it listens to yours through the microphone. It learns the
sound of each bell the first time. Good timing and long streaks earn more points,
and so do harder songs. A performance is always the whole song,
without pausing. Easy plays at 60% speed, Medium at 80% and Hard at full speed.
Each earns up to three stars: green for Easy, yellow for Medium and red for Hard.
The card shows the most stars earned, from the hardest level that earned that many.
The best score at each level is kept on the device, and the sound never leaves it.
The settings have a test that shows each bell it hears, a color for each bell to match
any brand, and a switch that unlocks every lesson.

Planned next: more songs.

## Modules

| Module | What it holds |
| --- | --- |
| `model` | The bells, notes and songs, and the notation songs are written in. Pure Kotlin. |
| `player` | Playback: the song clock, when each bell is due, and where falling notes are. Pure Kotlin, no UI. |
| `audio` | Makes the bell, string and drum sounds and plays them on each platform. Hears real bells through the microphone. |
| `shared` | The Compose Multiplatform UI for phone and TV, and its ViewModel. |
| `androidApp`, `iosApp` | Thin platform shells that host the shared UI. |
| `build-logic` | The Gradle convention plugin every Kotlin Multiplatform module applies. |

`player` and `audio` know nothing about each other. `shared` connects them.

## Building

You need JDK 17 or newer.

Run every module's tests on the JVM:

```sh
./gradlew jvmTest
```

Open the UI in a desktop window:

```sh
./gradlew :shared:run
```

Install the Android app on a connected phone or emulator:

```sh
./gradlew :androidApp:installDebug
```

Build and run the iOS app on a Mac with Xcode. Open `iosApp/iosApp.xcodeproj`
and run the `iosApp` scheme. To run on an iPhone, put your team ID in
`iosApp/Configuration/Config.xcconfig`.

## Showing it on a TV

On an iPhone or iPad, open Control Center, tap Screen Mirroring and pick the TV.
The bells fill the TV and the controls stay on the phone.

To try it without a TV, choose I/O > External Displays in the iOS Simulator.

## Adding songs of your own

Songs you may use but not share go in `shared/src/commonMain/composeResources/files/private`,
which git ignores. List each song file on its own line in `songs.txt`, next to
its WAV or M4A recording. `RecordedSong.kt` describes the format. Song titles
listed in `popular.txt` get a Popular row near the top of the song list. All of
this appears only in apps you build yourself.

## Where the songs come from

Most lessons are short exercises written for this app, and the rest are songs from the
collections below. They bring in rhythms in roughly the order of the
[Kodály sequence](https://dynamicmusicroom.com/kodaly-sequence).

Many melodies come from song books that are in the public domain in the United
States, read from the MusicXML scores in their Project Gutenberg editions:

- [The Baby's Opera](https://www.gutenberg.org/ebooks/25418)
- [The Baby's Bouquet](https://www.gutenberg.org/ebooks/25432)
- [Our Old Nursery Rhymes](https://www.gutenberg.org/ebooks/61009)
- [Little Songs of Long Ago](https://www.gutenberg.org/ebooks/55107)
- [Finger Plays for Nursery and Kindergarten](https://www.gutenberg.org/ebooks/24912)

The backing chords for these come from the books' piano parts. Each song is moved to a key the eight bells can play, and quick ones are slowed down. A
few have one note moved by an octave to stay in reach.

The hymns come from the public domain scores of the
[Open Hymnal Project](http://openhymnal.org), all but Amazing Grace.

Other famous tunes come from Wikipedia's scores, the
[Open Hymnal Project](http://openhymnal.org) and the
[tune collection of John Chambers](http://trillian.mit.edu/~jc/music/abc/).

You're a Grand Old Flag comes from its
[first printing in 1906](https://voices.pitt.edu/TeachersGuide/Unit%206/Song%20Page%20YoureAGrandOldFlag.htm).

The traditional melody of It's Raining, It's Pouring was read from
[Making Music Fun](https://makingmusicfun.net/htm/f_printit_free_printable_sheet_music/its_raining_piano).

## License

Copyright (c) 2026 Jacob Peterson. All rights reserved. See [LICENSE](LICENSE).
