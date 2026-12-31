package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

private val PictureSize = 104.dp

/** Asks who is playing, and is where profiles are added and changed. */
@Composable
internal fun ProfilesScreen(
    profiles: Profiles,
    onChoose: (Profile) -> Unit,
) {
    val all by profiles.all.collectAsStateWithLifecycle()
    var isEditing by rememberSaveable { mutableStateOf(false) }
    var isAdding by rememberSaveable { mutableStateOf(false) }
    var editedId by rememberSaveable { mutableStateOf<Int?>(null) }
    Surface(Modifier.fillMaxSize()) {
        Box(Modifier.safeDrawingPadding(), contentAlignment = Alignment.Center) {
            Column(
                Modifier.verticalScroll(rememberScrollState()).padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    if (isEditing) "Edit profiles" else "Who's playing?",
                    Modifier.semantics { heading() },
                    style = MaterialTheme.typography.headlineLarge,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    all.forEach { profile ->
                        ProfileTile(
                            profile.name,
                            onClick = { if (isEditing) editedId = profile.id else onChoose(profile) },
                        ) { ProfilePicture(profile.animal, PictureSize) }
                    }
                    ProfileTile("Add profile", onClick = { isAdding = true }) {
                        Box(
                            Modifier.size(PictureSize).border(2.dp, MaterialTheme.colorScheme.outline, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) { Icon(Icons.Add, contentDescription = null, Modifier.size(48.dp)) }
                    }
                }
                TextButton(onClick = { isEditing = !isEditing }) { Text(if (isEditing) "Done" else "Edit profiles") }
            }
        }
    }
    if (isAdding) {
        ProfileDialog(
            heading = "Add a profile",
            name = "",
            animal = Animal.entries.firstOrNull { animal -> all.none { it.animal == animal } } ?: Animal.Frog,
            onSave = { name, animal ->
                isAdding = false
                profiles.add(name, animal)
            },
            onCancel = { isAdding = false },
        )
    }
    all.find { it.id == editedId }?.let { profile ->
        ProfileEditor(profile, profiles, canDelete = all.size > 1, onClose = { editedId = null })
    }
}

@Composable
private fun ProfileEditor(
    profile: Profile,
    profiles: Profiles,
    canDelete: Boolean,
    onClose: () -> Unit,
) {
    var isDeleting by rememberSaveable { mutableStateOf(false) }
    if (isDeleting) {
        DeleteDialog(
            heading = "Delete ${profile.name}?",
            warning = "This deletes their stars, scores and favorites. You can't get them back.",
            onDelete = {
                onClose()
                profiles.delete(profile)
            },
            onCancel = { isDeleting = false },
        )
    } else {
        ProfileDialog(
            heading = "Edit profile",
            name = profile.name,
            animal = profile.animal,
            onSave = { name, animal ->
                onClose()
                profiles.change(profile.copy(name = name, animal = animal))
            },
            onCancel = onClose,
            onDelete = if (canDelete) ({ isDeleting = true }) else null,
        )
    }
}

@Composable
private fun ProfileTile(
    name: String,
    onClick: () -> Unit,
    picture: @Composable () -> Unit,
) = Column(
    Modifier
        .clip(RoundedCornerShape(16.dp))
        .clickable(role = Role.Button, onClick = onClick)
        .padding(8.dp)
        .width(PictureSize + 16.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
) {
    picture()
    Text(
        name,
        textAlign = TextAlign.Center,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        style = MaterialTheme.typography.titleMedium,
    )
}

@Composable
internal fun ProfilePicture(
    animal: Animal,
    size: Dp,
    modifier: Modifier = Modifier,
) = Box(
    modifier.size(size).background(MaterialTheme.colorScheme.surfaceContainerHighest, CircleShape),
    contentAlignment = Alignment.Center,
) { AnimalIcon(animal, contentDescription = null, Modifier.size(size * 0.7f)) }
