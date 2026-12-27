package io.github.jacobpeterson.tuneschool.model.songs

import io.github.jacobpeterson.tuneschool.model.Meter
import io.github.jacobpeterson.tuneschool.model.Song
import io.github.jacobpeterson.tuneschool.model.parseSong

/**
 * One verse each of hymns whose melodies fit the bells without changing a note, from the scores of the
 * [Open Hymnal Project](http://openhymnal.org). Be Still, My Soul leaves out its middle two lines.
 */
internal val hymns: List<Song> =
    listOf(
        parseSong(
            title = "Jesus Loves Me",
            beatsPerMinute = 96,
            melody =
                """
                G E E D E G G2
                A A c A A G G2
                G E E D E G G2
                A A G C E D C2
                G2 E G A c3
                G2 E C E D3
                G2 E G A c2 A
                G C E1.5 D0.5 C4
                """,
            meter = Meter.FourFour,
            chords = "C C F C C C F.C G7.C C F C G7 C F C.G7 C",
        ),
        parseSong(
            title = "Holy, Holy, Holy",
            beatsPerMinute = 92,
            melody =
                """
                C C E E G2 G2
                A2 A A G2 E2
                G1.5 G0.5 G G c2 B G
                D G A1.5 G0.5 G4
                C C E E G2 G2
                A1.5 A0.5 A A G2 G2
                c2 G G A2 E2
                F D D1.5 C0.5 C4
                """,
            meter = Meter.FourFour,
            chords = "C.Am G.C F C G.C Am.G7 G.D7 G.G7 C.Am G.C F C Am.C7 F.C Dm.G7 C",
        ),
        parseSong(
            title = "All Creatures of Our God and King",
            beatsPerMinute = 112,
            melody =
                """
                C2 C D E C E F G4
                C2 C D E C E F G4
                c B A2 G2 c B A2 G2
                c2 c G G F E F G4
                c2 c G G F E F G4
                F E D2 C2 F E D2 C2
                c B A2 G2 c B A2 G2
                F E D6 C4
                """,
            meter = Meter.TwoFour,
            pickup = 2.0,
            chords =
                """
                C C F C G C
                C C F C G C
                F C Am F C C
                C G7 C C G C
                C G7 C C G F
                G C F G C Am
                F C Am F C F
                Dm G G7 C C
                """,
        ),
        parseSong(
            title = "Come, Thou Fount of Every Blessing",
            beatsPerMinute = 72,
            melody =
                """
                E0.5 D0.5 C C E0.5 G0.5 D D
                E0.5 G0.5 A G E0.5 D0.5 C2
                E0.5 D0.5 C C E0.5 G0.5 D D
                E0.5 G0.5 A G E0.5 D0.5 C2
                G0.5 A0.25 B0.25 c B A0.5 G0.5 A0.5 G0.5 E
                G0.5 A0.25 B0.25 c B A0.5 G0.5 c2
                E0.5 D0.5 C C E0.5 G0.5 D D
                E0.5 G0.5 A G E0.5 D0.5 C2
                """,
            meter = Meter.ThreeFour,
            pickup = 1.0,
            chords = "C G.C C.G7 C C G.C C.G7 C C.F C Am.F C C G.C C.G7 C",
        ),
        parseSong(
            title = "Be Still, My Soul",
            beatsPerMinute = 88,
            melody =
                """
                E D E F3 E D E C1.5 D0.5 D E4
                E D E F3 E D E C1.5 D0.5 E5
                G G G A3 E E G G1.5 D0.5 D F4
                F E D E3 C C D D1.5 C0.5 C4
                """,
            meter = Meter.FourFour,
            pickup = 3.0,
            chords = "F G7.F C C F G7.F C C Am C Dm Dm C C.G7 C",
        ),
        parseSong(
            title = "How Firm a Foundation",
            beatsPerMinute = 108,
            melody =
                """
                C D F2 D F C2
                F G A2 G A C2 C2
                F2 D F C2 F G A2 G G F2
                A2 c2 A c F2
                F G A2 G A C2 C2
                F2 D F C2 F G A2 G G F2
                """,
            meter = Meter.FourFour,
            pickup = 2.0,
            chords = "F.Bb F F.C C F.Bb F.Dm F.C7 F F Dm.F F.C C F.Bb F.Dm F.C7 F",
        ),
        parseSong(
            title = "Love Divine, All Loves Excelling",
            beatsPerMinute = 120,
            melody =
                """
                C2 D C1.5 D0.5 E F2 E D C D
                G2 F E2 E D C D C3
                C2 D C1.5 D0.5 E F2 E D C D
                G2 F E2 E D C D C3
                G2 G G F E F2 F F E D
                E2 E E F G G F E D3
                G E G F D F E C E D0.5 E0.5 F0.5 E0.5 D
                G2 G A G F E2 D C3
                """,
            meter = Meter.ThreeFour,
            chords =
                """
                C.G7 C Dm.C G7 C.G7 C Dm.G7 C
                C.G7 C Dm.C G7 C.G7 C Dm.G7 C
                Em C Dm G7 C Am F G7
                C G7 Am G7 C F C.G7 C
                """,
        ),
        parseSong(
            title = "Savior, Like a Shepherd Lead Us",
            beatsPerMinute = 92,
            melody =
                """
                E E E0.5 D0.5 E0.5 F0.5 G c G E
                D E F0.5 A0.5 G0.5 F0.5 E3 -1
                E E E0.5 D0.5 E0.5 F0.5 G c G E
                D E F0.5 A0.5 G0.5 F0.5 E3
                G0.5 G0.5 A c2 B0.5 A0.5 G E2
                E0.5 E0.5 D A G F E3
                G0.5 G0.5 A c2 B0.5 A0.5 G c2
                C0.5 D0.5 E G F1.5 D0.5 C3
                """,
            meter = Meter.FourFour,
            chords = "C C G7 C C C G7 C F C G7 C F C C.G7 C",
        ),
        parseSong(
            title = "How Can I Keep from Singing?",
            beatsPerMinute = 126,
            melody =
                """
                C F G A3 F G F D3
                C F A c3 A A G3 -1
                C F G A3 F G F D3
                D C F A3 G G F3 -1
                A c1.5 c0.5 c3 A G A F3
                G A1.5 A0.5 A3 G A c3 -1
                A c1.5 c0.5 c3 A F D C3
                C F G A3 G G F4
                """,
            meter = Meter.TwoFour,
            pickup = 1.0,
            chords =
                """
                F F F Bb Bb F F F F C C C
                F F F Bb Bb Bb F F C F F F
                F F F C F F F F F F F F
                F F F Bb F F F F C F F F
                """,
        ),
        parseSong(
            title = "Jesus Shall Reign",
            beatsPerMinute = 100,
            melody =
                """
                C2 E F G2 A B c2 B A G4
                G2 G G A2 G2 F2 E2 D4
                E2 E D C E G c A G F E D4
                G2 A B c3 F E2 D2 C4
                """,
            meter = Meter.FourFour,
            chords = "C C.G7 C.G G C F.C Dm.C G C C F.Dm G C.G7 C.F C.G7 C",
        ),
    )
