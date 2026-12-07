package com.example.cinestreamtv.domain.repository

import com.example.cinestreamtv.domain.model.Episode
import com.example.cinestreamtv.domain.model.Genre
import com.example.cinestreamtv.domain.model.MediaDetail
import com.example.cinestreamtv.domain.model.MediaItem
import com.example.cinestreamtv.domain.model.MediaType
import com.example.cinestreamtv.domain.model.SearchFilters
import com.example.cinestreamtv.ui.UiState

interface ContentRepository {
    suspend fun getPopularMovies(): UiState<List<MediaItem>>
    suspend fun getPopularTV(): UiState<List<MediaItem>>
    suspend fun getTrendingThisWeek(): UiState<List<MediaItem>>
    suspend fun getTrendingToday(): UiState<List<MediaItem>>
    suspend fun search(query: String): UiState<List<MediaItem>>

    suspend fun getTopRated(): UiState<List<MediaItem>> = UiState.Empty
    suspend fun getUpcomingMovies(): UiState<List<MediaItem>> = UiState.Empty
    suspend fun getAiringTodayTV(): UiState<List<MediaItem>> = UiState.Empty
    suspend fun getOngoingTV(): UiState<List<MediaItem>> = UiState.Empty
    suspend fun getLatestMovies(): UiState<List<MediaItem>> = UiState.Empty

    suspend fun getGenres(type: MediaType): UiState<List<Genre>> = UiState.Empty
    suspend fun discover(filters: SearchFilters): UiState<List<MediaItem>> = UiState.Empty
    suspend fun getMediaDetail(id: Int, type: MediaType): UiState<MediaDetail> =
        UiState.Error("Not implemented")
    suspend fun getSeasonEpisodes(tvId: Int, seasonNumber: Int): UiState<List<Episode>> =
        UiState.Empty
}
