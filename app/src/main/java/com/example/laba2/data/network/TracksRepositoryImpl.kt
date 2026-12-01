package com.example.laba2.data.network

import com.example.laba2.data.TracksStorage
import com.example.laba2.data.TracksStorageImpl
import com.example.laba2.data.database.AppDatabase
import com.example.laba2.data.database.toEntity
import com.example.laba2.data.database.toTrack
import com.example.laba2.domain.api.TracksRepository
import com.example.laba2.domain.model.Track
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Locale

class TracksRepositoryImpl(
    private val tracksStorage: TracksStorage = TracksStorageImpl(),
    database: AppDatabase
) : TracksRepository {

    private val dao = database.tracksDao()

    override suspend fun searchTracks(expression: String): List<Track> {
        return tracksStorage.getTracks()
            .filter { it.trackName.contains(expression, ignoreCase = true) }
            .map { trackDto ->
                Track(
                    // Генерируем уникальный ID на основе названия и исполнителя
                    trackId = (trackDto.trackName + trackDto.artistName).hashCode().toLong(),
                    trackName = trackDto.trackName,
                    artistName = trackDto.artistName,
                    trackTime = SimpleDateFormat("mm:ss", Locale.getDefault()).format(trackDto.trackTimeMillis),
                    artworkUrl100 = ""
                )
            }
    }

    override fun getFavoriteTracks(): Flow<List<Track>> {
        return dao.getFavoriteTracks().map { list -> list.map { it.toTrack() } }
    }

    override suspend fun updateTrackFavoriteStatus(track: Track, isFavorite: Boolean) {
        dao.insertTrack(track.copy(favorite = isFavorite).toEntity())
    }

    override suspend fun getTrackById(id: Long): Track? {
        return dao.getTrackById(id)?.toTrack()
    }
}