package io.github.jacobpeterson.tuneschool.model

import io.github.jacobpeterson.tuneschool.model.Bell.A
import io.github.jacobpeterson.tuneschool.model.Bell.D
import io.github.jacobpeterson.tuneschool.model.Bell.E
import io.github.jacobpeterson.tuneschool.model.Bell.F
import io.github.jacobpeterson.tuneschool.model.Bell.G
import io.github.jacobpeterson.tuneschool.model.Bell.HighC
import io.github.jacobpeterson.tuneschool.model.Bell.LowC

/** The scales a C major bell set can play, from the fewest bells to the most. */
enum class Scale(
    val bells: Set<Bell>,
) {
    CFiveNote(setOf(LowC, D, E, F, G)),
    FPentatonic(setOf(LowC, D, F, G, A, HighC)),
    CMajor(Bell.entries.toSet()),
}

/** The smallest scale that has every bell in the song. */
val Song.scale: Scale get() = Scale.entries.first { it.bells.containsAll(bells) }
