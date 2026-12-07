package com.example.cinestreamtv.domain.model

data class MediaDetail(
    val id: Int,
    val title: String,
    val mediaType: MediaType,
    val overview: String,
    val tagline: String?,
    val posterUrl: String?,
    val backdropUrl: String?,
    val rating: Double?,
    val releaseDate: String?,
    val runtimeMinutes: Int?,
    val genres: List<Genre>,
    val cast: List<CastMember>,
    val recommendations: List<MediaItem>,
    val seasons: List<Season> = emptyList()
)