package io.github.jacobpeterson.tuneschool.model.songs

import io.github.jacobpeterson.tuneschool.model.LessonGroup
import io.github.jacobpeterson.tuneschool.model.Meter
import io.github.jacobpeterson.tuneschool.model.exercise
import io.github.jacobpeterson.tuneschool.model.songToPass

/** Pickups, waltzes, chords, minor tunes and repeats. */
internal val middleLessons: List<LessonGroup> =
    listOf(
        LessonGroup(
            name = "Before the Beat",
            idea = "Some tunes start early, just before the strong beat.",
            lessons =
                listOf(
                    exercise(
                        title = "One Before",
                        goal = "The first G comes early. Land on the strong beat after it.",
                        beatsPerMinute = 88,
                        melody =
                            """
                            G
                            C C C D E3 G
                            F F E D E3 G
                            C C C D E3 E
                            D D E D C3
                            """,
                        pickup = 1.0,
                        chords = "C C F.Am C F C G7.Am C",
                    ),
                    exercise(
                        title = "Two Before",
                        goal = "Two notes lead you to the strong beat.",
                        beatsPerMinute = 92,
                        melody =
                            """
                            C D
                            E2 E D C2 E F
                            G2 G F E2 C D
                            E2 G2 A2 G F
                            E2 D2 C2
                            """,
                        pickup = 2.0,
                        chords = "C Am G7 C C F.G7 C.G7 C",
                    ),
                    exercise(
                        title = "Ready, Set",
                        goal = "Two quick notes say ready, set. Then go!",
                        beatsPerMinute = 84,
                        melody =
                            """
                            C0.5 D0.5
                            E E E C0.5 D0.5 E2 - E0.5 F0.5
                            G G G E0.5 F0.5 G2 - G
                            A G F E D2 - C0.5 D0.5
                            E G D E C3
                            """,
                        pickup = 1.0,
                        chords = "C Am G7 C F G7 C.G7 C",
                    ),
                    exercise(
                        title = "Old Friends",
                        goal = "Start low, before the beat, and rise to high C.",
                        beatsPerMinute = 88,
                        melody =
                            """
                            C
                            F2 F A G2 F G
                            A2 F A c3 c
                            A2 F F G2 F G
                            A F D C F3
                            """,
                        pickup = 1.0,
                        chords = "F C7.Bb F C7 F C7.F Dm F",
                    ),
                    songToPass(
                        title = "Auld Lang Syne",
                        goal = "The first note comes before the beat. People sing this at New Year.",
                    ),
                ),
        ),
        LessonGroup(
            name = "Waltz Time",
            idea = "Count one, two, three. The first beat is the strong one.",
            lessons =
                listOf(
                    exercise(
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
                    exercise(
                        title = "Merry-Go-Round",
                        goal = "Long, short, long, short. Step lightly on three.",
                        beatsPerMinute = 104,
                        melody =
                            """
                            C2 E G2 E A2 F G3
                            F2 A G2 E D2 E D3
                            C2 E G2 E A2 c G3
                            F2 A G2 E D2 G C3
                            """,
                        meter = Meter.ThreeFour,
                        chords = "C C F C F C Dm G7 C C F C F C G7 C",
                    ),
                    exercise(
                        title = "Ice Skating",
                        goal = "Glide along in threes, then hold the long notes.",
                        beatsPerMinute = 104,
                        melody =
                            """
                            C D E F2 D E F G A2 F
                            G F E D2 G E D C D3
                            c2 A G2 E A2 F G2 E
                            F E D E F G E2 D C3
                            """,
                        meter = Meter.ThreeFour,
                        chords = "C G7 C F C G7 C G7 F C F C G7 C Am C",
                    ),
                    exercise(
                        title = "Three and One",
                        goal = "Count three, one. The tune starts on the last beat of the waltz.",
                        beatsPerMinute = 104,
                        melody =
                            """
                            C
                            F2 A c2 A G2 F G2 C
                            F2 A c2 A G2 G F2 C
                            D2 D F2 D C2 F A2 G
                            F2 A c2 A G2 G F2
                            """,
                        meter = Meter.ThreeFour,
                        pickup = 1.0,
                        chords = "F F C7 C7 F F C7 F Dm Bb F Dm F F C7 F",
                    ),
                    songToPass(
                        title = "Amazing Grace",
                        goal = "A slow waltz that starts before the beat.",
                    ),
                ),
        ),
        LessonGroup(
            name = "Broken Chords",
            idea = "Play the bells of a chord one at a time. They still sound like a family.",
            lessons =
                listOf(
                    exercise(
                        title = "Open and Close",
                        goal = "Go up three bells of a chord, and back down.",
                        beatsPerMinute = 92,
                        melody =
                            """
                            C E G E C2 C2
                            F A c A F2 F2
                            G B G D G2 G2
                            C E G E C4
                            """,
                        chords = "C Am F Dm G7 C C C",
                    ),
                    exercise(
                        title = "Rolling Hills",
                        goal = "Roll up the hills, and then roll down the other side.",
                        beatsPerMinute = 108,
                        melody =
                            """
                            C E G C E G F A c F A c
                            D G B D G B C E G c3
                            c G E c G E c A F c A F
                            B G D B G D C E G C3
                            """,
                        meter = Meter.ThreeFour,
                        chords = "C C F F G7 G7 C F C C F F G7 G7 C C",
                    ),
                    exercise(
                        title = "Music Box",
                        goal = "Turn the handle slowly and keep every note even.",
                        beatsPerMinute = 92,
                        melody =
                            """
                            c G E G c G E G
                            A F C F A2 F2
                            B G D G B2 G2
                            c G E D C4
                            """,
                        chords = "C C F Dm G7 G7 C C",
                    ),
                    exercise(
                        title = "Swing High",
                        goal = "Swing down from G and float back up.",
                        beatsPerMinute = 96,
                        melody =
                            """
                            G E C E G2 A2
                            G E D E D4
                            G E C E A2 G2
                            E D E D C4
                            """,
                        chords = "C G7.F C.Dm G7 C F.C Am C",
                    ),
                    songToPass(
                        title = "Morning Mood",
                        goal = "Grieg wrote this to sound like the sun coming up.",
                    ),
                ),
        ),
        LessonGroup(
            name = "Moonlight",
            idea = "Some tunes sound bright and some sound dark. The dark ones are called minor.",
            lessons =
                listOf(
                    exercise(
                        title = "Moonrise",
                        goal = "Home is D now. Listen to how dark it sounds.",
                        beatsPerMinute = 88,
                        melody =
                            """
                            D E F2 F E D2
                            D F A2 G F E2
                            F G A2 G F E2
                            D E F E D4
                            """,
                        chords = "Dm Dm Dm C Dm C Dm Dm",
                    ),
                    exercise(
                        title = "Owl in the Oak",
                        goal = "Home is A, up in the tree with the owl.",
                        beatsPerMinute = 88,
                        melody =
                            """
                            A c A2 E A E2
                            A B c B A2 A2
                            c B A2 G E G2
                            A B c B A4
                            """,
                        chords = "Am Am F Dm Am C F Am",
                    ),
                    exercise(
                        title = "Sunshine and Shadow",
                        goal = "C, E and G sound bright. D, F and A sound dark. Hear the switch.",
                        beatsPerMinute = 92,
                        melody =
                            """
                            C E G2 G E C2
                            D F A2 A F D2
                            C E G E D F A F
                            G F E D C4
                            """,
                        chords = "C C Dm Dm C Dm G7.Am C",
                    ),
                    exercise(
                        title = "Night Walk",
                        goal = "A waltz in the dark. Step softly.",
                        beatsPerMinute = 104,
                        melody =
                            """
                            A2 G F2 E D2 E F3
                            G2 F E2 D C2 E D3
                            A2 G F2 A c2 B A3
                            G2 F E2 G F2 E D3
                            """,
                        meter = Meter.ThreeFour,
                        chords = "Dm F Dm F C Am C Dm Am Dm C Dm C C Dm Dm",
                    ),
                    songToPass(
                        title = "Scarborough Fair",
                        goal = "A very old minor tune in waltz time.",
                    ),
                ),
        ),
        LessonGroup(
            name = "Copycats",
            idea = "Tunes love to repeat themselves. Spot the copy and it gets easier.",
            lessons =
                listOf(
                    exercise(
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
                    exercise(
                        title = "Climbing Copies",
                        goal = "The same shape starts one bell higher each time.",
                        beatsPerMinute = 96,
                        melody =
                            """
                            C D E2 D E F2
                            E F G2 F G A2
                            G A B2 c2 c2
                            G F E D C4
                            """,
                        chords = "C G7 C G7.F G7 C G7.Am C",
                    ),
                    exercise(
                        title = "Question and Answer",
                        goal = "The question ends up high. The answer comes home.",
                        beatsPerMinute = 92,
                        melody =
                            """
                            C E D F G4
                            G E F D C4
                            E G F A G4
                            c A G B c4
                            """,
                        chords = "C.Dm G7 C.G7 C C.F C F.G7 C",
                    ),
                    exercise(
                        title = "Quick Copies",
                        goal = "Hear it once, then play it again just the same.",
                        beatsPerMinute = 84,
                        melody =
                            """
                            C0.5 D0.5 E G2 C0.5 D0.5 E G2
                            G0.5 F0.5 E D2 G0.5 F0.5 E D2
                            E0.5 F0.5 G A G E0.5 F0.5 G A G
                            E D C2 E D C2
                            """,
                        chords = "C C G7 C.G7 C.F C.F Am C",
                    ),
                    songToPass(
                        title = "Frère Jacques",
                        goal = "Every line comes twice. Listen for the quick one.",
                    ),
                ),
        ),
    )
