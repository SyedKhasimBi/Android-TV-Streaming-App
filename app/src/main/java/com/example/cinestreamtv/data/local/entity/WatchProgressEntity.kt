package com.example.cinestreamtv.data.local.entity

import androidx.room.Entity

@Entity(tableName = "watch_progress", primaryKeys = ["profileId", "movieId"])
data class WatchProgressEntity(
    val profileId: Int,
    val movieId: Int,
    val title: String,
    val positionMs: Long,
    val durationMs: Long
)