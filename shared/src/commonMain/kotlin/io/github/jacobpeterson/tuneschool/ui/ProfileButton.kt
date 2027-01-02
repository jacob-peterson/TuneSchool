package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

internal val ProfileButtonSize = 44.dp

internal val Profile.buttonLabel: String get() = "Profile: $name"

/** The animal of the [profile] on a button in the style of the platform. */
@Composable
internal expect fun ProfileButton(
    profile: Profile,
    onSwitchProfile: () -> Unit,
    opacity: Float = 1f,
)

@Composable
internal fun PlainProfileButton(
    profile: Profile,
    onSwitchProfile: () -> Unit,
    opacity: Float,
) = ProfilePicture(
    profile.animal,
    ProfileButtonSize,
    Modifier
        .alpha(opacity)
        .clip(CircleShape)
        .clickable(onClickLabel = "Switch profile", role = Role.Button, onClick = onSwitchProfile)
        .semantics { contentDescription = profile.buttonLabel },
)
