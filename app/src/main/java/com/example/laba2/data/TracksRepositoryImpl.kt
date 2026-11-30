package com.example.laba2.data

import com.example.laba2.domain.api.TracksRepository
import com.example.laba2.domain.model.Track
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class TracksRepositoryImpl : TracksRepository {
    private val _favorites = MutableStateFlow<List<Track>>(MockData.favorites.toList())

    override suspend fun searchTracks(expression: String): List<Track> {
        return MockData.tracks.filter {
            it.trackName.contains(expression, ignoreCase = true) ||
                    it.artistName.contains(expression, ignoreCase = true)
        }
    }

    override fun getFavoriteTracks(): Flow<List<Track>> = _favorites.asStateFlow()

    override suspend fun updateTrackFavoriteStatus(track: Track, isFavorite: Boolean) {
        MockData.tracks.find { it.id == track.id }?.favorite = isFavorite
        if (isFavorite) {
            if (MockData.favorites.none { it.id == track.id }) {
                MockData.favorites.add(track.copy(favorite = true))
            }
        } else {
            MockData.favorites.removeIf { it.id == track.id }
        }
        _favorites.update { MockData.favorites.toList() }
    }
}