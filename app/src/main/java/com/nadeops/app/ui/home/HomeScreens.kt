package com.nadeops.app.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.NorthEast
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.createSavedStateHandle
import coil3.compose.AsyncImage
import com.nadeops.app.core.appViewModel
import com.nadeops.app.core.assets.imageAssetData
import com.nadeops.app.domain.model.GameMap
import com.nadeops.app.ui.components.EmptyStatePanel
import com.nadeops.app.ui.components.ScreenTitle
import com.nadeops.app.ui.map.MapCategoryStat
import com.nadeops.app.ui.map.MapUiState
import com.nadeops.app.ui.map.MapViewModel
import com.nadeops.app.ui.utilities.UtilityListCategory

@Composable
fun HomeRoute(
    paddingValues: PaddingValues,
    onOpenMap: (String) -> Unit,
    onOpenCreateUtility: () -> Unit,
) {
    val viewModel: HomeViewModel = appViewModel { container ->
        HomeViewModel(container.contentRepository)
    }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    HomeScreen(
        paddingValues = paddingValues,
        uiState = uiState,
        onOpenMap = onOpenMap,
        onOpenCreateUtility = onOpenCreateUtility,
    )
}

@Composable
private fun HomeScreen(
    paddingValues: PaddingValues,
    uiState: HomeUiState,
    onOpenMap: (String) -> Unit,
    onOpenCreateUtility: () -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = paddingValues.calculateTopPadding() + 20.dp,
            bottom = paddingValues.calculateBottomPadding() + 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            ScreenTitle(
                title = "NadeOps",
                subtitle = "Tap a map or add your own lineup from phone captures.",
            )
        }

        item {
            Button(
                onClick = onOpenCreateUtility,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Add,
                    contentDescription = null,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Add Lineup")
            }
        }

        item {
            SectionBlock(title = "Map Pool") {
                if (uiState.maps.isEmpty()) {
                    EmptyStatePanel(
                        title = "No maps loaded",
                        description = "Seed local JSON assets to populate the playbook.",
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        uiState.maps.chunked(2).forEach { rowMaps ->
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                rowMaps.forEach { map ->
                                    MapCard(
                                        map = map,
                                        modifier = Modifier.weight(1f),
                                        onClick = { onOpenMap(map.id) },
                                    )
                                }
                                if (rowMaps.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MapRoute(
    paddingValues: PaddingValues,
    onBack: () -> Unit,
    onOpenCategory: (UtilityListCategory) -> Unit,
) {
    val viewModel: MapViewModel = appViewModel { container ->
        MapViewModel(
            savedStateHandle = createSavedStateHandle(),
            contentRepository = container.contentRepository,
        )
    }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    MapScreen(
        paddingValues = paddingValues,
        uiState = uiState,
        onBack = onBack,
        onOpenCategory = onOpenCategory,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MapScreen(
    paddingValues: PaddingValues,
    uiState: MapUiState,
    onBack: () -> Unit,
    onOpenCategory: (UtilityListCategory) -> Unit,
) {
    val featuredInstantCategory = uiState.categories.firstOrNull {
        it.category == UtilityListCategory.INSTANT_WINDOW_SMOKES && it.count > 0
    }
    val remainingCategories = uiState.categories.filterNot {
        it.category == UtilityListCategory.INSTANT_WINDOW_SMOKES && it.count > 0
    }

    Scaffold(
        modifier = Modifier.padding(bottom = paddingValues.calculateBottomPadding()),
        topBar = {
            TopAppBar(
                title = { Text(uiState.map?.name ?: "Map") },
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
                bottom = 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                ScreenTitle(
                    title = uiState.map?.name ?: "Map",
                    subtitle = when (uiState.map?.id) {
                        "mirage" -> "Fast access to smokes, flashes, molotovs and instant window smokes from T spawn."
                        else -> "Open a section and get to the lineup in one more tap."
                    },
                )
            }

            uiState.map?.let { map ->
                item {
                    AsyncImage(
                        model = imageAssetData(map.imageAsset),
                        contentDescription = map.name,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1.85f)
                            .clip(RoundedCornerShape(22.dp)),
                        contentScale = ContentScale.Crop,
                    )
                }
            }

            if (featuredInstantCategory != null) {
                item {
                    FeaturedCategoryCard(
                        stat = featuredInstantCategory,
                        onClick = { onOpenCategory(featuredInstantCategory.category) },
                    )
                }
            }

            item {
                SectionBlock(title = "Sections") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        remainingCategories.chunked(2).forEach { rowStats ->
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                rowStats.forEach { stat ->
                                    CategoryCard(
                                        stat = stat,
                                        modifier = Modifier.weight(1f),
                                        onClick = { onOpenCategory(stat.category) },
                                    )
                                }
                                if (rowStats.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionBlock(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        SectionTitle(title)
        content()
    }
}

@Composable
private fun SectionTitle(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        modifier = modifier,
        style = MaterialTheme.typography.titleLarge,
    )
}

@Composable
private fun MapCard(
    map: GameMap,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
    ) {
        Column {
            AsyncImage(
                model = imageAssetData(map.imageAsset),
                contentDescription = map.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.4f),
                contentScale = ContentScale.Crop,
            )
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Map,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = map.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }
}

@Composable
private fun FeaturedCategoryCard(
    stat: MapCategoryStat,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        tonalElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "Priority Access",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                    text = stat.category.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                    text = "${stat.count} Mirage window instants from T spawn.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
            Icon(
                imageVector = Icons.Outlined.NorthEast,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
    }
}

@Composable
private fun CategoryCard(
    stat: MapCategoryStat,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .clickable(enabled = stat.count > 0, onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = stat.category.title,
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = if (stat.count == 0) {
                    "No lineups yet"
                } else {
                    "${stat.count} util${if (stat.count == 1) "ity" else "ities"}"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
