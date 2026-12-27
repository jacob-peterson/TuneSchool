package io.github.jacobpeterson.tuneschool.model.songs

import io.github.jacobpeterson.tuneschool.model.Meter
import io.github.jacobpeterson.tuneschool.model.Song
import io.github.jacobpeterson.tuneschool.model.parseSong

/**
 * Themes from classical pieces, each moved to a key the bells can play. Notes the bells do not have become ones that
 * suit the chord or the shape of the tune, such as the sharp in Für Elise.
 */
internal val classicalPieces: List<Song> =
    listOf(
        parseSong(
            title = "Für Elise",
            beatsPerMinute = 56,
            melody =
                """
                A0.25 G0.25
                A0.25 G0.25 A0.25 E0.25 G0.25 F0.25 D1.5 E1.5 F A0.25 G0.25
                A0.25 G0.25 A0.25 E0.25 G0.25 F0.25 D1.5 E F0.25 E0.25 D A0.25 G0.25
                A0.25 G0.25 A0.25 E0.25 G0.25 F0.25 D1.5 E1.5 F A0.25 G0.25
                A0.25 G0.25 A0.25 E0.25 G0.25 F0.25 D1.5 E F0.25 E0.25 D0.75 E0.25 F0.25 G0.25
                A0.75 A0.25 c0.25 A0.25 G0.75 G0.25 A0.25 G0.25
                F0.75 F0.25 G0.25 F0.25 E A0.25 G0.25
                A0.25 G0.25 A0.25 E0.25 G0.25 F0.25 D1.5 E1.5 F A0.25 G0.25
                A0.25 G0.25 A0.25 E0.25 G0.25 F0.25 D1.5 E F0.25 E0.25 D1.5
                """,
            meter = Meter.ThreeEight,
            pickup = 0.5,
            chords = "Dm Dm A Dm Dm Dm A Dm Dm Dm A Dm Dm Dm A Dm F C Dm A Dm Dm A Dm Dm Dm A Dm",
        ),
        parseSong(
            title = "Morning Mood",
            beatsPerMinute = 50,
            melody =
                """
                G0.5 E0.5 D0.5 C0.5 D0.5 E0.5
                G0.5 E0.5 D0.5 C0.5 D0.25 E0.25 D0.25 E0.25
                G0.5 E0.5 G0.5 A0.5 E0.5 A0.5
                G0.5 E0.5 D0.5 C1.5
                G0.5 E0.5 D0.5 C0.5 D0.5 E0.5
                G0.5 E0.5 D0.5 C0.5 D0.25 E0.25 D0.25 E0.25
                G0.5 E0.5 G0.5 A0.5 E0.5 A0.5
                G0.5 E0.5 D0.5 C1.5
                """,
            meter = Meter.SixEight,
            chords = "C C C.Am C C C C.Am C",
        ),
        parseSong(
            title = "New World Largo",
            beatsPerMinute = 76,
            melody =
                """
                E1.5 G0.5 G2 E1.5 D0.5 C2
                D1.5 E0.5 G1.5 E0.5 D4
                E1.5 G0.5 G2 E1.5 D0.5 C2
                D E D1.5 C0.5 C4
                A1.5 c0.5 c2 B G A2
                A c B G A4
                E1.5 G0.5 G2 E1.5 D0.5 C2
                D E D1.5 C0.5 C4
                """,
            meter = Meter.FourFour,
            chords = "C C G7 G7 C C G7 C F Em.Am F.Em Am C C G7 C",
        ),
        parseSong(
            title = "Can-Can",
            beatsPerMinute = 92,
            melody =
                """
                C2 D0.5 F0.5 E0.5 D0.5 G G G0.5 A0.5 E0.5 F0.5
                D D D0.5 F0.5 E0.5 D0.5 C0.5 c0.5 B0.5 A0.5 G0.5 F0.5 E0.5 D0.5
                C2 D0.5 F0.5 E0.5 D0.5 G G G0.5 A0.5 E0.5 F0.5
                D D D0.5 F0.5 E0.5 D0.5 C0.5 G0.5 D0.5 E0.5 C2
                G0.5 D0.5 D0.5 E0.5 D0.5 C0.5 C0.5 E0.5
                F0.5 A0.5 c0.5 A0.5 A0.5 G0.5 G
                A0.5 D0.5 D0.5 A0.5 G0.5 C0.5 C0.5 E0.5
                E0.5 D0.5 E0.5 D0.5 D0.5 C0.5 C
                C2 D0.5 F0.5 E0.5 D0.5 G G G0.5 A0.5 E0.5 F0.5
                D D D0.5 F0.5 E0.5 D0.5 C0.5 c0.5 B0.5 A0.5 G0.5 F0.5 E0.5 D0.5
                C2 D0.5 F0.5 E0.5 D0.5 G G G0.5 A0.5 E0.5 F0.5
                D D D0.5 F0.5 E0.5 D0.5 C0.5 G0.5 D0.5 E0.5 C2
                """,
            meter = Meter.TwoFour,
            chords =
                """
                C G7 C C G7 G7 C G7 C G7 C C G7 G7 C.G7 C
                G7 C F C G7 C G7 C C G7 C C G7 G7 C G7
                C G7 C C G7 G7 C.G7 C
                """,
        ),
        parseSong(
            title = "Pachelbel's Canon",
            beatsPerMinute = 72,
            melody =
                """
                A2 G2 F2 E2 D2 C2 D2 E2
                A c G E F A E C
                D F C F D F E G
                A2 G2 F2 E2 D2 C2 D2 E2
                F4
                """,
            meter = Meter.FourFour,
            chords = "F.C Dm.Am Bb.F Bb.C F.C Dm.Am Bb.F Bb.C F.C Dm.Am Bb.F Bb.C F",
        ),
        parseSong(
            title = "Brahms' Lullaby",
            beatsPerMinute = 84,
            melody =
                """
                E0.5 E0.5 G1.5 E0.5 E G2 E0.5 G0.5
                c B1.5 A0.5 A G D0.5 E0.5
                F D D0.5 E0.5 F2 D0.5 F0.5
                B0.5 A0.5 G B c2 C0.5 C0.5
                c2 A0.5 F0.5 G2 E0.5 C0.5 F G A G2 C0.5 C0.5
                c2 A0.5 F0.5 G2 E0.5 C0.5 F E D C3
                """,
            meter = Meter.ThreeFour,
            pickup = 1.0,
            chords = "C C C G7 G7 G7 G7 C F C G7 C F C G7 C",
        ),
        parseSong(
            title = "Spring",
            beatsPerMinute = 120,
            melody =
                """
                C
                E E E D0.5 C0.5 G3 G0.5 F0.5
                E E E D0.5 C0.5 G3 G0.5 F0.5
                E F0.5 G0.5 F E D3 C
                E E E D0.5 C0.5 G3 G0.5 F0.5
                E E E D0.5 C0.5 G3 G0.5 F0.5
                E F0.5 G0.5 F E D3 E
                G F0.5 E0.5 F G A G2 E
                G F0.5 E0.5 F G A G2 C
                A G F E D4 C4
                """,
            meter = Meter.FourFour,
            pickup = 1.0,
            chords = "C C C C C.F G C C C C C.F G C F.C C F.C F.C G7 C",
        ),
        parseSong(
            title = "Minuet in G",
            beatsPerMinute = 100,
            melody =
                """
                G C0.5 D0.5 E0.5 F0.5 G C C
                A F0.5 G0.5 A0.5 B0.5 c C C
                F G0.5 F0.5 E0.5 D0.5 E F0.5 E0.5 D0.5 C0.5
                D C0.5 D0.5 E0.5 C0.5 D3
                G C0.5 D0.5 E0.5 F0.5 G C C
                A F0.5 G0.5 A0.5 B0.5 c C C
                F G0.5 F0.5 E0.5 D0.5 E F0.5 E0.5 D0.5 C0.5
                D E0.5 D0.5 C0.5 D0.5 C3
                """,
            meter = Meter.ThreeFour,
            chords = "C C F C G7 C G7 G7 C C F C G7 C G7 C",
        ),
        parseSong(
            title = "Dance of the Sugar Plum Fairy",
            beatsPerMinute = 84,
            melody =
                """
                -1 c0.5 A0.5 c B G A G0.5 G0.5 G
                F0.5 F0.5 F E0.5 E0.5 E E0.5 A0.5 F0.5 A0.5 E -1
                -1 c0.5 A0.5 c B G A G0.5 G0.5 G
                F0.5 F0.5 F E0.5 E0.5 E E0.5 A0.5 F0.5 A0.5 E -1
                -1 A0.5 F0.5 A G -1 G0.5 E0.5 G F
                -1 F0.5 D0.5 F E -1 B A2
                """,
            meter = Meter.FourFour,
            chords = "Am.G7 Am.C Dm.E7 Am Am.G7 Am.C Dm.E7 Am Dm.G7 C.F G7.C E7.Am",
        ),
    )
