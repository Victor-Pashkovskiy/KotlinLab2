package com.example.laba2.ui.navigation

import org.koin.androidx.compose.koinViewModel
import com.example.laba2.presentation.PlaylistViewModel
import android.net.Uri
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.laba2.domain.model.Track
import com.example.laba2.presentation.PlaylistsViewModel
import com.example.laba2.presentation.SearchViewModel
import com.example.laba2.ui.main.MainScreen
import com.example.laba2.ui.screens.*
import com.example.laba2.ui.search.SearchScreen
import com.example.laba2.ui.setting.SettingScreen
import com.google.gson.Gson

@Composable
fun PlaylistHost(
    modifier: Modifier = Modifier,
    startDestination: String = "main",
    navController: NavHostController,
    gson: Gson,
    searchViewModel: SearchViewModel
) {
    val playlistsViewModel: PlaylistsViewModel = koinViewModel()

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable("main") {
            MainScreen(
                onSearchClick = { navController.navigate("search") },
                onSettingsClick = { navController.navigate("setting") },
                onPlaylistsClick = { navController.navigate("playlists") },
                onFavoritesClick = { navController.navigate("favorites") },
                onBottomSheetClick = { navController.navigate("bottom_sheet") }
            )
        }

        composable("bottom_sheet") {
            BottomSheetScreen(modifier = Modifier.fillMaxSize())
        }

        composable("search") {
            SearchScreen(
                searchViewModel = searchViewModel,
                navigateToDetailScreen = { track ->
                    searchViewModel.addToHistory(track)
                    val json = Uri.encode(gson.toJson(track))
                    navController.navigate("details/$json")
                },
                navigateBack = { navController.popBackStack() }
            )
        }

        composable("details/{trackJson}") { backStackEntry: NavBackStackEntry ->
            val json = backStackEntry.arguments?.getString("trackJson")
            if (json != null) {
                val track = gson.fromJson(Uri.decode(json), Track::class.java)
                TrackDetailsScreen(
                    track = track,
                    playlistsViewModel = playlistsViewModel,
                    onBackClick = { navController.popBackStack() }
                )
            }
        }

        composable("playlists") {
            PlaylistsScreen(
                playlistsViewModel = playlistsViewModel,
                addNewPlaylist = { navController.navigate("new_playlist") },
                navigateToPlaylist = { playlistId ->
                    navController.navigate("playlist/$playlistId")
                },
                navigateBack = { navController.popBackStack() }
            )
        }

        // НОВЫЙ МАРШРУТ ДЛЯ ЭКРАНА ПЛЕЙЛИСТА
        composable(
            route = "playlist/{playlistId}",
            arguments = listOf(navArgument("playlistId") { type = NavType.LongType })
        ) { backStackEntry ->
            val playlistId = backStackEntry.arguments?.getLong("playlistId") ?: 0L
            val playlistViewModel: PlaylistViewModel = viewModel(
                factory = PlaylistViewModel.getViewModelFactory(playlistId)
            )
            PlaylistScreen(
                playlistViewModel = playlistViewModel,
                onBackClick = { navController.popBackStack() },
                onTrackClick = { track ->
                    val json = Uri.encode(gson.toJson(track))
                    navController.navigate("details/$json")
                }
            )
        }

        composable("new_playlist") {
            NewPlaylistScreen(
                playlistsViewModel = playlistsViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable("favorites") {
            FavoritesScreen(
                playlistsViewModel = playlistsViewModel, // Передаем ViewModel
                onBackClick = { navController.popBackStack() },
                onTrackClick = { track ->
                    // Переход на детали трека
                    val json = Uri.encode(gson.toJson(track))
                    navController.navigate("details/$json")
                }
            )
        }

        composable("setting") {
            SettingScreen(onBackClick = { navController.popBackStack() })
        }
    }
}