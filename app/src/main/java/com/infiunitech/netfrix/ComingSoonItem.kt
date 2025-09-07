package com.infiunitech.netfrix

import java.util.Date

data class ComingSoonItem(
    val id: String,
    val title: String,
    val imageUrl: String,
    val releaseDate: Date,
    val description: String,
    val categories: List<String>,
    val isNotificationSet: Boolean = false
)
