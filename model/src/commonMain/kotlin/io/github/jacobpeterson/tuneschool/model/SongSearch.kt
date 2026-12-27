package io.github.jacobpeterson.tuneschool.model

private val PLAIN_LETTERS =
    mapOf(
        'è' to 'e',
        'é' to 'e',
        'ê' to 'e',
        'à' to 'a',
        'ç' to 'c',
        'ü' to 'u',
        'ö' to 'o',
        'ä' to 'a',
    )

/**
 * The songs whose titles have every word of [query], or the start of it.
 *
 * Case, accents and punctuation do not matter.
 */
fun List<Song>.search(query: String): List<Song> {
    val wanted = query.words()
    return filter { song ->
        val title = song.title.words()
        wanted.all { start -> title.any { it.startsWith(start) } }
    }
}

private fun String.words(): List<String> =
    lowercase()
        .filterNot { it == '\'' || it == '’' }
        .map { PLAIN_LETTERS[it] ?: it }
        .joinToString("")
        .split(Regex("[^a-z0-9]+"))
        .filter { it.isNotEmpty() }
