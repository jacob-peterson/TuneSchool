package io.github.jacobpeterson.tuneschool.model.songs

import io.github.jacobpeterson.tuneschool.model.Meter
import io.github.jacobpeterson.tuneschool.model.Song
import io.github.jacobpeterson.tuneschool.model.parseSong

/** Melodies from *The Baby's Opera*, by Walter Crane, 1877. */
internal val theBabysOpera: List<Song> =
    listOf(
        parseSong(
            title = "King Arthur",
            beatsPerMinute = 50,
            melody =
                """
                D0.5 E0.5 D0.5 C0.75 D0.25 E0.5 D0.5 C0.75 E0.25 F0.5 A0.5 G0.75 E0.25 D1.5 E0.5 F0.5
                A0.5 G0.75 E0.25 G0.5 E0.5 C0.75 G0.25 A0.5 c0.5 E0.75 D0.25 C1.5
                """,
            meter = Meter.TwoFour,
            pickup = 0.5,
            chords = "C C.Am Dm.C G7.C Dm.C Em.C F.C C",
        ),
        parseSong(
            title = "My Lady's Garden",
            beatsPerMinute = 100,
            melody =
                """
                C0.5 D0.5 E0.5 D F0.5 E C0.5 C1.5 E0.5 F0.5 G0.5 F A0.5 G E0.5 E F0.5 G A0.5 G c0.5 G
                F0.5 E F0.5 G0.5 A0.5 G0.5 F0.5 E0.5 D0.5 C2.5
                """,
            meter = Meter.SixEight,
            chords = "C.G7 C C.F C C C C.G7 C",
        ),
        parseSong(
            title = "St. Paul's Steeple",
            beatsPerMinute = 150,
            melody =
                """
                c B A G F E D C c A F D B G E C c B A G F E D C E F A D B c G E D C c B A G F E D C E F
                A D2 B2 c3
                """,
            meter = Meter.FourFour,
            pickup = 1.0,
            chords = "G7 Em.C F.G7 Em.C G7 Em.C F.G7 C C.G7 G7.Em C.Dm G7 C",
        ),
    )
