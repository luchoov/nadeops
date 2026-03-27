package com.nadeops.app.data.repository

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MapsSeedPayload(
    @SerialName("contentVersion")
    val contentVersion: Int = 1,
    val maps: List<SeedMapDto> = emptyList(),
)

@Serializable
data class SeedMapDto(
    val id: String = "",
    val name: String = "",
    val imageAsset: String = "",
    val orderIndex: Int = 0,
)

@Serializable
data class UtilitiesSeedPayload(
    @SerialName("contentVersion")
    val contentVersion: Int = 1,
    val utilities: List<SeedUtilityDto> = emptyList(),
)

@Serializable
data class SeedUtilityDto(
    val id: String = "",
    val mapId: String = "",
    val side: String = "GENERAL",
    val utilityType: String = "setup",
    val name: String = "",
    val description: String = "",
    val startZone: String = "",
    val targetZone: String = "",
    val technique: String = "",
    val difficulty: String = "medium",
    val timing: String = "",
    val isInstant: Boolean = false,
    val isFavorite: Boolean = false,
    val learningStatus: String = "pending",
    val tags: List<String> = emptyList(),
    val media: List<SeedUtilityMediaDto> = emptyList(),
)

@Serializable
data class SeedUtilityMediaDto(
    val id: String = "",
    val type: String = "image",
    val assetPath: String = "",
    val orderIndex: Int = 0,
)

@Serializable
data class ExecutePacksSeedPayload(
    @SerialName("contentVersion")
    val contentVersion: Int = 1,
    val executePacks: List<SeedExecutePackDto> = emptyList(),
)

@Serializable
data class SeedExecutePackDto(
    val id: String = "",
    val mapId: String = "",
    val side: String = "GENERAL",
    val name: String = "",
    val items: List<SeedExecutePackItemDto> = emptyList(),
)

@Serializable
data class SeedExecutePackItemDto(
    val utilityId: String = "",
    val orderIndex: Int = 0,
)

