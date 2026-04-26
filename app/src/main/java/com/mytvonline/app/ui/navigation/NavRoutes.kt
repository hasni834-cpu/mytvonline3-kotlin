package com.mytvonline.app.ui.navigation

sealed class NavRoutes(val route: String) {
    data object Splash : NavRoutes("splash")
    data object Login : NavRoutes("login")
    data object Home : NavRoutes("home")
    data object LiveTV : NavRoutes("live_tv")
    data object LiveTVCategory : NavRoutes("live_tv/{category}") {
        fun createRoute(category: String) = "live_tv/$category"
    }
    data object Vod : NavRoutes("vod")
    data object VodCategory : NavRoutes("vod/{category}") {
        fun createRoute(category: String) = "vod/$category"
    }
    data object VodDetail : NavRoutes("vod_detail/{vodId}") {
        fun createRoute(vodId: Long) = "vod_detail/$vodId"
    }
    data object Series : NavRoutes("series")
    data object SeriesCategory : NavRoutes("series/{category}") {
        fun createRoute(category: String) = "series/$category"
    }
    data object SeriesDetail : NavRoutes("series_detail/{seriesId}") {
        fun createRoute(seriesId: Long) = "series_detail/$seriesId"
    }
    data object Favorites : NavRoutes("favorites")
    data object Search : NavRoutes("search")
    data object Epg : NavRoutes("epg")
    data object Settings : NavRoutes("settings")
    data object PlaylistManager : NavRoutes("playlist_manager")
    data object AddPlaylist : NavRoutes("add_playlist")
    data object EditPlaylist : NavRoutes("edit_playlist/{playlistId}") {
        fun createRoute(playlistId: Long) = "edit_playlist/$playlistId"
    }
}
