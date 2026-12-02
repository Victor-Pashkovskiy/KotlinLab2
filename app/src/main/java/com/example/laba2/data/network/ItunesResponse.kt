package com.example.laba2.data.network

import com.google.gson.annotations.SerializedName

data class ItunesResponse(
    @SerializedName("resultCount") val resultCount: Int = 0,
    @SerializedName("results") val results: List<ItunesTrack> = emptyList()
)

data class ItunesTrack(
    @SerializedName("trackId") val trackId: Long = 0L,
    @SerializedName("trackName") val trackName: String = "",
    @SerializedName("artistName") val artistName: String = "",
    @SerializedName("collectionName") val collectionName: String? = null,
    @SerializedName("trackTimeMillis") val trackTimeMillis: Long? = null,
    @SerializedName("artworkUrl100") val artworkUrl100: String? = null,
    @SerializedName("releaseDate") val releaseDate: String? = null,
    @SerializedName("primaryGenreName") val primaryGenreName: String? = null,
    @SerializedName("country") val country: String? = null,
    @SerializedName("previewUrl") val previewUrl: String? = null
)
