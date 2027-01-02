package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.jacobpeterson.tuneschool.model.LessonGroup
import io.github.jacobpeterson.tuneschool.model.Lessons
import io.github.jacobpeterson.tuneschool.model.Song

/** Where the lesson to do next is in the list, with the heading of its group or the lesson before it on top. */
internal val LessonPath.currentItem: Int
    get() {
        val headingsBefore = groups.indexOfFirst { current in it.lessons }
        return lessons.indexOf(current) + headingsBefore
    }

/** The lessons on the [path] in their groups, each locked until the one before it is passed. */
@Composable
internal fun LessonPathScreen(
    profile: Profile,
    path: LessonPath,
    onPlay: (Song) -> Unit,
    onOpenSettings: () -> Unit,
    onSwitchProfile: () -> Unit,
    listState: LazyListState,
    barHeight: Dp,
) {
    val lessonsLayer = rememberGraphicsLayer()
    Scaffold(
        topBar = {
            Row(
                Modifier.toolbar(lessonsLayer).padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Lessons", Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineLarge)
                    Text("${path.passedCount} of ${path.lessons.size} passed")
                }
                HeaderButton(HeaderAction.Settings, "Settings", onOpenSettings)
                ProfileButton(profile, onSwitchProfile)
            }
        },
        contentWindowInsets = WindowInsets(0),
    ) { padding ->
        LazyColumn(
            Modifier
                .fillMaxSize()
                .shownBehindToolbar(lessonsLayer)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)),
            state = listState,
            contentPadding =
                PaddingValues(
                    start = 16.dp,
                    top = padding.calculateTopPadding() + 6.dp,
                    end = 16.dp,
                    bottom = barHeight + 6.dp,
                ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            path.groups.forEach { group ->
                item(key = "Group: ${group.name}") {
                    GroupHeading(group, bookName = Lessons.books.find { it.groups.first() == group }?.name)
                }
                items(group.lessons, key = { it.title }) { lesson ->
                    val isOpen = path.isOpen(lesson)
                    SongCard(
                        lesson,
                        stars = null,
                        onClick = { onPlay(lesson) },
                        Modifier.fillMaxWidth(),
                        title = "${path.numberOf(lesson)}. ${lesson.title}",
                        isLocked = !isOpen,
                        border =
                            BorderStroke(2.dp, MaterialTheme.colorScheme.primary).takeIf { lesson == group.song },
                    ) { LessonMark(isOpen, isPassed = path.isPassed(lesson)) }
                }
            }
        }
    }
}

@Composable
private fun GroupHeading(
    group: LessonGroup,
    bookName: String?,
) = Column(Modifier.padding(top = 20.dp)) {
    if (bookName != null) {
        Text(
            bookName,
            Modifier.padding(bottom = 12.dp).semantics { heading() },
            style = MaterialTheme.typography.headlineMedium,
        )
    }
    Text(
        group.name,
        Modifier.semantics { heading() },
        color = MaterialTheme.colorScheme.primary,
        style = MaterialTheme.typography.titleLarge,
    )
    Text(group.idea)
}

@Composable
private fun LessonMark(
    isOpen: Boolean,
    isPassed: Boolean,
) = Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
    when {
        !isOpen -> Icon(Icons.Lock, contentDescription = "Locked")
        isPassed -> Icon(Icons.Check, contentDescription = "Passed", tint = MaterialTheme.colorScheme.primary)
    }
}
