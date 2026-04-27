package com.mytvonline.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.mytvonline.app.ui.screens.epg.EpgScreen
import com.mytvonline.app.ui.screens.favorites.FavoritesScreen
import com.mytvonline.app.ui.screens.home.HomeScreen
import com.mytvonline.app.ui.screens.livetv.LiveTVCategoryScreen
import com.mytvonline.app.ui.screens.livetv.LiveTVScreen
import com.mytvonline.app.ui.screens.login.AddPlaylistScreen
import com.mytvonline.app.ui.screens.login.LoginScreen
import com.mytvonline.app.ui.screens.login.PlaylistManagerScreen
import com.mytvonline.app.ui.screens.series.SeriesCategoryScreen
import com.mytvonline.app.ui.screens.series.SeriesDetailScreen
import com.mytvonline.app.ui.screens.series.SeriesScreen
import com.mytvonline.app.ui.screens.settings.SettingsScreen
import com.mytvonline.app.ui.screens.splash.SplashScreen
import com.mytvonline.app.ui.screens.vod.VodCategoryScreen
import com.mytvonline.app.ui.screens.vod.VodDetailScreen
import com.mytvonline.app.ui.screens.vod.VodScreen

@Composable
fun AppNavigation(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = NavRoutes.Splash.route
    ) {
        composable(NavRoutes.Splash.route) {
            SplashScreen(
                onNavigateToLogin = {
                    navController.navigate(NavRoutes.Login.route) {
                        popUpTo(NavRoutes.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToHome = {
                    navController.navigate(NavRoutes.Home.route) {
                        popUpTo(NavRoutes.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        composable(NavRoutes.Login.route) {
            LoginScreen(
                onNavigateToHome = {
                    navController.navigate(NavRoutes.Home.route) {
                        popUpTo(NavRoutes.Login.route) { inclusive = true }
                    }
                },
                onNavigateToAddPlaylist = {
                    navController.navigate(NavRoutes.AddPlaylist.route)
                },
                onNavigateToPlaylistManager = {
                    navController.navigate(NavRoutes.PlaylistManager.route)
                }
            )
        }

        composable(NavRoutes.Home.route) {
            HomeScreen(
                onNavigateToLiveTV = { navController.navigate(NavRoutes.LiveTV.route) },
                onNavigateToVod = { navController.navigate(NavRoutes.Vod.route) },
                onNavigateToSeries = { navController.navigate(NavRoutes.Series.route) },
                onNavigateToFavorites = { navController.navigate(NavRoutes.Favorites.route) },
                onNavigateToEpg = { navController.navigate(NavRoutes.Epg.route) },
                onNavigateToSettings = { navController.navigate(NavRoutes.Settings.route) },
                onNavigateToSearch = { navController.navigate(NavRoutes.Search.route) },
                onNavigateToPlaylistManager = { navController.navigate(NavRoutes.PlaylistManager.route) }
            )
        }

        composable(NavRoutes.LiveTV.route) {
            LiveTVScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToCategory = { category ->
                    navController.navigate(NavRoutes.LiveTVCategory.createRoute(category))
                }
            )
        }

        composable(
            NavRoutes.LiveTVCategory.route,
            arguments = listOf(navArgument("category") { type = NavType.StringType })
        ) { backStackEntry ->
            val category = backStackEntry.arguments?.getString("category") ?: ""
            LiveTVCategoryScreen(
                category = category,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(NavRoutes.Vod.route) {
            VodScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToCategory = { category ->
                    navController.navigate(NavRoutes.VodCategory.createRoute(category))
                },
                onNavigateToDetail = { vodId ->
                    navController.navigate(NavRoutes.VodDetail.createRoute(vodId))
                }
            )
        }

        composable(
            NavRoutes.VodCategory.route,
            arguments = listOf(navArgument("category") { type = NavType.StringType })
        ) { backStackEntry ->
            val category = backStackEntry.arguments?.getString("category") ?: ""
            VodCategoryScreen(
                category = category,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToDetail = { vodId ->
                    navController.navigate(NavRoutes.VodDetail.createRoute(vodId))
                }
            )
        }

        composable(
            NavRoutes.VodDetail.route,
            arguments = listOf(navArgument("vodId") { type = NavType.LongType })
        ) { backStackEntry ->
            val vodId = backStackEntry.arguments?.getLong("vodId") ?: 0L
            VodDetailScreen(
                vodId = vodId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(NavRoutes.Series.route) {
            SeriesScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToCategory = { category ->
                    navController.navigate(NavRoutes.SeriesCategory.createRoute(category))
                },
                onNavigateToDetail = { seriesId ->
                    navController.navigate(NavRoutes.SeriesDetail.createRoute(seriesId))
                }
            )
        }

        composable(
            NavRoutes.SeriesCategory.route,
            arguments = listOf(navArgument("category") { type = NavType.StringType })
        ) { backStackEntry ->
            val category = backStackEntry.arguments?.getString("category") ?: ""
            SeriesCategoryScreen(
                category = category,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToDetail = { seriesId ->
                    navController.navigate(NavRoutes.SeriesDetail.createRoute(seriesId))
                }
            )
        }

        composable(
            NavRoutes.SeriesDetail.route,
            arguments = listOf(navArgument("seriesId") { type = NavType.LongType })
        ) { backStackEntry ->
            val seriesId = backStackEntry.arguments?.getLong("seriesId") ?: 0L
            SeriesDetailScreen(
                seriesId = seriesId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(NavRoutes.Favorites.route) {
            FavoritesScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(NavRoutes.Epg.route) {
            EpgScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(NavRoutes.Settings.route) {
            SettingsScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToPlaylistManager = {
                    navController.navigate(NavRoutes.PlaylistManager.route)
                }
            )
        }

        composable(NavRoutes.PlaylistManager.route) {
            PlaylistManagerScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToAddPlaylist = {
                    navController.navigate(NavRoutes.AddPlaylist.route)
                }
            )
        }

        composable(NavRoutes.AddPlaylist.route) {
            AddPlaylistScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
