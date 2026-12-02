package com.example.laba2.data.database

import com.example.laba2.data.database.entity.PlaylistWithTracks
import com.example.laba2.data.database.entity.TrackEntity
import com.example.laba2.domain.model.Playlist
import com.example.laba2.domain.model.Track

fun TrackEntity.toTrack(): Track {
    return Track(
        trackId = this.id,
        trackName = this.trackName,
        artistName = this.artistName,
        trackTime = this.trackTime,
        artworkUrl100 = this.image,
        id = this.id,
        artworkUrl = this.image,
        favorite = this.favorite
    )
}

fun Track.toEntity(): TrackEntity {
    return TrackEntity(
        id = this.id,
        trackName = this.trackName,
        artistName = this.artistName,
        trackTime = this.trackTime,
        image = this.artworkUrl.ifBlank { this.artworkUrl100 ?: "" },
        favorite = this.favorite
    )
}

fun PlaylistWithTracks.toPlaylist(): Playlist {
    return Playlist(
        id = this.playlist.id,
        name = this.playlist.name,
        description = this.playlist.description,
        coverImageUri = this.playlist.coverImageUri,
        tracks = this.tracks.map { it.toTrack() }
    )
}
