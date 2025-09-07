package com.infiunitech.netfrix

import java.util.UUID

data class ProfileData(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val avatarUrl: String = "",
    val isKidsProfile: Boolean = false
)