package com.example.cinestreamtv.domain.model

data class Episode(
    val id: Int,
    val number: Int,
    val title: String,
    val overview: String,
    val stillUrl: String?,
    val airDate: String?,
    val runtimeMinutes: Int?
)