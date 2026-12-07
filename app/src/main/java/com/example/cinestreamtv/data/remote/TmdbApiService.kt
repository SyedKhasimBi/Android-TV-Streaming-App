package com.example.cinestreamtv.data.remote

import retrofit2.http.GET
import retrofit2.http.Path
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

    @GET("movie/top_rated")
    suspend fun getTopRatedMovies(
        @Query("api_key") apiKey: String
    ): TmdbResponse

    @GET("movie/upcoming")
    suspend fun getUpcomingMovies(
        @Query("api_key") apiKey: String
    ): TmdbResponse

    @GET("tv/airing_today")
    suspend fun getAiringTodayTvShows(
        @Query("api_key") apiKey: String
    ): TmdbResponse

    @GET("tv/on_the_air")
    suspend fun getOngoingTvShows(
        @Query("api_key") apiKey: String
    ): TmdbResponse

    @GET("movie/now_playing")
    suspend fun getNowPlayingMovies(
        @Query("api_key") apiKey: String
    ): TmdbResponse

    @GET("search/multi")
    suspend fun searchMulti(
        @Query("api_key") apiKey: String,
        @Query("query") query: String
    ): TmdbResponse

    @GET("genre/movie/list")
    suspend fun getMovieGenres(
        @Query("api_key") apiKey: String
    ): TmdbGenreListResponse

    @GET("genre/tv/list")
    suspend fun getTvGenres(
        @Query("api_key") apiKey: String
    ): TmdbGenreListResponse

    @GET("discover/movie")
    suspend fun discoverMovies(
        @Query("api_key") apiKey: String,
        @Query("with_genres") genreId: Int? = null,
        @Query("vote_average.gte") minRating: Double? = null,
        @Query("vote_count.gte") minVoteCount: Int? = null,
        @Query("sort_by") sortBy: String = "popularity.desc"
    ): TmdbResponse

    @GET("discover/tv")
    suspend fun discoverTvShows(
        @Query("api_key") apiKey: String,
        @Query("with_genres") genreId: Int? = null,
        @Query("vote_average.gte") minRating: Double? = null,
        @Query("vote_count.gte") minVoteCount: Int? = null,
        @Query("sort_by") sortBy: String = "popularity.desc"
    ): TmdbResponse

    @GET("movie/{movie_id}")
    suspend fun getMovieDetail(
        @Path("movie_id") movieId: Int,
        @Query("api_key") apiKey: String,
        @Query("append_to_response") appendToResponse: String = "credits,recommendations"
    ): TmdbMediaDetailResponse

    @GET("tv/{tv_id}")
    suspend fun getTvDetail(
        @Path("tv_id") tvId: Int,
        @Query("api_key") apiKey: String,
        @Query("append_to_response") appendToResponse: String = "credits,recommendations"
    ): TmdbMediaDetailResponse

    @GET("tv/{tv_id}/season/{season_number}")
    suspend fun getTvSeasonEpisodes(
        @Path("tv_id") tvId: Int,
        @Path("season_number") seasonNumber: Int,
        @Query("api_key") apiKey: String
    ): TmdbSeasonDetailResponse
}
  
       
   
