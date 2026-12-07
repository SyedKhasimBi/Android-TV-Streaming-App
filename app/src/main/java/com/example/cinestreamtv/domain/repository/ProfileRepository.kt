package com.example.cinestreamtv.domain.repository

import com.example.cinestreamtv.domain.model.Profile
import com.example.cinestreamtv.ui.UiState

interface ProfileRepository {
    suspend fun getAllProfiles(): UiState<List<Profile>>
    suspend fun addProfile(name: String, avatarId: Int): UiState<Profile>
    suspend fun deleteProfile(id: Int): UiState<Unit>
}