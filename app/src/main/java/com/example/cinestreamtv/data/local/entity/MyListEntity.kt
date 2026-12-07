package com.example.cinestreamtv.data.local.entity

import androidx.room.Entity

@Entity(tableName = "my_list", primaryKeys = ["profileId", "movieId"])
data class MyListEntity(
    val profileId: Int,
    val movieId: Int,
    val title: String,
    val posterPath: String?,
    val mediaType: String = "MOVIE"
)