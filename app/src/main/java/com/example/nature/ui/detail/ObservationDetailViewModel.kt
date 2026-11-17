package com.example.nature.ui.detail

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.nature.data.FavoritesRepository
import com.example.nature.data.ObservationRepository
import com.example.nature.data.settingsDataStore
import com.example.nature.data.toLoadError
import com.example.nature.ui.navigation.NatureDestinations
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ObservationDetailViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {

    private val observationId: Long = savedStateHandle.get<Long>(NatureDestinations.OBSERVATION_ID) ?: -1L
    private val observationRepository = ObservationRepository()
    private val favoritesRepository = FavoritesRepository(application.settingsDataStore)

    private val _uiState = MutableStateFlow(ObservationDetailUiState(observationId = observationId))
    val uiState: StateFlow<ObservationDetailUiState> = combine(
        _uiState,
        favoritesRepository.favoriteIds
    ) { state, favoriteIds ->
        state.copy(isFavorite = observationId in favoriteIds)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = _uiState.value
    )

    fun onToggleFavorite() {
        viewModelScope.launch {
            favoritesRepository.toggleFavorite(observationId)
        }
    }

    init {
        loadObservation()
    }

    fun onRetryClicked() {
        loadObservation()
    }

    private fun loadObservation() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val observation = observationRepository.getObservation(observationId)
                _uiState.update { it.copy(isLoading = false, observation = observation) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.toLoadError()) }
            }
        }
    }
}
