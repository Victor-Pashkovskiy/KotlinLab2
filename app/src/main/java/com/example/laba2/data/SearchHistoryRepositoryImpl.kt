package com.example.laba2.data

import com.example.laba2.data.preferences.SearchHistoryPreferences
import com.example.laba2.domain.api.SearchHistoryRepository

class SearchHistoryRepositoryImpl(
    private val preferences: SearchHistoryPreferences
) : SearchHistoryRepository {
    override suspend fun getHistory(): List<String> = preferences.getEntries()
    override fun addToHistory(word: String) = preferences.addEntry(word)
}
