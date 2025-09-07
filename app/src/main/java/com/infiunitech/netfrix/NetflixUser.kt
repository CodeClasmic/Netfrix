package com.infiunitech.netfrix
// User data model
data class NetflixUser(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val profileImageUrl: String = "",
    val memberSince: String = "",
    val plan: String = "Premium",
    val profiles: List<ProfileData> = emptyList()
)
