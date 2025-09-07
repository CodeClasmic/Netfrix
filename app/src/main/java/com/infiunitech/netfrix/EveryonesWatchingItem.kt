package com.infiunitech.netfrix

import kotlin.random.Random

data class EveryonesWatchingItem
    (
    val id: String,
    val title: String,
    val imageUrl: String,
    val description: String,
    val categories: List<String>,
    val matchPercentage: Int = Random.nextInt(70, 99)
            )