package com.nadeops.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nadeops.app.domain.model.GameMap
import com.nadeops.app.domain.repository.ContentRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class HomeUiState(
    val maps: List<GameMap> = emptyList(),
)

class HomeViewModel(
    contentRepository: ContentRepository,
) : ViewModel() {
    val uiState: StateFlow<HomeUiState> = contentRepository.observeMaps()
        .map { maps -> HomeUiState(maps = maps) }
        .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState(),
    )
}
