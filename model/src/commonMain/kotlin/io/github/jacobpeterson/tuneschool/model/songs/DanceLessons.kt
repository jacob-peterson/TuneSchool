package io.github.jacobpeterson.tuneschool.model.songs

import io.github.jacobpeterson.tuneschool.model.LessonGroup
import io.github.jacobpeterson.tuneschool.model.Meter
import io.github.jacobpeterson.tuneschool.model.exercise
import io.github.jacobpeterson.tuneschool.model.songToPass

/** Dotted rhythms, octaves, dances, whispers and a grand concert. */
internal val danceLessons: List<LessonGroup> =
    listOf(
        LessonGroup(
            name = "Stretch and Snap",
            idea = "Stretch the long note, then let the short one hurry in.",
            lessons =
                listOf(
                    exercise(
                        title = "Rubber Band",
                        goal = "Stretch for a beat and a half. Then snap to the next bell.",
                        beatsPerMinute = 92,
                        melody =
                            """
                            C1.5 D0.5 E G F1.5 E0.5 D2
                            E1.5 F0.5 G c A1.5 B0.5 c2
                            c1.5 B0.5 A F G1.5 F0.5 E C
                            D1.5 E0.5 D G C4
                            """,
                        chords = "C G7 C Am F C G7 C",
                    ),
                    exercise(
                        title = "Ribbon and Bow",
                        goal = "This time the short note is a skip away.",
                        beatsPerMinute = 96,
                        melody =
                            """
                            G1.5 E0.5 C E F1.5 D0.5 G2
                            A1.5 F0.5 G E D1.5 E0.5 D2
                            G1.5 E0.5 C E F1.5 A0.5 c2
                            B1.5 A0.5 G B c4
                            """,
                        chords = "C G7 F.C G7 C F G7 C",
                    ),
                    exercise(
                        title = "Paper Chains",
                        goal = "Four quick links, then a stretch and a snap.",
                        beatsPerMinute = 96,
                        melody =
                            """
                            E0.5 F0.5 G0.5 E0.5 F1.5 E0.5 D E D2
                            F0.5 G0.5 A0.5 F0.5 G1.5 F0.5 E F E2
                            c1.5 B0.5 A G A0.5 G0.5 F0.5 E0.5 D G
                            E1.5 D0.5 C D C4
                            """,
                        chords = "C.F Dm G7 C Am F.G7 C C",
                    ),
                    exercise(
                        title = "Snowball Fight",
                        goal = "Snap one from high C, and then throw four in a row.",
                        beatsPerMinute = 104,
                        melody =
                            """
                            c1.5 A0.5 G G F0.5 G0.5 A0.5 F0.5 G2
                            E1.5 F0.5 G C D0.5 E0.5 F0.5 D0.5 E2
                            c1.5 A0.5 G G A0.5 B0.5 c0.5 A0.5 B2
                            c G A F E D C2
                            """,
                        chords = "C G7 C G7.C F.C F.G7 C.F C",
                    ),
                    songToPass(
                        title = "Deck the Halls",
                        goal = "Stretch the first note of each line. The fa-la-las are quick.",
                    ),
                ),
        ),
        LessonGroup(
            name = "Top to Bottom",
            idea = "Low C and high C are as far apart as bells can be. Look, then leap.",
            lessons =
                listOf(
                    exercise(
                        title = "Floor to Ceiling",
                        goal = "Leap from low C to high C while the low one still rings.",
                        beatsPerMinute = 80,
                        melody =
                            """
                            C c C2 E G c2
                            C c A F G4
                            C c C2 F A c2
                            B G D G C4
                            """,
                        chords = "C C F G7 C F G7 C",
                    ),
                    exercise(
                        title = "Ready, Set, Leap",
                        goal = "Ring twice quickly, and then leap.",
                        beatsPerMinute = 84,
                        melody =
                            """
                            C0.5 C0.5 G2 E0.5 E0.5 c2 A0.5 F0.5 A2 G3
                            C0.5 C0.5 c2 B0.5 G0.5 B2 A0.5 F0.5 D B c3
                            E0.5 E0.5 c2 G0.5 E0.5 G2 F0.5 F0.5 A2 D3
                            C0.5 C0.5 c2 A0.5 F0.5 A2 G0.5 B0.5 D G C3
                            """,
                        meter = Meter.ThreeFour,
                        chords = "C Am F G7 C G7 Dm C Am C F G7 C F G7 C",
                    ),
                    exercise(
                        title = "Star Catcher",
                        goal = "Reach up for a star in every other measure.",
                        beatsPerMinute = 88,
                        melody =
                            """
                            C c2 B A G D B2 A G F
                            E c2 A F A G D G E3
                            C c2 A G E D A2 G F D
                            E G c F A c B G D C3
                            """,
                        meter = Meter.ThreeFour,
                        chords = "C G7 G7 F C F G7 C F Am Dm G7 C F G7 C",
                    ),
                    exercise(
                        title = "Rocking Cradle",
                        goal = "Two quick notes rock you up to each long one.",
                        beatsPerMinute = 88,
                        melody =
                            """
                            E0.5 G0.5 c2 B0.5 A0.5 G2 D0.5 F0.5 B2 A0.5 G0.5 E2
                            C0.5 E0.5 A2 G0.5 F0.5 D2 E0.5 C0.5 G D C3
                            C0.5 C0.5 c2 A0.5 F0.5 A2 D0.5 D0.5 B2 G0.5 D0.5 G2
                            E0.5 G0.5 c2 A0.5 c0.5 A2 G0.5 E0.5 D G C3
                            """,
                        meter = Meter.ThreeFour,
                        chords = "C G7 G7 Am Am G7 C F C F G7 G7 C F G7 C",
                    ),
                    songToPass(
                        title = "Brahms' Lullaby",
                        goal = "Play it softly. The biggest leap comes in the second half.",
                    ),
                ),
        ),
        LessonGroup(
            name = "Dancing Shoes",
            idea = "A dance mixes quick runs with steady steps. Run, then land.",
            lessons =
                listOf(
                    exercise(
                        title = "Curtsy",
                        goal = "One high step, and then two low ones.",
                        beatsPerMinute = 92,
                        melody =
                            """
                            G C C A C C F E0.5 D0.5 C D3
                            G C C A C C D E0.5 F0.5 D C3
                            c G G A F F G F0.5 E0.5 D E3
                            c G G A F F E D0.5 E0.5 D C3
                            """,
                        meter = Meter.ThreeFour,
                        chords = "C Am F G7 C F G7 C C F G7 C C F Am C",
                    ),
                    exercise(
                        title = "Staircase Dance",
                        goal = "Run up four stairs and land on the fifth.",
                        beatsPerMinute = 92,
                        melody =
                            """
                            C0.5 D0.5 E0.5 F0.5 G G2 E D0.5 E0.5 F0.5 G0.5 A A2 F
                            E0.5 F0.5 G0.5 A0.5 B B2 G A B G c3
                            c0.5 B0.5 A0.5 G0.5 F A2 F B0.5 A0.5 G0.5 F0.5 E G2 E
                            A0.5 G0.5 F0.5 E0.5 D F2 D E D G C3
                            """,
                        meter = Meter.ThreeFour,
                        chords = "C C Dm F C G7 F C F Dm G7 C Dm G7 C C",
                    ),
                    exercise(
                        title = "Twirl and Bow",
                        goal = "Twirl around one bell, run down and bow.",
                        beatsPerMinute = 96,
                        melody =
                            """
                            E F0.5 E0.5 D0.5 C0.5 D2 G F G0.5 F0.5 E0.5 D0.5 E2 C
                            A B0.5 A0.5 G0.5 F0.5 G2 E D E0.5 D0.5 C0.5 D0.5 C3
                            G A0.5 G0.5 F0.5 E0.5 F2 D E F0.5 E0.5 D0.5 C0.5 D2 G
                            c B0.5 A0.5 G0.5 F0.5 E2 G F0.5 E0.5 D0.5 E0.5 D C3
                            """,
                        meter = Meter.ThreeFour,
                        chords = "C G7 G7 C F C G7 C C G7 C G7 F C G7 C",
                    ),
                    exercise(
                        title = "Ballroom",
                        goal = "The runs and the steps trade places. Stay light on your feet.",
                        beatsPerMinute = 100,
                        melody =
                            """
                            c G0.5 A0.5 B c G E A F0.5 G0.5 A G3
                            F A0.5 G0.5 F E G C D0.5 E0.5 F0.5 D0.5 G E3
                            c G0.5 A0.5 B c G E A F0.5 G0.5 A G3
                            F0.5 G0.5 A0.5 B0.5 c A F D E0.5 F0.5 D G C3
                            """,
                        meter = Meter.ThreeFour,
                        chords = "C C F C G7 C G7 C F C F C F Dm G7 C",
                    ),
                    songToPass(
                        title = "Minuet in G",
                        goal = "Run up to the top and land with two steady steps.",
                    ),
                ),
        ),
        LessonGroup(
            name = "Back and Forth",
            idea = "Two neighbors take turns, as quick as a whisper.",
            lessons =
                listOf(
                    exercise(
                        title = "Whispering Neighbors",
                        goal = "Go back and forth between two bells. Then rest on a long one.",
                        beatsPerMinute = 92,
                        melody =
                            """
                            A0.5 G0.5 A0.5 G0.5 A E3 F0.5 E0.5 F0.5 E0.5 F D3
                            E0.5 D0.5 E0.5 D0.5 E C3 D E G A3
                            A0.5 G0.5 A0.5 G0.5 A c3 B0.5 A0.5 B0.5 A0.5 B G3
                            F0.5 E0.5 F0.5 E0.5 F E2 C D E G A3
                            """,
                        meter = Meter.ThreeFour,
                        chords = "Am C F G Am F G Am F Am G C F Am G Am",
                    ),
                    exercise(
                        title = "Humming Wings",
                        goal = "Hum between two bells, and then fly off to a third.",
                        beatsPerMinute = 96,
                        melody =
                            """
                            D0.5 E0.5 D0.5 E0.5 F A3 G0.5 A0.5 G0.5 F0.5 E D3
                            F0.5 G0.5 F0.5 G0.5 A c3 A0.5 G0.5 F0.5 E0.5 D D3
                            A0.5 c0.5 A0.5 c0.5 A G3 F0.5 A0.5 F0.5 A0.5 F E3
                            D0.5 E0.5 D0.5 E0.5 F A2 G F0.5 E0.5 F0.5 E0.5 C D3
                            """,
                        meter = Meter.ThreeFour,
                        chords = "Dm Am C Dm F C Dm Dm Am C Dm C Dm Am F Dm",
                    ),
                    exercise(
                        title = "Secret Letter",
                        goal = "Six quick notes in a row. Let your hands stay low and close.",
                        beatsPerMinute = 96,
                        melody =
                            """
                            A0.5 G0.5 A0.5 F0.5 G0.5 E0.5 F2 D E0.5 F0.5 G0.5 E0.5 F0.5 D0.5 E2 C
                            A0.5 G0.5 A0.5 F0.5 G0.5 E0.5 F2 A G0.5 F0.5 E0.5 G0.5 F0.5 E0.5 D3
                            F0.5 G0.5 A0.5 F0.5 c A3 E0.5 F0.5 G0.5 E0.5 A F3
                            D0.5 E0.5 F0.5 D0.5 G E2 A F0.5 E0.5 D0.5 F0.5 E D3
                            """,
                        meter = Meter.ThreeFour,
                        chords = "Dm Dm C C Dm F C Dm F Dm Am F Dm Am Dm Dm",
                    ),
                    exercise(
                        title = "Moth and Candle",
                        goal = "Flutter back and forth, and then circle the flame.",
                        beatsPerMinute = 100,
                        melody =
                            """
                            A0.5 G0.5 A0.5 G0.5 A0.5 F0.5 E2 C G0.5 F0.5 G0.5 F0.5 G0.5 E0.5 D3
                            F0.5 A0.5 c0.5 A0.5 F G0.5 E0.5 C0.5 E0.5 G A0.5 F0.5 G0.5 E0.5 F0.5 E0.5 D3
                            D0.5 F0.5 A0.5 F0.5 D C0.5 E0.5 G0.5 E0.5 C F0.5 G0.5 A0.5 G0.5 F E3
                            A0.5 G0.5 A0.5 G0.5 A0.5 F0.5 G0.5 F0.5 G0.5 F0.5 G0.5 E0.5 F0.5 E0.5 F0.5 E0.5 C D3
                            """,
                        meter = Meter.ThreeFour,
                        chords = "Dm Am C Dm F C Dm Dm Dm C Dm C Dm C F Dm",
                    ),
                    songToPass(
                        title = "Für Elise",
                        goal = "The whisper between A and G keeps coming back. You know it now.",
                    ),
                ),
        ),
        LessonGroup(
            name = "The Grand Concert",
            idea = "Patterns, gallops, leaps, runs and dances. Time to show them all.",
            lessons =
                listOf(
                    exercise(
                        title = "Tuning Up",
                        goal = "Long notes, a big leap, a stretch and a run.",
                        beatsPerMinute = 92,
                        melody =
                            """
                            C2 c2 G A0.5 G0.5 E2
                            F1.5 E0.5 D F G4
                            C2 c2 B A0.5 B0.5 G2
                            F0.5 E0.5 D0.5 E0.5 F D C4
                            """,
                        chords = "C C Dm G7 C G7 G7 C",
                    ),
                    exercise(
                        title = "Juggling Act",
                        goal = "Keep low, middle and high bells in the air.",
                        beatsPerMinute = 96,
                        melody =
                            """
                            C E0.5 C0.5 G E D F0.5 D0.5 A F
                            E G0.5 E0.5 c G A0.5 B0.5 c B2
                            c A0.5 c0.5 G E F D0.5 F0.5 E C
                            D0.5 E0.5 F0.5 G0.5 A B c4
                            """,
                        chords = "C Dm C F.G7 C G7.C G7.F C",
                    ),
                    exercise(
                        title = "Fireworks",
                        goal = "Shoot up to the sky and sparkle back down.",
                        beatsPerMinute = 96,
                        melody =
                            """
                            C0.5 E0.5 G0.5 c0.5 c2 B0.5 A0.5 G0.5 F0.5 E2
                            D0.5 F0.5 A0.5 c0.5 B2 A0.5 G0.5 F0.5 E0.5 D2
                            C0.5 E0.5 G0.5 c0.5 A2 F0.5 A0.5 c0.5 A0.5 G2
                            E0.5 F0.5 G0.5 E0.5 D G C4
                            """,
                        chords = "C G7.C G7 Dm Am F.G7 C.G7 C",
                    ),
                    exercise(
                        title = "Last Rehearsal",
                        goal = "Play it all the way through. The stage is waiting.",
                        beatsPerMinute = 104,
                        melody =
                            """
                            C C0.5 D0.5 E G c1.5 B0.5 A2
                            G G0.5 F0.5 E C D2 - D
                            E E0.5 F0.5 G c A1.5 B0.5 c2
                            B0.5 A0.5 G0.5 F0.5 E D C2 - C
                            F A F A G E G2
                            F0.5 E0.5 D0.5 C0.5 D G c c C2
                            """,
                        chords = "C F C G7 C F G7.Am C F C G7 C",
                    ),
                    songToPass(
                        title = "You're a Grand Old Flag",
                        goal = "The grand finale! March on stage, play it proudly and take a bow.",
                    ),
                ),
        ),
    )
