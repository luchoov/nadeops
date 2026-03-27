package com.nadeops.app.ui.recents

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nadeops.app.domain.model.UtilitySummary
import com.nadeops.app.domain.repository.ContentRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class RecentsUiState(
    val items: List<UtilitySummary> = emptyList(),
)

class RecentsViewModel(
    contentRepository: ContentRepository,
) : ViewModel() {
    val uiState: StateFlow<RecentsUiState> = contentRepository.observeUtilities()
        .map { utilities ->
            RecentsUiState(
                items = utilities
                    .filter { it.lastViewedAt != null }
                    .sortedByDescending { it.lastViewedAt },
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = RecentsUiState(),
        )
}

