package io.github.jacobpeterson.tuneschool.model.songs

import io.github.jacobpeterson.tuneschool.model.Meter
import io.github.jacobpeterson.tuneschool.model.Song
import io.github.jacobpeterson.tuneschool.model.parseSong

/** Melodies from *Little Songs of Long Ago*, arranged by Alfred Moffat, 1912. */
internal val littleSongsOfLongAgo: List<Song> =
    listOf(
        parseSong(
            title = "Dance a Baby Diddy",
            beatsPerMinute = 100,
            melody =
                """
                C G0.5 G F0.5 E0.5 G2 -0.5 C G0.5 G0.5 G0.5 F0.5 E0.5 G2 -0.5 E0.5 D0.5 E0.5 C1.5 G0.5
                F0.5 G0.5 E G0.5 A G0.5 G F0.5 E0.5 C2
                """,
            meter = Meter.SixEight,
            chords = "C.G7 C C.G7 C Em.C C F.G7 C",
        ),
        parseSong(
            title = "Young Lambs to Sell",
            beatsPerMinute = 100,
            melody =
                """
                G0.5 G D0.5 D0.5 E0.5 F0.5 E C0.5 C G0.5 G D0.5 D0.5 E0.5 F0.5 E C0.5 C G0.5 C0.5 C0.5
                C0.5 D0.5 D0.5 D0.5 E E0.5 F E0.5 D0.5 D0.5 G0.5 G0.5 E0.5 F0.5 E1.5 D1.5 C2.5 -0.5
                C0.75 C0.25 C0.5 C0.5 C F0.75 F0.25 F0.5 F F0.5 G G0.5 G F0.5 E0.5 E0.5 D0.5 C
                """,
            meter = Meter.SixEight,
            pickup = 0.5,
            chords = "G7 C G7 C C.G7 C.G7 G7.C C.G7 C Am F G7 C",
        ),
        parseSong(
            title = "Little Polly Flinders",
            beatsPerMinute = 90,
            melody =
                """
                G0.75 A0.25 G0.5 F0.5 E E F0.75 G0.25 F0.5 E0.5 D D G E0.5 E0.5 F0.5 F0.5 E0.5 D0.5 C3.5
                G0.5 G0.75 A0.25 G0.5 F0.5 E E0.5 E0.5 F0.75 G0.25 F0.5 E0.5 D D0.5 D0.5 G E0.5 E0.5
                F0.5 E0.5 D C3.5
                """,
            meter = Meter.TwoFour,
            chords = "C C G7 G7 C F.G7 C C C C G7 G7 Em.C F.G7 C C",
        ),
        parseSong(
            title = "I Saw Three Ships",
            beatsPerMinute = 100,
            melody =
                """
                C0.5 C C0.5 C A0.5 G F0.5 E1.5 D0.5 E0.5 F0.5 E1.5 D0.5 E0.5 F0.5 E C0.5 C C0.5 C A0.5 G
                F0.5 E G0.5 A0.5 G0.5 F0.5 E0.5 D0.5 C0.5 D1.5 C
                """,
            meter = Meter.SixEight,
            pickup = 0.5,
            chords = "C.Am C G7.C G7.C C.Am C F.C G7.C",
        ),
        parseSong(
            title = "There Came to My Window",
            beatsPerMinute = 98,
            melody =
                """
                G0.5 G0.75 A0.25 G0.5 c0.5 B0.5 A0.5 G0.5 F0.5 E0.5 D D0.5 D0.5 E0.5 F0.5 G0.5 F0.5 E0.5
                F0.5 E0.5 D0.5 E G0.5 c0.5 G0.5 G0.5 A0.5 G0.5 G0.5 c0.5 G0.5 G0.5 A A0.25 B0.25 c0.5
                B0.5 A0.5 G0.5 F0.5 E0.5 D0.5 C0.5 B0.5 C
                """,
            meter = Meter.SixEight,
            pickup = 0.5,
            chords = "C.F C.G7 G7.C G7.C C C.Am D7.C G7.C",
        ),
        parseSong(
            title = "See-Saw, Marjorie Daw",
            beatsPerMinute = 100,
            melody =
                """
                C1.5 D1.5 E0.75 F0.25 E0.5 D1.5 F0.75 G0.25 A0.5 G0.5 F0.5 E0.5 D1.5 C -0.5 c0.5 c0.5
                c0.5 B0.75 B0.25 B0.5 A0.5 B0.5 A0.5 G G0.5 F0.5 F0.5 F0.5 E0.5 F0.5 E0.5 D1.5 C
                """,
            meter = Meter.SixEight,
            chords = "C.G7 C.G7 F.G7 G7.C Am.Em F.C G7.C G7.C",
        ),
        parseSong(
            title = "Lavender's Blue",
            beatsPerMinute = 50,
            melody =
                """
                C0.5 G0.5 G0.5 G0.5 F0.25 E0.25 D0.25 C0.25 C0.5 A0.5 A0.5 A1.5 C0.5 G0.5 G0.5 G0.5
                F0.25 E0.25 D0.25 C0.25 F0.5 E0.5 D0.5 C1.5
                """,
            meter = Meter.ThreeEight,
            chords = "C C F F C C G7 C",
        ),
        parseSong(
            title = "I Had a Little Nut Tree",
            beatsPerMinute = 100,
            melody =
                """
                C0.5 C0.5 D0.5 C0.5 E0.5 G G A0.5 A0.5 A0.5 c0.5 G2 F0.5 F0.5 F0.5 G0.5 E E D0.5 F0.5
                D0.5 B0.5 C1.5 C0.5 C0.5 D0.5 C0.5 E0.5 G G A0.5 G0.5 A0.5 c0.5 G1.5 G0.5 A0.5 c0.5 G0.5
                E0.5 A F0.5 F0.5 E0.25 E0.75 D C1.5
                """,
            meter = Meter.FourFour,
            pickup = 0.5,
            chords = "C F.C F.C G7.C C F.C C.Dm C",
        ),
        parseSong(
            title = "Goosey, Goosey, Gander",
            beatsPerMinute = 100,
            melody =
                """
                C0.5 D0.5 C0.5 E0.5 G G A A0.5 c0.5 G G F F0.5 G0.5 E E0.5 E0.5 D0.5 F0.5 D0.5 B0.5 C C
                C0.5 D0.5 C0.5 E0.5 G G0.5 G0.5 A0.5 G0.5 A0.5 c0.5 G G0.5 G0.5 A0.5 c0.5 G0.5 E0.5 A
                F0.75 F0.25 E0.5 F0.5 D0.5 E0.5 C2
                """,
            meter = Meter.FourFour,
            chords = "C F.C G7.C G7.C C F.C F C",
        ),
        parseSong(
            title = "Sleep, Baby, Sleep",
            beatsPerMinute = 80,
            melody =
                """
                A2 G G F3 C A A G G F3 C G G E C c c A F G G E C c c A - A2 G G F3
                """,
            meter = Meter.FourFour,
            chords = "F.C7 F F.C7 F C7 Am.F C7 Am.F F.C7 F",
        ),
    )
