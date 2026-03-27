package com.nadeops.app.ui.editor

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nadeops.app.core.appViewModel
import com.nadeops.app.domain.model.NewUtilityInput
import com.nadeops.app.domain.model.Side
import com.nadeops.app.domain.model.UtilityType
import com.nadeops.app.ui.components.ChoiceChipRow
import com.nadeops.app.ui.components.EmptyStatePanel
import com.nadeops.app.ui.components.ScreenTitle

@Composable
fun UtilityEditorRoute(
    paddingValues: PaddingValues,
    onBack: () -> Unit,
    onSaved: (String) -> Unit,
) {
    val viewModel: UtilityEditorViewModel = appViewModel { container ->
        UtilityEditorViewModel(container.contentRepository)
    }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.createdUtilityId) {
        val createdId = uiState.createdUtilityId ?: return@LaunchedEffect
        onSaved(createdId)
        viewModel.consumeCreatedState()
    }

    UtilityEditorScreen(
        paddingValues = paddingValues,
        uiState = uiState,
        onBack = onBack,
        onSave = viewModel::saveUtility,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UtilityEditorScreen(
    paddingValues: PaddingValues,
    uiState: UtilityEditorUiState,
    onBack: () -> Unit,
    onSave: (NewUtilityInput, List<String>) -> Unit,
) {
    var selectedMapId by remember { mutableStateOf<String?>(null) }
    var selectedSide by remember { mutableStateOf(Side.T) }
    var selectedType by remember { mutableStateOf(UtilityType.SMOKE) }
    var isInstant by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var startZone by remember { mutableStateOf("") }
    var targetZone by remember { mutableStateOf("") }
    var technique by remember { mutableStateOf("") }
    var timing by remember { mutableStateOf("spawn") }
    var description by remember { mutableStateOf("") }
    var tagsRaw by remember { mutableStateOf("") }
    val selectedMediaUris = remember { mutableStateListOf<String>() }

    LaunchedEffect(uiState.maps, selectedMapId) {
        if (selectedMapId == null && uiState.maps.isNotEmpty()) {
            selectedMapId = uiState.maps.first().id
        }
    }

    val mediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 20),
    ) { uris ->
        selectedMediaUris.clear()
        selectedMediaUris.addAll(uris.map(Uri::toString))
    }

    Scaffold(
        modifier = Modifier.padding(bottom = paddingValues.calculateBottomPadding()),
        topBar = {
            TopAppBar(
                title = { Text("Add Lineup") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { innerPadding ->
        if (uiState.maps.isEmpty()) {
            EmptyStatePanel(
                title = "No maps available",
                description = "Load map pool first, then create lineups.",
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
                    title = "Create Local Lineup",
                    subtitle = "Add your own nades directly from your phone media.",
                )
            }

            item {
                ChoiceChipRow(
                    options = uiState.maps,
                    selected = uiState.maps.firstOrNull { it.id == selectedMapId },
                    label = { it.name },
                    allLabel = "Map",
                    onSelect = { selectedMapId = it?.id ?: selectedMapId },
                )
            }

            item {
                ChoiceChipRow(
                    options = listOf(Side.T, Side.CT, Side.GENERAL),
                    selected = selectedSide,
                    label = { it.label },
                    onSelect = { selected -> selectedSide = selected ?: Side.T },
                )
            }

            item {
                ChoiceChipRow(
                    options = listOf(
                        UtilityType.SMOKE,
                        UtilityType.FLASH,
                        UtilityType.MOLOTOV,
                        UtilityType.HE,
                        UtilityType.ONE_WAY,
                        UtilityType.MOVEMENT,
                    ),
                    selected = selectedType,
                    label = { it.label },
                    onSelect = { selected -> selectedType = selected ?: UtilityType.SMOKE },
                )
            }

            item {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Lineup name") },
                    singleLine = true,
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedTextField(
                        value = startZone,
                        onValueChange = { startZone = it },
                        modifier = Modifier.weight(1f),
                        label = { Text("Start zone") },
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = targetZone,
                        onValueChange = { targetZone = it },
                        modifier = Modifier.weight(1f),
                        label = { Text("Target zone") },
                        singleLine = true,
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedTextField(
                        value = technique,
                        onValueChange = { technique = it },
                        modifier = Modifier.weight(1f),
                        label = { Text("Technique") },
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = timing,
                        onValueChange = { timing = it },
                        modifier = Modifier.weight(1f),
                        label = { Text("Timing") },
                        singleLine = true,
                    )
                }
            }

            item {
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    label = { Text("Steps / notes") },
                )
            }

            item {
                OutlinedTextField(
                    value = tagsRaw,
                    onValueChange = { tagsRaw = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Tags (comma separated)") },
                )
            }

            item {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surface,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Instant lineup")
                        Switch(
                            checked = isInstant,
                            onCheckedChange = { isInstant = it },
                        )
                    }
                }
            }

            item {
                Button(
                    onClick = {
                        mediaPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo),
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AddPhotoAlternate,
                        contentDescription = null,
                    )
                    Text("  Select Captures / GIFs / Videos")
                }
            }

            if (selectedMediaUris.isNotEmpty()) {
                item {
                    Text(
                        text = "Selected media: ${selectedMediaUris.size}",
                        style = MaterialTheme.typography.titleSmall,
                    )
                }
                items(selectedMediaUris) { rawUri ->
                    Text(
                        text = Uri.parse(rawUri).lastPathSegment ?: rawUri,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (!uiState.errorMessage.isNullOrBlank()) {
                item {
                    Text(
                        text = uiState.errorMessage.orEmpty(),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }

            item {
                val canSave = !uiState.isSaving &&
                    selectedMapId != null &&
                    name.isNotBlank() &&
                    selectedMediaUris.isNotEmpty()

                Button(
                    onClick = {
                        val mapId = selectedMapId ?: return@Button
                        onSave(
                            NewUtilityInput(
                                mapId = mapId,
                                side = selectedSide,
                                utilityType = selectedType,
                                name = name,
                                description = description,
                                startZone = startZone,
                                targetZone = targetZone,
                                technique = technique,
                                timing = timing,
                                isInstant = isInstant,
                                tags = tagsRaw.split(",").map(String::trim).filter(String::isNotBlank),
                            ),
                            selectedMediaUris.toList(),
                        )
                    },
                    enabled = canSave,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(),
                ) {
                    Text(if (uiState.isSaving) "Saving..." else "Save Local Lineup")
                }
            }
        }
    }
}
