package com.example.cinestreamtv.data.fake

import com.example.cinestreamtv.domain.model.Profile
import com.example.cinestreamtv.domain.repository.ProfileRepository
import com.example.cinestreamtv.ui.UiState

class FakeProfileRepository : ProfileRepository {

    private val profiles = mutableListOf(
        Profile(id = 1, name = "Alex", avatarId = 0),
        Profile(id = 2, name = "Sam", avatarId = 1)
    )

    override suspend fun getAllProfiles(): UiState<List<Profile>> {
        return if (profiles.isEmpty()) UiState.Empty
        else UiState.Success(profiles.toList())
    }

    override suspend fun addProfile(name: String, avatarId: Int): UiState<Profile> {
        val newProfile = Profile(id = profiles.size + 1, name = name, avatarId = avatarId)
        profiles.add(newProfile)
        return UiState.Success(newProfile)
    }

    override suspend fun deleteProfile(id: Int): UiState<Unit> {
        profiles.removeAll { it.id == id }
        return UiState.Success(Unit)
    }
}