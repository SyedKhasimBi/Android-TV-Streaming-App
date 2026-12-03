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
