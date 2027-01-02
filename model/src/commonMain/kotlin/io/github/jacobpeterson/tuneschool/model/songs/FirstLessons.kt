package io.github.jacobpeterson.tuneschool.model.songs

import io.github.jacobpeterson.tuneschool.model.LessonGroup
import io.github.jacobpeterson.tuneschool.model.exercise
import io.github.jacobpeterson.tuneschool.model.songToPass

/** The steady beat, and the bells from C to G. */
internal val firstLessons: List<LessonGroup> =
    listOf(
        LessonGroup(
            name = "Keep the Beat",
            idea = "Music has a steady beat, like a clock or your footsteps.",
            lessons =
                listOf(
                    exercise(
                        title = "The First Bell",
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
                    exercise(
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
                    exercise(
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
                    exercise(
                        title = "Downstairs, Upstairs",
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
                    exercise(
                        title = "The Clock Tower",
                        goal = "Your first song! It has low C, high C and rests.",
                        beatsPerMinute = 84,
                        melody =
                            """
                            C C c2 C C c2
                            C C C C c4
                            c c C2 c c C2
                            c - c - C4
                            C C c2 C C c2
                            C - c - C2 c2
                            """,
                        chords = "C Am F C F C F C F C F C",
                    ),
                ),
        ),
        LessonGroup(
            name = "Big Jumps",
            idea = "Some bells are far apart. Look ahead and get your hand there early.",
            lessons =
                listOf(
                    exercise(
                        title = "The Big Jump",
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
                    exercise(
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
                    exercise(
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
                    exercise(
                        title = "Up the Hill",
                        goal = "Ride the chord from low C all the way up to high C.",
                        beatsPerMinute = 80,
                        melody =
                            """
                            C E G c c4
                            c G E C C4
                            C E G G c c G2
                            c G E E C4
                            """,
                        chords = "C F C F C C C C",
                    ),
                    exercise(
                        title = "Camp Wake-Up",
                        goal = "Wake up the whole camp with every jump you know.",
                        beatsPerMinute = 88,
                        melody =
                            """
                            C E G2 C E G2
                            G G E E C4
                            C E G c c2 G2
                            G E G E C4
                            G - G - E - E -
                            C E G c c4
                            """,
                        chords = "C C C F C C C F C Am C C",
                    ),
                ),
        ),
        LessonGroup(
            name = "Small Steps",
            idea = "Most tunes move to the bell next door.",
            lessons =
                listOf(
                    exercise(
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
                    exercise(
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
                    exercise(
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
                    exercise(
                        title = "Quick, Quick, Slow",
                        goal = "Two quick rings fit in one beat.",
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
                    songToPass(
                        title = "Hot Cross Buns",
                        goal = "Three bells, small steps and quick notes make a real song.",
                    ),
                ),
        ),
        LessonGroup(
            name = "Walk and Jump",
            idea = "Tunes walk along for a while, and then they jump.",
            lessons =
                listOf(
                    exercise(
                        title = "Over the Puddle",
                        goal = "Jump over the gap from E to G without slowing down.",
                        beatsPerMinute = 80,
                        melody =
                            """
                            E D C2 E G G2
                            E D C D E2 G2
                            G G E2 D D C2
                            E G E D C4
                            """,
                        chords = "C C Am C C G7.F C C",
                    ),
                    exercise(
                        title = "Three of a Kind",
                        goal = "Ring the same bell three times, then get ready to move.",
                        beatsPerMinute = 84,
                        melody =
                            """
                            E E E2 D D D2
                            E G G2 E E E2
                            D D D D E E E E
                            D D E D C4
                            """,
                        chords = "C G7 C Am G7 C G7.Am C",
                    ),
                    exercise(
                        title = "The Long Way Home",
                        goal = "Walk down and back up, and count two for the long notes.",
                        beatsPerMinute = 88,
                        melody =
                            """
                            E D C D E2 E2
                            D2 D2 E2 G2
                            G E D C D2 D2
                            E D E D C4
                            """,
                        chords = "C Am G7 C C.Dm G7 C C",
                    ),
                    exercise(
                        title = "Hopscotch",
                        goal = "Hop between the bells in a new order each time.",
                        beatsPerMinute = 84,
                        melody =
                            """
                            C E D G E2 C2
                            D G E2 D4
                            C E D G G2 E2
                            D E D D C4
                            """,
                        chords = "C.G7 C G7.C G7 C.G7 C G7 C",
                    ),
                    songToPass(
                        title = "Mary Had a Little Lamb",
                        goal = "Listen for the steps, and for the one jump up to G.",
                    ),
                ),
        ),
        LessonGroup(
            name = "Five in a Row",
            idea = "C, D, E, F and G make a ladder with no gaps.",
            lessons =
                listOf(
                    exercise(
                        title = "Meet F",
                        goal = "F sits between E and G. Step through it instead of jumping.",
                        beatsPerMinute = 80,
                        melody =
                            """
                            E F E2 E F G2
                            G F E F E4
                            E F G G F F E2
                            G F E D C4
                            """,
                        chords = "C C G7.C Am C F.C G7.Am C",
                    ),
                    exercise(
                        title = "Five in a Row",
                        goal = "Walk from C up to G without missing a bell.",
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
                    exercise(
                        title = "Down the Slide",
                        goal = "Slide down from G, one bell at a time.",
                        beatsPerMinute = 88,
                        melody =
                            """
                            G F E D C2 C2
                            G F E D E2 E2
                            F E D C D2 G2
                            G F E D C4
                            """,
                        chords = "C F G7.Am C Dm G7 G7.Am C",
                    ),
                    exercise(
                        title = "Wait, Then Climb",
                        goal = "Wait for one quiet beat, then climb to a long G.",
                        beatsPerMinute = 92,
                        melody =
                            """
                            - C E F G4
                            - C E F G4
                            G F E C E2 D2
                            E E D D C4
                            """,
                        chords = "C G7 C C G7.C Am.G7 C.G7 C",
                    ),
                    songToPass(
                        title = "When the Saints Go Marching In",
                        goal = "Feel the quiet beat before each climb.",
                    ),
                ),
        ),
    )
