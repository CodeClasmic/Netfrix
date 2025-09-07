package com.infiunitech.netfrix

sealed class AppScreens(val route: String) {
    object Login : AppScreens("login")
    object Register : AppScreens("register")
    object Home : AppScreens("home")
    object Profile : AppScreens("profile")
    object New: AppScreens("hot and new")
    object Search: AppScreens("search")
    object InFo : AppScreens("movie_info/{movieId}") {
        fun createRoute(movieId: String) = "movie_info/$movieId"
    }

}
