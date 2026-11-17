package com.example.nature.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringSetPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.io.IOException

class FavoritesRepository(
    private val dataStore: DataStore<Preferences>
) {

    val favoriteIds: Flow<Set<Long>> = dataStore.data
        .catch { error ->
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map { preferences ->
            preferences[FAVORITE_IDS].orEmpty().mapNotNull { it.toLongOrNull() }.toSet()
        }
        .distinctUntilChanged()

    suspend fun toggleFavorite(id: Long) {
        dataStore.edit { preferences ->
            val current = preferences[FAVORITE_IDS].orEmpty()
            val key = id.toString()
            preferences[FAVORITE_IDS] = if (key in current) current - key else current + key
        }
    }

    private companion object {
        val FAVORITE_IDS = stringSetPreferencesKey("favorite_observation_ids")
    }
}
