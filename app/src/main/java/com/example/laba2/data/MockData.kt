package com.example.laba2.data

import com.example.laba2.domain.model.Playlist
import com.example.laba2.domain.model.Track

object MockData {
    // Теперь seed используется в строке, чтобы не было предупреждения
    private fun art(seed: Int) = "https://dummyimage.com/200x200/3772E7/FFFFFF.png&text=Cover$seed"

    val tracks: List<Track> = listOf(
        Track(1, "Yesterday (Remastered 2009)", "The Beatles", 175_000, art(1)),
        Track(2, "Here Comes The Sun (Remastered 2009)", "The Beatles", 241_000, art(2)),
        Track(3, "No Reply", "The Beatles", 312_000, art(3)),
        Track(4, "Let It Be", "The Beatles", 361_000, art(4)),
        Track(5, "Girl", "The Beatles", 251_000, art(5)),
        Track(6, "Michelle", "The Beatles", 181_000, art(6)),
        Track(7, "Eleanor Rigby", "The Beatles", 372_000, art(7)),
        Track(8, "Come Together", "The Beatles", 249_000, art(8)),
        Track(9, "Help!", "The Beatles", 232_000, art(9))
    )

    val playlists: List<Playlist> = listOf(
        Playlist(
            id = 1,
            name = "Best songs 2021",
            description = "Мои любимые песни",
            coverImageUri = art(101),
            tracks = emptyList()
        ),
        Playlist(
            id = 2,
            name = "Summer Party",
            description = "Летнее настроение",
            coverImageUri = art(102),
            tracks = emptyList()
        ),
        Playlist(
            id = 3,
            name = "Morning",
            description = "Утренний плейлист",
            coverImageUri = art(103),
            tracks = emptyList()
        )
    )

    val searchHistory: MutableList<Track> = mutableListOf(
        tracks[0], tracks[1], tracks[2], tracks[3], tracks[4]
    )

    val favorites: MutableList<Track> = mutableListOf()
}