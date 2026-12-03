package com.example.cinestreamtv

import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Query

interface TmdbApiService {

    @GET("movie/popular")
    fun getPopularMovies(
        @Query("api_key") apiKey: String
    ): Call<MovieResponse>

    @GET("trending/all/week")
    fun getTrendingContent(
        @Query("api_key") apiKey: String
    ): Call<MovieResponse>
}
