package com.example.cinestreamtv.domain.repository

import com.example.cinestreamtv.domain.model.MediaItem
import com.example.cinestreamtv.ui.UiState


interface ContentRepository {
    suspend fun getPopularMovies(): UiState<List<MediaItem>>
    suspend fun getPopularTV(): UiState<List<MediaItem>>
    suspend fun getTrendingThisWeek(): UiState<List<MediaItem>>
    suspend fun getTrendingToday(): UiState<List<MediaItem>>
    suspend fun search(query: String): UiState<List<MediaItem>>
}