package io.github.jacobpeterson.tuneschool.model.songs

import io.github.jacobpeterson.tuneschool.model.Meter
import io.github.jacobpeterson.tuneschool.model.Song
import io.github.jacobpeterson.tuneschool.model.parseSong

/** Melodies from *Finger Plays for Nursery and Kindergarten*, by Emilie Poulsson, 1893. */
internal val fingerPlays: List<Song> =
    listOf(
        parseSong(
            title = "All for Baby",
            beatsPerMinute = 100,
            melody =
                """
                E0.5 G0.5 F0.5 D0.5 E C D0.5 D0.5 E0.5 E0.5 D - E0.5 G0.5 F0.5 D0.5 E C D0.5 D0.5 E0.5
                D0.5 C
                """,
            meter = Meter.TwoFour,
            chords = "C.G7 C G7.C G7 C.G7 C G7 C",
        ),
        parseSong(
            title = "How the Corn Grew",
            beatsPerMinute = 96,
            melody =
                """
                C0.5 C0.75 C0.25 E0.5 E0.5 D0.5 C0.5 C0.5 G0.5 G0.75 E0.25 C0.5 E0.5 G -0.5 G0.5 A0.75
                G0.25 F0.5 E0.5 D0.5 E0.5 F0.5 G0.5 E0.75 D0.25 C0.5 E0.5 D -0.5 G0.5 G0.75 E0.25 C0.5
                E0.5 G0.5 A0.5 G0.5 F0.5 E0.75 F0.25 D0.5 G0.5 C
                """,
            meter = Meter.TwoFour,
            pickup = 0.5,
            chords = "C C Em.C G7 Am.F Dm.G7 C G7 C C Em.G7 C",
        ),
        parseSong(
            title = "The Lambs",
            beatsPerMinute = 100,
            melody =
                """
                F0.5 C0.5 F0.5 A0.5 G0.5 F0.5 E0.5 F0.5 G0.5 F -0.5 D0.5 E0.5 F0.5 G0.5 A0.5 G0.5 F0.5
                E0.5 D0.5 C -0.5 E0.5 G0.5 E0.5 C0.5 D0.5 E0.5 F0.5 E0.5 F0.5 G -0.5 A0.5 G0.5 F0.5 D0.5
                E0.5 F0.5 C0.5 D0.5 E0.5 F
                """,
            meter = Meter.SixEight,
            chords = "F C7.F Dm.Gm G7.C7 C7 F.C7 F.Dm C7.F",
        ),
        parseSong(
            title = "The Pigs",
            beatsPerMinute = 100,
            melody =
                """
                G G0.5 c B0.5 A B0.5 c -0.5 G G0.5 A G0.5 E C0.5 D -0.5 D E0.5 F D0.5 E F0.5 G -0.5 A
                c0.5 G E0.5 D E0.5 C
                """,
            meter = Meter.SixEight,
            chords = "C F.C C.F C.G7 G7 C F.C G7.C",
        ),
        parseSong(
            title = "Mrs. Pussycat's Dinner",
            beatsPerMinute = 96,
            melody =
                """
                G0.5 E0.5 C0.25 E0.75 D0.5 E0.5 C E0.5 G0.5 c0.25 A0.75 G - G0.5 G0.5 A0.5 A0.5 B0.5
                B0.5 c A0.5 F0.5 D0.25 G0.75 C
                """,
            meter = Meter.TwoFour,
            chords = "C G7.C C.F C C.F G7.Am Dm.G7 C",
        ),
        parseSong(
            title = "The Sparrows",
            beatsPerMinute = 100,
            melody =
                """
                G0.5 F0.5 E0.5 E0.5 D0.5 C0.5 F0.5 G0.5 A0.5 G -0.5 A0.5 G0.5 F0.5 E0.5 F0.5 G0.5 G0.5
                F0.5 E0.5 D -0.5 D0.5 D0.5 D0.5 E E0.5 F0.5 G0.5 A0.5 G -0.5 A0.5 B0.5 A0.5 G0.5 E0.5
                C0.5 D0.5 G0.5 B0.5 C
                """,
            meter = Meter.ThreeEight,
            chords = "C C F C F C Em G7 G7 C G7 C F C G7 C",
        ),
        parseSong(
            title = "Making Bread",
            beatsPerMinute = 100,
            melody =
                """
                C0.5 C0.5 F0.5 F0.5 F0.5 E0.5 G C0.5 C0.5 C0.5 D0.5 E0.5 F1.5 C0.5 C0.5 F0.5 F0.5 F0.5
                E0.5 G E0.5 D0.5 D0.5 G0.5 G0.5 C1.5 C0.5 D0.5 D0.5 E0.5 F0.5 G0.5 C C0.5 D0.5 D0.5 E0.5
                F0.5 G1.5 C0.5 C0.5 F0.5 F0.5 F0.5 E0.5 G C0.5 D0.5 D0.5 E0.5 E0.5 F1.5
                """,
            meter = Meter.TwoFour,
            pickup = 0.5,
            chords = "F C7 C7 F F C7 Gm.G7 C7 Bb.C7 C7 Bb.C7 C7 F C7 C7 F",
        ),
    )
