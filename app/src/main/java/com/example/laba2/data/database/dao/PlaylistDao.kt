package com.example.laba2.data.database.dao

import androidx.room.*
import com.example.laba2.data.database.entity.PlaylistEntity
import com.example.laba2.data.database.entity.PlaylistTrackEntity
import com.example.laba2.data.database.entity.TrackEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PlaylistsDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylist(playlist: PlaylistEntity): Long

    @Query("SELECT * FROM playlists")
    fun getAllPlaylists(): Flow<List<PlaylistEntity>>

    @Query("SELECT * FROM playlists WHERE id = :playlistId")
    fun getPlaylistById(playlistId: Long): Flow<PlaylistEntity?>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPlaylistTrack(ref: PlaylistTrackEntity)

    @Query("SELECT * FROM tracks INNER JOIN playlist_tracks ON tracks.id = playlist_tracks.trackId WHERE playlist_tracks.playlistId = :playlistId")
    fun getTracksForPlaylist(playlistId: Long): Flow<List<TrackEntity>>
}