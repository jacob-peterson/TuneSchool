package io.github.jacobpeterson.tuneschool.model.songs

import io.github.jacobpeterson.tuneschool.model.Genre
import io.github.jacobpeterson.tuneschool.model.Meter
import io.github.jacobpeterson.tuneschool.model.Song
import io.github.jacobpeterson.tuneschool.model.parseSong

/**
 * Short original exercises, in the order to learn them. Each adds one bell or one idea to those before it.
 *
 * The bells arrive in the order of the Prodigies course for colored bells: C, high C, G and E, then do-re-mi from C, F
 * and G. Rhythms follow the Kodály sequence, from a steady beat to rests, eighth notes, waltz time and dotted notes.
 */
internal val lessons: List<Song> =
    listOf(
        lesson(
            title = "Hello, C",
            goal = "Ring the red C bell and let it sing until the next one lands.",
            beatsPerMinute = 80,
            melody =
                """
                C2 C2 C2 C2
                C2 C2 C4
                C2 C2 C2 C2
                C2 C2 C4
                """,
            chords = "C F Am C C F Am C",
        ),
        lesson(
            title = "Steady as a Clock",
            goal = "Keep an even beat, like a clock: tick, tock, tick, tock.",
            beatsPerMinute = 80,
            melody =
                """
                C C C C C C C C
                C C C C C4
                C C C C C C C C
                C C C C C4
                """,
            chords = "C F Am C C F Am C",
        ),
        lesson(
            title = "Ring, Ring, Rest",
            goal = "Leave a quiet beat when no bell falls. Resting is part of the music.",
            beatsPerMinute = 80,
            melody =
                """
                C C C - C C C -
                C - C - C C C -
                C C C - C C C -
                C - C - C2 -2
                """,
            chords = "C F Am C C F Am C",
        ),
        lesson(
            title = "Low C, High C",
            goal = "Meet high C. It sounds like low C, only higher.",
            beatsPerMinute = 80,
            melody =
                """
                C C C2 c c c2
                C2 c2 C4
                c c c2 C C C2
                c2 C2 c4
                """,
            chords = "C F Am C F C Am C",
        ),
        lesson(
            title = "C and G",
            goal = "Meet G. Look ahead to see which bell comes next.",
            beatsPerMinute = 76,
            melody =
                """
                C C G G C C G2
                G G C C G G C2
                C C G G C C G2
                G G C C G2 C2
                """,
            chords = "C C.G7 G7.C G7.C C C.G7 G7.C G7.C",
        ),
        lesson(
            title = "Bugle Call",
            goal = "Meet E. C, E and G sound good together and make a chord.",
            beatsPerMinute = 76,
            melody =
                """
                C E G2 C E G2
                G E C2 G E C2
                C C E E G G E2
                G G E E C4
                """,
            chords = "C C C C C C G7.C C",
        ),
        lesson(
            title = "Cuckoo in the Tree",
            goal = "Sing like a cuckoo as you go from G down to E.",
            beatsPerMinute = 80,
            melody =
                """
                G E G E G G E2
                G E G E G E E2
                G G E E G G E2
                G E G E G2 E2
                """,
            chords = "C C C C C C C C",
        ),
        lesson(
            title = "Next-Door Neighbors",
            goal = "Meet D. It lives right beside C, so take a small step.",
            beatsPerMinute = 80,
            melody =
                """
                C C D D C C D2
                D D C C D D C2
                C D C D C C D2
                D C D C D2 C2
                """,
            chords = "C.G7 C.G7 G7.C G7.C C.G7 C.G7 G7.C G7.C",
        ),
        lesson(
            title = "Do Re Mi",
            goal = "Step up C, D, E and back down. Singers call them do, re, mi.",
            beatsPerMinute = 80,
            melody =
                """
                C D E2 E D C2
                C D E D C4
                C C D D E E D2
                E D C D C4
                """,
            chords = "C C.G7 C.G7 C C.G7 C.G7 C.G7 C",
        ),
        lesson(
            title = "Step or Skip?",
            goal = "Listen: C to D is a step. C to E skips over a bell.",
            beatsPerMinute = 80,
            melody =
                """
                C D E2 C E C2
                E D C2 E C E2
                C D E2 C E C2
                E D C E C4
                """,
            chords = "C C C.Am C C C C.Am C",
        ),
        lesson(
            title = "Quick, Quick, Slow",
            goal = "Two quick rings fit in one beat. Then try Hot Cross Buns.",
            beatsPerMinute = 72,
            melody =
                """
                C0.5 C0.5 C D0.5 D0.5 D E0.5 E0.5 E D2
                E0.5 E0.5 E D0.5 D0.5 D C0.5 C0.5 C C2
                C0.5 C0.5 C D0.5 D0.5 D E0.5 E0.5 E D2
                E0.5 E0.5 E D0.5 D0.5 D C4
                """,
            chords = "C.G7 C.G7 C.G7 C C.G7 C.G7 C.G7 C",
        ),
        lesson(
            title = "Rain on the Roof",
            goal = "Meet A, just above G. Then try Mary Had a Little Lamb.",
            beatsPerMinute = 80,
            melody =
                """
                G G A A G G E2
                G A G E G4
                A A G G E E G2
                G A G E E4
                """,
            chords = "C.F C C C F.C C C C",
        ),
        lesson(
            title = "Five Good Friends",
            goal = "Play C, D, E, G and A in one tune, and watch for the jump from E to G.",
            beatsPerMinute = 76,
            melody =
                """
                C D E G A G E2
                A G E D C4
                G G A A G E D2
                C D E D C4
                """,
            chords = "C F.C F.G7 C C.F C.G7 C.G7 C",
        ),
        lesson(
            title = "Do Re Mi Moves to F",
            goal = "Meet F. This is Do Re Mi again, starting from a new bell.",
            beatsPerMinute = 80,
            melody =
                """
                F G A2 A G F2
                F G A G F4
                F F G G A A G2
                A G F G F4
                """,
            chords = "F F.C7 F.C7 F F.C7 F.C7 F.C7 F",
        ),
        lesson(
            title = "Five in a Row",
            goal = "Walk from C up to G without missing a bell. Then try Ode to Joy.",
            beatsPerMinute = 80,
            melody =
                """
                C D E F G2 G2
                G F E D C2 C2
                C D E F G G G2
                G F E D C4
                """,
            chords = "C C G7 C C C G7 C",
        ),
        lesson(
            title = "Waltzing Bells",
            goal = "Count one, two, three, and feel the one. This is a waltz.",
            beatsPerMinute = 92,
            melody =
                """
                C E E D F F E G G G3
                G E E F D D E D D C3
                C E E D F F E G G G3
                G E E F D D E D D C3
                """,
            meter = Meter.ThreeFour,
            chords = "C G7 C C C G7 G7 C C G7 C C C G7 G7 C",
        ),
        lesson(
            title = "Echo, Echo",
            goal = "Play each tune twice, the second time softly like an echo.",
            beatsPerMinute = 80,
            melody =
                """
                C D E - C D E -
                E F G - E F G -
                G A G - G A G -
                E D C - E D C -
                """,
            chords = "C C C C C C C C",
        ),
        lesson(
            title = "Do Re Mi Moves to G",
            goal = "Meet B, the last new bell. Do Re Mi now starts from G.",
            beatsPerMinute = 80,
            melody =
                """
                G A B2 B A G2
                G A B A G4
                G G A A B B A2
                B A G A G4
                """,
            chords = "G G.D7 G.D7 G G.D7 G.D7 G.D7 G",
        ),
        lesson(
            title = "Almost Home",
            goal = "Hear how B wants to go up to high C, like going home.",
            beatsPerMinute = 80,
            melody =
                """
                G A B c c2 c2
                c B A G G2 G2
                G A B B c c c2
                A A B B c4
                """,
            chords = "G7 C F.G7 C G7 C F.G7 C",
        ),
        lesson(
            title = "Climb the Ladder",
            goal = "Play all eight bells in order, up to the top and back down.",
            beatsPerMinute = 80,
            melody =
                """
                C D E F G A B c
                c2 c2 c4
                c B A G F E D C
                C2 C2 C4
                """,
            chords = "C.F C.G7 F C C.F F.G7 F C",
        ),
        lesson(
            title = "Skipping Stones",
            goal = "Skip over a bell, step back and skip again.",
            beatsPerMinute = 72,
            melody =
                """
                C E D F E G F A
                G B A c c4
                c A B G A F G E
                F D E C C4
                """,
            chords = "C.Dm C.F G7.F C F.G7 F.C Dm.C C",
        ),
        lesson(
            title = "Giant Leaps",
            goal = "Each jump gets bigger. Look for the next bell before you move.",
            beatsPerMinute = 84,
            melody =
                """
                C2 E2 C2 F2
                C2 G2 C2 c2
                c2 G2 c2 F2
                c2 E2 C4
                """,
            chords = "C F C C C F C C",
        ),
        lesson(
            title = "Long and Short",
            goal = "Hold the long note, then ring a quick one just before the next beat.",
            beatsPerMinute = 76,
            melody =
                """
                C1.5 D0.5 E2 E1.5 F0.5 G2
                G1.5 F0.5 E D E D C2
                G1.5 A0.5 G E F1.5 G0.5 F D
                E1.5 D0.5 C D C4
                """,
            chords = "C C C.G7 C.G7 C G7 C.G7 C",
        ),
        lesson(
            title = "Running Feet",
            goal = "Run up two quick steps and land on the third.",
            beatsPerMinute = 72,
            melody =
                """
                C0.5 D0.5 E C0.5 D0.5 E E0.5 F0.5 G G2
                G0.5 A0.5 B G0.5 A0.5 B B0.5 B0.5 c c2
                c0.5 B0.5 A c0.5 B0.5 A A0.5 G0.5 F F2
                E0.5 F0.5 G E0.5 D0.5 C D0.5 D0.5 C C2
                """,
            chords = "C C G7 G7.C F F C G7.C",
        ),
        lesson(
            title = "The Bell Parade",
            goal = "Steps, skips, leaps, rests and quick notes: you know them all. Take a bow!",
            beatsPerMinute = 76,
            melody =
                """
                C E G - C E G -
                A0.5 A0.5 A G E F E D2
                C E G - C E G -
                A0.5 A0.5 A B B c4
                c B A2 A G F2
                F0.5 F0.5 F E C D E D2
                C E G - C E G -
                A0.5 A0.5 A B B c2 C2
                """,
            chords = "C C F.C F.G7 C C F.G7 C C.F C.F F.C G7 C C F.G7 C",
        ),
    ).mapIndexed { index, song -> song.copy(title = "${index + 1}. ${song.title}") }

private fun lesson(
    title: String,
    goal: String,
    beatsPerMinute: Int,
    melody: String,
    chords: String,
    meter: Meter = Meter.FourFour,
): Song = parseSong(title, beatsPerMinute, melody, meter, chords = chords).copy(genre = Genre.Lesson, goal = goal)
