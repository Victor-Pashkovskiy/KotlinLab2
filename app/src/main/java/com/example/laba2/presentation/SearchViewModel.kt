package com.example.laba2.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.laba2.data.network.TracksRepositoryImpl
import com.example.laba2.domain.api.TracksRepository
import com.example.laba2.domain.model.Track
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

@OptIn(FlowPreview::class)
class SearchViewModel(
    private val tracksRepository: TracksRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _screenState = MutableStateFlow<SearchState>(SearchState.Initial)
    val screenState = _screenState.asStateFlow()

    private val _history = MutableStateFlow<List<Track>>(emptyList())
    val history = _history.asStateFlow()

    init {
        viewModelScope.launch {
            _searchQuery
                .debounce(1000)
                .distinctUntilChanged()
                .collect { query ->
                    if (query.isNotBlank()) performSearch(query)
                }
        }
    }

    fun updateQuery(query: String) {
        _searchQuery.value = query
    }

    private fun performSearch(request: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _screenState.update { SearchState.Searching }
                val list = tracksRepository.searchTracks(request)
                _screenState.update { SearchState.Success(list) }
            } catch (e: IOException) {
                _screenState.update { SearchState.Fail(e.message ?: "Ошибка") }
            }
        }
    }

    fun addToHistory(track: Track) {
        val current = _history.value.toMutableList()
        current.removeAll { it.id == track.id }
        current.add(0, track)
        if (current.size > 10) {
            current.removeAt(current.lastIndex)
        }
        _history.update { current }
    }

    fun clearSearch() {
        _screenState.update { SearchState.Initial }
    }

    companion object {
        fun getViewModelFactory(): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    // Передаем реализацию репозитория без аргументов
                    return SearchViewModel(TracksRepositoryImpl()) as T
                }
            }
    }
}