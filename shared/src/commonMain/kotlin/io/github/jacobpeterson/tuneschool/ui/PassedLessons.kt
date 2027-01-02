package io.github.jacobpeterson.tuneschool.ui

import com.russhwolf.settings.Settings
import com.russhwolf.settings.set
import io.github.jacobpeterson.tuneschool.model.Song
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val PASSED_LESSONS = "passedLessons"

/** Remembers which lessons were passed by their titles, even after the app is closed. */
internal class PassedLessons(
    private val storage: Settings,
    private val prefix: String = "",
) {
    private val mutableTitles =
        MutableStateFlow(
            storage
                .getString(prefix + PASSED_LESSONS, "")
                .lines()
                .filter { it.isNotEmpty() }
                .toSet(),
        )
    val titles: StateFlow<Set<String>> = mutableTitles.asStateFlow()

    fun add(lesson: Song) {
        val passed = titles.value + lesson.title
        storage[prefix + PASSED_LESSONS] = passed.joinToString("\n")
        mutableTitles.value = passed
    }

    fun erase() = storage.remove(prefix + PASSED_LESSONS)
}
