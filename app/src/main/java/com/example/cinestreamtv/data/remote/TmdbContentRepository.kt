package com.example.cinestreamtv.data.remote

import com.example.cinestreamtv.domain.model.MediaItem
import com.example.cinestreamtv.domain.model.MediaType
import com.example.cinestreamtv.domain.repository.ContentRepository
import com.example.cinestreamtv.ui.UiState

class TmdbContentRepository(
    private val apiService: TmdbApiService = RetrofitClient.apiService,
    private val apiKey: String = RetrofitClient.API_KEY
) : ContentRepository {

    private fun TmdbMovie.toMediaItem(defaultType: MediaType = MediaType.MOVIE): MediaItem {
        val type = when (mediaType?.lowercase()) {
            "tv" -> MediaType.TV
            "movie" -> MediaType.MOVIE
            else -> defaultType
        }
        return MediaItem(
            id = id,
            title = title ?: name ?: "Untitled",
            mediaType = type,
            posterUrl = posterPath?.let { "https://tmdb.org" },
            backdropUrl = backdropPath?.let { "https://tmdb.org" },
            overview = overview ?: "",
            rating = voteAverage
        )
    }

    override suspend fun getPopularMovies(): UiState<List<MediaItem>> {
        return try {
            val response = apiService.getPopularMovies(apiKey)
            val items = response.results.map { it.toMediaItem(MediaType.MOVIE) }
            if (items.isEmpty()) UiState.Empty else UiState.Success(items)
        } catch (e: Exception) {
            UiState.Error(e.message ?: "Failed to load popular movies")
        }
    }

    override suspend fun getPopularTV(): UiState<List<MediaItem>> {
        return try {
            val response = apiService.getPopularTvShows(apiKey)
            val items = response.results.map { it.toMediaItem(MediaType.TV) }
            if (items.isEmpty()) UiState.Empty else UiState.Success(items)
        } catch (e: Exception) {
            UiState.Error(e.message ?: "Failed to load popular TV shows")
        }
    }

    override suspend fun getTrendingThisWeek(): UiState<List<MediaItem>> {
        return try {
            val response = apiService.getTrendingThisWeek(apiKey)
            val items = response.results.map { it.toMediaItem() }
            if (items.isEmpty()) UiState.Empty else UiState.Success(items)
        } catch (e: Exception) {
            UiState.Error(e.message ?: "Failed to load weekly trending")
        }
    }

    override suspend fun getTrendingToday(): UiState<List<MediaItem>> {
        return try {
            val response = apiService.getTrendingToday(apiKey)
            val items = response.results.map { it.toMediaItem() }
            if (items.isEmpty()) UiState.Empty else UiState.Success(items)
        } catch (e: Exception) {
            UiState.Error(e.message ?: "Failed to load today's trending")
        }
    }

    override suspend fun search(query: String): UiState<List<MediaItem>> {
        if (query.isBlank()) return UiState.Empty
        return try {
            val response = apiService.searchMulti(apiKey, query)
            val items = response.results
                .filter { it.mediaType == "movie" || it.mediaType == "tv" }
                .map { it.toMediaItem() }
            if (items.isEmpty()) UiState.Empty else UiState.Success(items)
        } catch (e: Exception) {
            UiState.Error(e.message ?: "Search failed")
        }
    }
}
