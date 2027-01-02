package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.jacobpeterson.tuneschool.model.Bell
import io.github.jacobpeterson.tuneschool.model.Song
import io.github.jacobpeterson.tuneschool.model.difficulty
import io.github.jacobpeterson.tuneschool.ui.stage.drawBell
import io.github.jacobpeterson.tuneschool.ui.theme.LocalBellColors

private const val LOCKED_ALPHA = 0.5f

/** A [song] to pick, with its best [stars] and an [action] in the corner. */
@Composable
internal fun SongCard(
    song: Song,
    stars: EarnedStars?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    title: String = song.title,
    isLocked: Boolean = false,
    border: BorderStroke? = null,
    action: @Composable () -> Unit,
) {
    val difficulty = remember(song) { song.difficulty }
    val colors = CardDefaults.cardColors()
    Card(
        onClick,
        modifier.alpha(if (isLocked) LOCKED_ALPHA else 1f),
        enabled = !isLocked,
        colors =
            colors.copy(
                disabledContainerColor = colors.containerColor,
                disabledContentColor = colors.contentColor,
            ),
        border = border,
    ) {
        Row(Modifier.padding(start = 12.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                DifficultyIcon(difficulty, Modifier.size(56.dp))
                if (stars != null) StarRow(stars, starSize = 18.dp)
            }
            Column(Modifier.padding(start = 12.dp, top = 4.dp, bottom = 16.dp)) {
                Row(Modifier.height(48.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        title,
                        Modifier.weight(1f),
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        autoSize = TextAutoSize.StepBased(minFontSize = 12.sp, maxFontSize = 22.sp),
                    )
                    action()
                }
                BellRow(song.bells)
            }
        }
    }
}

/** The whole bell set in miniature, with the [needed] bells lit. */
@Composable
private fun BellRow(needed: List<Bell>) {
    val colors = LocalBellColors.current
    Canvas(Modifier.width(224.dp).height(24.dp)) {
        val lane = size.width / Bell.entries.size
        Bell.entries.forEach { bell ->
            val color = if (bell in needed) colors[bell] else colors[bell].copy(alpha = 0.15f)
            drawBell(Offset(lane * (bell.ordinal + 0.5f), size.height / 2), size.height, color)
        }
    }
}
