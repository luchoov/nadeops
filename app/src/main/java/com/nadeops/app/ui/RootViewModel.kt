package com.nadeops.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nadeops.app.domain.model.AppSettings
import com.nadeops.app.domain.repository.ContentRepository
import com.nadeops.app.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class RootUiState(
    val isBootstrapping: Boolean = true,
    val settings: AppSettings = AppSettings(),
    val errorMessage: String? = null,
)

class RootViewModel(
    private val contentRepository: ContentRepository,
    settingsRepository: SettingsRepository,
) : ViewModel() {
    private val isBootstrapping = MutableStateFlow(true)
    private val errorMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<RootUiState> = combine(
        settingsRepository.settings,
        isBootstrapping,
        errorMessage,
    ) { settings, loading, error ->
        RootUiState(
            isBootstrapping = loading,
            settings = settings,
            errorMessage = error,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = RootUiState(),
    )

    init {
        bootstrap()
    }

    fun retryBootstrap() {
        bootstrap()
    }

    private fun bootstrap() {
        viewModelScope.launch {
            isBootstrapping.value = true
            errorMessage.value = null
            runCatching { contentRepository.seedIfNeeded() }
                .onFailure { throwable ->
                    errorMessage.value = throwable.message ?: "Seed failed."
                }
            isBootstrapping.value = false
        }
    }
}

