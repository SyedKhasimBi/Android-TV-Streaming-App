package com.example.cinestreamtv.data.fake
import com.example.cinestreamtv.domain.model.MediaItem
import com.example.cinestreamtv.domain.model.MediaType
import com.example.cinestreamtv.domain.repository.ContentRepository
import com.example.cinestreamtv.ui.UiState

class FakeContentRepository : ContentRepository {

    private fun sample(type: MediaType, count: Int = 8): List<MediaItem> =
        List(count) { i ->
            MediaItem(
                id = i + 1,
                title = if (i == 2) "Sample title that is very long to test how the card wraps its text"
                else "Sample ${type.name} ${i + 1}",
                mediaType = type,
                posterUrl = null,
                backdropUrl = null,
                overview = "A short fake description for layout testing.",
                rating = if (i == 3) null else 6.0 + i * 0.4
            )
        }

    override suspend fun getPopularMovies(): UiState<List<MediaItem>> = UiState.Success(sample(MediaType.MOVIE))
    override suspend fun getPopularTV(): UiState<List<MediaItem>> = UiState.Success(sample(MediaType.TV))
    override suspend fun getTrendingThisWeek(): UiState<List<MediaItem>> = UiState.Success(sample(MediaType.MOVIE))
    override suspend fun getTrendingToday(): UiState<List<MediaItem>> = UiState.Success(sample(MediaType.TV))

    override suspend fun search(query: String): UiState<List<MediaItem>> {
        return if (query.isBlank()) UiState.Empty
        else UiState.Success(sample(MediaType.MOVIE, count = 4))
    }
}