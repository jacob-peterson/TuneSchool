package io.github.jacobpeterson.tuneschool.model

import io.github.jacobpeterson.tuneschool.model.songs.fingerPlays
import io.github.jacobpeterson.tuneschool.model.songs.littleSongsOfLongAgo
import io.github.jacobpeterson.tuneschool.model.songs.ourOldNurseryRhymes
import io.github.jacobpeterson.tuneschool.model.songs.theBabysBouquet
import io.github.jacobpeterson.tuneschool.model.songs.theBabysOpera

/** The songs that come with the app. */
object Songs {
    val hotCrossBuns: Song =
        parseSong(
            title = "Hot Cross Buns",
            beatsPerMinute = 90,
            melody =
                """
                E D C2 E D C2
                C0.5 C0.5 C0.5 C0.5 D0.5 D0.5 D0.5 D0.5
                E D C2
                """,
        )

    val maryHadALittleLamb: Song =
        parseSong(
            title = "Mary Had a Little Lamb",
            beatsPerMinute = 100,
            melody =
                """
                E D C D E E E2
                D D D2 E G G2
                E D C D E E E E
                D D E D C4
                """,
        )

    val odeToJoy: Song =
        parseSong(
            title = "Ode to Joy",
            beatsPerMinute = 100,
            melody =
                """
                E E F G G F E D C C D E E1.5 D0.5 D2
                E E F G G F E D C C D E D1.5 C0.5 C2
                D D E C D E0.5 F0.5 E C
                D E0.5 F0.5 E D C D G2
                E E F G G F E D C C D E D1.5 C0.5 C2
                """,
        )

    val jingleBells: Song =
        parseSong(
            title = "Jingle Bells",
            beatsPerMinute = 120,
            melody =
                """
                E E E2 E E E2 E G C1.5 D0.5 E4
                F F F1.5 F0.5 F E E E0.5 E0.5 E D D E D2 G2
                E E E2 E E E2 E G C1.5 D0.5 E4
                F F F1.5 F0.5 F E E E0.5 E0.5 G G F D C4
                """,
        )

    val oldMacDonald: Song =
        parseSong(
            title = "Old MacDonald Had a Farm",
            beatsPerMinute = 110,
            melody =
                """
                F F F C D D C2 A A G G F3
                C F F F C D D C2 A A G G F3
                C0.5 C0.5 F F F C0.5 C0.5 F F F2
                F0.5 F0.5 F F0.5 F0.5 F F0.5 F0.5 F0.5 F0.5 F F
                F F F C D D C2 A A G G F4
                """,
        )

    val amazingGrace: Song =
        parseSong(
            title = "Amazing Grace",
            beatsPerMinute = 80,
            melody =
                """
                C F2 A0.5 F0.5 A2 G F2 D C2
                C F2 A0.5 F0.5 A2 G c5
                A c2 A0.5 F0.5 A2 G F2 D C2
                C F2 A0.5 F0.5 A2 G F3
                """,
        )

    val twinkleTwinkle: Song =
        parseSong(
            title = "Twinkle, Twinkle, Little Star",
            beatsPerMinute = 80,
            melody =
                """
                C C G G A A G2
                F F E E D D C2
                G G F F E E D2
                G G F F E E D2
                C C G G A A G2
                F F E E D D C2
                """,
        )

    val londonBridge: Song =
        parseSong(
            title = "London Bridge Is Falling Down",
            beatsPerMinute = 100,
            melody =
                """
                G1.5 A0.5 G F E F G2
                D E F2 E F G2
                G1.5 A0.5 G F E F G2
                D2 G2 E C3
                """,
        )

    val frereJacques: Song =
        parseSong(
            title = "Frère Jacques",
            beatsPerMinute = 100,
            melody =
                """
                C D E C C D E C
                E F G2 E F G2
                G0.5 A0.5 G0.5 F0.5 E C G0.5 A0.5 G0.5 F0.5 E C
                C G C2 C G C2
                """,
        )

    val rowRowRowYourBoat: Song =
        parseSong(
            title = "Row, Row, Row Your Boat",
            beatsPerMinute = 180,
            melody =
                """
                C3 C3 C2 D E3
                E2 D E2 F G6
                c c c G G G E E E C C C
                G2 F E2 D C6
                """,
        )

    val joyToTheWorld: Song =
        parseSong(
            title = "Joy to the World",
            beatsPerMinute = 66,
            melody =
                """
                c B0.75 A0.25 G1.5 F0.5 E D C1.5
                G0.5 A1.5 A0.5 B1.5 B0.5 c1.5
                c0.5 c0.5 B0.5 A0.5 G0.5 G0.75 F0.25 E0.5
                c0.5 c0.5 B0.5 A0.5 G0.5 G0.75 F0.25 E0.5
                E0.5 E0.5 E0.5 E0.5 E0.25 F0.25 G1.5
                F0.25 E0.25 D0.5 D0.5 D0.5 D0.25 E0.25 F1.5
                E0.25 D0.25 C0.5 c A0.5 G0.75 F0.25 E0.5 F0.5 E D C2
                """,
        )

    private val favorites =
        listOf(
            hotCrossBuns,
            maryHadALittleLamb,
            odeToJoy,
            jingleBells,
            oldMacDonald,
            amazingGrace,
            twinkleTwinkle,
            londonBridge,
            frereJacques,
            rowRowRowYourBoat,
            joyToTheWorld,
        )

    /** Every song, grouped by scale and with the ones that need fewest bells first. */
    val all: List<Song> =
        (favorites + ourOldNurseryRhymes + littleSongsOfLongAgo + theBabysOpera + theBabysBouquet + fingerPlays)
            .sortedWith(compareBy({ it.scale }, { it.bells.size }, { it.notes.size }))
}
