package com.example.laba2.data.di

import com.example.laba2.presentation.PlaylistsViewModel
import com.example.laba2.presentation.SearchViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val viewModelModule = module {
    // Для SearchViewModel нужен только TracksRepository
    viewModel { SearchViewModel(get()) }

    // Для PlaylistsViewModel нужны и PlaylistsRepository, и TracksRepository
    viewModel { PlaylistsViewModel(get(), get()) }
}