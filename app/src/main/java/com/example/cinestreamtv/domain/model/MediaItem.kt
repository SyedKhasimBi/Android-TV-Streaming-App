package com.example.cinestreamtv.domain.model

enum class MediaType {
    MOVIE,
    TV
}

data class MediaItem(
    val id: Int,
    val title: String,
    val mediaType: MediaType,
    val posterUrl: String?,
    val backdropUrl: String?,
    val overview: String,
    val rating: Double?
)