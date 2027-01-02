package io.github.jacobpeterson.tuneschool.model.songs

import io.github.jacobpeterson.tuneschool.model.LessonGroup
import io.github.jacobpeterson.tuneschool.model.Meter
import io.github.jacobpeterson.tuneschool.model.exercise
import io.github.jacobpeterson.tuneschool.model.songToPass

/** Gallops, runs, rests, scales and a concert. */
internal val lastLessons: List<LessonGroup> =
    listOf(
        LessonGroup(
            name = "Gallop",
            idea = "Some beats split into three, like a horse galloping.",
            lessons =
                listOf(
                    exercise(
                        title = "Giddy-Up",
                        goal = "Long, short, long, short, like a horse.",
                        beatsPerMinute = 76,
                        melody =
                            """
                            C C0.5 C C0.5 E E0.5 E1.5 D D0.5 D D0.5 G G0.5 G1.5
                            E E0.5 E E0.5 F F0.5 F1.5 D D0.5 D D0.5 C3
                            """,
                        meter = Meter.SixEight,
                        chords = "C Am G7 C Am F G7 C",
                    ),
                    exercise(
                        title = "Three Little Steps",
                        goal = "Three quick steps fit in one galloping beat.",
                        beatsPerMinute = 72,
                        melody =
                            """
                            C0.5 D0.5 E0.5 E1.5 E0.5 F0.5 G0.5 G1.5 G0.5 F0.5 E0.5 D1.5 E0.5 D0.5 C0.5 C1.5
                            C0.5 D0.5 E0.5 E1.5 E0.5 F0.5 G0.5 G1.5 G0.5 G0.5 G0.5 F0.5 E0.5 D0.5 C3
                            """,
                        meter = Meter.SixEight,
                        chords = "C C G7 C Am C G7 C",
                    ),
                    exercise(
                        title = "Rocking Boat",
                        goal = "Rock from side to side, two big beats at a time.",
                        beatsPerMinute = 76,
                        melody =
                            """
                            C1.5 E1.5 G1.5 E1.5 F A0.5 G1.5 E3
                            F1.5 A1.5 G E0.5 C1.5 D E0.5 D1.5 C3
                            """,
                        meter = Meter.SixEight,
                        chords = "C C G7 C F C G7 C",
                    ),
                    exercise(
                        title = "Pony Ride",
                        goal = "Gallop over the jumps, up to high C and back.",
                        beatsPerMinute = 72,
                        melody =
                            """
                            C E0.5 G E0.5 C E0.5 G1.5 c G0.5 E G0.5 c3
                            c A0.5 F A0.5 G E0.5 C1.5 D F0.5 E D0.5 C3
                            """,
                        meter = Meter.SixEight,
                        chords = "C C C Am F C G7 C",
                    ),
                    songToPass(
                        title = "Row, Row, Row Your Boat",
                        goal = "Gallop gently down the stream. Merrily has three quick rings on each bell.",
                    ),
                ),
        ),
        LessonGroup(
            name = "Running Feet",
            idea = "Quick notes are small and light. Stay close to the bells.",
            lessons =
                listOf(
                    exercise(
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
                    exercise(
                        title = "Drummer Bells",
                        goal = "Four quick rings on one bell, like a drum roll.",
                        beatsPerMinute = 84,
                        melody =
                            """
                            C0.5 C0.5 C0.5 C0.5 E E G0.5 G0.5 G0.5 G0.5 E2
                            F0.5 F0.5 F0.5 F0.5 A A G0.5 G0.5 G0.5 G0.5 E2
                            c0.5 c0.5 c0.5 c0.5 A A G0.5 G0.5 G0.5 G0.5 E2
                            D0.5 D0.5 D0.5 D0.5 E D C4
                            """,
                        chords = "C C F C F C G7.Am C",
                    ),
                    exercise(
                        title = "Little Runs",
                        goal = "Run up four bells and stop on the fifth.",
                        beatsPerMinute = 76,
                        melody =
                            """
                            C0.5 D0.5 E0.5 F0.5 G2 G0.5 F0.5 E0.5 D0.5 C2
                            F0.5 G0.5 A0.5 B0.5 c2 c0.5 B0.5 A0.5 G0.5 F2
                            E0.5 F0.5 G0.5 A0.5 G E D0.5 E0.5 F0.5 G0.5 F D
                            G0.5 F0.5 E0.5 D0.5 E D C4
                            """,
                        chords = "C G7.C G7.C F C G7 G7.Am C",
                    ),
                    exercise(
                        title = "Quick March",
                        goal = "March on the beat and slip the quick notes in between.",
                        beatsPerMinute = 92,
                        melody =
                            """
                            C C D E0.5 F0.5 G E C2
                            D0.5 E0.5 F D2 E0.5 F0.5 G E2
                            C C D E0.5 F0.5 G A G E
                            F0.5 E0.5 D G D C4
                            """,
                        chords = "C.G7 C G7 C F.G7 C G7 C",
                    ),
                    songToPass(
                        title = "Yankee Doodle",
                        goal = "Quick feet and a steady march.",
                    ),
                ),
        ),
        LessonGroup(
            name = "Surprises",
            idea = "Rests can hide anywhere. Keep counting when it goes quiet.",
            lessons =
                listOf(
                    exercise(
                        title = "Freeze!",
                        goal = "Play, then freeze for three beats.",
                        beatsPerMinute = 92,
                        melody =
                            """
                            C C E E G - - -
                            E E G G c - - -
                            A A F F G - E -
                            D D G G C - - -
                            """,
                        chords = "C G7 C Am F C G7 C",
                    ),
                    exercise(
                        title = "Hiccups",
                        goal = "The rests keep moving around. Count through them.",
                        beatsPerMinute = 92,
                        melody =
                            """
                            C - E - G E C -
                            D - F - A F D -
                            G - G G - G E -
                            F - D - C4
                            """,
                        chords = "C C G7 Dm G7 C G7 C",
                    ),
                    exercise(
                        title = "Late for Lunch",
                        goal = "Miss the first beat on purpose, then hurry to catch up.",
                        beatsPerMinute = 84,
                        melody =
                            """
                            -0.5 C0.5 E G2 -0.5 C0.5 E G2
                            -0.5 D0.5 F A2 -0.5 D0.5 F A2
                            G G E E F F D D
                            -0.5 G0.5 F E D C4
                            """,
                        chords = "C C Dm Dm C Dm G7.Am C",
                    ),
                    exercise(
                        title = "Tiptoe, Pop!",
                        goal = "Tiptoe along, wait, and pop up to high C.",
                        beatsPerMinute = 80,
                        melody =
                            """
                            C D0.5 E D0.5 C1.5 G1.5 C D0.5 E F0.5 G3
                            F E0.5 D E0.5 F A0.5 G1.5 -1.5 c1.5 G E0.5 C1.5
                            """,
                        meter = Meter.SixEight,
                        chords = "C C Am C Dm G7 C C",
                    ),
                    songToPass(
                        title = "Pop Goes the Weasel",
                        goal = "Gallop along and get ready for the pop!",
                    ),
                ),
        ),
        LessonGroup(
            name = "The Whole Ladder",
            idea = "All eight bells in order make a scale.",
            lessons =
                listOf(
                    exercise(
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
                    exercise(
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
                    exercise(
                        title = "Down the Stairs",
                        goal = "Come all the way down from high C, with long and short steps.",
                        beatsPerMinute = 84,
                        melody =
                            """
                            c1.5 B0.5 A G F1.5 E0.5 D C
                            G A B2 c4
                            c1.5 B0.5 A G F1.5 E0.5 D C
                            G1.5 F0.5 E D C4
                            """,
                        chords = "C.F Dm G7 C F Dm G7.Am C",
                    ),
                    exercise(
                        title = "Four Quick Steps",
                        goal = "Take four quick steps, one bell higher each time.",
                        beatsPerMinute = 80,
                        melody =
                            """
                            C0.5 D0.5 E0.5 F0.5 E2 D0.5 E0.5 F0.5 G0.5 F2
                            E0.5 F0.5 G0.5 A0.5 G2 F0.5 G0.5 A0.5 B0.5 A2
                            G0.5 A0.5 B0.5 c0.5 B2 c0.5 B0.5 A0.5 G0.5 A G
                            F0.5 E0.5 D0.5 C0.5 D G C4
                            """,
                        chords = "C G7 C F G7 F G7 C",
                    ),
                    songToPass(
                        title = "Joy to the World",
                        goal = "It starts by coming down the whole ladder.",
                    ),
                ),
        ),
        LessonGroup(
            name = "Concert Time",
            idea = "You know every bell and every idea. Now put them together.",
            lessons =
                listOf(
                    exercise(
                        title = "The Bell Parade",
                        goal = "Steps, skips, leaps, rests and quick notes: you know them all.",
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
                    exercise(
                        title = "Fast Hands",
                        goal = "Keep low notes and high notes going at the same time.",
                        beatsPerMinute = 96,
                        melody =
                            """
                            C G0.5 G0.5 E G C G0.5 G0.5 E2
                            D A0.5 A0.5 F A D A0.5 A0.5 F2
                            E c0.5 c0.5 G c F A0.5 A0.5 c A
                            G B0.5 B0.5 G D C4
                            """,
                        chords = "C C Dm Dm C F G7 C",
                    ),
                    exercise(
                        title = "Tumbling Down",
                        goal = "Tumble down from high C, then race back up.",
                        beatsPerMinute = 100,
                        melody =
                            """
                            c c0.5 B0.5 A A G G0.5 F0.5 E E
                            F F0.5 E0.5 D D E G C2
                            c c0.5 B0.5 A A G G0.5 F0.5 E E
                            D0.5 E0.5 F0.5 G0.5 A B c4
                            """,
                        chords = "C.F C G7 C F C G7.F C",
                    ),
                    exercise(
                        title = "Dress Rehearsal",
                        goal = "Play it as if people are watching. Your concert is next.",
                        beatsPerMinute = 96,
                        melody =
                            """
                            C E G c c B A2
                            A0.5 G0.5 F E D E2 - C
                            D0.5 E0.5 F D A G2 - G
                            c0.5 B0.5 A G F E2 D2
                            C E G c A0.5 A0.5 A B B
                            c G E G C4
                            """,
                        chords = "C Am F.Am C Dm C F.G7 C.G7 C F.G7 C C",
                    ),
                    songToPass(
                        title = "Can-Can",
                        goal = "This is your concert! Play the whole dance and take a bow.",
                    ),
                ),
        ),
    )
