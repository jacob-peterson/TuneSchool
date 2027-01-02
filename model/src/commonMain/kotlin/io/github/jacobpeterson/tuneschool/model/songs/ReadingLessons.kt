package io.github.jacobpeterson.tuneschool.model.songs

import io.github.jacobpeterson.tuneschool.model.LessonGroup
import io.github.jacobpeterson.tuneschool.model.Meter
import io.github.jacobpeterson.tuneschool.model.NoteView
import io.github.jacobpeterson.tuneschool.model.exercise
import io.github.jacobpeterson.tuneschool.model.songToPass

/** Bars, rests and skips, and then reading with no help at all. */
internal val readingLessons: List<LessonGroup> =
    listOf(
        LessonGroup(
            name = "Bars and Rests",
            idea = "Bar lines split the music into equal boxes. Rests are quiet beats.",
            lessons =
                listOf(
                    exercise(
                        title = "Boxes of Four",
                        goal = "Count four beats in every box.",
                        beatsPerMinute = 84,
                        melody =
                            """
                            C C E E G G E2
                            F F D D G2 G2
                            C E G E A A F2
                            G F E D C4
                            """,
                        chords = "C C Dm G7 C F G7.Am C",
                        view = NoteView.ColoredStaff,
                    ),
                    exercise(
                        title = "Boxes of Three",
                        goal = "Now every box has three beats, like a waltz.",
                        beatsPerMinute = 88,
                        melody =
                            """
                            C E G G2 E D F A G3
                            E G c A2 F G F D C3
                            c B A G2 E F E D G3
                            E F G A2 B c G D C3
                            """,
                        meter = Meter.ThreeFour,
                        chords = "C C Dm G7 C F G7 C F C Dm G7 C F C C",
                        view = NoteView.ColoredStaff,
                    ),
                    exercise(
                        title = "Squiggle Means Shh",
                        goal = "The squiggle is a rest. Stay quiet for one beat.",
                        beatsPerMinute = 84,
                        melody =
                            """
                            C D E - E F G -
                            A G F - E D - -
                            C D E - E F G -
                            A - B - c4
                            """,
                        chords = "C C F C Am C F.G7 C",
                        view = NoteView.ColoredStaff,
                    ),
                    exercise(
                        title = "The Little Hat",
                        goal = "A hat sitting on a line is a rest for two beats.",
                        beatsPerMinute = 84,
                        melody =
                            """
                            G2 -2 E2 -2
                            F G A B c2 -2
                            A2 -2 F2 -2
                            G F E D C4
                            """,
                        chords = "C Am G7.F C Am F G7.Am C",
                        view = NoteView.ColoredStaff,
                    ),
                    songToPass(
                        title = "Sleep, Baby, Sleep",
                        goal = "There is one rest near the end. Can you spot it?",
                        view = NoteView.ColoredStaff,
                    ),
                ),
        ),
        LessonGroup(
            name = "Steps and Skips",
            idea = "Line to space is a step. Line to line is a skip.",
            lessons =
                listOf(
                    exercise(
                        title = "Line to Line",
                        goal = "These notes skip from one line to another.",
                        beatsPerMinute = 80,
                        melody =
                            """
                            C E G E C2 E2
                            G B G E G4
                            C E G B c2 G2
                            E G E C C4
                            """,
                        chords = "C Am G7.C G7 C.G7 C C C",
                        view = NoteView.ColoredStaff,
                    ),
                    exercise(
                        title = "Space to Space",
                        goal = "These notes skip from one space to another.",
                        beatsPerMinute = 80,
                        melody =
                            """
                            F A c A F2 A2
                            D F A F D2 C2
                            F A c A c2 A2
                            A F D E F4
                            """,
                        chords = "F F Dm Bb.C7 F F Dm F",
                        view = NoteView.ColoredStaff,
                    ),
                    exercise(
                        title = "Same, Step or Skip",
                        goal = "Each note stays, steps or skips. Look before you ring.",
                        beatsPerMinute = 84,
                        melody =
                            """
                            C C D F E E F A
                            G G A c B2 G2
                            c c B G A A G E
                            F F D G C4
                            """,
                        chords = "C.G7 C.F C.F G7 C.G7 F.C G7 C",
                        view = NoteView.ColoredStaff,
                    ),
                    exercise(
                        title = "Mind the Gap",
                        goal = "The bigger the gap on the staff, the farther you reach.",
                        beatsPerMinute = 84,
                        melody =
                            """
                            C G C2 D A D2
                            E B E2 G c G2
                            C c G E F c A F
                            G D E G C4
                            """,
                        chords = "C Dm Am C C F G7.C C",
                        view = NoteView.ColoredStaff,
                    ),
                    songToPass(
                        title = "Love Divine, All Loves Excelling",
                        goal = "Mostly steps. Be ready for the jump up to G.",
                        view = NoteView.ColoredStaff,
                    ),
                ),
        ),
        LessonGroup(
            name = "Landmarks",
            idea = "The colors are gone. Find low C, G and high C first, and then count from there.",
            lessons =
                listOf(
                    exercise(
                        title = "Three Signposts",
                        goal = "Low C has its little line, G has the curl and high C is near the top.",
                        beatsPerMinute = 72,
                        melody =
                            """
                            C2 G2 c4
                            c2 G2 C4
                            C G c G C2 c2
                            G G c G C4
                            """,
                        chords = "C F C F C F C C",
                        view = NoteView.PlainStaff,
                    ),
                    exercise(
                        title = "Near Low C",
                        goal = "Everything is close to low C.",
                        beatsPerMinute = 76,
                        melody =
                            """
                            C D C2 D E C2
                            C D E D C4
                            E D C D E2 C2
                            D C D E C4
                            """,
                        chords = "C G7.C Am C Am C G7 C",
                        view = NoteView.PlainStaff,
                    ),
                    exercise(
                        title = "Near the Curl",
                        goal = "Start from G. Is the next note above it or below it?",
                        beatsPerMinute = 76,
                        melody =
                            """
                            G A G2 G F G2
                            G A B A G4
                            F G A G E2 G2
                            F G A B c4
                            """,
                        chords = "C G7 G7 C G7.F C G7.F C",
                        view = NoteView.PlainStaff,
                    ),
                    exercise(
                        title = "Near High C",
                        goal = "Start from high C and look down a step or two.",
                        beatsPerMinute = 76,
                        melody =
                            """
                            c B c2 c A c2
                            B c B A G4
                            A B c B A2 G2
                            A B c B c4
                            """,
                        chords = "C F G7 C Am F.C F C",
                        view = NoteView.PlainStaff,
                    ),
                    songToPass(
                        title = "The Farmer in the Dell",
                        goal = "It starts at low C and moves up the staff a little at a time.",
                        view = NoteView.PlainStaff,
                    ),
                ),
        ),
        LessonGroup(
            name = "Read Ahead",
            idea = "Good readers look at the next note while they ring this one.",
            lessons =
                listOf(
                    exercise(
                        title = "Two by Two",
                        goal = "The notes come in pairs of neighbors. Read two at a time.",
                        beatsPerMinute = 80,
                        melody =
                            """
                            C D F G E F A B
                            G A c B A2 G2
                            F G E F D E C D
                            E G F D C4
                            """,
                        chords = "C.G7 Am C F.C G7.C G7.F C.G7 C",
                        view = NoteView.PlainStaff,
                    ),
                    exercise(
                        title = "Spot the Twin",
                        goal = "The start comes back later with a new ending.",
                        beatsPerMinute = 80,
                        melody =
                            """
                            E G F A G2 E2
                            D F E C D2 G2
                            E G F A G2 c2
                            B A G B c4
                            """,
                        chords = "C.F C G7.C G7 C.F C G7 C",
                        view = NoteView.PlainStaff,
                    ),
                    exercise(
                        title = "No Peeking",
                        goal = "Keep your eyes on the staff and let your hand find the bells.",
                        beatsPerMinute = 84,
                        melody =
                            """
                            G E A F G2 C2
                            F D G E D4
                            c A B G A2 F2
                            E G D G C4
                            """,
                        chords = "C.F C G7.C G7 F.G7 F C.G7 C",
                        view = NoteView.PlainStaff,
                    ),
                    exercise(
                        title = "Quick Glance",
                        goal = "Read each pair of flags in one quick look.",
                        beatsPerMinute = 84,
                        melody =
                            """
                            C E0.5 F0.5 G E D F0.5 G0.5 A2
                            G c0.5 B0.5 A G F2 D2
                            E0.5 F0.5 G E C F0.5 G0.5 A F2
                            G F0.5 E0.5 D G C4
                            """,
                        chords = "C Dm C.F G7 C F G7 C",
                        view = NoteView.PlainStaff,
                    ),
                    songToPass(
                        title = "Up on the Housetop",
                        goal = "Keep looking ahead. Up, up, up!",
                        view = NoteView.PlainStaff,
                    ),
                ),
        ),
        LessonGroup(
            name = "The Reading Concert",
            idea = "You can read music! Now play it like a musician.",
            lessons =
                listOf(
                    exercise(
                        title = "First Look",
                        goal = "Musicians call this sight-reading: playing a tune you have never seen.",
                        beatsPerMinute = 84,
                        melody =
                            """
                            E D C G A G E2
                            F E D A G2 -2
                            c B A E F G A2
                            G E D B c4
                            """,
                        chords = "C Am Dm C Am G7.F C.G7 C",
                        view = NoteView.PlainStaff,
                    ),
                    exercise(
                        title = "Waltz on Paper",
                        goal = "Three beats in a box. Ring the first one a little louder.",
                        beatsPerMinute = 92,
                        melody =
                            """
                            E2 G c2 B A B c G3
                            F2 A G2 E D E F D3
                            E2 G c2 B A c A F3
                            G F E D2 G E D D C3
                            """,
                        meter = Meter.ThreeFour,
                        chords = "C Am F C F C Dm G7 C Am F G7 C G7 C C",
                        view = NoteView.PlainStaff,
                    ),
                    exercise(
                        title = "The Fine Print",
                        goal = "Dots, flags, rests and leaps. You know what they all mean.",
                        beatsPerMinute = 84,
                        melody =
                            """
                            C1.5 D0.5 E G c2 - G
                            A0.5 G0.5 F A2 G4
                            E1.5 F0.5 G c B2 - G
                            A0.5 F0.5 D G B c4
                            """,
                        chords = "C C F G7 C G7 Dm.G7 C",
                        view = NoteView.PlainStaff,
                    ),
                    exercise(
                        title = "The Music Stand",
                        goal = "One last practice. Sit up tall and read ahead.",
                        beatsPerMinute = 88,
                        melody =
                            """
                            C E D F E G F A
                            G1.5 A0.5 B G c2 - c
                            A0.5 B0.5 c A F G0.5 A0.5 B G2
                            E G F D C4
                            """,
                        chords = "C.G7 C.F G7 C F G7 C.G7 C",
                        view = NoteView.PlainStaff,
                    ),
                    songToPass(
                        title = "Spring",
                        goal = "Your reading concert! This is real music by Vivaldi, and you can read it.",
                        view = NoteView.PlainStaff,
                    ),
                ),
        ),
    )
