package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.jacobpeterson.tuneschool.model.Difficulty
import io.github.jacobpeterson.tuneschool.shared.resources.Res
import io.github.jacobpeterson.tuneschool.shared.resources.chick
import io.github.jacobpeterson.tuneschool.shared.resources.dragon
import io.github.jacobpeterson.tuneschool.shared.resources.elephant
import io.github.jacobpeterson.tuneschool.shared.resources.fox
import io.github.jacobpeterson.tuneschool.shared.resources.frog
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

/** An animal for each difficulty: green, blue, yellow, orange and red, from easiest to hardest. */
@Composable
internal fun DifficultyIcon(
    difficulty: Difficulty,
    modifier: Modifier = Modifier,
) = Image(
    painterResource(difficulty.animal),
    contentDescription = "Difficulty ${difficulty.level} of ${Difficulty.entries.size}",
    modifier,
)

private val Difficulty.animal: DrawableResource
    get() =
        when (this) {
            Difficulty.VeryEasy -> Res.drawable.frog
            Difficulty.Easy -> Res.drawable.elephant
            Difficulty.Medium -> Res.drawable.chick
            Difficulty.Hard -> Res.drawable.fox
            Difficulty.VeryHard -> Res.drawable.dragon
        }
