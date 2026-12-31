package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.jacobpeterson.tuneschool.shared.resources.Res
import io.github.jacobpeterson.tuneschool.shared.resources.chick
import io.github.jacobpeterson.tuneschool.shared.resources.dragon
import io.github.jacobpeterson.tuneschool.shared.resources.elephant
import io.github.jacobpeterson.tuneschool.shared.resources.fox
import io.github.jacobpeterson.tuneschool.shared.resources.frog
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

internal enum class Animal(
    val picture: DrawableResource,
) {
    Frog(Res.drawable.frog),
    Elephant(Res.drawable.elephant),
    Chick(Res.drawable.chick),
    Fox(Res.drawable.fox),
    Dragon(Res.drawable.dragon),
}

@Composable
internal fun AnimalIcon(
    animal: Animal,
    contentDescription: String?,
    modifier: Modifier = Modifier,
) = Image(painterResource(animal.picture), contentDescription, modifier)
