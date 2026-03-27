package com.nadeops.app.ui.editor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nadeops.app.domain.model.GameMap
import com.nadeops.app.domain.model.NewUtilityInput
import com.nadeops.app.domain.repository.ContentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UtilityEditorUiState(
    val maps: List<GameMap> = emptyList(),
    val isSaving: Boolean = false,
    val createdUtilityId: String? = null,
    val errorMessage: String? = null,
)

class UtilityEditorViewModel(
    private val contentRepository: ContentRepository,
) : ViewModel() {
    private val isSaving = MutableStateFlow(false)
    private val createdUtilityId = MutableStateFlow<String?>(null)
    private val errorMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<UtilityEditorUiState> = combine(
        contentRepository.observeMaps(),
        isSaving,
        createdUtilityId,
        errorMessage,
    ) { maps, saving, createdId, error ->
        UtilityEditorUiState(
            maps = maps,
            isSaving = saving,
            createdUtilityId = createdId,
            errorMessage = error,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UtilityEditorUiState(),
    )

    fun saveUtility(
        input: NewUtilityInput,
        mediaUris: List<String>,
    ) {
        viewModelScope.launch {
            isSaving.value = true
            errorMessage.value = null
            createdUtilityId.value = null

            runCatching {
                contentRepository.addUtility(input = input, mediaUris = mediaUris)
            }.onSuccess { createdId ->
                createdUtilityId.value = createdId
            }.onFailure { throwable ->
                errorMessage.value = throwable.message ?: "Could not save lineup."
            }

            isSaving.value = false
        }
    }

    fun consumeCreatedState() {
        createdUtilityId.update { null }
    }
}
