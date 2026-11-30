package com.example.laba2.data.database

import com.example.laba2.data.database.entity.PlaylistEntity
import com.example.laba2.data.database.entity.TrackEntity
import com.example.laba2.domain.model.Playlist
import com.example.laba2.domain.model.Track

fun TrackEntity.toTrack(): Track {
    return Track(
        id = this.id,
        trackName = this.trackName,
        artistName = this.artistName,
        trackTime = this.trackTime,
        artworkUrl100 = this.image,
        favorite = this.favorite
    )
}

fun Track.toEntity(): TrackEntity {
    return TrackEntity(
        id = this.id,
        trackName = this.trackName,
        artistName = this.artistName,
        trackTime = this.trackTime,
        image = this.artworkUrl100 ?: "",
        favorite = this.favorite
    )
}

fun PlaylistEntity.toPlaylist(tracks: List<Track> = emptyList()): Playlist {
    return Playlist(
        id = this.id,
        name = this.name,
        description = this.description,
        tracks = tracks
    )
}