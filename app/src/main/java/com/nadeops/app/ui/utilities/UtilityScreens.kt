package com.nadeops.app.ui.utilities

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.createSavedStateHandle
import coil3.compose.AsyncImage
import com.nadeops.app.core.appViewModel
import com.nadeops.app.core.assets.imageAssetData
import com.nadeops.app.domain.model.LearningStatus
import com.nadeops.app.domain.model.UtilitySummary
import com.nadeops.app.ui.components.ChoiceChipRow
import com.nadeops.app.ui.components.EmptyStatePanel
import com.nadeops.app.ui.components.MediaGallery
import com.nadeops.app.ui.components.MetadataChip
import com.nadeops.app.ui.components.ScreenTitle
import com.nadeops.app.ui.components.UtilityCompactCard
import com.nadeops.app.ui.detail.ExecutePackDetailUiState
import com.nadeops.app.ui.detail.ExecutePackDetailViewModel
import com.nadeops.app.ui.detail.UtilityDetailUiState
import com.nadeops.app.ui.detail.UtilityDetailViewModel

@Composable
fun UtilityListRoute(
    paddingValues: PaddingValues,
    onBack: () -> Unit,
    onOpenUtility: (String) -> Unit,
) {
    val viewModel: UtilityListViewModel = appViewModel { container ->
        UtilityListViewModel(
            savedStateHandle = createSavedStateHandle(),
            contentRepository = container.contentRepository,
        )
    }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    UtilityListScreen(
        paddingValues = paddingValues,
        uiState = uiState,
        onBack = onBack,
        onOpenUtility = onOpenUtility,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UtilityListScreen(
    paddingValues: PaddingValues,
    uiState: UtilityListUiState,
    onBack: () -> Unit,
    onOpenUtility: (String) -> Unit,
) {
    val isInstantWindowGallery = uiState.category == UtilityListCategory.INSTANT_WINDOW_SMOKES

    Scaffold(
        modifier = Modifier.padding(bottom = paddingValues.calculateBottomPadding()),
        topBar = {
            TopAppBar(
                title = { Text(uiState.title) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = innerPadding.calculateTopPadding() + 12.dp,
                bottom = 28.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                ScreenTitle(
                    title = uiState.title,
                    subtitle = uiState.subtitle,
                )
            }

            if (isInstantWindowGallery) {
                if (uiState.items.isEmpty()) {
                    item {
                        EmptyStatePanel(
                            title = "No instant window smokes yet",
                            description = "Add the Mirage T spawn window lineups to the local seed.",
                        )
                    }
                } else {
                    item {
                        InstantWindowGallery(
                            items = uiState.items,
                            onOpenUtility = onOpenUtility,
                        )
                    }
                }
            } else {
                if (uiState.items.isEmpty()) {
                    item {
                        EmptyStatePanel(
                            title = "No utilities match",
                            description = "No utilities loaded yet for this type on this map.",
                        )
                    }
                } else {
                    items(uiState.items, key = { it.id }) { item ->
                        UtilityCompactCard(
                            item = item,
                            onClick = { onOpenUtility(item.id) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InstantWindowGallery(
    items: List<UtilitySummary>,
    onOpenUtility: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "All five spawn windows at once. Tap the screenshot that matches your lineup.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        items.chunked(2).forEach { rowItems ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                rowItems.forEach { item ->
                    InstantWindowCard(
                        item = item,
                        modifier = Modifier.weight(1f),
                        onClick = { onOpenUtility(item.id) },
                    )
                }
                if (rowItems.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun InstantWindowCard(
    item: UtilitySummary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            AsyncImage(
                model = item.previewMedia?.assetPath?.let(::imageAssetData),
                contentDescription = item.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.05f)
                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),
                contentScale = ContentScale.Crop,
            )

            Column(
                modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = item.technique,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
fun UtilityDetailRoute(
    paddingValues: PaddingValues,
    onBack: () -> Unit,
) {
    val viewModel: UtilityDetailViewModel = appViewModel { container ->
        UtilityDetailViewModel(
            savedStateHandle = createSavedStateHandle(),
            contentRepository = container.contentRepository,
            settingsRepository = container.settingsRepository,
        )
    }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    UtilityDetailScreen(
        paddingValues = paddingValues,
        uiState = uiState,
        onBack = onBack,
        onToggleFavorite = viewModel::toggleFavorite,
        onLearningStatusChange = viewModel::updateLearningStatus,
        onSaveNote = viewModel::saveNote,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UtilityDetailScreen(
    paddingValues: PaddingValues,
    uiState: UtilityDetailUiState,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onLearningStatusChange: (LearningStatus) -> Unit,
    onSaveNote: (String) -> Unit,
) {
    val detail = uiState.detail
    var noteDraft by remember(detail?.personalNote) { mutableStateOf(detail?.personalNote.orEmpty()) }

    LaunchedEffect(detail?.personalNote) {
        noteDraft = detail?.personalNote.orEmpty()
    }

    Scaffold(
        modifier = Modifier.padding(bottom = paddingValues.calculateBottomPadding()),
        topBar = {
            TopAppBar(
                title = { Text(detail?.summary?.name ?: "Utility") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { innerPadding ->
        if (detail == null) {
            EmptyStatePanel(
                title = "Utility not found",
                description = "The requested utility is not available in the local catalog.",
                modifier = Modifier
                    .padding(innerPadding)
                    .padding(16.dp),
            )
            return@Scaffold
        }

        LazyColumn(
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = innerPadding.calculateTopPadding() + 12.dp,
                bottom = 28.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                ScreenTitle(
                    title = detail.summary.name,
                    subtitle = "${detail.summary.mapName} | ${detail.summary.side.label} | ${detail.summary.targetZone}",
                )
            }

            item {
                MediaGallery(
                    media = detail.media,
                    autoplay = uiState.settings.autoplayVideo,
                    mute = uiState.settings.muteVideo,
                )
            }

            if (detail.summary.technique.isNotBlank()) {
                item {
                    TechniqueCallout(detail.summary.technique)
                }
            }

            item {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    MetadataChip(detail.summary.utilityType.label)
                    if (detail.summary.timing.isNotBlank()) MetadataChip(detail.summary.timing)
                    MetadataChip(detail.summary.difficulty.label)
                    if (detail.summary.isInstant) MetadataChip("Instant")
                    detail.summary.tags.forEach { MetadataChip(it.replace('_', ' ')) }
                }
            }

            item {
                Button(onClick = onToggleFavorite) {
                    Text(if (detail.summary.isFavorite) "Remove Favorite" else "Add Favorite")
                }
            }

            item {
                SectionCard(title = "Lineup") {
                    Text(
                        text = "Start: ${detail.summary.startZone}\nTarget: ${detail.summary.targetZone}",
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }

            item {
                SectionCard(title = "Steps") {
                    val steps = detail.summary.description.lines().filter(String::isNotBlank)
                    if (steps.isEmpty()) {
                        Text(
                            text = "No step breakdown added yet.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            steps.forEachIndexed { index, step ->
                                Text(
                                    text = "${index + 1}. $step",
                                    style = MaterialTheme.typography.bodyLarge,
                                )
                            }
                        }
                    }
                }
            }

            item {
                SectionCard(title = "Learning Status") {
                    ChoiceChipRow(
                        options = LearningStatus.entries,
                        selected = detail.summary.learningStatus,
                        allLabel = "Reset",
                        label = { it.label },
                        onSelect = { selected ->
                            onLearningStatusChange(selected ?: LearningStatus.PENDING)
                        },
                    )
                }
            }

            item {
                SectionCard(title = "Personal Notes") {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = noteDraft,
                            onValueChange = { noteDraft = it },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 4,
                            label = { Text("Your note") },
                        )
                        Button(onClick = { onSaveNote(noteDraft) }) {
                            Text("Save Note")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TechniqueCallout(
    technique: String,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        tonalElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "Throw Input",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Text(
                text = technique,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
fun ExecutePackDetailRoute(
    paddingValues: PaddingValues,
    onBack: () -> Unit,
    onOpenUtility: (String) -> Unit,
) {
    val viewModel: ExecutePackDetailViewModel = appViewModel { container ->
        ExecutePackDetailViewModel(
            savedStateHandle = createSavedStateHandle(),
            contentRepository = container.contentRepository,
        )
    }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ExecutePackDetailScreen(
        paddingValues = paddingValues,
        uiState = uiState,
        onBack = onBack,
        onOpenUtility = onOpenUtility,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExecutePackDetailScreen(
    paddingValues: PaddingValues,
    uiState: ExecutePackDetailUiState,
    onBack: () -> Unit,
    onOpenUtility: (String) -> Unit,
) {
    Scaffold(
        modifier = Modifier.padding(bottom = paddingValues.calculateBottomPadding()),
        topBar = {
            TopAppBar(
                title = { Text(uiState.pack?.name ?: "Execute Pack") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { innerPadding ->
        val pack = uiState.pack
        if (pack == null) {
            EmptyStatePanel(
                title = "Execute pack not found",
                description = "The local database does not contain the requested pack.",
                modifier = Modifier
                    .padding(innerPadding)
                    .padding(16.dp),
            )
            return@Scaffold
        }

        LazyColumn(
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = innerPadding.calculateTopPadding() + 12.dp,
                bottom = 28.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                ScreenTitle(
                    title = pack.name,
                    subtitle = "${pack.mapName} | ${pack.side.label}",
                )
            }
            items(pack.utilities, key = { it.id }) { item ->
                UtilityCompactCard(
                    item = item,
                    onClick = { onOpenUtility(item.id) },
                )
            }
        }
    }
}

@Composable
private fun SectionCard(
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
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
            )
            content()
        }
    }
}
