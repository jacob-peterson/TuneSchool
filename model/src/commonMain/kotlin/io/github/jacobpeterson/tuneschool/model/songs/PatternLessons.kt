package io.github.jacobpeterson.tuneschool.model.songs

import io.github.jacobpeterson.tuneschool.model.LessonGroup
import io.github.jacobpeterson.tuneschool.model.Meter
import io.github.jacobpeterson.tuneschool.model.exercise
import io.github.jacobpeterson.tuneschool.model.songToPass

/** Long lines, moving patterns, early gallops, marches and fast waltzes. */
internal val patternLessons: List<LessonGroup> =
    listOf(
        LessonGroup(
            name = "One Long Breath",
            idea = "Slow tunes need patience. Let each bell ring until its time is up.",
            lessons =
                listOf(
                    exercise(
                        title = "Slow Breathing",
                        goal = "Breathe in for one bell and out for the next.",
                        beatsPerMinute = 72,
                        melody =
                            """
                            E2 G2 A2 G2
                            F2 E2 D4
                            E2 G2 A2 c2
                            B2 G2 c4
                            """,
                        chords = "C F.C F.C G7 C F G7 C",
                    ),
                    exercise(
                        title = "Sailing Home",
                        goal = "Hold the first bell for three beats before you sail on.",
                        beatsPerMinute = 80,
                        melody =
                            """
                            C3 D E2 G2
                            A3 G E4
                            F3 E D2 F2
                            E2 D2 C4
                            """,
                        chords = "C C F C F G7 C.G7 C",
                    ),
                    exercise(
                        title = "Evening Bells",
                        goal = "Keep the walking notes as calm as the long ones.",
                        beatsPerMinute = 80,
                        melody =
                            """
                            G2 E F G2 c2
                            B A G F E4
                            F2 D E F2 A2
                            G F E D C4
                            """,
                        chords = "C C G7 C G7 F G7.Am C",
                    ),
                    exercise(
                        title = "Lanterns",
                        goal = "Climb slowly to high C and float back down.",
                        beatsPerMinute = 84,
                        melody =
                            """
                            E2 D C A2 G2
                            F G A B c4
                            c2 B A G2 E2
                            F E D G C4
                            """,
                        chords = "C.G7 F.C G7.F C F.G7 C G7 C",
                    ),
                    songToPass(
                        title = "Abide with Me",
                        goal = "Play each line as if it were one long breath.",
                    ),
                ),
        ),
        LessonGroup(
            name = "Patterns on the Move",
            idea = "Learn one small pattern. Then play it again from a new bell.",
            lessons =
                listOf(
                    exercise(
                        title = "Falling Steps",
                        goal = "Three steps down, again and again, each time one bell lower.",
                        beatsPerMinute = 80,
                        melody =
                            """
                            A2 G2 F2 E2
                            D2 C2 D2 E2
                            A G F2 G F E2
                            F E D2 F4
                            """,
                        chords = "F.C7 F.C7 Bb.F Bb.C7 F C7 Bb F",
                    ),
                    exercise(
                        title = "Zigzag Down",
                        goal = "Skip down, step up. The zigzag moves lower each time.",
                        beatsPerMinute = 84,
                        melody =
                            """
                            c A B G A F G E
                            F D E C D2 G2
                            c A B G A F G E
                            F D G B c4
                            """,
                        chords = "F.G7 F.C G7.C G7 F.G7 F.C G7 C",
                    ),
                    exercise(
                        title = "Turn and Go",
                        goal = "Walk down and turn back. Then flip it over and climb.",
                        beatsPerMinute = 84,
                        melody =
                            """
                            c B A B A G F G
                            F E D E D2 C2
                            C D E D E F G F
                            G A B A c4
                            """,
                        chords = "C.Am F.G7 Dm G7.C Am C.G7 G7 C",
                    ),
                    exercise(
                        title = "Over and Under",
                        goal = "Every pair of bells is a skip. Watch for the pair that goes up.",
                        beatsPerMinute = 80,
                        melody =
                            """
                            A F G E F D E C
                            D F E G F2 A2
                            c A G E F D C E
                            D F G E F4
                            """,
                        chords = "F.C7 Bb.C7 Bb.C7 F F.C7 Bb.C7 Bb.C7 F",
                    ),
                    songToPass(
                        title = "Pachelbel's Canon",
                        goal = "It starts with slow steps down. Then the same steps begin to dance.",
                    ),
                ),
        ),
        LessonGroup(
            name = "Early Gallop",
            idea = "A gallop can start early too, with one quick note before the big beat.",
            lessons =
                listOf(
                    exercise(
                        title = "Early Pony",
                        goal = "One quick G, and the pony is off.",
                        beatsPerMinute = 76,
                        melody =
                            """
                            G0.5
                            C C0.5 E E0.5 G1.5 E G0.5 F F0.5 D D0.5 E2.5 G0.5
                            C C0.5 E E0.5 G1.5 E G0.5 F D0.5 G D0.5 C2.5
                            """,
                        meter = Meter.SixEight,
                        pickup = 0.5,
                        chords = "C C G7 C Am C G7 C",
                    ),
                    exercise(
                        title = "Over the Hill",
                        goal = "Gallop up one side of the hill and down the other.",
                        beatsPerMinute = 76,
                        melody =
                            """
                            C0.5
                            C D0.5 E F0.5 G1.5 E E0.5 F E0.5 D E0.5 C2.5 C0.5
                            C D0.5 E F0.5 G1.5 A A0.5 G F0.5 E D0.5 C2.5
                            """,
                        meter = Meter.SixEight,
                        pickup = 0.5,
                        chords = "C C G7 C Am C G7 C",
                    ),
                    exercise(
                        title = "Rainy Window",
                        goal = "Drops slide down and then climb all the way to high C.",
                        beatsPerMinute = 80,
                        melody =
                            """
                            E0.5
                            E D0.5 C D0.5 E1.5 G1.5 F E0.5 D E0.5 F2.5 F0.5
                            G F0.5 E F0.5 G1.5 c1.5 B G0.5 A B0.5 c2.5
                            """,
                        meter = Meter.SixEight,
                        pickup = 0.5,
                        chords = "C C G7 F G7 C G7 C",
                    ),
                    exercise(
                        title = "Barrel Roll",
                        goal = "Roll down from high C. Each long note lands on the big beat.",
                        beatsPerMinute = 80,
                        melody =
                            """
                            G0.5
                            c G0.5 A F0.5 G1.5 E E0.5 F D0.5 E C0.5 D2.5 G0.5
                            c G0.5 A F0.5 G1.5 E C0.5 D E0.5 D G0.5 C2.5
                            """,
                        meter = Meter.SixEight,
                        pickup = 0.5,
                        chords = "F C F G7 F C G7 C",
                    ),
                    songToPass(
                        title = "Itsy Bitsy Spider",
                        goal = "Gallop up the spout, and start each line a little early.",
                    ),
                ),
        ),
        LessonGroup(
            name = "Marching Band",
            idea = "Count one, two, one, two. Left, right, left, right.",
            lessons =
                listOf(
                    exercise(
                        title = "Left, Right",
                        goal = "March in place and ring one bell for each foot.",
                        beatsPerMinute = 96,
                        melody =
                            """
                            C G C G E F G2
                            F D F D E D C2
                            C G C G E F G2
                            A G F D G B c2
                            """,
                        meter = Meter.TwoFour,
                        chords = "C C Am C Dm G7 C F C C Am C F Dm G7 C",
                    ),
                    exercise(
                        title = "Drum Major",
                        goal = "One long, two short, and then two steady steps.",
                        beatsPerMinute = 92,
                        melody =
                            """
                            C C0.5 C0.5 E E D D0.5 D0.5 G2
                            E E0.5 E0.5 G G F D C2
                            c c0.5 c0.5 G G A A0.5 A0.5 E2
                            F F0.5 F0.5 D D G G C2
                            """,
                        meter = Meter.TwoFour,
                        chords = "C Am G7 C Am C G7 C F C F C F Dm G7 C",
                    ),
                    exercise(
                        title = "Toy Soldiers",
                        goal = "Stop sharply on each rest, like a toy soldier.",
                        beatsPerMinute = 96,
                        melody =
                            """
                            G E G E F0.5 E0.5 D C -
                            A F A F G0.5 F0.5 E D -
                            G E G E F0.5 E0.5 D C2
                            A B c G F D C2
                            """,
                        meter = Meter.TwoFour,
                        chords = "C C G7 C Dm F C G7 C C G7 C F C G7 C",
                    ),
                    exercise(
                        title = "Parade Street",
                        goal = "Two quick steps start each march up the street.",
                        beatsPerMinute = 100,
                        melody =
                            """
                            C0.5 D0.5 E E G F0.5 E0.5 D D2
                            D0.5 E0.5 F F A G0.5 F0.5 E E2
                            C0.5 D0.5 E E G A0.5 B0.5 c A2
                            G E F D C G C2
                            """,
                        meter = Meter.TwoFour,
                        chords = "C C G7 Dm G7 F C Am C C Am F C G7 C C",
                    ),
                    songToPass(
                        title = "This Old Man",
                        goal = "Keep marching, even when the knick-knacks get quick.",
                    ),
                ),
        ),
        LessonGroup(
            name = "Swinging Threes",
            idea = "Fast waltzes feel like one big swing in every measure.",
            lessons =
                listOf(
                    exercise(
                        title = "Big Swings",
                        goal = "Swing on the first beat and step lightly on the third.",
                        beatsPerMinute = 120,
                        melody =
                            """
                            C2 G E2 G F2 A G3
                            F2 D E2 C D2 G C3
                            C2 G E2 G A2 c A3
                            G2 E F2 D G2 B c3
                            """,
                        meter = Meter.ThreeFour,
                        chords = "C C F C G7 C G7 C C C Am F C Dm G7 C",
                    ),
                    exercise(
                        title = "One, Two, Hold",
                        goal = "Three quick bells, and then one long one.",
                        beatsPerMinute = 120,
                        melody =
                            """
                            C E G A3 G E C D3
                            D F A B3 A F D G3
                            C E G c3 A F A G3
                            F E D G3 C E D C3
                            """,
                        meter = Meter.ThreeFour,
                        chords = "C F C G7 Dm G7 Dm G7 C Am F C G7 C Am C",
                    ),
                    exercise(
                        title = "Up in the Stands",
                        goal = "Start high, skip down and hold on.",
                        beatsPerMinute = 126,
                        melody =
                            """
                            c2 A G F E G3 E3
                            D2 E F E D G3 G3
                            c2 A G F E F3 A3
                            G A B c G E D3 C3
                            """,
                        meter = Meter.ThreeFour,
                        chords = "F C G7 C G7 Dm G7 C F C G7 F G7 C G7 C",
                    ),
                    exercise(
                        title = "Home Run",
                        goal = "Leap from the bottom to the top, and then run home.",
                        beatsPerMinute = 132,
                        melody =
                            """
                            C2 c B A G A3 F3
                            D2 B A G F G3 E3
                            C2 c B A G A3 c3
                            B2 G A2 B c3 C3
                            """,
                        meter = Meter.ThreeFour,
                        chords = "C G7 Am F G7 F G7 C F G7 F C G7 Am F C",
                    ),
                    songToPass(
                        title = "Take Me Out to the Ball Game",
                        goal = "Swing for the big leap at the start of each verse.",
                    ),
                ),
        ),
    )
