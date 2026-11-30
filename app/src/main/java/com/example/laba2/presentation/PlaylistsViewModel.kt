package com.example.laba2.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.laba2.data.MockData
import com.example.laba2.domain.model.Playlist
import com.example.laba2.domain.model.Track
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PlaylistsViewModel : ViewModel() {
    private val _playlists = MutableStateFlow(MockData.playlists)
    val playlists: Flow<List<Playlist>> = _playlists

    fun createNewPlaylist(name: String, description: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val newList = _playlists.value.toMutableList()
            val nextId = (newList.maxOfOrNull { it.id } ?: 0L) + 1
            newList.add(Playlist(id = nextId, name = name, description = description, tracks = emptyList()))
            _playlists.update { newList }
        }
    }

    fun toggleFavorite(track: Track, isFavorite: Boolean) {
        // Заглушка для избранного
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