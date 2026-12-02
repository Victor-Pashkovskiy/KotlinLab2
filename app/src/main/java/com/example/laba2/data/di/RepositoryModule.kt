package com.example.laba2.data.di

import androidx.room.Room
import com.example.laba2.data.PlaylistsRepositoryImpl
import com.example.laba2.data.SearchHistoryRepositoryImpl
import com.example.laba2.data.database.AppDatabase
import com.example.laba2.data.network.TracksRepositoryImpl
import com.example.laba2.domain.api.PlaylistsRepository
import com.example.laba2.domain.api.SearchHistoryRepository
import com.example.laba2.domain.api.TracksRepository
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val databaseModule = module {
    single {
        Room.databaseBuilder(
            androidContext(),
            AppDatabase::class.java,
            "playlists_maker_v2.db"
        )
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
    }
}

val repositoryModule = module {
    single<TracksRepository> { TracksRepositoryImpl(database = get()) }
    single<PlaylistsRepository> { PlaylistsRepositoryImpl(database = get()) }
    single<SearchHistoryRepository> { SearchHistoryRepositoryImpl(get()) }
}
