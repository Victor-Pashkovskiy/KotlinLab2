package com.example.laba2

import com.example.laba2.data.TracksStorage
import com.example.laba2.data.TracksStorageImpl
import com.example.laba2.data.network.TracksRepositoryImpl
import com.example.laba2.domain.api.TracksRepository

object Creator {

    fun getTracksStorage(): TracksStorage {
        return TracksStorageImpl()
    }

    fun getTracksRepository(): TracksRepository {
        return TracksRepositoryImpl(getTracksStorage())
    }

}