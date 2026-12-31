package io.github.jacobpeterson.tuneschool.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.jacobpeterson.tuneschool.model.Difficulty

/** An animal for each difficulty: green, blue, yellow, orange and red, from easiest to hardest. */
@Composable
internal fun DifficultyIcon(
    difficulty: Difficulty,
    modifier: Modifier = Modifier,
) = AnimalIcon(
    difficulty.animal,
    contentDescription = "Difficulty ${difficulty.level} of ${Difficulty.entries.size}",
    modifier,
)

private val Difficulty.animal: Animal
    get() =
        when (this) {
            Difficulty.VeryEasy -> Animal.Frog
            Difficulty.Easy -> Animal.Elephant
            Difficulty.Medium -> Animal.Chick
            Difficulty.Hard -> Animal.Fox
            Difficulty.VeryHard -> Animal.Dragon
        }
