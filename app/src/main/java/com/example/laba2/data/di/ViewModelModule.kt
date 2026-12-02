package com.example.laba2.data.di

import com.example.laba2.presentation.PlaylistViewModel
import com.example.laba2.presentation.PlaylistsViewModel
import com.example.laba2.presentation.SearchViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val viewModelModule = module {
    viewModel { SearchViewModel(get(), get()) }
    viewModel { PlaylistsViewModel(get(), get()) }
    viewModel { (playlistId: Long) -> PlaylistViewModel(get(), get(), playlistId) }
}
