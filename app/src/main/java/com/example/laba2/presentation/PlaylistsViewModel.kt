package com.example.laba2.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.laba2.data.MockData
import com.example.laba2.data.PlaylistsRepositoryImpl
import com.example.laba2.domain.api.PlaylistsRepository
import com.example.laba2.domain.model.Playlist
import com.example.laba2.domain.model.Track
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PlaylistsViewModel : ViewModel() {
    private val repository: PlaylistsRepository = PlaylistsRepositoryImpl()

    // Для экрана плейлистов
    val playlists: Flow<List<Playlist>> = repository.getAllPlaylists()

    // Для избранного (используем локальный стейт, так как отдельного репозитория нет)
    private val _favorites = MutableStateFlow(MockData.favorites.toList())

    fun createNewPlaylist(name: String, description: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.addNewPlaylist(name, description)
        }
    }

    fun toggleFavorite(track: Track, isFavorite: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            // Обновляем в общем списке треков
            MockData.tracks.find { it.id == track.id }?.favorite = isFavorite
            // Обновляем локальный список избранного
            if (isFavorite) {
                if (MockData.favorites.none { it.id == track.id }) {
                    MockData.favorites.add(track.copy(favorite = true))
                }
            } else {
                MockData.favorites.removeIf { it.id == track.id }
            }
            _favorites.update { MockData.favorites.toList() }
        }
    }

    companion object {
        fun getViewModelFactory(): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return PlaylistsViewModel() as T
                }
            }
    }
}