package com.infiunitech.netfrix

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable

@Composable
fun AppNavigation(navController: NavHostController,modifier: Modifier) {
    NavHost(navController =navController , startDestination = AppScreens.Login.route , modifier=Modifier)
    {
        composable(AppScreens.Login.route) {
            LoginScreen(navController)
        }
        composable(AppScreens.Register.route) {
            RegisterScreen(navController)

        }
        composable(AppScreens.Home.route) {
            HomeScreen(navController)
        }
        composable(AppScreens.Profile.route) {
            ProfileScreen(navController)
        }
        composable(AppScreens.New.route) {
            NewScreen(navController)
        }
        composable(AppScreens.Search.route) {
            SearchScreen(navController)
        }
        composable(AppScreens.InFo.route) { backStackEntry ->
            val movieId = backStackEntry.arguments?.getString("movieId") ?: ""
            MovieInfoScreen(navController = navController, movieId = movieId)
        }

    }
}