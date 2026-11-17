package com.example.nature.ui.favorites

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.nature.data.FavoritesRepository
import com.example.nature.data.ObservationRepository
import com.example.nature.data.SettingsRepository
import com.example.nature.data.settingsDataStore
import com.example.nature.data.toLoadError
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class FavoritesViewModel(application: Application) : AndroidViewModel(application) {

    private val favoritesRepository = FavoritesRepository(application.settingsDataStore)
    private val settingsRepository = SettingsRepository(application.settingsDataStore)
    private val observationRepository = ObservationRepository()

    private val _uiState = MutableStateFlow(FavoritesUiState())

    val uiState: StateFlow<FavoritesUiState> = combine(
        _uiState,
        settingsRepository.showScientificNames
    ) { state, showScientificNames ->
        state.copy(showScientificNames = showScientificNames)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = _uiState.value
    )

    private var loadJob: Job? = null

    init {
        viewModelScope.launch {
            favoritesRepository.favoriteIds.collect { ids -> onFavoriteIdsChanged(ids) }
        }
    }

    fun onToggleFavorite(id: Long) {
        viewModelScope.launch {
            favoritesRepository.toggleFavorite(id)
        }
    }

    fun onRetryClicked() {
        loadFavorites(_uiState.value.favoriteIds)
    }

    private fun onFavoriteIdsChanged(ids: Set<Long>) {
        _uiState.update { it.copy(favoriteIds = ids) }
        if (ids.isEmpty()) {
            loadJob?.cancel()
            _uiState.update { it.copy(content = FavoritesContent.Empty) }
            return
        }
        val loaded = (_uiState.value.content as? FavoritesContent.Success)?.observations
        val loadedIds = loaded?.map { it.id }?.toSet().orEmpty()
        if (loaded != null && ids.all { it in loadedIds }) {
            _uiState.update {
                it.copy(content = FavoritesContent.Success(loaded.filter { observation -> observation.id in ids }))
            }
            return
        }
        loadFavorites(ids)
    }

    private fun loadFavorites(ids: Set<Long>) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(content = FavoritesContent.Loading) }
            val content = try {
                val observations = observationRepository.getObservationsByIds(ids.sortedDescending())
                if (observations.isEmpty()) FavoritesContent.Empty else FavoritesContent.Success(observations)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                FavoritesContent.Error(e.toLoadError())
            }
            _uiState.update { it.copy(content = content) }
        }
    }
}
