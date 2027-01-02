package io.github.jacobpeterson.tuneschool.player

import io.github.jacobpeterson.tuneschool.model.Bell
import io.github.jacobpeterson.tuneschool.model.Lessons
import io.github.jacobpeterson.tuneschool.model.Songs
import io.github.jacobpeterson.tuneschool.model.Strike
import io.github.jacobpeterson.tuneschool.model.difficulty
import io.github.jacobpeterson.tuneschool.model.parseSong
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

class PerformanceTest {
    private val song = parseSong("Test", beatsPerMinute = 60, melody = "C D E F G F E D C D")

    private fun perform(
        speed: Speed = Speed.Full,
        share: NoteShare = NoteShare.All,
        late: Duration = Duration.ZERO,
        skip: Set<Int> = emptySet(),
    ): Performance {
        val notes = song.notesToShow(share)
        val strikes = notes.filterIndexed { i, _ -> i !in skip }.map { Strike(it.bell, it.start + late) }
        return strikes.fold(Performance(song, notes, speed), Performance::strike)
    }

    @Test
    fun aFlawlessRunEarnsEveryPoint() {
        val score = perform().finalScore()

        assertEquals(10_000 + 2_500 * song.difficulty.ordinal, score.points)
        assertEquals(3, score.stars)
        assertEquals(song.notes.size, score.longestStreak)
        assertEquals(song.notes.size, score.count(Timing.Perfect))
    }

    /** How well one note is played when it is [late] and every other note is on time. */
    private fun timingWhen(
        late: Duration,
        speed: Speed = Speed.Full,
    ) = song.notes
        .foldIndexed(Performance(song, song.notes, speed)) { i, soFar, note ->
            soFar.strike(Strike(note.bell, note.start + if (i == 5) late else Duration.ZERO))
        }.finalScore()
        .timings[5]

    @Test
    fun timingDecidesHowMuchANoteEarns() {
        assertEquals(Timing.Perfect, timingWhen((-100).milliseconds))
        assertEquals(Timing.Good, timingWhen(200.milliseconds))
        assertEquals(Timing.Missed, timingWhen(400.milliseconds))
    }

    @Test
    fun thereIsMoreRoomToBeEarlyThanLate() {
        assertEquals(Timing.Perfect, timingWhen((-200).milliseconds))
        assertEquals(Timing.Good, timingWhen((-380).milliseconds))
        assertEquals(Timing.Missed, timingWhen((-450).milliseconds))
    }

    @Test
    fun aSlowerSongAllowsAsMuchRealTime() {
        assertEquals(Timing.Perfect, timingWhen(140.milliseconds))
        assertEquals(Timing.Good, timingWhen(140.milliseconds, Speed(50)))
    }

    @Test
    fun ringingSteadilyLateOrEarlyDoesNotCount() {
        for (speed in listOf(Speed(50), Speed.Full)) {
            for (late in listOf(240, 200, -140, -240)) {
                val score = perform(speed, late = late.milliseconds * speed.factor).finalScore()
                assertEquals(setOf(Timing.Perfect), score.timings.toSet())
            }
        }
    }

    @Test
    fun aDelayDoesNotMixUpQuickRepeats() {
        val quick = parseSong("Quick", beatsPerMinute = 200, melody = "C D E F F G G C C D D")
        val score =
            quick.notes
                .fold(Performance(quick, quick.notes, Speed.Full)) { soFar, note ->
                    soFar.strike(Strike(note.bell, note.start + 160.milliseconds))
                }.finalScore()

        assertEquals(quick.notes.size, score.count(Timing.Perfect))
    }

    @Test
    fun harderSettingsNeverScoreLess() {
        val bySpeed = Speed.choices.map { perform(speed = it).finalScore() }
        val byShare = NoteShare.entries.map { perform(share = it).finalScore() }

        for (scores in listOf(bySpeed, byShare)) {
            assertEquals(scores.map { it.points }.sorted(), scores.map { it.points })
            assertEquals(scores.map { it.stars }.sorted(), scores.map { it.stars })
        }
    }

    @Test
    fun aSlowerSongEarnsFewerPointsButAsManyStars() {
        val slow = perform(speed = Speed(60)).finalScore()

        assertEquals(3, slow.stars)
        assertTrue(slow.points < perform().finalScore().points)
    }

    @Test
    fun aMissEndsTheStreak() {
        val score = perform(skip = setOf(4)).finalScore()

        assertEquals(5, score.longestStreak)
        assertEquals(1, score.count(Timing.Missed))
        assertTrue(score.points < perform().finalScore().points)
    }

    @Test
    fun theWrongBellEndsTheStreak() {
        val score = perform().strike(Strike(Bell.B, 4.5.seconds)).finalScore()

        assertEquals(5, score.longestStreak)
        assertEquals(0, score.count(Timing.Missed))
    }

    @Test
    fun ringingBeforeTheFirstNoteIsFine() =
        assertEquals(perform().finalScore(), perform().strike(Strike(Bell.B, (-2).seconds)).finalScore())

    @Test
    fun aCloserStrikeTakesOverANote() {
        val early = Performance(song, song.notes, Speed.Full).strike(Strike(Bell.E, 1.75.seconds))
        assertEquals(Timing.Good, early.finalScore().timings[2])

        assertEquals(Timing.Perfect, early.strike(Strike(Bell.E, 2.seconds)).finalScore().timings[2])
    }

    @Test
    fun aBellThatRingsOnDoesNotEndTheStreak() =
        assertEquals(
            perform().finalScore(),
            song.notes
                .fold(Performance(song, song.notes, Speed.Full)) { soFar, note ->
                    val struck = soFar.strike(Strike(note.bell, note.start))
                    struck.strike(Strike(note.bell, note.start + 400.milliseconds))
                }.finalScore(),
        )

    @Test
    fun anUnsureStrikeOnlyCountsRightOnTime() {
        val silent = Performance(song, song.notes, Speed.Full)

        assertEquals(Timing.Perfect, silent.strike(Strike(Bell.D, 1.1.seconds), isSure = false).finalScore().timings[1])
        assertEquals(silent, silent.strike(Strike(Bell.D, 1.2.seconds), isSure = false))
        assertEquals(silent, silent.strike(Strike(Bell.B, 1.seconds), isSure = false))
    }

    @Test
    fun oneStrikeCountsForOnlyOneNote() {
        val quick = parseSong("Quick", beatsPerMinute = 300, melody = "C C")
        val once = Performance(quick, quick.notes, Speed.Full).strike(Strike(Bell.LowC, 90.milliseconds))

        assertEquals(listOf(Timing.Perfect, Timing.Missed), once.finalScore().timings)
        assertEquals(
            listOf(Timing.Perfect, Timing.Perfect),
            once.strike(Strike(Bell.LowC, 210.milliseconds)).finalScore().timings,
        )
    }

    @Test
    fun aNoteIsOnlyMissedOnceItsStrikeWouldHaveBeenHeard() {
        val silent = Performance(song, song.notes, Speed.Full)

        assertEquals(0, silent.scoreAt(500.milliseconds).count(Timing.Missed))
        assertEquals(1, silent.scoreAt(800.milliseconds).count(Timing.Missed))
    }

    @Test
    fun silenceEarnsNoStars() =
        assertEquals(0, Performance(song, song.notes, Speed.Full).finalScore().let { it.stars + it.points })

    @Test
    fun everySongCanEarnThreeStars() =
        (Lessons.all + Songs.all).forEach { song ->
            val performance =
                song.notes.fold(Performance(song, song.notes, Speed.Full)) { soFar, note ->
                    soFar.strike(Strike(note.bell, note.start))
                }
            assertEquals(3, performance.finalScore().stars, song.title)
        }
}
