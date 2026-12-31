package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.jacobpeterson.tuneschool.player.Performance
import io.github.jacobpeterson.tuneschool.player.PlayerState
import io.github.jacobpeterson.tuneschool.player.Stars
import io.github.jacobpeterson.tuneschool.player.Timing
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

private const val DIGITS_IN_GROUP = 3
private val timeBetweenUpdates = 100.milliseconds

/** The points and streak so far, and how the last note went. */
@Composable
internal fun ScoreLine(
    performance: Performance,
    playing: PlayerState,
    best: BestScore?,
) {
    val score by
        produceState(performance.scoreAt(playing.position()), performance, playing) {
            do {
                value = performance.scoreAt(playing.position())
                delay(timeBetweenUpdates)
            } while (playing.isPlaying)
        }
    Row(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 8.dp), Arrangement.SpaceBetween) {
        val style = MaterialTheme.typography.titleMedium
        Text(score.points.grouped(), Modifier.weight(1f), fontWeight = FontWeight.Bold, style = style)
        Text(
            score.timings
                .lastOrNull()
                ?.label
                .orEmpty(),
            color = MaterialTheme.colorScheme.primary,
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

/** How a finished song went. */
@Composable
internal fun ResultCard(
    result: SongResult,
    modifier: Modifier = Modifier,
) = Surface(
    modifier.padding(16.dp).widthIn(max = 400.dp),
    shape = RoundedCornerShape(24.dp),
    color = MaterialTheme.colorScheme.surfaceContainerHighest,
) {
    Column(
        Modifier.padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val score = result.score
        StarRow(score.stars, starSize = 64.dp)
        Text(score.points.grouped(), style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
        if (result.isNewBest) {
            Text("New best!", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleLarge)
        }
        Text("${score.count(Timing.Perfect)} perfect, ${score.count(Timing.Good)} good")
        Text("${score.count(Timing.Missed)} missed")
        Text("Longest streak ${score.longestStreak}")
    }
}

/** Every star there is to earn, with [earned] of them lit. */
@Composable
internal fun StarRow(
    earned: Int,
    starSize: Dp,
    modifier: Modifier = Modifier,
) = Row(modifier.clearAndSetSemantics { contentDescription = "$earned of ${Stars.MOST} stars" }) {
    repeat(Stars.MOST) { i ->
        val lit = MaterialTheme.colorScheme.primary
        Icon(
            Icons.Star,
            contentDescription = null,
            Modifier.size(starSize),
            tint = if (i < earned) lit else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
        )
    }
}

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
