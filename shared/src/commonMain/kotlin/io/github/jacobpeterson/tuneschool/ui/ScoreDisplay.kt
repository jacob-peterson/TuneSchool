package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.jacobpeterson.tuneschool.model.Song
import io.github.jacobpeterson.tuneschool.player.Performance
import io.github.jacobpeterson.tuneschool.player.PlayerState
import io.github.jacobpeterson.tuneschool.player.Stars
import io.github.jacobpeterson.tuneschool.player.Timing
import io.github.jacobpeterson.tuneschool.ui.theme.color
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

private const val DIGITS_IN_GROUP = 3
private val timeBetweenUpdates = 100.milliseconds

/** The points and streak so far, and how the last note went. */
@Composable
internal fun ScoreLine(
    performance: Performance,
    playing: PlayerState,
    mode: PlayMode,
    bests: SongBests?,
) {
    val level = (mode as? PlayMode.Perform)?.level ?: return
    val isLesson = performance.song.isLesson
    val best = bests?.get(level).takeUnless { isLesson }
    val score by
        produceState(performance.scoreAt(playing.position()), performance, playing) {
            do {
                value = performance.scoreAt(playing.position())
                delay(timeBetweenUpdates)
            } while (playing.isPlaying)
        }
    Row(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 8.dp), Arrangement.SpaceBetween) {
        val style = MaterialTheme.typography.titleMedium
        val soFar = if (isLesson) "${score.percentHit}% hit" else score.points.grouped()
        Text(soFar, Modifier.weight(1f), fontWeight = FontWeight.Bold, style = style)
        val lastTiming = score.timings.lastOrNull()
        Text(
            lastTiming?.label ?: if (isLesson) "$PERCENT_TO_PASS% to pass" else level.name,
            color = if (lastTiming == null && !isLesson) level.color else MaterialTheme.colorScheme.primary,
            style = style,
        )
        Text(
            if (score.timings.isEmpty() && best != null) "Best ${best.points.grouped()}" else "Streak ${score.streak}",
            Modifier.weight(1f),
            textAlign = TextAlign.End,
            style = style,
        )
    }
}

/** How a finished song or lesson went, with any [buttons] for what to do next. Passing a lesson is celebrated. */
@Composable
internal fun Result(
    result: PlayResult,
    buttons: @Composable () -> Unit = {},
) {
    val isPassed = result is LessonResult && result.isPassed
    ResultCard(result, if (isPassed) Modifier.popIn() else Modifier, buttons)
    if (isPassed) Confetti(Modifier.fillMaxSize())
}

@Composable
private fun ResultCard(
    result: PlayResult,
    modifier: Modifier,
    buttons: @Composable () -> Unit,
) = Surface(
    modifier.padding(16.dp).width(320.dp),
    shape = RoundedCornerShape(24.dp),
    color = MaterialTheme.colorScheme.surfaceContainerHighest,
) {
    Column(
        Modifier.verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        when (result) {
            is SongResult -> SongSummary(result)
            is LessonResult -> LessonSummary(result)
        }
        val score = result.score
        Text("${score.count(Timing.Perfect)} perfect, ${score.count(Timing.Good)} good")
        Text("${score.count(Timing.Missed)} missed")
        Text("Longest streak ${score.longestStreak}")
        buttons()
    }
}

@Composable
private fun SongSummary(result: SongResult) {
    StarRow(EarnedStars(result.score.stars, result.level), starSize = 64.dp)
    Text(result.level.name, color = result.level.color, style = MaterialTheme.typography.titleMedium)
    Text(
        result.score.points.grouped(),
        style = MaterialTheme.typography.displaySmall,
        fontWeight = FontWeight.Bold,
    )
    if (result.isNewBest) {
        Text("New best!", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleLarge)
    }
}

@Composable
private fun LessonSummary(result: LessonResult) {
    Text(
        if (result.isPassed) "You passed!" else "Not yet. Try again!",
        color = MaterialTheme.colorScheme.primary,
        style = MaterialTheme.typography.headlineSmall,
    )
    Text(
        "${result.score.percentHit}%",
        style = MaterialTheme.typography.displaySmall,
        fontWeight = FontWeight.Bold,
    )
    if (!result.isPassed) Text("Hit $PERCENT_TO_PASS% of the notes to pass")
}

/** Goes on to the next lesson after passing, or back to the start of this one. */
@Composable
internal fun LessonButtons(
    result: LessonResult,
    onRetry: () -> Unit,
    onNextLesson: (Song) -> Unit,
) {
    val next = remember(result) { LessonPath(emptySet()).after(result.lesson) }
    when {
        !result.isPassed -> {
            Button(onRetry) { Text("Try again") }
        }

        next == null -> {
            Text("You finished every lesson!", textAlign = TextAlign.Center)
            TextButton(onRetry) { Text("Play again") }
        }

        else -> {
            Button(onClick = { onNextLesson(next) }) { Text("Next lesson") }
            TextButton(onRetry) { Text("Play again") }
        }
    }
}

/** What to do in a lesson, shown until it starts. */
@Composable
internal fun GoalCard(
    goal: String,
    modifier: Modifier = Modifier,
) = Surface(
    modifier.padding(16.dp).width(320.dp),
    shape = RoundedCornerShape(24.dp),
    color = MaterialTheme.colorScheme.surfaceContainerHighest,
) {
    Text(goal, Modifier.padding(24.dp), style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
}

/** Every star there is to earn, with those [earned] lit in the color of their level. */
@Composable
internal fun StarRow(
    earned: EarnedStars,
    starSize: Dp,
    modifier: Modifier = Modifier,
) = Row(modifier.clearAndSetSemantics { contentDescription = earned.description }) {
    repeat(Stars.MOST) { i ->
        Icon(
            Icons.Star,
            contentDescription = null,
            Modifier.size(starSize),
            tint = if (i < earned.count) earned.level.color else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
        )
    }
}

private val EarnedStars.description: String
    get() = "$count of ${Stars.MOST} ${level.name.lowercase()} stars"

private val Timing.label: String
    get() =
        when (this) {
            Timing.Perfect -> "Perfect!"
            Timing.Good -> "Good"
            Timing.Missed -> "Missed"
        }

internal fun Int.grouped(): String =
    toString()
        .reversed()
        .chunked(DIGITS_IN_GROUP)
        .joinToString(",")
        .reversed()
