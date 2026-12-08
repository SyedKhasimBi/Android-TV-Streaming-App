package com.example.cinestreamtv.data.remote

import com.example.cinestreamtv.domain.model.CastMember
import com.example.cinestreamtv.domain.model.Episode
import com.example.cinestreamtv.domain.model.Genre
import com.example.cinestreamtv.domain.model.MediaDetail
import com.example.cinestreamtv.domain.model.MediaItem
import com.example.cinestreamtv.domain.model.MediaType
import com.example.cinestreamtv.domain.model.SearchFilters
import com.example.cinestreamtv.domain.model.Season
import com.example.cinestreamtv.domain.model.SortOption
import com.example.cinestreamtv.domain.repository.ContentRepository
import com.example.cinestreamtv.ui.UiState
import java.io.IOException

class TmdbContentRepository(
    private val apiService: TmdbApiService = RetrofitClient.apiService,
    private val apiKey: String = RetrofitClient.API_KEY
) : ContentRepository {

    companion object {
        private const val IMAGE_BASE_URL = "https://image.tmdb.org/t/p/"
        private const val POSTER_SIZE = "w500"
        private const val BACKDROP_SIZE = "w780"
        private const val PROFILE_SIZE = "w185"
        private const val STILL_SIZE = "w300"
    }

    private fun buildImageUrl(size: String, path: String?): String? {
        if (path.isNullOrBlank()) return null
        val normalizedPath = if (path.startsWith("/")) path else "/$path"
        return "$IMAGE_BASE_URL$size$normalizedPath"
    }

    private fun mapError(e: Exception): UiState.Error {
        val message = if (e is IOException) {
            "Couldn't reach the server. Check your connection."
        } else {
            "Something went wrong. Please try again."
        }
        return UiState.Error(message)
    }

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
            posterUrl = buildImageUrl(POSTER_SIZE, posterPath),
            backdropUrl = buildImageUrl(BACKDROP_SIZE, backdropPath),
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
            mapError(e)
        }
    }

    override suspend fun getPopularTV(): UiState<List<MediaItem>> {
        return try {
            val response = apiService.getPopularTvShows(apiKey)
            val items = response.results.map { it.toMediaItem(MediaType.TV) }
            if (items.isEmpty()) UiState.Empty else UiState.Success(items)
        } catch (e: Exception) {
            mapError(e)
        }
    }

    override suspend fun getTrendingThisWeek(): UiState<List<MediaItem>> {
        return try {
            val response = apiService.getTrendingThisWeek(apiKey)
            val items = response.results.map { it.toMediaItem() }
            if (items.isEmpty()) UiState.Empty else UiState.Success(items)
        } catch (e: Exception) {
            mapError(e)
        }
    }

    override suspend fun getTrendingToday(): UiState<List<MediaItem>> {
        return try {
            val response = apiService.getTrendingToday(apiKey)
            val items = response.results.map { it.toMediaItem() }
            if (items.isEmpty()) UiState.Empty else UiState.Success(items)
        } catch (e: Exception) {
            mapError(e)
        }
    }

    override suspend fun getTopRated(): UiState<List<MediaItem>> {
        return try {
            val response = apiService.getTopRatedMovies(apiKey)
            val items = response.results.map { it.toMediaItem(MediaType.MOVIE) }
            if (items.isEmpty()) UiState.Empty else UiState.Success(items)
        } catch (e: Exception) {
            mapError(e)
        }
    }

    override suspend fun getUpcomingMovies(): UiState<List<MediaItem>> {
        return try {
            val response = apiService.getUpcomingMovies(apiKey)
            val items = response.results.map { it.toMediaItem(MediaType.MOVIE) }
            if (items.isEmpty()) UiState.Empty else UiState.Success(items)
        } catch (e: Exception) {
            mapError(e)
        }
    }

    override suspend fun getAiringTodayTV(): UiState<List<MediaItem>> {
        return try {
            val response = apiService.getAiringTodayTvShows(apiKey)
            val items = response.results.map { it.toMediaItem(MediaType.TV) }
            if (items.isEmpty()) UiState.Empty else UiState.Success(items)
        } catch (e: Exception) {
            mapError(e)
        }
    }

    override suspend fun getOngoingTV(): UiState<List<MediaItem>> {
        return try {
            val response = apiService.getOngoingTvShows(apiKey)
            val items = response.results.map { it.toMediaItem(MediaType.TV) }
            if (items.isEmpty()) UiState.Empty else UiState.Success(items)
        } catch (e: Exception) {
            mapError(e)
        }
    }

    override suspend fun getLatestMovies(): UiState<List<MediaItem>> {
        return try {
            val response = apiService.getNowPlayingMovies(apiKey)
            val items = response.results.map { it.toMediaItem(MediaType.MOVIE) }
            if (items.isEmpty()) UiState.Empty else UiState.Success(items)
        } catch (e: Exception) {
            mapError(e)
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
            mapError(e)
        }
    }

    override suspend fun getGenres(type: MediaType): UiState<List<Genre>> {
        return try {
            val response = if (type == MediaType.TV) {
                apiService.getTvGenres(apiKey)
            } else {
                apiService.getMovieGenres(apiKey)
            }
            val genres = response.genres.map { Genre(id = it.id, name = it.name) }
            if (genres.isEmpty()) UiState.Empty else UiState.Success(genres)
        } catch (e: Exception) {
            mapError(e)
        }
    }

    override suspend fun discover(filters: SearchFilters): UiState<List<MediaItem>> {
        return try {
            val isTv = filters.mediaType == MediaType.TV
            val sortParam = when (filters.sortBy) {
                SortOption.POPULARITY -> "popularity.desc"
                SortOption.RATING -> "vote_average.desc"
                SortOption.NEWEST -> if (isTv) "first_air_date.desc" else "primary_release_date.desc"
            }
            val minVoteCount = if (filters.sortBy == SortOption.RATING) 100 else null

            val response = if (isTv) {
                apiService.discoverTvShows(
                    apiKey = apiKey,
                    genreId = filters.genreId,
                    minRating = filters.minRating,
                    minVoteCount = minVoteCount,
                    sortBy = sortParam
                )
            } else {
                apiService.discoverMovies(
                    apiKey = apiKey,
                    genreId = filters.genreId,
                    minRating = filters.minRating,
                    minVoteCount = minVoteCount,
                    sortBy = sortParam
                )
            }
            val items = response.results.map { it.toMediaItem(filters.mediaType) }
            if (items.isEmpty()) UiState.Empty else UiState.Success(items)
        } catch (e: Exception) {
            mapError(e)
        }
    }

    override suspend fun getMediaDetail(id: Int, type: MediaType): UiState<MediaDetail> {
        return try {
            val isTv = type == MediaType.TV
            val response = if (isTv) {
                apiService.getTvDetail(id, apiKey)
            } else {
                apiService.getMovieDetail(id, apiKey)
            }

            val detail = MediaDetail(
                id = response.id,
                title = response.title ?: response.name ?: "Untitled",
                mediaType = type,
                overview = response.overview ?: "",
                tagline = response.tagline,
                posterUrl = buildImageUrl(POSTER_SIZE, response.posterPath),
                backdropUrl = buildImageUrl(BACKDROP_SIZE, response.backdropPath),
                rating = response.voteAverage,
                releaseDate = if (isTv) response.firstAirDate else response.releaseDate,
                runtimeMinutes = if (isTv) response.episodeRunTime?.firstOrNull() else response.runtime,
                genres = response.genres.map { Genre(id = it.id, name = it.name) },
                cast = response.credits?.cast?.take(15)?.map {
                    CastMember(
                        id = it.id,
                        name = it.name,
                        character = it.character ?: "",
                        photoUrl = buildImageUrl(PROFILE_SIZE, it.profilePath)
                    )
                } ?: emptyList(),
                recommendations = response.recommendations?.results?.map {
                    it.toMediaItem(type)
                } ?: emptyList(),
                seasons = if (isTv) {
                    response.seasons
                        .filter { it.seasonNumber > 0 }
                        .map {
                            Season(
                                number = it.seasonNumber,
                                name = it.name,
                                episodeCount = it.episodeCount,
                                posterUrl = buildImageUrl(POSTER_SIZE, it.posterPath)
                            )
                        }
                } else {
                    emptyList()
                }
            )
            UiState.Success(detail)
        } catch (e: Exception) {
            mapError(e)
        }
    }

    override suspend fun getSeasonEpisodes(tvId: Int, seasonNumber: Int): UiState<List<Episode>> {
        return try {
            val response = apiService.getTvSeasonEpisodes(tvId, seasonNumber, apiKey)
            val episodes = response.episodes.map {
                Episode(
                    id = it.id,
                    number = it.episodeNumber,
                    title = it.name,
                    overview = it.overview ?: "",
                    stillUrl = buildImageUrl(STILL_SIZE, it.stillPath),
                    airDate = it.airDate,
                    runtimeMinutes = it.runtime
                )
            }
            if (episodes.isEmpty()) UiState.Empty else UiState.Success(episodes)
        } catch (e: Exception) {
            mapError(e)
        }
    }
}
       
           

   
            
       
                
            
                    

            
                     
  
    

    
