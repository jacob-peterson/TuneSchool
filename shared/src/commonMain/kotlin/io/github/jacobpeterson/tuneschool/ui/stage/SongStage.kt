package io.github.jacobpeterson.tuneschool.ui.stage

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.jacobpeterson.tuneschool.model.Bell
import io.github.jacobpeterson.tuneschool.model.NoteView
import io.github.jacobpeterson.tuneschool.model.Strike
import io.github.jacobpeterson.tuneschool.player.NoteShare
import io.github.jacobpeterson.tuneschool.player.PlayerState

/** The song in the chosen [view]. Only falling bells can be [hiddenBells]. */
@Composable
internal fun SongStage(
    state: PlayerState,
    view: NoteView,
    noteShare: NoteShare,
    hiddenBells: Set<Bell>,
    strikes: List<Strike>?,
    modifier: Modifier = Modifier,
) = when (view) {
    NoteView.FallingBells -> {
        BellStage(state, noteShare, hiddenBells, modifier, strikes = strikes)
    }

    NoteView.LetteredStaff, NoteView.ColoredStaff, NoteView.PlainStaff -> {
        StaffStage(state, noteShare, view, modifier, strikes)
    }
}
