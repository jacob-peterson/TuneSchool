package io.github.jacobpeterson.tuneschool.model.songs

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
        ),
        parseSong(
            title = "The Pigs",
            beatsPerMinute = 100,
            melody =
                """
                G G0.5 c B0.5 A B0.5 c -0.5 G G0.5 A G0.5 E C0.5 D -0.5 D E0.5 F D0.5 E F0.5 G -0.5 A
                c0.5 G E0.5 D E0.5 C
                """,
        ),
        parseSong(
            title = "Mrs. Pussycat's Dinner",
            beatsPerMinute = 96,
            melody =
                """
                G0.5 E0.5 C0.25 E0.75 D0.5 E0.5 C E0.5 G0.5 c0.25 A0.75 G - G0.5 G0.5 A0.5 A0.5 B0.5
                B0.5 c A0.5 F0.5 D0.25 G0.75 C
                """,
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
        ),
    )
