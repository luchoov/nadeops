package com.nadeops.app.ui.practice

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nadeops.app.domain.model.LearningStatus
import com.nadeops.app.domain.model.UtilitySummary
import com.nadeops.app.domain.repository.ContentRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class PracticeUiState(
    val pending: List<UtilitySummary> = emptyList(),
    val practicing: List<UtilitySummary> = emptyList(),
    val mastered: List<UtilitySummary> = emptyList(),
)

class PracticeViewModel(
    contentRepository: ContentRepository,
) : ViewModel() {
    val uiState: StateFlow<PracticeUiState> = contentRepository.observeUtilities()
        .map { utilities ->
            PracticeUiState(
                pending = utilities.filter { it.learningStatus == LearningStatus.PENDING },
                practicing = utilities.filter { it.learningStatus == LearningStatus.PRACTICING },
                mastered = utilities.filter { it.learningStatus == LearningStatus.MASTERED },
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = PracticeUiState(),
        )
}

