package com.anitrack.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.NavType
import com.anitrack.app.ui.details.DetailsScreen
import com.anitrack.app.ui.home.HomeScreen
import com.anitrack.app.ui.player.PlayerScreen
import com.anitrack.app.ui.search.SearchScreen
import com.anitrack.app.ui.watchlist.WatchlistScreen

private data class TopLevelTab(val destination: Destination, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

private val topLevelTabs = listOf(
    TopLevelTab(Destination.Home, "Home", Icons.Filled.Home),
    TopLevelTab(Destination.Search, "Search", Icons.Filled.Search),
    TopLevelTab(Destination.Watchlist, "Watchlist", Icons.Filled.Star)
)

@Composable
fun AniTrackNavHost() {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = {
            val backStackEntry by navController.currentBackStackEntryAsState()
            val currentDestination = backStackEntry?.destination
            NavigationBar {
                topLevelTabs.forEach { tab ->
                    val selected = currentDestination?.hierarchy?.any { it.route == tab.destination.route } == true
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(tab.destination.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Destination.Home.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(Destination.Home.route) {
                HomeScreen(onAnimeClick = { id -> navController.navigate(Destination.Details.createRoute(id)) })
            }
            composable(Destination.Search.route) {
                SearchScreen(onAnimeClick = { id -> navController.navigate(Destination.Details.createRoute(id)) })
            }
            composable(Destination.Watchlist.route) {
                WatchlistScreen(onAnimeClick = { id -> navController.navigate(Destination.Details.createRoute(id)) })
            }
            composable(
                route = Destination.Details.route,
                arguments = listOf(navArgument("animeId") { type = NavType.IntType })
            ) { backStackEntry ->
                val animeId = backStackEntry.arguments?.getInt("animeId") ?: return@composable
                DetailsScreen(
                    onPlayEpisode = { episode ->
                        navController.navigate(Destination.Player.createRoute(animeId, episode))
                    },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(
                route = Destination.Player.route,
                arguments = listOf(
                    navArgument("animeId") { type = NavType.IntType },
                    navArgument("episode") { type = NavType.IntType }
                )
            ) {
                PlayerScreen()
            }
        }
    }
}
