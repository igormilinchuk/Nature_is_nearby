package com.example.nature.ui.favorites

import com.example.nature.data.LoadError
import com.example.nature.data.Observation
import com.example.nature.data.SettingsRepository

sealed interface FavoritesContent {
    data object Loading : FavoritesContent
    data class Error(val error: LoadError) : FavoritesContent
    data object Empty : FavoritesContent
    data class Success(val observations: List<Observation>) : FavoritesContent
}

data class FavoritesUiState(
    val content: FavoritesContent = FavoritesContent.Loading,
    val favoriteIds: Set<Long> = emptySet(),
    val showScientificNames: Boolean = SettingsRepository.DEFAULT_SHOW_SCIENTIFIC_NAMES
)
