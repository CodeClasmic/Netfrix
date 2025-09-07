package com.infiunitech.netfrix

import java.util.Date

data class NewOnNetflixItem(
    val id: String,
    val title: String,
    val imageUrl: String,
    val addedDate: Date,
    val description: String,
    val categories: List<String>
)
