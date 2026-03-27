package com.nadeops.app.ui.map

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nadeops.app.domain.model.GameMap
import com.nadeops.app.domain.repository.ContentRepository
import com.nadeops.app.ui.utilities.UtilityListCategory
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class MapCategoryStat(
    val category: UtilityListCategory,
    val count: Int,
)

data class MapUiState(
    val map: GameMap? = null,
    val categories: List<MapCategoryStat> = emptyList(),
)

class MapViewModel(
    savedStateHandle: SavedStateHandle,
    contentRepository: ContentRepository,
) : ViewModel() {
    private val mapId = checkNotNull(savedStateHandle.get<String>("mapId"))

    val uiState: StateFlow<MapUiState> = combine(
        contentRepository.observeMaps(),
        contentRepository.observeUtilities(),
    ) { maps, utilities ->
        val map = maps.firstOrNull { it.id == mapId }
        val filtered = utilities.filter { it.mapId == mapId }
        MapUiState(
            map = map,
            categories = UtilityListCategory.mapScreenEntriesFor(mapId).map { category ->
                MapCategoryStat(
                    category = category,
                    count = filtered.count { category.matches(it, mapId) },
                )
            },
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MapUiState(),
    )
}
