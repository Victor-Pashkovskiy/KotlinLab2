package com.example.laba2.data.network

import com.example.laba2.data.TracksStorage
import com.example.laba2.data.TracksStorageImpl
import com.example.laba2.domain.api.TracksRepository
import com.example.laba2.domain.model.Track
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Locale

class TracksRepositoryImpl(
    private val tracksStorage: TracksStorage = TracksStorageImpl()
) : TracksRepository {

    private val _favorites = MutableStateFlow<List<Track>>(emptyList())

    override suspend fun searchTracks(expression: String): List<Track> {
        kotlinx.coroutines.delay(1000) // Имитация задержки сети

        return tracksStorage.getTracks()
            .filter {
                it.trackName.contains(expression, ignoreCase = true) ||
                        it.artistName.contains(expression, ignoreCase = true)
            }
            .mapIndexed { index, trackDto -> // Используем mapIndexed для генерации id
                Track(
                    trackId = index.toLong(), // Генерируем id
                    trackName = trackDto.trackName,
                    artistName = trackDto.artistName,
                    trackTime = SimpleDateFormat("mm:ss", Locale.getDefault()).format(trackDto.trackTimeMillis),
                    artworkUrl100 = "" // В TrackDto этого поля нет, оставляем пустым
                )
            }
    }

    override fun getFavoriteTracks(): Flow<List<Track>> = _favorites.asStateFlow()

    override suspend fun updateTrackFavoriteStatus(track: Track, isFavorite: Boolean) {
        if (isFavorite) {
            if (_favorites.value.none { it.id == track.id }) {
                _favorites.update { it + track.copy(favorite = true) }
            }
        } else {
            _favorites.update { list -> list.filter { it.id != track.id } }
        }
    }
}