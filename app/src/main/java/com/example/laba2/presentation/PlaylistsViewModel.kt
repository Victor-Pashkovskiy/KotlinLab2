package com.example.laba2.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.laba2.domain.api.PlaylistsRepository
import com.example.laba2.domain.api.TracksRepository
import com.example.laba2.domain.model.Playlist
import com.example.laba2.domain.model.Track
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class PlaylistsViewModel(
    private val playlistsRepository: PlaylistsRepository,
    private val tracksRepository: TracksRepository
) : ViewModel() {

    val playlists: Flow<List<Playlist>> = playlistsRepository.getAllPlaylists()

    val favoriteList: Flow<List<Track>> = tracksRepository.getFavoriteTracks()

    fun createNewPlaylist(name: String, description: String, coverImageUri: String?) {
        viewModelScope.launch(Dispatchers.IO) {
            playlistsRepository.addNewPlaylist(name, description, coverImageUri)
        }
    }

    fun toggleFavorite(track: Track, isFavorite: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            tracksRepository.updateTrackFavoriteStatus(track, isFavorite)
        }
    }

    fun addTrackToPlaylist(track: Track, playlistId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            tracksRepository.addTrackToPlaylist(track, playlistId)
        }
    }

    fun removeTrackFromPlaylist(trackId: Long, playlistId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            tracksRepository.removeTrackFromPlaylist(trackId, playlistId)
        }
    }

    fun deletePlaylistById(id: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            playlistsRepository.deletePlaylistById(id)
        }
    }
}
