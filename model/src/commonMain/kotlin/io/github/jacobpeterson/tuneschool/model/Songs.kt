package io.github.jacobpeterson.tuneschool.model

/** The songs that come with the app. */
object Songs {
    val twinkleTwinkle: Song =
        parseSong(
            title = "Twinkle, Twinkle, Little Star",
            beatsPerMinute = 80,
            melody =
                """
                C C G G A A G2
                F F E E D D C2
                G G F F E E D2
                G G F F E E D2
                C C G G A A G2
                F F E E D D C2
                """,
        )
}
