package com.nadeops.app.ui.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nadeops.app.domain.model.UtilitySummary
import com.nadeops.app.domain.repository.ContentRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class FavoritesUiState(
    val items: List<UtilitySummary> = emptyList(),
)

class FavoritesViewModel(
    contentRepository: ContentRepository,
) : ViewModel() {
    val uiState: StateFlow<FavoritesUiState> = contentRepository.observeUtilities()
        .map { utilities -> FavoritesUiState(items = utilities.filter { it.isFavorite }) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = FavoritesUiState(),
        )
}

