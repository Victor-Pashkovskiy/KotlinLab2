package com.example.laba2.data.network

import androidx.room.withTransaction
import com.example.laba2.data.database.AppDatabase
import com.example.laba2.data.database.entity.PlaylistTrackEntity
import com.example.laba2.data.database.toEntity
import com.example.laba2.data.database.toTrack
import com.example.laba2.domain.api.TracksRepository
import com.example.laba2.domain.model.Track
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class TracksRepositoryImpl(
    private val database: AppDatabase
) : TracksRepository {

    private val tracksDao = database.tracksDao()
    private val playlistsDao = database.playlistsDao()

    override suspend fun searchTracks(expression: String): List<Track> {
        val response = withContext(Dispatchers.IO) {
            RetrofitFactory.api.searchTracks(term = expression)
        }

        return response.results.map { netTrack ->
            val millis = netTrack.trackTimeMillis ?: 0L
            val artwork = netTrack.artworkUrl100.orEmpty()

            Track(
                trackId = netTrack.trackId,
                trackName = netTrack.trackName,
                artistName = netTrack.artistName,
                trackTime = formatTime(millis),
                artworkUrl100 = artwork,
                trackTimeMillis = millis,
                id = netTrack.trackId,
                artworkUrl = artwork,
                collectionName = netTrack.collectionName.orEmpty(),
                releaseDate = netTrack.releaseDate.orEmpty(),
                primaryGenreName = netTrack.primaryGenreName.orEmpty(),
                country = netTrack.country.orEmpty(),
                previewUrl = netTrack.previewUrl.orEmpty(),
                favorite = false
            )
        }
    }

    override fun getFavoriteTracks(): Flow<List<Track>> {
        return tracksDao.getFavoriteTracks().map { list -> list.map { it.toTrack() } }
    }

    override suspend fun updateTrackFavoriteStatus(track: Track, isFavorite: Boolean) {
        // Вставляем трек, если его ещё нет, и обновляем статус отдельным UPDATE,
        // чтобы не удалить связи с плейлистами (REPLACE вызывает CASCADE DELETE).
        tracksDao.insertTrack(track.copy(favorite = isFavorite).toEntity())
        tracksDao.updateFavoriteStatus(track.id, isFavorite)
    }

    override suspend fun getTrackById(id: Long): Track? {
        return tracksDao.getTrackById(id)?.toTrack()
    }

    override suspend fun addTrackToPlaylist(track: Track, playlistId: Long) {
        database.withTransaction {
            // Трек должен существовать в таблице tracks из-за внешнего ключа.
            tracksDao.insertTrack(track.toEntity())
            playlistsDao.insertPlaylistTrack(
                PlaylistTrackEntity(playlistId = playlistId, trackId = track.id)
            )
        }
    }

    override suspend fun removeTrackFromPlaylist(trackId: Long, playlistId: Long) {
        playlistsDao.removeTrackFromPlaylist(trackId, playlistId)
    }

    private fun formatTime(millis: Long): String {
        val totalSeconds = millis / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return String.format("%02d:%02d", minutes, seconds)
    }
}
