package io.github.jacobpeterson.tuneschool.model

import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/**
 * Reads a song that plays along with a recording, such as:
 * ```
 * title: Two Notes
 * recording: two-notes.wav
 * length: 3.5
 * 0.5 G  1.25 c
 * ```
 * Each note is when it is struck, in seconds into the recording, and then its bell letter. It rings until the next one.
 */
fun parseRecordedSong(text: String): Song {
    val (headers, melody) = text.lines().filter { it.isNotBlank() }.partition { ':' in it }
    val fields = headers.associate { it.substringBefore(':').trim() to it.substringAfter(':').trim() }

    fun field(name: String) = requireNotNull(fields[name]) { "The song needs a line that starts with \"$name:\"" }

    val strikes =
        melody.flatMap { it.trim().split(WHITESPACE) }.chunked(2).map { strike ->
            require(strike.size == 2) { "\"${strike.first()}\" needs a bell letter after it" }
            secondsIn(strike.first()) to bellFor(strike.last())
        }
    val ends = strikes.drop(1).map { (start) -> start } + secondsIn(field("length"))
    val notes = strikes.zip(ends) { (start, bell), end -> Note(bell, start, length = end - start) }
    return Song(field("title"), notes, recording = field("recording"))
}

private fun secondsIn(text: String): Duration =
    requireNotNull(text.toDoubleOrNull()) { "\"$text\" should be a number of seconds" }.seconds
