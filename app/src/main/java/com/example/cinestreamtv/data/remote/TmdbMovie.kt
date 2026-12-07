package com.example.cinestreamtv.data.remote

import com.google.gson.annotations.SerializedName

data class TmdbResponse(
    val results: List<TmdbMovie>
)

data class TmdbMovie(
    val id: Int,
    val title: String? = null,
    val name: String? = null,
    @SerializedName("media_type") val mediaType: String? = null,
    @SerializedName("poster_path") val posterPath: String? = null,
    @SerializedName("backdrop_path") val backdropPath: String? = null,
    val overview: String? = null,
    @SerializedName("vote_average") val voteAverage: Double? = null
)

data class TmdbGenreListResponse(
    val genres: List<TmdbGenreDto>
)

data class TmdbGenreDto(
    val id: Int,
    val name: String
)

data class TmdbMediaDetailResponse(
    val id: Int,
    val title: String? = null,
    val name: String? = null,
    val overview: String? = null,
    val tagline: String? = null,
    @SerializedName("poster_path") val posterPath: String? = null,
    @SerializedName("backdrop_path") val backdropPath: String? = null,
    @SerializedName("vote_average") val voteAverage: Double? = null,
    @SerializedName("release_date") val releaseDate: String? = null,
    @SerializedName("first_air_date") val firstAirDate: String? = null,
    val runtime: Int? = null,
    @SerializedName("episode_run_time") val episodeRunTime: List<Int>? = null,
    val genres: List<TmdbGenreDto> = emptyList(),
    val credits: TmdbCreditsResponse? = null,
    val recommendations: TmdbResponse? = null,
    val seasons: List<TmdbSeasonDto> = emptyList()
)

data class TmdbCreditsResponse(
    val cast: List<TmdbCastDto> = emptyList()
)

data class TmdbCastDto(
    val id: Int,
    val name: String,
    val character: String? = null,
    @SerializedName("profile_path") val profilePath: String? = null
)

data class TmdbSeasonDto(
    @SerializedName("season_number") val seasonNumber: Int,
    val name: String,
    @SerializedName("episode_count") val episodeCount: Int = 0,
    @SerializedName("poster_path") val posterPath: String? = null
)

data class TmdbSeasonDetailResponse(
    val episodes: List<TmdbEpisodeDto> = emptyList()
)

data class TmdbEpisodeDto(
    val id: Int,
    @SerializedName("episode_number") val episodeNumber: Int,
    val name: String,
    val overview: String? = null,
    @SerializedName("still_path") val stillPath: String? = null,
    @SerializedName("air_date") val airDate: String? = null,
    val runtime: Int? = null
)
