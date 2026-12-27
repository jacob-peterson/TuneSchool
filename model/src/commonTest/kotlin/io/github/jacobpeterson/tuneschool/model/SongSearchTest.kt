package io.github.jacobpeterson.tuneschool.model

import kotlin.test.Test
import kotlin.test.assertEquals

class SongSearchTest {
    private fun titles(query: String) = Songs.all.search(query).map { it.title }

    @Test
    fun findsSongsByTheStartOfAnyWord() {
        assertEquals(listOf("Baa, Baa, Black Sheep"), titles("shee"))
        assertEquals(listOf("Baa, Baa, Black Sheep"), titles("sheep baa"))
    }

    @Test
    fun ignoresCaseAccentsAndPunctuation() {
        assertEquals(listOf("Frère Jacques"), titles("FRERE"))
        assertEquals(listOf("Lavender's Blue"), titles("lavenders"))
        assertEquals(listOf("Lavender's Blue"), titles("lavender’s"))
    }

    @Test
    fun blankFindsEverySongAndNonsenseFindsNone() {
        assertEquals(Songs.all, Songs.all.search("  "))
        assertEquals(emptyList(), titles("zzz"))
    }
}
