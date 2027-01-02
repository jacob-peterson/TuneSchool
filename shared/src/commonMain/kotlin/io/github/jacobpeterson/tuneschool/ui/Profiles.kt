package io.github.jacobpeterson.tuneschool.ui

import com.russhwolf.settings.Settings
import com.russhwolf.settings.set
import io.github.jacobpeterson.tuneschool.model.Song
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val PROFILES = "profiles"
private const val CURRENT_PROFILE = "currentProfile"
private const val FIRST_ID = 1

/** Someone who plays on this device. */
internal data class Profile(
    val id: Int,
    val name: String,
    val animal: Animal,
)

/** What is kept apart for each profile. */
internal class ProfileData(
    storage: Settings,
    id: Int,
) {
    /** The first profile has what was saved before there were profiles. */
    private val prefix = if (id == FIRST_ID) "" else "profile$id."
    val settings = SavedSettings(storage, prefix)
    val songs = SavedSongs(storage, prefix)
    val scores = BestScores(storage, prefix)
    val passedLessons = PassedLessons(storage, prefix)

    fun erase() {
        settings.erase()
        songs.erase()
        scores.erase()
        passedLessons.erase()
    }
}

/** Remembers everyone who plays on this device and who played last, even after the app is closed. */
internal class Profiles(
    private val storage: Settings,
) {
    private val dataById = mutableMapOf<Int, ProfileData>()
    private val mutableAll = MutableStateFlow(read())

    /** There is always at least one. */
    val all: StateFlow<List<Profile>> = mutableAll.asStateFlow()
    private val mutableCurrent =
        MutableStateFlow(
            storage.getInt(CURRENT_PROFILE, FIRST_ID).let { id -> all.value.find { it.id == id } ?: all.value.first() },
        )
    val current: StateFlow<Profile> = mutableCurrent.asStateFlow()
    private val mutableData = MutableStateFlow(dataOf(current.value))

    /** What is saved for the [current] profile. */
    val data: StateFlow<ProfileData> = mutableData.asStateFlow()

    fun choose(profile: Profile) {
        storage[CURRENT_PROFILE] = profile.id
        mutableCurrent.value = profile
        mutableData.value = dataOf(profile)
    }

    fun add(
        name: String,
        animal: Animal,
    ) = save(all.value + Profile(all.value.maxOf { it.id } + 1, name, animal))

    /** Gives the profile with the same id a new name and animal. */
    fun change(profile: Profile) {
        save(all.value.map { if (it.id == profile.id) profile else it })
        if (profile.id == current.value.id) mutableCurrent.value = profile
    }

    /** Deletes a [profile] and all that is saved for it, unless it is the only one. */
    fun delete(profile: Profile) {
        val others = all.value.filter { it.id != profile.id }
        if (others.isEmpty()) return
        save(others)
        if (profile.id == current.value.id) choose(others.first())
        dataOf(profile).erase()
        dataById -= profile.id
    }

    /** Follows a song that everyone shares to its new title. */
    fun renameSong(
        title: String,
        newTitle: String,
    ) = all.value.map(::dataOf).forEach {
        it.songs.rename(title, newTitle)
        it.scores.rename(title, newTitle)
    }

    fun forgetSong(song: Song) =
        all.value.map(::dataOf).forEach {
            it.songs.forget(song)
            it.scores.forget(song)
        }

    private fun dataOf(profile: Profile) = dataById.getOrPut(profile.id) { ProfileData(storage, profile.id) }

    private fun save(changed: List<Profile>) {
        storage[PROFILES] = changed.joinToString("\n") { "${it.id} ${it.animal.name} ${it.name}" }
        mutableAll.value = changed
    }

    private fun read(): List<Profile> =
        storage
            .getString(PROFILES, "")
            .lines()
            .filter { it.isNotEmpty() }
            .map { line ->
                val (id, animal, name) = line.split(' ', limit = 3)
                Profile(id.toInt(), name, Animal.entries.find { it.name == animal } ?: Animal.Frog)
            }.ifEmpty { listOf(Profile(FIRST_ID, "Player 1", Animal.Frog)) }
}
