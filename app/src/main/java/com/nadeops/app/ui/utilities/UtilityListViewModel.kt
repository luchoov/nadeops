package com.nadeops.app.ui.utilities

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nadeops.app.domain.model.UtilitySummary
import com.nadeops.app.domain.repository.ContentRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class UtilityListUiState(
    val title: String = "",
    val subtitle: String = "",
    val category: UtilityListCategory = UtilityListCategory.ALL,
    val mapId: String = "all",
    val items: List<UtilitySummary> = emptyList(),
)

class UtilityListViewModel(
    savedStateHandle: SavedStateHandle,
    contentRepository: ContentRepository,
) : ViewModel() {
    private val mapId = checkNotNull(savedStateHandle.get<String>("mapId"))
    private val category = UtilityListCategory.fromRoute(savedStateHandle.get<String>("category"))

    val uiState: StateFlow<UtilityListUiState> = contentRepository.observeUtilities()
        .map { utilities ->
            val catalog = utilities
                .filter { mapId == "all" || it.mapId == mapId }
                .filter { category.matches(it, mapId) }
                .sortedWith(category.comparator())

            UtilityListUiState(
                title = category.title,
                subtitle = when {
                    category == UtilityListCategory.INSTANT_WINDOW_SMOKES ->
                        "Mirage T spawn. Open the image that matches your instant."
                    mapId == "all" -> "All maps"
                    else -> mapId.replaceFirstChar(Char::uppercase)
                },
                category = category,
                mapId = mapId,
                items = catalog,
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UtilityListUiState(category = category, mapId = mapId),
        )
}

private fun UtilityListCategory.comparator(): Comparator<UtilitySummary> = when (this) {
    UtilityListCategory.INSTANT_WINDOW_SMOKES -> compareBy<UtilitySummary>({ it.instantWindowOrder() }, { it.name.lowercase() })
    else -> compareBy<UtilitySummary>({ it.mapOrderIndex }, { it.name.lowercase() })
}

private fun UtilitySummary.instantWindowOrder(): Int = when (technique.lowercase()) {
    "w + jumpthrow" -> 0
    "jumpthrow" -> 1
    "crouch + jumpthrow" -> 2
    "shift + jumpthrow" -> 3
    "run + jumpthrow" -> 4
    else -> Int.MAX_VALUE
}
