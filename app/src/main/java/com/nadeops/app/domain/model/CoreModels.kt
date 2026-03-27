package com.nadeops.app.domain.model

enum class Side(val wireValue: String, val label: String) {
    T("T", "T"),
    CT("CT", "CT"),
    GENERAL("GENERAL", "General");

    companion object {
        fun fromRaw(raw: String?): Side = entries.firstOrNull {
            it.wireValue.equals(raw, ignoreCase = true) || it.name.equals(raw, ignoreCase = true)
        } ?: GENERAL
    }
}

enum class UtilityType(val wireValue: String, val label: String) {
    SMOKE("smoke", "Smoke"),
    FLASH("flash", "Flash"),
    MOLOTOV("molotov", "Molotov"),
    HE("he", "HE"),
    ONE_WAY("one_way", "One-way"),
    MOVEMENT("movement", "Movement"),
    SETUP("setup", "Setup");

    companion object {
        fun fromRaw(raw: String?): UtilityType = entries.firstOrNull {
            it.wireValue.equals(raw, ignoreCase = true) || it.name.equals(raw, ignoreCase = true)
        } ?: SETUP
    }
}

enum class Difficulty(val wireValue: String, val label: String, val rank: Int) {
    EASY("easy", "Easy", 0),
    MEDIUM("medium", "Medium", 1),
    HARD("hard", "Hard", 2);

    companion object {
        fun fromRaw(raw: String?): Difficulty = entries.firstOrNull {
            it.wireValue.equals(raw, ignoreCase = true) || it.name.equals(raw, ignoreCase = true)
        } ?: MEDIUM
    }
}

enum class LearningStatus(val wireValue: String, val label: String) {
    PENDING("pending", "Pending"),
    PRACTICING("practicing", "Practicing"),
    MASTERED("mastered", "Mastered");

    companion object {
        fun fromRaw(raw: String?): LearningStatus = entries.firstOrNull {
            it.wireValue.equals(raw, ignoreCase = true) || it.name.equals(raw, ignoreCase = true)
        } ?: PENDING
    }
}

enum class MediaType(val wireValue: String) {
    IMAGE("image"),
    VIDEO("video");

    companion object {
        fun fromRaw(raw: String?): MediaType = entries.firstOrNull {
            it.wireValue.equals(raw, ignoreCase = true) || it.name.equals(raw, ignoreCase = true)
        } ?: IMAGE
    }
}

enum class ThemePreference {
    SYSTEM,
    LIGHT,
    DARK
}

enum class SortMode(val label: String) {
    MAP_ORDER("Map order"),
    NAME("Name"),
    DIFFICULTY("Difficulty"),
    RECENT("Recent")
}

data class DefaultFilters(
    val side: Side? = null,
    val onlyInstants: Boolean = false,
    val contextTags: List<String> = emptyList(),
)

data class AppSettings(
    val theme: ThemePreference = ThemePreference.DARK,
    val autoplayVideo: Boolean = true,
    val muteVideo: Boolean = true,
    val defaultFilters: DefaultFilters = DefaultFilters(),
    val sortMode: SortMode = SortMode.MAP_ORDER,
)

data class GameMap(
    val id: String,
    val name: String,
    val imageAsset: String,
    val orderIndex: Int,
)

data class UtilityMedia(
    val id: String,
    val type: MediaType,
    val assetPath: String,
    val orderIndex: Int,
)

data class UtilitySummary(
    val id: String,
    val mapId: String,
    val mapName: String,
    val mapImageAsset: String,
    val mapOrderIndex: Int,
    val side: Side,
    val utilityType: UtilityType,
    val name: String,
    val description: String,
    val startZone: String,
    val targetZone: String,
    val technique: String,
    val difficulty: Difficulty,
    val timing: String,
    val isInstant: Boolean,
    val isFavorite: Boolean,
    val learningStatus: LearningStatus,
    val tags: List<String>,
    val previewMedia: UtilityMedia?,
    val lastViewedAt: Long?,
)

data class UtilityDetail(
    val summary: UtilitySummary,
    val media: List<UtilityMedia>,
    val personalNote: String,
)

data class NewUtilityInput(
    val mapId: String,
    val side: Side,
    val utilityType: UtilityType,
    val name: String,
    val description: String,
    val startZone: String,
    val targetZone: String,
    val technique: String,
    val difficulty: Difficulty = Difficulty.MEDIUM,
    val timing: String = "",
    val isInstant: Boolean = false,
    val tags: List<String> = emptyList(),
)

data class ExecutePack(
    val id: String,
    val mapId: String,
    val mapName: String,
    val side: Side,
    val name: String,
    val utilities: List<UtilitySummary>,
)
