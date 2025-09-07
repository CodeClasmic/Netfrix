package com.infiunitech.netfrix

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.google.firebase.FirebaseApp
import com.infiunitech.netfrix.ui.theme.NetFrixTheme

class MainActivity : ComponentActivity() {
    @SuppressLint("UnrememberedMutableState")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseApp.initializeApp(this)
        enableEdgeToEdge()
        setContent {
            NetFrixTheme {
                val navController = rememberNavController()
                val tabs = listOf("Home", "New & Hot", "Search", "Profile")

                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route


                val selectedTabIndex by derivedStateOf {
                    when (currentRoute) {
                        AppScreens.Home.route -> 0
                        AppScreens.New.route -> 1
                        AppScreens.Search.route -> 2
                        AppScreens.Profile.route -> 3
                        else -> 0
                    }
                }

                Scaffold(
                    containerColor = NetflixBlack,
                    bottomBar = {
                        NetflixBottomNavBar(
                            items = tabs,
                            selectedIndex = selectedTabIndex,
                            onTabSelected = { index ->
                                val selectedRoute = when (tabs[index]) {
                                    "Home" -> AppScreens.Home.route
                                    "New & Hot" -> AppScreens.New.route
                                    "Search" -> AppScreens.Search.route
                                    "Profile" -> AppScreens.Profile.route
                                    else -> null
                                }

                                selectedRoute?.let {
                                    if (currentRoute != it) {
                                        navController.navigate(it) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                }
                            }
                        )
                    }
                ) { innerPadding ->
                    AppNavigation(navController, modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}
