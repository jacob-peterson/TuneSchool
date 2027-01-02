package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.runtime.Composable

@Composable
internal actual fun ProfileButton(
    profile: Profile,
    onSwitchProfile: () -> Unit,
    opacity: Float,
) = PlainProfileButton(profile, onSwitchProfile, opacity)
