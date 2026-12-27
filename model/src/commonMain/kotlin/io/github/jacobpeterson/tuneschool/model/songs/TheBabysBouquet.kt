package io.github.jacobpeterson.tuneschool.model.songs

import io.github.jacobpeterson.tuneschool.model.Song
import io.github.jacobpeterson.tuneschool.model.parseSong

/** Melodies from *The Baby's Bouquet*, by Walter Crane, 1878. */
internal val theBabysBouquet: List<Song> =
    listOf(
        parseSong(
            title = "La Bergère",
            beatsPerMinute = 100,
            melody =
                """
                C0.5 F G0.5 A G0.5 F1.5 C C0.5 D D0.5 C0.5 C0.5 C0.5 D D0.5 C C0.5 F G0.5 A G0.5 F1.5 C
                c0.5 A F0.5 G E0.5 F F0.5 F c0.5 A F0.5 G E0.5 F2
                """,
        ),
        parseSong(
            title = "The Carrion Crow",
            beatsPerMinute = 50,
            melody =
                """
                C0.5 F0.5 F0.5 E0.5 E0.5 D0.5 D0.5 C C0.25 D0.25 E0.25 F0.25 G0.5 E0.5 G C0.5 C0.5 c0.5
                c0.5 B0.5 B0.5 A0.5 A0.5 G F0.25 F0.25 F0.5 E0.5 E0.5 D0.25 D0.25 D0.5 C F E0.5 E0.5
                D0.5 D0.5 C C0.25 D0.25 E0.25 F0.25 G0.5 E0.5 G C0.5
                """,
        ),
        parseSong(
            title = "Et moi de m'en courir",
            beatsPerMinute = 100,
            melody =
                """
                E0.5 F0.5 G0.5 G0.5 G0.5 G0.5 G0.5 E0.5 E0.5 F0.5 G A G0.5 E0.5 E0.5 F0.5 G A G0.5 G0.5
                G0.5 G0.5 G0.5 G0.5 G0.5 G0.5 G0.5 c0.5 G0.5 G0.5 G0.5 c0.5 G0.5 G0.5 G0.5 E0.5 E0.5
                F0.5 G0.5 G0.5 G0.5 G0.5 G0.5 c0.5 G0.5 G0.5 G0.5 c0.5 G0.5 G0.5 G0.5 E0.5 E0.5 F0.5 E
                D0.5 D0.5 C0.5 E0.5 E0.5 F0.5 E D C
                """,
        ),
        parseSong(
            title = "Gefunden",
            beatsPerMinute = 100,
            melody =
                """
                C0.5 C E E0.5 A0.5 G0.5 E0.5 F D E1.5 G0.5 A B0.5 c0.5 c0.5 A0.5 G0.5 F0.5 E D C1.5
                """,
        ),
        parseSong(
            title = "Hausgesinde",
            beatsPerMinute = 50,
            melody =
                """
                C0.75 D0.25 E0.25 F0.25 G0.5 c0.5 E0.5 G0.5 F0.5 D0.5 D0.5 C0.5 -0.5 G0.5 F0.5 D0.5 A0.5
                G0.5 E0.5 G0.5 F0.5 D0.5 A0.5 G0.25 G0.25 E0.5 C0.75 D0.25 E0.25 F0.25 G0.5 c0.5 E0.5
                G0.5 F0.5 D0.5 D0.5 C0.5
                """,
        ),
        parseSong(
            title = "The Little Woman and the Pedlar",
            beatsPerMinute = 100,
            melody =
                """
                C0.5 C0.5 D0.5 E0.5 F0.5 G0.5 G0.5 -0.5 G0.5 c c A - G2 E2 D0.5 C0.5 D0.5 E0.5 C - C0.5
                D0.5 E0.5 F0.5 G G0.5 G0.5 c c0.75 c0.25 A - G2 E2 D0.5 C0.5 D0.5 E0.5 C - c c0.75 c0.25
                C C0.75 C0.25 c0.75 c0.25 c0.75 c0.25 C -0.5 C0.5 c c0.5 c0.5 B0.5 B0.5 B0.5 B0.5 A0.5
                G0.5 A0.5 B0.5 G - C0.5 D0.5 E0.5 F0.5 G G c c A - G2 E2 D0.5 C0.5 D0.5 E0.5 C
                """,
        ),
        parseSong(
            title = "The Old Man in Leather",
            beatsPerMinute = 99,
            melody =
                """
                C0.5 C0.5 F0.5 F0.5 F0.5 F0.5 F C0.5 C0.5 A0.5 A0.5 A0.5 A0.5 A -0.5 c0.5 G0.5 c0.5 G0.5
                A0.5 F0.5 A0.5 F0.5 G0.5 D0.5 G0.5 D0.5 E0.5 C0.5 c C0.5 F0.5 F0.5 F0.5 F0.5 F C0.5 C0.5
                A0.5 A0.5 A0.5 A1.5 A0.5 c0.5 G0.5 c0.5 G0.5 A0.5 F0.5 A0.5 F0.5 G0.5 D0.5 F0.25 E0.25
                D0.25 E0.25 F0.5 A0.5 F0.5
                """,
        ),
        parseSong(
            title = "Le petit chasseur",
            beatsPerMinute = 100,
            melody =
                """
                C0.5 E0.5 G0.5 c0.5 G0.5 A0.5 G C0.5 E0.5 G0.5 c0.5 G0.5 A0.5 G E0.5 E0.5 E0.5 G0.5 D0.5
                E0.5 C E0.5 E0.5 E0.5 G0.5 D0.5 E0.5 C0.5 E0.5 E0.5 E0.5 F0.5 F0.5 D0.5 D0.5 G0.5 E0.5
                E0.5 E0.5 F0.5 F0.5 G0.5 G0.5 C
                """,
        ),
        parseSong(
            title = "Pussy-Cat, Pussy-Cat",
            beatsPerMinute = 160,
            melody =
                """
                F1.5 G0.5 F A3 G1.5 F0.5 G F3 c E E E1.5 F0.5 G G F F F3
                """,
        ),
        parseSong(
            title = "Ringeltanz",
            beatsPerMinute = 100,
            melody =
                """
                G0.5 C0.5 D0.5 E0.5 F0.5 G A0.5 F0.5 E D C -0.5 G0.75 F0.25 E0.5 G0.5 F0.5 E0.5 D G0.75
                F0.25 E0.5 G0.5 F0.5 E0.5 D C0.5 D0.5 E0.5 F0.5 G A0.5 F0.5 E D C
                """,
        ),
        parseSong(
            title = "The Scarecrow",
            beatsPerMinute = 100,
            melody =
                """
                C0.5 C E0.5 G E0.5 A F0.5 D C0.5 C E0.5 G E0.5 A F0.5 D C0.5 C E0.5 G E0.5 A F0.5 D G0.5
                G2.25 F0.25 E0.25 F0.25 D2.5 E0.5 F2.25 E0.25 D0.25 E0.25 C2.5
                """,
        ),
        parseSong(
            title = "The Three Little Kittens",
            beatsPerMinute = 100,
            melody =
                """
                C0.25 C0.25 F F0.25 F0.25 C0.5 C0.5 C0.5 A A0.5 F0.5 F0.5 F0.5 G G0.5 E E0.5 F3 F1.5
                C1.5 A1.5 F1.5 G1.5 E1.5 F2
                """,
        ),
    )
