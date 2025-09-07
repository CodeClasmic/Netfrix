package com.infiunitech.netfrix

// Reusable data model
data class Movie(
    val id: String,
    val title: String,
    val posterPath: String,
    val backdropPath: String = "",
    val categories: List<String> = emptyList(),
    val isOriginal: Boolean = false,
    val isTop10: Boolean = false,
    val top10Rank: Int? = null,
    val watchProgress: Float? = null
)

