package com.example.laba2.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.laba2.data.MockData
import com.example.laba2.domain.model.Playlist
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class PlaylistViewModel(playlistId: Long) : ViewModel() {
    val playlist: Flow<Playlist?> = flowOf(
        MockData.playlists.find { it.id == playlistId }
    )

    companion object {
        fun getViewModelFactory(playlistId: Long): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return PlaylistViewModel(playlistId) as T
                }
            }
    }
}