package com.nadeops.app.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nadeops.app.domain.model.AppSettings
import com.nadeops.app.domain.model.Side
import com.nadeops.app.domain.model.SortMode
import com.nadeops.app.domain.model.ThemePreference
import com.nadeops.app.domain.repository.ContentRepository
import com.nadeops.app.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SettingsUiState(
    val settings: AppSettings = AppSettings(),
    val isResetting: Boolean = false,
)

class SettingsViewModel(
    private val contentRepository: ContentRepository,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {
    private val isResetting = MutableStateFlow(false)

    val uiState: StateFlow<SettingsUiState> = combine(
        settingsRepository.settings,
        isResetting,
    ) { settings, resetting ->
        SettingsUiState(
            settings = settings,
            isResetting = resetting,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState(),
    )

    fun setTheme(themePreference: ThemePreference) {
        viewModelScope.launch {
            settingsRepository.setTheme(themePreference)
        }
    }

    fun setAutoplay(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setAutoplayVideo(enabled)
        }
    }

    fun setMute(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setMuteVideo(enabled)
        }
    }

    fun setDefaultSide(side: Side?) {
        viewModelScope.launch {
            settingsRepository.setDefaultSide(side)
        }
    }

    fun setDefaultOnlyInstants(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setDefaultOnlyInstants(enabled)
        }
    }

    fun setSortMode(sortMode: SortMode) {
        viewModelScope.launch {
            settingsRepository.setSortMode(sortMode)
        }
    }

    fun resetDatabase() {
        viewModelScope.launch {
            isResetting.value = true
            runCatching { contentRepository.resetAndReseed() }
            isResetting.value = false
        }
    }
}
