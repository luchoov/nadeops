package com.nadeops.app.ui.utilities

import com.nadeops.app.domain.model.UtilitySummary
import com.nadeops.app.domain.model.UtilityType

enum class UtilityListCategory(
    val routeValue: String,
    val title: String,
) {
    ALL("all", "All"),
    SMOKES("smokes", "Smokes"),
    FLASHES("flashes", "Flashes"),
    MOLOTOVS("molotovs", "Molotovs"),
    INSTANT_WINDOW_SMOKES("instant_window_smokes", "Instant Window Smokes"),
    HE("he", "HE"),
    INSTANTS("instants", "Instants"),
    EXECUTES("executes", "Executes"),
    RETAKES("retakes", "Retakes"),
    ANTI_RUSH("anti_rush", "Anti-rush"),
    POST_PLANT("post_plant", "Post-plant"),
    ONE_WAYS("one_ways", "One-ways"),
    MOVEMENT("movement", "Movement");

    fun matches(
        item: UtilitySummary,
        currentMapId: String? = null,
    ): Boolean = when (this) {
        ALL -> true
        SMOKES -> item.utilityType == UtilityType.SMOKE &&
            !(currentMapId == "mirage" && isMirageInstantWindow(item))
        FLASHES -> item.utilityType == UtilityType.FLASH
        MOLOTOVS -> item.utilityType == UtilityType.MOLOTOV
        INSTANT_WINDOW_SMOKES -> isMirageInstantWindow(item)
        HE -> item.utilityType == UtilityType.HE
        INSTANTS -> item.isInstant
        EXECUTES -> "execute" in item.tags
        RETAKES -> "retake" in item.tags
        ANTI_RUSH -> "anti_rush" in item.tags
        POST_PLANT -> "post_plant" in item.tags
        ONE_WAYS -> item.utilityType == UtilityType.ONE_WAY
        MOVEMENT -> item.utilityType == UtilityType.MOVEMENT
    }

    companion object {
        fun mapScreenEntriesFor(mapId: String): List<UtilityListCategory> = when (mapId) {
            "mirage" -> listOf(
                INSTANT_WINDOW_SMOKES,
                SMOKES,
                FLASHES,
                MOLOTOVS,
                HE,
            )

            else -> listOf(
                SMOKES,
                FLASHES,
                MOLOTOVS,
                HE,
            )
        }

        fun fromRoute(value: String?): UtilityListCategory = entries.firstOrNull {
            it.routeValue.equals(value, ignoreCase = true)
        } ?: ALL

        private fun isMirageInstantWindow(item: UtilitySummary): Boolean = item.mapId == "mirage" &&
            item.utilityType == UtilityType.SMOKE &&
            item.isInstant &&
            item.side == com.nadeops.app.domain.model.Side.T &&
            item.targetZone.equals("Window", ignoreCase = true)
    }
}
