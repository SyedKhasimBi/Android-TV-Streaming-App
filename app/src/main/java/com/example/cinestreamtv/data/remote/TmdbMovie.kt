package com.example.cinestreamtv.data.remote

data class MovieResponse(
    val results:List<TmdbMovie>
)
data class TmdbMovie(
    val id:Int,
    val title:String?,
    val poster_path:String?,
    val backdrop_path:String?,
    val overview:String?,
    val vote_average:Double?
)
