package com.example.laba2.data

import com.example.laba2.domain.api.PlaylistsRepository
import com.example.laba2.domain.model.Playlist
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class PlaylistsRepositoryImpl : PlaylistsRepository {
    private val _playlists = MutableStateFlow<List<Playlist>>(MockData.playlists.toList())
    private var nextId = (MockData.playlists.maxOfOrNull { it.id } ?: 0L) + 1

    override fun getAllPlaylists(): Flow<List<Playlist>> = _playlists.asStateFlow()

    override suspend fun addNewPlaylist(name: String, description: String) {
        val new = Playlist(
            id = nextId++,
            name = name,
            description = description,
            coverImageUri = null,   // <-- твое поле
            tracks = emptyList()    // <-- твое поле
        )
        _playlists.update { it + new }
    }
}