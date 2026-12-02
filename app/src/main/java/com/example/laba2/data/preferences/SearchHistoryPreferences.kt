package com.example.laba2.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.CoroutineName
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class SearchHistoryPreferences(
    private val dataStore: DataStore<Preferences>,
    private val coroutineScope: CoroutineScope = CoroutineScope(
        CoroutineName("search-history-preferences") + SupervisorJob()
    )
) {
    fun addEntry(word: String) {
        val entry = word.trim()
        if (entry.isEmpty()) return

        coroutineScope.launch {
            dataStore.edit { preferences ->
                val historyString = preferences[preferencesKey].orEmpty()
                val history = if (historyString.isNotEmpty()) {
                    historyString.split(SEPARATOR).toMutableList()
                } else {
                    mutableListOf()
                }

                history.remove(entry)
                history.add(0, entry)

                preferences[preferencesKey] = history.take(MAX_ENTRIES).joinToString(SEPARATOR)
            }
        }
    }

    suspend fun getEntries(): List<String> {
        val historyString = dataStore.data.first()[preferencesKey].orEmpty()
        return if (historyString.isEmpty()) {
            emptyList()
        } else {
            historyString.split(SEPARATOR)
        }
    }

    private companion object {
        const val MAX_ENTRIES = 10
        const val SEPARATOR = "\u001F"

        val preferencesKey = stringPreferencesKey("search_history")
    }
}
