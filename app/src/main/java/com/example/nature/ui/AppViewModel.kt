package com.example.nature.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.nature.data.SettingsRepository
import com.example.nature.data.ThemeMode
import com.example.nature.data.settingsDataStore
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Стан рівня застосунку: обрана тема. Живе в MainActivity, тож спільний для всіх екранів. */
class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepository = SettingsRepository(application.settingsDataStore)

    /** null — тему ще не прочитано з DataStore; поки так, тримаємо splash, щоб не блимнула не та схема. */
    val themeMode: StateFlow<ThemeMode?> = settingsRepository.themeMode
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = null
        )

    fun onThemeModeChange(mode: ThemeMode) {
        viewModelScope.launch {
            settingsRepository.setThemeMode(mode)
        }
    }
}
