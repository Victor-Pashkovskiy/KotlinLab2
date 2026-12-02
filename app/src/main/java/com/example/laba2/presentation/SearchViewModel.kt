package com.example.laba2.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.laba2.domain.api.SearchHistoryRepository
import com.example.laba2.domain.api.TracksRepository
import com.example.laba2.domain.model.Track
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class)
class SearchViewModel(
    private val tracksRepository: TracksRepository,
    private val searchHistoryRepository: SearchHistoryRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _screenState = MutableStateFlow<SearchState>(SearchState.Initial)
    val screenState = _screenState.asStateFlow()

    private val _history = MutableStateFlow<List<String>>(emptyList())
    val history = _history.asStateFlow()

    private var lastQuery = ""
    private var lastSearchedQuery = ""

    init {
        viewModelScope.launch {
            _history.value = searchHistoryRepository.getHistory()
        }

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
        lastQuery = query
        _searchQuery.value = query
        if (query.isBlank()) {
            lastSearchedQuery = ""
            _screenState.value = SearchState.Initial
        }
    }

    /** Поиск по текущему запросу (кнопка «Лупа» / IME). */
    fun search() {
        if (lastQuery.isNotBlank() && lastQuery != lastSearchedQuery) {
            performSearch(lastQuery, force = true)
        }
    }

    fun retry() {
        if (lastQuery.isNotBlank()) performSearch(lastQuery, force = true)
    }

    private fun performSearch(request: String, force: Boolean = false) {
        if (!force && request == lastSearchedQuery) return
        lastSearchedQuery = request

        viewModelScope.launch {
            _screenState.value = SearchState.Searching
            try {
                searchHistoryRepository.addToHistory(request)
                _history.update { current ->
                    (listOf(request) + current.filterNot { it == request }).take(MAX_HISTORY_SIZE)
                }

                val list = tracksRepository.searchTracks(request)
                _screenState.value = SearchState.Success(list)
            } catch (e: Exception) {
                _screenState.value = SearchState.Fail(e.message ?: "Ошибка поиска")
            }
        }
    }

    fun clearSearch() {
        lastSearchedQuery = ""
        _screenState.value = SearchState.Initial
    }

    private companion object {
        const val MAX_HISTORY_SIZE = 10
    }
}

sealed class SearchState {
    object Initial : SearchState()
    object Searching : SearchState()
    data class Success(val foundList: List<Track>) : SearchState()
    data class Fail(val error: String) : SearchState()
}
