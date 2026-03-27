package com.nadeops.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nadeops.app.core.appViewModel
import com.nadeops.app.domain.model.Side
import com.nadeops.app.domain.model.SortMode
import com.nadeops.app.domain.model.ThemePreference
import com.nadeops.app.domain.model.UtilitySummary
import com.nadeops.app.ui.favorites.FavoritesUiState
import com.nadeops.app.ui.favorites.FavoritesViewModel
import com.nadeops.app.ui.practice.PracticeUiState
import com.nadeops.app.ui.practice.PracticeViewModel
import com.nadeops.app.ui.recents.RecentsUiState
import com.nadeops.app.ui.recents.RecentsViewModel
import com.nadeops.app.ui.settings.SettingsUiState
import com.nadeops.app.ui.settings.SettingsViewModel

@Composable
fun FavoritesRoute(
    paddingValues: PaddingValues,
    onOpenUtility: (String) -> Unit,
) {
    val viewModel: FavoritesViewModel = appViewModel { container ->
        FavoritesViewModel(container.contentRepository)
    }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    UtilityCollectionScreen(
        paddingValues = paddingValues,
        title = "Favorites",
        subtitle = "Pinned lineups for quick repeat access.",
        items = uiState.items,
        emptyTitle = "No favorites yet",
        emptyDescription = "Mark a lineup as favorite from the detail screen.",
        onOpenUtility = onOpenUtility,
    )
}

@Composable
fun PracticeRoute(
    paddingValues: PaddingValues,
    onOpenUtility: (String) -> Unit,
) {
    val viewModel: PracticeViewModel = appViewModel { container ->
        PracticeViewModel(container.contentRepository)
    }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    PracticeScreen(
        paddingValues = paddingValues,
        uiState = uiState,
        onOpenUtility = onOpenUtility,
    )
}

@Composable
fun RecentsRoute(
    paddingValues: PaddingValues,
    onOpenUtility: (String) -> Unit,
) {
    val viewModel: RecentsViewModel = appViewModel { container ->
        RecentsViewModel(container.contentRepository)
    }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    UtilityCollectionScreen(
        paddingValues = paddingValues,
        title = "Recents",
        subtitle = "Last viewed local utility details.",
        items = uiState.items,
        emptyTitle = "No recent activity",
        emptyDescription = "Open any lineup detail to populate this section.",
        onOpenUtility = onOpenUtility,
    )
}

@Composable
fun SettingsRoute(
    paddingValues: PaddingValues,
) {
    val viewModel: SettingsViewModel = appViewModel { container ->
        SettingsViewModel(
            contentRepository = container.contentRepository,
            settingsRepository = container.settingsRepository,
        )
    }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    SettingsScreen(
        paddingValues = paddingValues,
        uiState = uiState,
        onThemeChange = viewModel::setTheme,
        onAutoplayChange = viewModel::setAutoplay,
        onMuteChange = viewModel::setMute,
        onDefaultSideChange = viewModel::setDefaultSide,
        onDefaultOnlyInstantsChange = viewModel::setDefaultOnlyInstants,
        onSortModeChange = viewModel::setSortMode,
        onResetDatabase = viewModel::resetDatabase,
    )
}

@Composable
private fun UtilityCollectionScreen(
    paddingValues: PaddingValues,
    title: String,
    subtitle: String,
    items: List<UtilitySummary>,
    emptyTitle: String,
    emptyDescription: String,
    onOpenUtility: (String) -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = paddingValues.calculateTopPadding() + 20.dp,
            bottom = paddingValues.calculateBottomPadding() + 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            ScreenTitle(
                title = title,
                subtitle = subtitle,
            )
        }
        if (items.isEmpty()) {
            item {
                EmptyStatePanel(
                    title = emptyTitle,
                    description = emptyDescription,
                )
            }
        } else {
            items(items, key = { it.id }) { item ->
                UtilityCompactCard(
                    item = item,
                    onClick = { onOpenUtility(item.id) },
                )
            }
        }
    }
}

@Composable
private fun PracticeScreen(
    paddingValues: PaddingValues,
    uiState: PracticeUiState,
    onOpenUtility: (String) -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = paddingValues.calculateTopPadding() + 20.dp,
            bottom = paddingValues.calculateBottomPadding() + 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            ScreenTitle(
                title = "Practice",
                subtitle = "Track what still needs reps and what is already mastered.",
            )
        }

        practiceSection("Pending", uiState.pending, onOpenUtility)
        practiceSection("Practicing", uiState.practicing, onOpenUtility)
        practiceSection("Mastered", uiState.mastered, onOpenUtility)
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.practiceSection(
    title: String,
    items: List<UtilitySummary>,
    onOpenUtility: (String) -> Unit,
) {
    item {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
        )
    }
    if (items.isEmpty()) {
        item {
            EmptyStatePanel(
                title = "No $title items",
                description = "Update the learning status from a utility detail.",
            )
        }
    } else {
        items(items, key = { it.id }) { item ->
            UtilityCompactCard(
                item = item,
                onClick = { onOpenUtility(item.id) },
            )
        }
    }
}

@Composable
private fun SettingsScreen(
    paddingValues: PaddingValues,
    uiState: SettingsUiState,
    onThemeChange: (ThemePreference) -> Unit,
    onAutoplayChange: (Boolean) -> Unit,
    onMuteChange: (Boolean) -> Unit,
    onDefaultSideChange: (Side?) -> Unit,
    onDefaultOnlyInstantsChange: (Boolean) -> Unit,
    onSortModeChange: (SortMode) -> Unit,
    onResetDatabase: () -> Unit,
) {
    Scaffold(
        modifier = Modifier.padding(bottom = paddingValues.calculateBottomPadding()),
    ) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = innerPadding.calculateTopPadding() + 20.dp,
                bottom = 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                ScreenTitle(
                    title = "Settings",
                    subtitle = "Everything stays local: theme, media behavior and default browse behavior.",
                )
            }

            item {
                SettingsCard(title = "Theme") {
                    ChoiceChipRow(
                        options = ThemePreference.entries,
                        selected = uiState.settings.theme,
                        allLabel = "System",
                        label = { it.name.lowercase().replaceFirstChar(Char::uppercase) },
                        onSelect = { onThemeChange(it ?: ThemePreference.SYSTEM) },
                    )
                }
            }

            item {
                SettingsCard(title = "Video") {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SettingToggle(
                            title = "Autoplay local video",
                            checked = uiState.settings.autoplayVideo,
                            onCheckedChange = onAutoplayChange,
                        )
                        SettingToggle(
                            title = "Mute video by default",
                            checked = uiState.settings.muteVideo,
                            onCheckedChange = onMuteChange,
                        )
                    }
                }
            }

            item {
                SettingsCard(title = "Default Filters") {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        ChoiceChipRow(
                            options = listOf(Side.T, Side.CT, Side.GENERAL),
                            selected = uiState.settings.defaultFilters.side,
                            label = { it.label },
                            onSelect = onDefaultSideChange,
                        )
                        SettingToggle(
                            title = "Open lists with only instants enabled",
                            checked = uiState.settings.defaultFilters.onlyInstants,
                            onCheckedChange = onDefaultOnlyInstantsChange,
                        )
                    }
                }
            }

            item {
                SettingsCard(title = "Sort Mode") {
                    ChoiceChipRow(
                        options = SortMode.entries,
                        selected = uiState.settings.sortMode,
                        allLabel = "Map order",
                        label = { it.label },
                        onSelect = { it?.let(onSortModeChange) },
                    )
                }
            }

            item {
                SettingsCard(title = "Database") {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "Reset clears local state and reseeds the Room database from bundled JSON assets.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Button(
                            onClick = onResetDatabase,
                            enabled = !uiState.isResetting,
                        ) {
                            Text(if (uiState.isResetting) "Resetting..." else "Reset and Reseed")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable () -> Unit,
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
            )
            content()
        }
    }
}

@Composable
private fun SettingToggle(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
        )
    }
}
