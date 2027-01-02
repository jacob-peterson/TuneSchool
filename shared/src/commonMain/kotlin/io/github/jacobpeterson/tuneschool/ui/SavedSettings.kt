package io.github.jacobpeterson.tuneschool.ui

import com.russhwolf.settings.Settings
import com.russhwolf.settings.set
import io.github.jacobpeterson.tuneschool.model.NoteView
import io.github.jacobpeterson.tuneschool.player.NoteShare
import io.github.jacobpeterson.tuneschool.player.Speed
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val SPEED = "speed"
private const val NOTE_SHARE = "noteShare"
private const val BELL_VOLUME = "bellVolume"
private const val BACKING_VOLUME = "backingVolume"
private const val NOTE_VIEW = "noteView"

/** Remembers the [LessonSettings], even after the app is closed. */
internal class SavedSettings(
    private val storage: Settings,
    private val prefix: String = "",
) {
    private val mutableCurrent = MutableStateFlow(read())
    val current: StateFlow<LessonSettings> = mutableCurrent.asStateFlow()

    fun update(change: (LessonSettings) -> LessonSettings) {
        val changed = change(current.value)
        mutableCurrent.value = changed
        storage[prefix + SPEED] = changed.speed.percent
        storage[prefix + NOTE_SHARE] = changed.noteShare.percent
        storage[prefix + BELL_VOLUME] = changed.bellVolume
        storage[prefix + BACKING_VOLUME] = changed.backingVolume
        storage[prefix + NOTE_VIEW] = changed.noteView.name
    }

    fun erase() =
        listOf(SPEED, NOTE_SHARE, BELL_VOLUME, BACKING_VOLUME, NOTE_VIEW).forEach { storage.remove(prefix + it) }

    /** Uses the default for anything missing, or no longer offered by this version of the app. */
    private fun read(): LessonSettings {
        val default = LessonSettings()
        val speed = storage.getIntOrNull(prefix + SPEED)
        val noteView = storage.getStringOrNull(prefix + NOTE_VIEW)
        val noteShare = storage.getIntOrNull(prefix + NOTE_SHARE)
        return LessonSettings(
            speed = Speed.choices.find { it.percent == speed } ?: default.speed,
            noteShare = NoteShare.entries.find { it.percent == noteShare } ?: default.noteShare,
            bellVolume = storage.getFloat(prefix + BELL_VOLUME, default.bellVolume),
            backingVolume = storage.getFloat(prefix + BACKING_VOLUME, default.backingVolume),
            noteView = NoteView.entries.find { it.name == noteView } ?: default.noteView,
        )
    }
}
