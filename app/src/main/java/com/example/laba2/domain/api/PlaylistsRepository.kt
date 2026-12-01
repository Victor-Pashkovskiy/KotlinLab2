package com.example.laba2.domain.api

import com.example.laba2.domain.model.Playlist
import kotlinx.coroutines.flow.Flow

interface PlaylistsRepository {
    fun getAllPlaylists(): Flow<List<Playlist>>
    suspend fun addNewPlaylist(name: String, description: String, coverImageUri: String?)
    fun getPlaylist(playlistId: Long): Flow<Playlist?>
    suspend fun deletePlaylistById(id: Long)
    suspend fun addTrackToPlaylist(trackId: Long, playlistId: Long)
}