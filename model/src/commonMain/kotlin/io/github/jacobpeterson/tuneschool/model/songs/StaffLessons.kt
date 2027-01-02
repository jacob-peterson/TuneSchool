package io.github.jacobpeterson.tuneschool.model.songs

import io.github.jacobpeterson.tuneschool.model.LessonGroup
import io.github.jacobpeterson.tuneschool.model.Meter
import io.github.jacobpeterson.tuneschool.model.NoteView
import io.github.jacobpeterson.tuneschool.model.exercise
import io.github.jacobpeterson.tuneschool.model.songToPass

/** Where each bell is on the staff, and how long each shape of note rings. */
internal val staffLessons: List<LessonGroup> =
    listOf(
        LessonGroup(
            name = "Up the Staff",
            idea = "High notes sit high and low notes sit low. Ring each one as it reaches the yellow line.",
            lessons =
                listOf(
                    exercise(
                        title = "Climb the Staff",
                        goal = "The notes climb up the staff and come back down, one step at a time.",
                        beatsPerMinute = 72,
                        melody =
                            """
                            C2 D2 E2 F2
                            G2 A2 B2 c2
                            c2 B2 A2 G2
                            F E D2 C4
                            """,
                        chords = "C.G7 C.G7 C.F G7.C F.G7 F.C G7 C",
                        view = NoteView.LetteredStaff,
                    ),
                    exercise(
                        title = "The First Three",
                        goal = "C has its own little line. D hangs under the staff. E sits on the bottom line.",
                        beatsPerMinute = 76,
                        melody =
                            """
                            C C D D E E D2
                            C D E D C2 C2
                            E E D D C C D2
                            E D C D C4
                            """,
                        chords = "C.G7 C.G7 C F C.G7 C.G7 C C",
                        view = NoteView.LetteredStaff,
                    ),
                    exercise(
                        title = "Up to G",
                        goal = "Watch the notes step from line to space to line.",
                        beatsPerMinute = 76,
                        melody =
                            """
                            C D E F G4
                            G F E D C4
                            E F G F E2 C2
                            D E F D C4
                            """,
                        chords = "C C G7.C F C.G7 C G7 C",
                        view = NoteView.LetteredStaff,
                    ),
                    exercise(
                        title = "Over the Top",
                        goal = "These notes live in the top half. High C is in the space above B.",
                        beatsPerMinute = 76,
                        melody =
                            """
                            G2 A2 B2 c2
                            c B A G G4
                            G A B c c2 A2
                            F G A B c4
                            """,
                        chords = "C.F G7.C F C G7 F G7.F C",
                        view = NoteView.LetteredStaff,
                    ),
                    songToPass(
                        title = "Fairest Lord Jesus",
                        goal = "Read the letters, and notice where each note sits.",
                        view = NoteView.LetteredStaff,
                    ),
                ),
        ),
        LessonGroup(
            name = "Notes on Lines",
            idea = "E, G and B sit on lines. The line goes right through the middle of the note.",
            lessons =
                listOf(
                    exercise(
                        title = "Line by Line",
                        goal = "Every note here is on a line: E, G or B.",
                        beatsPerMinute = 72,
                        melody =
                            """
                            E2 G2 B4
                            B2 G2 E4
                            E G B2 B G E2
                            E G B G E4
                            """,
                        chords = "C G7 G7 C C.G7 G7.Am C.G7 C",
                        view = NoteView.LetteredStaff,
                    ),
                    exercise(
                        title = "The Bottom Line",
                        goal = "E is on the bottom line. Keep coming back to it.",
                        beatsPerMinute = 80,
                        melody =
                            """
                            E E E2 D E E2
                            E G E2 C E E2
                            E E G2 E E C2
                            D E D E C4
                            """,
                        chords = "C G7.Am C Am C Am G7 C",
                        view = NoteView.LetteredStaff,
                    ),
                    exercise(
                        title = "G Has a Curl",
                        goal = "The big swirly clef curls around one line. That line is G.",
                        beatsPerMinute = 80,
                        melody =
                            """
                            G4 F G2 F
                            G2 E2 G4
                            A G2 A G2 c2
                            B G A B c4
                            """,
                        chords = "C G7 C G7 F C G7.F C",
                        view = NoteView.LetteredStaff,
                    ),
                    exercise(
                        title = "Little Ledger",
                        goal = "Low C needs a little line of its own.",
                        beatsPerMinute = 80,
                        melody =
                            """
                            C2 G2 C2 E2
                            C G C G C4
                            C E C G C2 B2
                            C G E D C4
                            """,
                        chords = "C Am C F C F.G7 C C",
                        view = NoteView.LetteredStaff,
                    ),
                    songToPass(
                        title = "Jingle Bells",
                        goal = "It starts on the bottom line. Jingle on E!",
                        view = NoteView.LetteredStaff,
                    ),
                ),
        ),
        LessonGroup(
            name = "Notes in Spaces",
            idea = "F, A and high C sit in spaces, tucked between two lines.",
            lessons =
                listOf(
                    exercise(
                        title = "Space by Space",
                        goal = "Every note here is in a space: F, A or high C.",
                        beatsPerMinute = 72,
                        melody =
                            """
                            F2 A2 c4
                            c2 A2 F4
                            F A c2 c A F2
                            F A c A F4
                            """,
                        chords = "F C7 F Bb F F F F",
                        view = NoteView.LetteredStaff,
                    ),
                    exercise(
                        title = "Line, Space, Line",
                        goal = "Neighbors take turns: a line, a space, a line.",
                        beatsPerMinute = 80,
                        melody =
                            """
                            E F G2 G F E2
                            G A B2 B A G2
                            E F G A B c c2
                            c A G D C4
                            """,
                        chords = "C G7.C G7 G7 C G7.C F.G7 C",
                        view = NoteView.LetteredStaff,
                    ),
                    exercise(
                        title = "Hanging D",
                        goal = "D hangs just under the bottom line.",
                        beatsPerMinute = 80,
                        melody =
                            """
                            D2 E2 D2 F2
                            D E F E D2 G2
                            C D E D F2 D2
                            G D E D C4
                            """,
                        chords = "G7.C G7 Dm G7 C Dm G7.Am C",
                        view = NoteView.LetteredStaff,
                    ),
                    exercise(
                        title = "The Top Space",
                        goal = "High C is as high as your bells go.",
                        beatsPerMinute = 80,
                        melody =
                            """
                            c2 G2 c2 A2
                            c B c A G4
                            A2 c2 B2 G2
                            A B c B c4
                            """,
                        chords = "C Am F C F G7 F C",
                        view = NoteView.LetteredStaff,
                    ),
                    songToPass(
                        title = "It's Raining, It's Pouring",
                        goal = "Lines and spaces, all mixed up like puddles.",
                        view = NoteView.LetteredStaff,
                    ),
                ),
        ),
        LessonGroup(
            name = "Colors Only",
            idea = "The letters are gone, but the colors stay. Look at where each note sits.",
            lessons =
                listOf(
                    exercise(
                        title = "Color Steps",
                        goal = "No letters now. The notes still move in steps.",
                        beatsPerMinute = 76,
                        melody =
                            """
                            C D E2 D E F2
                            E F G2 F E D2
                            E F G A G2 E2
                            F E D G C4
                            """,
                        chords = "C G7 C G7 C C G7 C",
                        view = NoteView.ColoredStaff,
                    ),
                    exercise(
                        title = "Red Low, Red High",
                        goal = "Both Cs are red. Low C is under the staff and high C is inside it.",
                        beatsPerMinute = 76,
                        melody =
                            """
                            C2 c2 C C c2
                            c A G2 E D C2
                            C2 c2 B A G2
                            c G E G c2 C2
                            """,
                        chords = "C Am F.G7 C F G7 C C",
                        view = NoteView.ColoredStaff,
                    ),
                    exercise(
                        title = "Next-Door Colors",
                        goal = "Is the next note one step up or one step down?",
                        beatsPerMinute = 80,
                        melody =
                            """
                            G A G2 E F E2
                            B c B2 A4
                            G A G F E D E2
                            F E D B c4
                            """,
                        chords = "C Am G7 F G7 C G7 C",
                        view = NoteView.ColoredStaff,
                    ),
                    exercise(
                        title = "Rainbow Road",
                        goal = "All eight colors, from the bottom to the top.",
                        beatsPerMinute = 84,
                        melody =
                            """
                            C E G c B G E2
                            D F A c B2 G2
                            c B A G F E D2
                            C E D G C4
                            """,
                        chords = "C G7.C G7.F G7 F G7 C.G7 C",
                        view = NoteView.ColoredStaff,
                    ),
                    songToPass(
                        title = "Holy, Holy, Holy",
                        goal = "It climbs by skips: a line, another line, and another.",
                        view = NoteView.ColoredStaff,
                    ),
                ),
        ),
        LessonGroup(
            name = "Note Shapes",
            idea = "The shape of a note tells you how long it rings.",
            lessons =
                listOf(
                    exercise(
                        title = "Open or Filled?",
                        goal = "Filled notes last one beat. Open notes with a stem last two.",
                        beatsPerMinute = 80,
                        melody =
                            """
                            G G E2 F F D2
                            E F G A G2 G2
                            A A F2 G G E2
                            D E F D C2 C2
                            """,
                        chords = "C G7 C G7 F C G7 C",
                        view = NoteView.ColoredStaff,
                    ),
                    exercise(
                        title = "Round and Open",
                        goal = "An open note with no stem rings for four whole beats.",
                        beatsPerMinute = 76,
                        melody =
                            """
                            C4 E2 G2
                            c4 A2 F2
                            G4 E F G E
                            D2 G2 C4
                            """,
                        chords = "C C Am F G7 C G7 C",
                        view = NoteView.ColoredStaff,
                    ),
                    exercise(
                        title = "Little Flags",
                        goal = "Two notes with flags fit in one beat.",
                        beatsPerMinute = 76,
                        melody =
                            """
                            C0.5 D0.5 E C2 D0.5 E0.5 F D2
                            E0.5 F0.5 G E G A G F2
                            G0.5 F0.5 E G2 F0.5 E0.5 D F2
                            E D C0.5 D0.5 G C4
                            """,
                        chords = "C G7 C F C G7 C C",
                        view = NoteView.ColoredStaff,
                    ),
                    exercise(
                        title = "The Little Dot",
                        goal = "A dot makes a note half as long again.",
                        beatsPerMinute = 80,
                        melody =
                            """
                            G3 E F3 D
                            E1.5 F0.5 G2 D4
                            A3 F G3 E
                            D1.5 E0.5 D G C4
                            """,
                        chords = "C G7 C G7 F C G7 C",
                        view = NoteView.ColoredStaff,
                    ),
                    songToPass(
                        title = "London Bridge Is Falling Down",
                        goal = "Look for the dot on the very first note.",
                        view = NoteView.ColoredStaff,
                    ),
                ),
        ),
    )
