package com.nadeops.app.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nadeops.app.domain.model.AppSettings
import com.nadeops.app.domain.model.ExecutePack
import com.nadeops.app.domain.model.LearningStatus
import com.nadeops.app.domain.model.UtilityDetail
import com.nadeops.app.domain.repository.ContentRepository
import com.nadeops.app.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class UtilityDetailUiState(
    val detail: UtilityDetail? = null,
    val settings: AppSettings = AppSettings(),
)

class UtilityDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val contentRepository: ContentRepository,
    settingsRepository: SettingsRepository,
) : ViewModel() {
    private val utilityId = checkNotNull(savedStateHandle.get<String>("utilityId"))

    val uiState: StateFlow<UtilityDetailUiState> = combine(
        contentRepository.observeUtilityDetail(utilityId),
        settingsRepository.settings,
    ) { detail, settings ->
        UtilityDetailUiState(
            detail = detail,
            settings = settings,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UtilityDetailUiState(),
    )

    init {
        viewModelScope.launch {
            contentRepository.markViewed(utilityId)
        }
    }

    fun toggleFavorite() {
        viewModelScope.launch {
            contentRepository.toggleFavorite(utilityId)
        }
    }

    fun updateLearningStatus(status: LearningStatus) {
        viewModelScope.launch {
            contentRepository.updateLearningStatus(utilityId, status)
        }
    }

    fun saveNote(text: String) {
        viewModelScope.launch {
            contentRepository.savePersonalNote(utilityId, text)
        }
    }
}

data class ExecutePackDetailUiState(
    val pack: ExecutePack? = null,
)

class ExecutePackDetailViewModel(
    savedStateHandle: SavedStateHandle,
    contentRepository: ContentRepository,
) : ViewModel() {
    private val packId = checkNotNull(savedStateHandle.get<String>("packId"))

    val uiState: StateFlow<ExecutePackDetailUiState> = contentRepository.observeExecutePacks()
        .map { packs ->
            ExecutePackDetailUiState(pack = packs.firstOrNull { it.id == packId })
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ExecutePackDetailUiState(),
        )
}
