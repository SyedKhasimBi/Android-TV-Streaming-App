package com.example.cinestreamtv.data.local

import com.example.cinestreamtv.data.local.dao.MyListDao
import com.example.cinestreamtv.data.local.dao.ProfileDao
import com.example.cinestreamtv.data.local.dao.WatchProgressDao
import com.example.cinestreamtv.data.local.entity.ProfileEntity
import com.example.cinestreamtv.domain.model.Profile
import com.example.cinestreamtv.domain.repository.ProfileRepository
import com.example.cinestreamtv.ui.UiState

class RoomProfileRepository(
    private val profileDao: ProfileDao,
    private val myListDao: MyListDao,
    private val watchProgressDao: WatchProgressDao
) : ProfileRepository {

    override suspend fun getAllProfiles(): UiState<List<Profile>> {
        return try {
            val entities = profileDao.getAllProfiles()
            if (entities.isEmpty()) {
                UiState.Empty
            } else {
                val profiles = entities.map { entity ->
                    Profile(id = entity.id, name = entity.name, avatarId = entity.avatarId)
                }
                UiState.Success(profiles)
            }
        } catch (e: Exception) {
            UiState.Error(e.message ?: "Failed to load profiles")
        }
    }

    override suspend fun addProfile(name: String, avatarId: Int): UiState<Profile> {
        return try {
            val newId = profileDao.insertProfile(
                ProfileEntity(name = name, avatarId = avatarId)
            ).toInt()
            UiState.Success(Profile(id = newId, name = name, avatarId = avatarId))
        } catch (e: Exception) {
            UiState.Error(e.message ?: "Failed to add profile")
        }
    }

    override suspend fun deleteProfile(id: Int): UiState<Unit> {
        return try {
            myListDao.deleteAllForProfile(id)
            watchProgressDao.deleteAllForProfile(id)
            profileDao.deleteProfileById(id)
            UiState.Success(Unit)
        } catch (e: Exception) {
            UiState.Error(e.message ?: "Failed to delete profile")
        }
    }
}