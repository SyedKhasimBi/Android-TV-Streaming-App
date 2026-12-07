package com.example.cinestreamtv.domain.model

data class Season(
    val number: Int,
    val name: String,
    val episodeCount: Int,
    val posterUrl: String?
)