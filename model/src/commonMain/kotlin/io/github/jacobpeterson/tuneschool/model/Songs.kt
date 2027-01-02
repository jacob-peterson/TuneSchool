package io.github.jacobpeterson.tuneschool.model

import io.github.jacobpeterson.tuneschool.model.songs.christmasSongs
import io.github.jacobpeterson.tuneschool.model.songs.classicalPieces
import io.github.jacobpeterson.tuneschool.model.songs.famousTunes
import io.github.jacobpeterson.tuneschool.model.songs.fingerPlays
import io.github.jacobpeterson.tuneschool.model.songs.hymns
import io.github.jacobpeterson.tuneschool.model.songs.lessons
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
            meter = Meter.FourFour,
            chords = "C C C.G7 C",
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
            meter = Meter.FourFour,
            chords = "C C G7 C C C G7 C",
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
            meter = Meter.FourFour,
            chords = "C G7 C G7 C G7 C G7.C G7.C G7.C G7.Am C.G7 C G7 C G7.C",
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
            meter = Meter.FourFour,
            chords = "C C C C F C D7 G7 C C C C F C G7 C",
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
            meter = Meter.FourFour,
            chords = "F Bb.F F.C7 F F Bb.F F.C7 F F F F F F Bb.F F.C7 F",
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
            meter = Meter.ThreeFour,
            pickup = 1.0,
            chords = "F F Bb F F F C7 C7 F F Bb F F C7 F",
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
            meter = Meter.FourFour,
            chords = "C F.C F.C G7.C C.F C.G7 C.F C.G7 C F.C F.C G7.C",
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
            meter = Meter.FourFour,
            chords = "C C G7 C C C G7 C",
        )

    val wheelsOnTheBus: Song =
        parseSong(
            title = "The Wheels on the Bus",
            beatsPerMinute = 100,
            melody =
                """
                C F F0.5 F0.5 F A c A F2
                G G G2 E D C
                C F F0.5 F0.5 F A c A F2
                G2 C2 F3
                C F F0.5 F0.5 F A c A F2
                G G G2 E D C
                C F F0.5 F0.5 F A c A F2
                G2 C2 F3
                """,
            meter = Meter.TwoFour,
            pickup = 1.0,
            chords =
                """
                F F F F C7 C7 C7 C7 F F F F C7 C7 F F
                F F F F C7 C7 C7 C7 F F F F C7 C7 F F
                """,
        )

    val grandOldFlag: Song =
        parseSong(
            title = "You're a Grand Old Flag",
            beatsPerMinute = 100,
            melody =
                """
                c0.5 A0.5
                F F F D0.5 C0.5 F0.5 G E0.5 F D0.5 C0.5
                F D0.5 C0.5 F D0.5 C0.5 E2.5 -0.5 C0.5 D0.5
                E F G1.5 C0.5 F G A1.5 F0.5
                G0.5 A F0.5 G0.5 A F0.5 G2.5 -0.5 c0.5 A0.5
                F F F D0.5 C0.5 F0.5 G E0.5 F E0.5 E0.5
                D F0.5 A0.5 D A G2.5 -0.5 C0.5 C0.5
                F1.5 E0.5 F A G1.5 F0.5 G E0.5 C0.5
                D0.5 F D0.5 F E F3.5
                """,
            meter = Meter.TwoFour,
            pickup = 1.0,
            chords =
                """
                F F F.C7 F F F C7 C7
                C7 C7 F.C7 F G7 G7 C C7
                F F F.C7 F Dm Dm Gm Gm.C7
                F F C7 C7 G7 Gm.C7 F F
                """,
        )

    val itsRaining: Song =
        parseSong(
            title = "It's Raining, It's Pouring",
            beatsPerMinute = 104,
            melody =
                """
                G
                G2 E F G2 E F
                G2 E A G2 E E
                F F D D F F D D
                G F E D E2 C G
                G2 E F G2 E F
                G2 E A G2 E E
                F F D D F F D D
                G F E D E2 C2
                """,
            meter = Meter.FourFour,
            pickup = 1.0,
            chords = "C C C C G7 G7 G7 C C C C C G7 G7 G7 C",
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
            meter = Meter.FourFour,
            chords = "C C C C C C C C",
        )

    val rowRowRowYourBoat: Song =
        parseSong(
            title = "Row, Row, Row Your Boat",
            beatsPerMinute = 90,
            melody =
                """
                C1.5 C1.5 C D0.5 E1.5
                E D0.5 E F0.5 G3
                c0.5 c0.5 c0.5 G0.5 G0.5 G0.5 E0.5 E0.5 E0.5 C0.5 C0.5 C0.5
                G F0.5 E D0.5 C3
                """,
            meter = Meter.SixEight,
            chords = "C C C C C C G7 C",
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
            meter = Meter.TwoFour,
            chords = "C C C.G7 C F G7 C C C C C C C G7 G7 C.F C C.G7 C",
        )

    /** The last line starts on high C, in place of the B flat that the bells do not have. */
    val happyBirthday: Song =
        parseSong(
            title = "Happy Birthday",
            beatsPerMinute = 100,
            melody =
                """
                C0.5 C0.5 D C F E2.167
                C0.5 C0.5 D C G F2.167
                C0.5 C0.5 c A F E D2
                c0.5 c0.5 A F G F3
                """,
            meter = Meter.ThreeFour,
            pickup = 1.0,
            chords = "F C7+0.167 C7 F+0.167 F Bb.C7+1 F.C7 F",
        )

    /** Tchaikovsky's dotted runs are played evenly here, and turn upwards where they would go below the lowest bell. */
    val nutcrackerMarch: Song =
        parseSong(
            title = "Nutcracker March",
            beatsPerMinute = 112,
            melody =
                """
                G G0.3333 G0.3333 G0.3334 A A B G A2
                G G0.3333 G0.3333 G0.3334 A A B G A2
                F0.5 G0.5 F0.5 E0.5 D0.5 C0.5 D0.5 G0.5 E0.5 F0.5 E0.5 D0.5 C0.5 E0.5 A0.5 c0.5
                B0.5 A0.5 B0.5 B0.5 c0.5 B0.5 A0.5 E0.5 F0.5 E0.5 D0.5 C0.5 G G
                G G0.3333 G0.3333 G0.3334 A A B G A2
                G G0.3333 G0.3333 G0.3334 A A B G A2
                F0.5 G0.5 F0.5 E0.5 D0.5 C0.5 D0.5 G0.5 E0.5 F0.5 E0.5 D0.5 C0.5 E0.5 A0.5 c0.5
                B0.5 A0.5 B0.5 B0.5 c0.5 B0.5 A0.5 E0.5 F0.5 E0.5 D0.5 C0.5 G G
                C4
                """,
            meter = Meter.FourFour,
            chords =
                """
                C.Am Em.Am C.Am Em.Am Dm.G7 C.Am E7.Am Dm.G7
                C.Am Em.Am C.Am Em.Am Dm.G7 C.Am E7.Am Dm.G7
                C
                """,
        )

    private val favorites =
        listOf(
            hotCrossBuns,
            maryHadALittleLamb,
            oldMacDonald,
            twinkleTwinkle,
            londonBridge,
            wheelsOnTheBus,
            grandOldFlag,
            itsRaining,
            frereJacques,
            rowRowRowYourBoat,
            happyBirthday,
        )

    private val classical =
        (
            listOf(
                odeToJoy,
                nutcrackerMarch,
            ) + classicalPieces
        ).map { it.copy(genre = Genre.Classical) }
    private val allHymns = (listOf(amazingGrace) + hymns).map { it.copy(genre = Genre.Hymn) }
    private val christmas =
        (listOf(jingleBells, joyToTheWorld) + christmasSongs).map { it.copy(genre = Genre.Christmas) }

    val all: List<Song> =
        (
            lessons + classical + allHymns + christmas + favorites + famousTunes + ourOldNurseryRhymes +
                littleSongsOfLongAgo +
                theBabysOpera +
                theBabysBouquet +
                fingerPlays
        ).easiestFirst()
}

/**
 * Puts lessons first, in the order they are taught.
 *
 * Classical pieces, hymns and Christmas songs follow, then other songs grouped by scale.
 *
 * Those that need fewest bells lead each group after the lessons.
 */
fun List<Song>.easiestFirst(): List<Song> {
    val (lessons, others) = partition { it.genre == Genre.Lesson }
    return lessons +
        others.sortedWith(
            compareBy({ it.genre?.ordinal ?: Genre.entries.size }, { it.scale }, { it.bells.size }, { it.notes.size }),
        )
}
