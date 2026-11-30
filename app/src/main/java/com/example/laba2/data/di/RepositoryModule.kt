package com.example.laba2.data.di

import androidx.room.Room
import com.example.laba2.data.database.AppDatabase
import com.example.laba2.data.PlaylistsRepositoryImpl
import com.example.laba2.domain.api.PlaylistsRepository
import com.example.laba2.domain.api.TracksRepository
import com.example.laba2.data.network.TracksRepositoryImpl
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val databaseModule = module {
    single {
        Room.databaseBuilder(
            androidContext(),
            AppDatabase::class.java,
            "playlists_maker.db"
        ).build()
    }
}

val repositoryModule = module {
    single<TracksRepository> {
        TracksRepositoryImpl(database = get())
    }
    single<PlaylistsRepository> {
        PlaylistsRepositoryImpl(database = get())
    }
}