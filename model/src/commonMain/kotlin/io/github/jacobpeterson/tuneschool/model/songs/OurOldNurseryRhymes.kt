package io.github.jacobpeterson.tuneschool.model.songs

import io.github.jacobpeterson.tuneschool.model.Meter
import io.github.jacobpeterson.tuneschool.model.Song
import io.github.jacobpeterson.tuneschool.model.parseSong

/** Melodies from *Our Old Nursery Rhymes*, arranged by Alfred Moffat, 1911. */
internal val ourOldNurseryRhymes: List<Song> =
    listOf(
        parseSong(
            title = "Baa, Baa, Black Sheep",
            beatsPerMinute = 100,
            melody =
                """
                C C G G A0.5 B0.5 c0.5 A0.5 G2 F F0.5 F0.5 E E D D C2 G G0.5 G0.5 F F0.5 F0.5 E E0.5
                E0.5 D1.5 D0.5 G G0.5 G0.5 F0.5 G0.5 A0.5 F0.5 E D0.5 D0.5 C2
                """,
            meter = Meter.TwoFour,
            chords = "C C.Em F C.Em F.G7 C.Em Dm.G7 C C G7 C G7 C F C.G7 C",
        ),
        parseSong(
            title = "Little Bo-Peep",
            beatsPerMinute = 100,
            melody =
                """
                C0.5 C0.5 C0.5 C C0.5 D D0.5 D D0.5 E0.5 F0.5 G0.5 G0.5 F0.5 E0.5 E1.5 D -0.5 G0.5 E0.5
                E0.5 E E0.5 F0.5 D0.5 D0.5 D D0.5 E0.5 F0.5 E0.5 D0.5 C0.5 D0.5 C1.5 C
                """,
            meter = Meter.SixEight,
            chords = "C G7 C C.G7 C G7 C.G7 C",
        ),
        parseSong(
            title = "Hickory, Dickory, Dock",
            beatsPerMinute = 100,
            melody =
                """
                E0.5 F0.5 G0.5 G0.5 A0.5 B0.5 c2.5 E0.5 E0.5 F0.5 G0.5 G0.5 A0.5 B0.5 c2.5 G0.5 c c0.5 B
                B0.5 A A0.5 G1.5 G0.5 A0.5 G0.5 F0.5 E0.5 D0.5 C2.5
                """,
            meter = Meter.SixEight,
            chords = "C.G7 C C.G7 C Am.Em F.C Em.G7 C",
        ),
        parseSong(
            title = "Georgie Porgie",
            beatsPerMinute = 100,
            melody =
                """
                C D0.5 E F0.5 G0.5 F0.5 E0.5 D -0.5 F G0.5 A0.5 G0.5 F0.5 E F0.5 G -0.5 F A0.5 F0.75
                E0.25 D0.5 E G0.5 E C0.5 D0.5 E0.5 F0.5 E0.5 F0.5 D0.5 E C0.5 C
                """,
            meter = Meter.SixEight,
            chords = "C C.G7 G7 C F C F.G7 C",
        ),
        parseSong(
            title = "Girls and Boys Come Out to Play",
            beatsPerMinute = 100,
            melody =
                """
                G E0.5 F D0.5 G E0.5 C C0.5 D E0.5 F0.5 E0.5 D0.5 G E0.5 C -0.5 G0.5 G0.5 E0.5 G G0.5
                A0.5 A0.5 F0.5 A B0.5 c0.5 B0.5 A0.5 G0.5 F0.5 E0.5 G E0.5 C -0.5 G E0.5 G0.5 G0.5 G0.5
                A F0.5 A B0.5 c0.5 B0.5 A0.5 G0.5 F0.5 E0.5 G E0.5 C
                """,
            meter = Meter.SixEight,
            chords = "C.G7 C G7 C C F C G7.C C F C G7.C",
        ),
        parseSong(
            title = "Hush-a-by Baby",
            beatsPerMinute = 72,
            melody =
                """
                C0.75 D0.25 C0.5 E E0.5 D0.75 C0.25 D0.5 C1.5 E0.75 F0.25 E0.5 G G0.5 F0.75 E0.25 F0.5
                E1.5 C0.75 D0.25 C0.5 E E0.5 D0.75 E0.25 D0.5 F1.5 G C0.5 F E0.5 D0.75 C0.25 B0.5 C1.5
                """,
            meter = Meter.SixEight,
            chords = "C G7.C C G7.C C.Am Dm.G7 C.F G7.C",
        ),
        parseSong(
            title = "Little Jack Horner",
            beatsPerMinute = 100,
            melody =
                """
                F0.5 E0.5 F0.5 D D0.5 E0.5 D0.5 E0.5 C C0.5 F0.5 E0.5 F0.5 D D0.5 G2.5 E0.5 F0.5 E0.5
                F0.5 D D0.5 E0.5 D0.5 E0.5 C C0.5 D0.5 F0.5 E0.5 D0.5 C0.5 B0.5 C2.5
                """,
            meter = Meter.SixEight,
            chords = "G7 C G7 C G7 C Dm.G7 C",
        ),
        parseSong(
            title = "Little Boy Blue",
            beatsPerMinute = 100,
            melody =
                """
                C0.5 D0.5 E0.5 E G0.5 A0.5 G0.5 E0.5 G G0.5 C0.5 D0.5 E0.5 E0.5 E0.5 G0.5 A0.5 G0.5 E0.5
                G -0.5 c c0.5 B0.75 B0.25 A0.5 A0.5 A0.5 A0.5 G G0.5 c0.5 c0.5 c0.5 B B0.5 A A0.5 G1.5
                C0.5 D0.5 E0.5 E G0.5 A0.5 G0.5 E0.5 G G0.5 G G0.5 A0.75 A0.25 A0.5 B0.5 A0.5 B0.5 c1.5
                """,
            meter = Meter.SixEight,
            chords = "C C.Em C C.Em Am.Em F.C Am.Em F.C C C.Em Em.G7 G7.C",
        ),
        parseSong(
            title = "I Love Little Kitty",
            beatsPerMinute = 50,
            melody =
                """
                E0.25 F0.25 E0.5 D0.5 D0.5 C0.5 E0.5 E0.5 G0.5 D0.5 D0.5 G E0.25 F0.25 E0.5 D0.5 D0.5
                C0.5 E0.5 E0.5 G0.5 D0.5 D0.25 E0.25 C
                """,
            meter = Meter.ThreeEight,
            pickup = 0.5,
            chords = "G7 C G7 C G7 C G7 C",
        ),
        parseSong(
            title = "The Mulberry Bush",
            beatsPerMinute = 100,
            melody =
                """
                F0.5 F0.5 F0.5 F A0.5 c A0.5 F F0.5 G G0.5 G F0.5 E D0.5 C1.5 F0.5 F0.5 F0.5 F A0.5 c
                A0.5 F F0.25 F0.25 G G0.5 C0.5 D0.5 E0.5 F1.5 F
                """,
            meter = Meter.SixEight,
            chords = "F F C7 C7 F F C7 F",
        ),
        parseSong(
            title = "Ride a Cock-Horse",
            beatsPerMinute = 100,
            melody =
                """
                E0.75 D0.25 E0.5 C C0.5 E0.75 D0.25 E0.5 C G0.5 c0.75 B0.25 c0.5 D0.5 B0.5 G0.5 A0.5
                G0.5 E0.5 G G0.5 c0.75 B0.25 c0.5 E0.5 F0.5 G0.5 A0.75 G0.25 A0.5 D D0.5 G0.75 A0.25
                B0.5 c0.5 G0.5 E0.5 D0.75 C0.25 D0.5 C1.5
                """,
            meter = Meter.SixEight,
            chords = "C C C.G7 C C F.Dm G7.C G7.C",
        ),
        parseSong(
            title = "Three Blind Mice",
            beatsPerMinute = 100,
            melody =
                """
                E1.5 D1.5 C2.5 -0.5 G1.5 F F0.5 E2.5 G0.5 c c0.5 B0.5 A0.5 B0.5 c G0.5 G G0.5 c0.5 c0.5
                c0.5 B0.5 A0.5 B0.5 c G0.5 G G0.5 c0.5 c0.5 c0.5 B0.5 A0.5 B0.5 c0.5 G0.5 G0.5 G F0.5
                E1.5 D1.5 C2.5
                """,
            meter = Meter.SixEight,
            chords = "C.G7 C C.G7 C C.G7 C C.G7 C C.G7 C C.G7 C",
        ),
    )
