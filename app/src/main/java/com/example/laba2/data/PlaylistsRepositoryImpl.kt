package com.example.laba2.data

import com.example.laba2.data.database.AppDatabase
import com.example.laba2.data.database.entity.PlaylistEntity
import com.example.laba2.data.database.entity.PlaylistTrackEntity
import com.example.laba2.data.database.toPlaylist
import com.example.laba2.data.database.toTrack
import com.example.laba2.domain.api.PlaylistsRepository
import com.example.laba2.domain.model.Playlist
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class PlaylistsRepositoryImpl(
    database: AppDatabase
) : PlaylistsRepository {

    private val dao = database.playlistsDao()

    override fun getAllPlaylists(): Flow<List<Playlist>> {
        return combine(
            dao.getAllPlaylists(),
            dao.getAllPlaylists() // Хак, чтобы обновлять при изменении
        ) { playlists, _ ->
            playlists.map { entity ->
                entity.toPlaylist()
            }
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
        return combine(
            dao.getPlaylistById(playlistId),
            dao.getTracksForPlaylist(playlistId)
        ) { playlistEntity, trackEntities ->
            playlistEntity?.toPlaylist(trackEntities.map { it.toTrack() })
        }
    }

    override suspend fun deletePlaylistById(id: Long) {
        // dao.deletePlaylistById(id) - добавь метод в DAO
    }

    override suspend fun addTrackToPlaylist(trackId: Long, playlistId: Long) {
        dao.insertPlaylistTrack(PlaylistTrackEntity(playlistId, trackId))
    }
}