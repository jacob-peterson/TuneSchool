package io.github.jacobpeterson.tuneschool.model.songs

import io.github.jacobpeterson.tuneschool.model.Meter
import io.github.jacobpeterson.tuneschool.model.Song
import io.github.jacobpeterson.tuneschool.model.parseSong

/**
 * Tunes nearly everyone knows. Where a score has a note the bells do not, a nearby one from the chord stands in:
 * the low pickups of Itsy Bitsy Spider and The Farmer in the Dell, the high D of Auld Lang Syne and Scarborough Fair,
 * the sharps and highest note of Take Me Out to the Ball Game, and the B flats and low A of Yankee Doodle.
 */
internal val famousTunes: List<Song> =
    listOf(
        parseSong(
            title = "When the Saints Go Marching In",
            beatsPerMinute = 112,
            melody =
                """
                C E F G4 - C E F G4
                - C E F G2 E2 C2 E2 D4
                - E E D C4 E2 G2 G F3
                -2 E F G2 E2 C2 D2 C4
                """,
            meter = Meter.FourFour,
            pickup = 3.0,
            chords =
                """
                C C C C C C G7 G7
                C C F F C F.G7 C
                """,
        ),
        parseSong(
            title = "Pop Goes the Weasel",
            beatsPerMinute = 100,
            melody =
                """
                C C0.5 D D0.5 E0.5 G0.5 E0.5 C1.5
                C C0.5 D D0.5 E1.5 C0.5 -1
                C C0.5 D D0.5 E0.5 G0.5 E0.5 C1.5
                A0.5 -1 D F0.5 E1.5 C0.5 -1
                C C0.5 D D0.5 E0.5 G0.5 E0.5 C1.5
                C C0.5 D D0.5 E1.5 C0.5 -1
                C C0.5 D D0.5 E0.5 G0.5 E0.5 C1.5
                A0.5 -1 D F0.5 E1.5 C0.5 -1
                """,
            meter = Meter.SixEight,
            chords =
                """
                C.G7 C C.G7 C C.G7 C F.G7 C
                C.G7 C C.G7 C C.G7 C F.G7 C
                """,
        ),
        parseSong(
            title = "Itsy Bitsy Spider",
            beatsPerMinute = 96,
            melody =
                """
                C0.5 C C0.5 C D0.5 E1.5 E E0.5 D C0.5 D E0.5 C3
                E1.5 E F0.5 G1.5 G1.5 F E0.5 F G0.5 E3
                C1.5 C D0.5 E1.5 E1.5 D C0.5 D E0.5 C1.5
                D D0.5 C C0.5 C D0.5 E1.5 E E0.5 D C0.5 D E0.5 C2.5
                """,
            meter = Meter.SixEight,
            pickup = 0.5,
            chords =
                """
                C C G7 C C G7 G7 C
                C Am G7 C.G7 C C G7 C
                """,
        ),
        parseSong(
            title = "This Old Man",
            beatsPerMinute = 104,
            melody =
                """
                G E G2 G E G2
                A G F E D E F2
                G C C0.5 C0.5 C C0.5 D0.5 E0.5 F0.5 G2
                G D D F E D C2
                G E G2 G E G2
                A G F E D E F2
                G C C0.5 C0.5 C C0.5 D0.5 E0.5 F0.5 G2
                G D D F E D C2
                """,
            meter = Meter.FourFour,
            chords =
                """
                C C F G7 C C G7 C
                C C F G7 C C G7 C
                """,
        ),
        parseSong(
            title = "The Farmer in the Dell",
            beatsPerMinute = 100,
            melody =
                """
                C0.5 C C0.5 C C0.5 C2.5 D0.5 E E0.5 E E0.5 E3
                G1.5 G A0.5 G E0.5 C D0.5 E E0.5 D D0.5 C2.5
                C0.5 C C0.5 C C0.5 C2.5 D0.5 E E0.5 E E0.5 E3
                G1.5 G A0.5 G E0.5 C D0.5 E E0.5 D D0.5 C2.5
                """,
            meter = Meter.SixEight,
            pickup = 0.5,
            chords =
                """
                C C C C C C C.G7 C
                C C C C C C C.G7 C
                """,
        ),
        parseSong(
            title = "Auld Lang Syne",
            beatsPerMinute = 96,
            melody =
                """
                C F1.5 F0.5 F A G1.5 F0.5 G A F1.5 F0.5 A c c3
                c c1.5 A0.5 A F G1.5 F0.5 G A F1.5 D0.5 D C F3
                c c1.5 A0.5 A F G1.5 F0.5 G c c1.5 A0.5 A c c3
                c c1.5 A0.5 A F G1.5 F0.5 G A F1.5 D0.5 D C F3
                """,
            meter = Meter.FourFour,
            pickup = 1.0,
            chords =
                """
                F C7 F F F C7 Dm.C7 F
                F C7 F F F C7 Dm.C7 F
                """,
        ),
        parseSong(
            title = "Take Me Out to the Ball Game",
            beatsPerMinute = 132,
            melody =
                """
                C2 c A G E G3 D3
                C2 c A G E G6
                A G A E F G A2 F D3
                A2 A A B c c B A G E D
                C2 c A G E G3 D2 E
                C2 D E F G A3 A A B
                c3 c3 c B A G F G
                A3 B3 c6
                """,
            meter = Meter.ThreeFour,
            chords =
                """
                C Am G7 G7 C Am G G7
                A7 A7 Dm Dm D7 D7 G7 G7
                C Am G7 G7 C C7 F F
                F D7 C A7 Dm G7 C C
                """,
        ),
        parseSong(
            title = "Yankee Doodle",
            beatsPerMinute = 116,
            melody =
                """
                F F G A F A G C
                F F G A F2 E2
                F F G A c A G F
                E C D E F2 F2
                D1.5 E0.5 D C D E F2
                C1.5 D0.5 C D C2 C2
                D1.5 E0.5 D C D E F D
                C F E G F2 F2
                """,
            meter = Meter.FourFour,
            chords =
                """
                F F.C7 F F.C7 F F C7 F
                Bb Bb F F Bb Bb F.C7 F
                """,
        ),
        parseSong(
            title = "Scarborough Fair",
            beatsPerMinute = 96,
            melody =
                """
                D2 D A0.5 A1.5 A E1.5 F0.5 E D3
                - A c c2 c A B G A2 c
                c2 c c2 A A G F E3
                D2 A G2 F E D C D3
                """,
            meter = Meter.ThreeFour,
            chords =
                """
                Dm Dm Am Dm Am F G F
                F Am Dm Am Dm C C Dm
                """,
        ),
    )
