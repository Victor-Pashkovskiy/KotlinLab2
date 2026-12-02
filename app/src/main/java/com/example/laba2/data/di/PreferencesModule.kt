package com.example.laba2.data.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import com.example.laba2.data.preferences.SearchHistoryPreferences
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

private val Context.searchHistoryDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "search_history"
)

val preferencesModule = module {
    single<DataStore<Preferences>> { androidContext().searchHistoryDataStore }
    single { SearchHistoryPreferences(get()) }
}
