package com.example.cinestreamtv.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface TmdbApiService {

    @GET("movie/popular")
    suspend fun getPopularMovies(
        @Query("api_key") apiKey: String
    ): TmdbResponse

    @GET("tv/popular")
    suspend fun getPopularTvShows(
        @Query("api_key") apiKey: String
    ): TmdbResponse

    @GET("trending/all/week")
    suspend fun getTrendingThisWeek(
        @Query("api_key") apiKey: String
    ): TmdbResponse

    @GET("trending/all/day")
    suspend fun getTrendingToday(
        @Query("api_key") apiKey: String
    ): TmdbResponse

    @GET("search/multi")
    suspend fun searchMulti(
        @Query("api_key") apiKey: String,
        @Query("query") query: String
    ): TmdbResponse
}
