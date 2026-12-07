package com.example.cinestreamtv.domain.model

enum class SortOption {
    POPULARITY,
    RATING,
    NEWEST
}

data class SearchFilters(
    val mediaType: MediaType = MediaType.MOVIE,
    val genreId: Int? = null,
    val minRating: Double? = null,
    val sortBy: SortOption = SortOption.POPULARITY
)