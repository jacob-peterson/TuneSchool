package io.github.jacobpeterson.tuneschool.model

import io.github.jacobpeterson.tuneschool.model.Bell.A
import io.github.jacobpeterson.tuneschool.model.Bell.B
import io.github.jacobpeterson.tuneschool.model.Bell.D
import io.github.jacobpeterson.tuneschool.model.Bell.E
import io.github.jacobpeterson.tuneschool.model.Bell.F
import io.github.jacobpeterson.tuneschool.model.Bell.G
import io.github.jacobpeterson.tuneschool.model.Bell.HighC
import io.github.jacobpeterson.tuneschool.model.Bell.LowC

/** The scales a C major bell set can play. Smaller scales come before the ones that contain them. */
enum class Scale(
    private val home: Set<Bell>,
    private val bells: Set<Bell>,
) {
    CFiveNote(home = setOf(LowC), bells = setOf(LowC, D, E, F, G)),
    CMajor(home = setOf(LowC, HighC), bells = Bell.entries.toSet()),
    FPentatonic(home = setOf(F), bells = setOf(LowC, D, F, G, A, HighC)),

    /** F major's fourth note is B flat, so only songs that skip it fit the bells. */
    FMajor(home = setOf(F), bells = Bell.entries.toSet() - B),
    ;

    internal fun fits(song: Song): Boolean = song.notes.last().bell in home && bells.containsAll(song.bells)
}

/**
 * The smallest scale that has every bell in the song and the note it comes home to at the end.
 *
 * A song that ends away from home counts as C major, which has every bell.
 */
val Song.scale: Scale
    get() = Scale.entries.find { it.fits(this) } ?: Scale.CMajor
