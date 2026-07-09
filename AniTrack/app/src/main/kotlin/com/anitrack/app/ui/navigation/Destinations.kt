package com.anitrack.app.ui.navigation

sealed class Destination(val route: String) {
    data object Home : Destination("home")
    data object Search : Destination("search")
    data object Watchlist : Destination("watchlist")
    data object Details : Destination("details/{animeId}") {
        fun createRoute(animeId: Int) = "details/$animeId"
    }
    data object Player : Destination("player/{animeId}/{episode}") {
        fun createRoute(animeId: Int, episode: Int) = "player/$animeId/$episode"
    }
}
