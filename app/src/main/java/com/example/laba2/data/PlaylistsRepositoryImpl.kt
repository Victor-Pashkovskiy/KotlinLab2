package com.example.laba2.data

import com.example.laba2.data.database.AppDatabase
import com.example.laba2.data.database.entity.PlaylistEntity
import com.example.laba2.data.database.toPlaylist
import com.example.laba2.domain.api.PlaylistsRepository
import com.example.laba2.domain.model.Playlist
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PlaylistsRepositoryImpl(
    database: AppDatabase
) : PlaylistsRepository {

    private val dao = database.playlistsDao()

    override fun getAllPlaylists(): Flow<List<Playlist>> {
        return dao.getAllPlaylists().map { playlists ->
            playlists.map { it.toPlaylist() }
        }
    }

    override suspend fun addNewPlaylist(name: String, description: String, coverImageUri: String?) {
        dao.insertPlaylist(
            PlaylistEntity(
                name = name,
                description = description,
                coverImageUri = coverImageUri
            )
        )
    }

    override fun getPlaylist(playlistId: Long): Flow<Playlist?> {
        return dao.getPlaylistById(playlistId).map { it?.toPlaylist() }
    }

    override suspend fun deletePlaylistById(id: Long) {
        dao.deletePlaylistById(id)
    }
}
