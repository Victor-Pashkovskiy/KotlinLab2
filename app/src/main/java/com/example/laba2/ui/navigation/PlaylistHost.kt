package com.example.laba2.ui.navigation

import android.net.Uri
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.laba2.domain.model.Track
import com.example.laba2.presentation.PlaylistsViewModel
import com.example.laba2.presentation.SearchViewModel
import com.example.laba2.ui.main.MainScreen
import com.example.laba2.ui.screens.* // Импортируем все новые экраны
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
    // Создаем ViewModel для плейлистов
    val playlistsViewModel: PlaylistsViewModel =
        viewModel(factory = PlaylistsViewModel.getViewModelFactory())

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
                onBottomSheetClick = { navController.navigate("bottom_sheet") } // Оставил твой старый маршрут
            )
        }

        composable("bottom_sheet") {
            BottomSheetScreen(modifier = Modifier.fillMaxSize())
        }

        composable("search") {
            SearchScreen(
                searchViewModel = searchViewModel,
                navigateToDetailScreen = { track ->
                    // ВОТ ЭТА СТРОКА ДОБАВЛЯЕТ ТРЕК В ИСТОРИЮ:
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
                navigateToPlaylist = { /* Пока пусто, сделаем позже */ },
                navigateBack = { navController.popBackStack() }
            )
        }

        composable("new_playlist") {
            NewPlaylistScreen(
                playlistsViewModel = playlistsViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable("favorites") {
            FavoritesScreen(modifier = Modifier.fillMaxSize())
        }

        composable("setting") {
            SettingScreen(onBackClick = { navController.popBackStack() })
        }
    }
}