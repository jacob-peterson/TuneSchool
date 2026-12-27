package io.github.jacobpeterson.tuneschool.model.songs

import io.github.jacobpeterson.tuneschool.model.Meter
import io.github.jacobpeterson.tuneschool.model.Song
import io.github.jacobpeterson.tuneschool.model.parseSong

/** In Deck the Halls, D stands in for the low B and F for the F sharp, which the bells do not have. */
internal val christmasSongs: List<Song> =
    listOf(
        parseSong(
            title = "Up on the Housetop",
            beatsPerMinute = 104,
            melody =
                """
                G G0.5 A0.5 G E0.5 D0.5 C E G2
                A A G E D G G2
                G G0.5 A0.5 G E0.5 D0.5 C E G2
                A A0.5 A0.5 G0.5 G0.5 E D G C2
                F F A2 G G0.5 G0.5 E2
                D F F2 E G0.5 G0.5 C E
                G G0.5 A0.5 G E F G A2
                G G0.5 A0.5 G0.5 G0.5 E D G C2
                """,
            meter = Meter.FourFour,
            chords =
                """
                C C F.C G7 C C F.C G7.C
                F C Dm C C.C7 F C G7.C
                """,
        ),
        parseSong(
            title = "The First Noel",
            beatsPerMinute = 104,
            melody =
                """
                E0.5 D0.5 C1.5 D0.5 E0.5 F0.5 G2 A0.5 B0.5 c B A G2
                A0.5 B0.5 c B A G A B c G F E2
                E0.5 D0.5 C1.5 D0.5 E0.5 F0.5 G2 A0.5 B0.5 c B A G2
                A0.5 B0.5 c B A G A B c G F E2
                E0.5 D0.5 C1.5 D0.5 E0.5 F0.5 G2 c0.5 B0.5 A2 A G2 G
                c B A G A B c G F E2
                """,
            meter = Meter.ThreeFour,
            pickup = 1.0,
            chords =
                """
                C G C.F C C.F C.G C.G7 C
                C G C.F C C.F C.G C.G7 C
                C C F C C.F C.G C.G7 C
                """,
        ),
        parseSong(
            title = "Deck the Halls",
            beatsPerMinute = 108,
            melody =
                """
                G1.5 F0.5 E D C D E C
                D0.5 E0.5 F0.5 D0.5 E1.5 D0.5 C D C2
                G1.5 F0.5 E D C D E C
                D0.5 E0.5 F0.5 D0.5 E1.5 D0.5 C D C2
                D1.5 E0.5 F D E1.5 F0.5 G D
                E0.5 F0.5 G A0.5 B0.5 c B A G2
                G1.5 F0.5 E D C D E C
                A0.5 A0.5 A0.5 A0.5 G1.5 F0.5 E D C2
                """,
            meter = Meter.FourFour,
            chords =
                """
                C C G7.C G7.C C C G7.C G7.C
                G7 C C.Am G C C F.C G7.C
                """,
        ),
    )
