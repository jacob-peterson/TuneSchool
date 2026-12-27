package io.github.jacobpeterson.tuneschool.model

/** The eight bells of a C major desk bell set, low to high, in the order they sit on the table. */
enum class Bell(
    val letter: String,
    val midiPitch: Int,
) {
    LowC("C", 60),
    D("D", 62),
    E("E", 64),
    F("F", 65),
    G("G", 67),
    A("A", 69),
    B("B", 71),
    HighC("C", 72),
}
