package io.github.jacobpeterson.tuneschool.model.songs

import io.github.jacobpeterson.tuneschool.model.LessonGroup
import io.github.jacobpeterson.tuneschool.model.exercise
import io.github.jacobpeterson.tuneschool.model.songToPass

/** The bells A and B, rhythms, leaps and a new home note. */
internal val earlyLessons: List<LessonGroup> =
    listOf(
        LessonGroup(
            name = "Meet A",
            idea = "A is one step above G. It makes a tune lift up before it comes home.",
            lessons =
                listOf(
                    exercise(
                        title = "Rain on the Roof",
                        goal = "Meet A, just above G.",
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
                    exercise(
                        title = "One Step Lower",
                        goal = "Play the same little turn again, one bell lower each time.",
                        beatsPerMinute = 84,
                        melody =
                            """
                            G A G2 F G F2
                            E F E2 D E D2
                            G A G F E F E D
                            C D E D C4
                            """,
                        chords = "C G7 C Dm G7 C Am C",
                    ),
                    exercise(
                        title = "Everything Twice",
                        goal = "Ring every bell twice before you move on.",
                        beatsPerMinute = 88,
                        melody =
                            """
                            C C E E G G A A
                            G G F F E4
                            F F A A G G E E
                            D D D D C4
                            """,
                        chords = "C G7.F G7 C F C G7 C",
                    ),
                    exercise(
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
                    songToPass(
                        title = "Twinkle, Twinkle, Little Star",
                        goal = "Six bells, two rings each, and one big jump at the start.",
                    ),
                ),
        ),
        LessonGroup(
            name = "Long and Short",
            idea = "Notes can be long or short. The mix is what makes a rhythm.",
            lessons =
                listOf(
                    exercise(
                        title = "Hold On",
                        goal = "Hold a note for three beats, then ring one.",
                        beatsPerMinute = 84,
                        melody =
                            """
                            E3 F G4
                            G3 F E4
                            E3 D C2 D2
                            E2 D2 C4
                            """,
                        chords = "C C G7 C Am C.G7 C.G7 C",
                    ),
                    exercise(
                        title = "Two for One",
                        goal = "Fit two quick notes into one beat.",
                        beatsPerMinute = 80,
                        melody =
                            """
                            E E F0.5 F0.5 G G0.5 G0.5 F E2
                            D D E0.5 E0.5 F F0.5 F0.5 E D2
                            C C D0.5 D0.5 E F F E0.5 E0.5 D
                            E E D0.5 D0.5 D C4
                            """,
                        chords = "C.G7 G7.C G7.C G7 C.G7 F.C Am.G7 C",
                    ),
                    exercise(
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
                    exercise(
                        title = "Long-Short Endings",
                        goal = "Listen for the long and short pair that ends each line.",
                        beatsPerMinute = 88,
                        melody =
                            """
                            C D E F E1.5 D0.5 D2
                            D E F G F1.5 E0.5 E2
                            G F E D E1.5 D0.5 C2
                            F E D D D1.5 C0.5 C2
                            """,
                        chords = "C Am.Dm G7 F.C G7.Am C G7 C",
                    ),
                    songToPass(
                        title = "Ode to Joy",
                        goal = "Beethoven's famous tune moves in steps, with long and short endings.",
                    ),
                ),
        ),
        LessonGroup(
            name = "A New Home",
            idea = "A tune can start and end on a new bell. Here, home is F.",
            lessons =
                listOf(
                    exercise(
                        title = "Do Re Mi Moves to F",
                        goal = "This is Do Re Mi again, starting from F.",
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
                    exercise(
                        title = "Down to Low C",
                        goal = "Drop from F to low C, and come back home.",
                        beatsPerMinute = 88,
                        melody =
                            """
                            F F C C F F C2
                            A A G G F4
                            F C F C F G A2
                            A G G C F4
                            """,
                        chords = "F F Dm.C7 F F Dm F.C7 F",
                    ),
                    exercise(
                        title = "Around the Barn",
                        goal = "Dip down to D and C, then find your way back to F.",
                        beatsPerMinute = 92,
                        melody =
                            """
                            F F D D C C C2
                            F F A A G G G2
                            A A F F D D C2
                            C C G G F4
                            """,
                        chords = "F.Bb C7 F C7 F Bb.F C7 F",
                    ),
                    exercise(
                        title = "Quick Chicks",
                        goal = "Two quick Cs lead up to F.",
                        beatsPerMinute = 84,
                        melody =
                            """
                            C0.5 C0.5 F F2 C0.5 C0.5 F F2
                            A0.5 A0.5 G F G A2 G2
                            C0.5 C0.5 F G A A0.5 A0.5 G F2
                            D0.5 D0.5 D C C F4
                            """,
                        chords = "F F Dm F.C7 F.C7 F Bb.C7 F",
                    ),
                    songToPass(
                        title = "Old MacDonald Had a Farm",
                        goal = "Home is F. Get ready for the quick notes in the middle.",
                    ),
                ),
        ),
        LessonGroup(
            name = "Giant Leaps",
            idea = "The bigger the leap, the sooner you move. Go while the last bell is still ringing.",
            lessons =
                listOf(
                    exercise(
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
                    exercise(
                        title = "Up the Tree",
                        goal = "Climb F, A and high C like branches.",
                        beatsPerMinute = 88,
                        melody =
                            """
                            F A c2 c A F2
                            F A c A F4
                            C F A2 c A G2
                            C F A F F4
                            """,
                        chords = "F F F Bb F F.C7 F F",
                    ),
                    exercise(
                        title = "Bouncing Ball",
                        goal = "Keep one bell in mind and bounce back to it.",
                        beatsPerMinute = 84,
                        melody =
                            """
                            C G C G E G E2
                            D A D A F A F2
                            E c E c G c G2
                            F D G2 C4
                            """,
                        chords = "C C Dm F Am C G7 C",
                    ),
                    exercise(
                        title = "Round and Round",
                        goal = "Quick notes and leaps together. Let the beat carry you.",
                        beatsPerMinute = 92,
                        melody =
                            """
                            F F0.5 F0.5 F A c2 A2
                            G G0.5 G0.5 G E C4
                            F F0.5 F0.5 F A c2 A2
                            G G C C F4
                            """,
                        chords = "F F C7 F Dm F C7 F",
                    ),
                    songToPass(
                        title = "The Wheels on the Bus",
                        goal = "Leap up to high C and back down as the wheels go round.",
                    ),
                ),
        ),
        LessonGroup(
            name = "Meet B",
            idea = "B is the last bell. It always wants to go up to high C.",
            lessons =
                listOf(
                    exercise(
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
                    exercise(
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
                    exercise(
                        title = "Leaning In",
                        goal = "Lean down one bell, then stand back up.",
                        beatsPerMinute = 84,
                        melody =
                            """
                            c B c2 c B A2
                            A G A2 A G E2
                            G A B G c2 B2
                            A2 B2 c4
                            """,
                        chords = "C Am F Am G7 C.G7 F.G7 C",
                    ),
                    exercise(
                        title = "Slow River",
                        goal = "Hold the long notes and let them flow into the short ones.",
                        beatsPerMinute = 80,
                        melody =
                            """
                            G1.5 E0.5 E2 A1.5 G0.5 G2
                            c1.5 B0.5 A2 G4
                            A1.5 B0.5 c2 B1.5 A0.5 G2
                            E1.5 D0.5 E D C4
                            """,
                        chords = "C F.C F C F G7 C C",
                    ),
                    songToPass(
                        title = "New World Largo",
                        goal = "A slow, peaceful tune by Dvořák. Take your time and let each bell ring.",
                    ),
                ),
        ),
    )
