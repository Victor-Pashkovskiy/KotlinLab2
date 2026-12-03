package com.example.laba2.ui.navigation

import android.util.Base64
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.laba2.domain.model.Track
import com.example.laba2.presentation.PlaylistViewModel
import com.example.laba2.presentation.PlaylistsViewModel
import com.example.laba2.presentation.SearchViewModel
import com.example.laba2.ui.main.MainScreen
import com.example.laba2.ui.screens.FavoritesScreen
import com.example.laba2.ui.screens.NewPlaylistScreen
import com.example.laba2.ui.screens.PlaylistScreen
import com.example.laba2.ui.screens.PlaylistsScreen
import com.example.laba2.ui.screens.TrackDetailsScreen
import com.example.laba2.ui.search.SearchScreen
import com.example.laba2.ui.setting.SettingScreen
import com.google.gson.Gson
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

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
                onFavoritesClick = { navController.navigate("favorites") }
            )
        }

        composable("search") {
            SearchScreen(
                searchViewModel = searchViewModel,
                navigateToDetailScreen = { track ->
                    navController.navigate("details/${encodeTrack(track, gson)}")
                },
                navigateBack = { navController.popBackStack() }
            )
        }

        composable("details/{trackJson}") { backStackEntry: NavBackStackEntry ->
            val encodedTrack = backStackEntry.arguments?.getString("trackJson")
            val track = encodedTrack?.let { decodeTrack(it, gson) }
            if (track != null) {
                val favorites by playlistsViewModel.favoriteList.collectAsState(initial = emptyList())
                val playlists by playlistsViewModel.playlists.collectAsState(initial = emptyList())

                TrackDetailsScreen(
                    track = track,
                    isFavorite = favorites.any { it.id == track.id },
                    playlists = playlists,
                    onBackClick = { navController.popBackStack() },
                    onFavoriteClick = { isFavorite ->
                        playlistsViewModel.toggleFavorite(track, isFavorite)
                    },
                    onAddToPlaylistClick = { playlistId ->
                        playlistsViewModel.addTrackToPlaylist(track, playlistId)
                    }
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

        composable(
            route = "playlist/{playlistId}",
            arguments = listOf(navArgument("playlistId") { type = NavType.LongType })
        ) { backStackEntry ->
            val playlistId = backStackEntry.arguments?.getLong("playlistId") ?: 0L
            val playlistViewModel: PlaylistViewModel = koinViewModel(
                parameters = { parametersOf(playlistId) }
            )
            PlaylistScreen(
                playlistViewModel = playlistViewModel,
                onBackClick = { navController.popBackStack() },
                onTrackClick = { track ->
                    navController.navigate("details/${encodeTrack(track, gson)}")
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
                playlistsViewModel = playlistsViewModel,
                onBackClick = { navController.popBackStack() },
                onTrackClick = { track ->
                    navController.navigate("details/${encodeTrack(track, gson)}")
                }
            )
        }

        composable("setting") {
            SettingScreen(onBackClick = { navController.popBackStack() })
        }
    }
}

/**
 * Безопасно кодирует трек для передачи в маршрут навигации.
 * Base64 URL-safe не содержит символов, ломающих маршрут (`/`, `?`, `#`, `%` и т.п.),
 * поэтому обложка/аудио-ссылка больше не влияют на переход к деталям.
 */
private fun encodeTrack(track: Track, gson: Gson): String {
    val json = gson.toJson(track)
    return Base64.encodeToString(
        json.toByteArray(Charsets.UTF_8),
        Base64.URL_SAFE or Base64.NO_WRAP
    )
}

private fun decodeTrack(encoded: String, gson: Gson): Track? {
    return runCatching {
        val json = String(
            Base64.decode(encoded, Base64.URL_SAFE or Base64.NO_WRAP),
            Charsets.UTF_8
        )
        gson.fromJson(json, Track::class.java)
    }.getOrNull()
}
