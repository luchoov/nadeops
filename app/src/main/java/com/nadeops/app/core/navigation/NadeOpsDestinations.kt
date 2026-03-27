package com.nadeops.app.core.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Timeline
import androidx.compose.ui.graphics.vector.ImageVector
import com.nadeops.app.domain.model.Side
import com.nadeops.app.ui.utilities.UtilityListCategory

data class TopLevelDestination(
    val route: String,
    val label: String,
    val icon: ImageVector,
)

object NadeOpsDestinations {
    const val HOME = "home"
    const val FAVORITES = "favorites"
    const val PRACTICE = "practice"
    const val RECENTS = "recents"
    const val SETTINGS = "settings"

    const val MAP_ROUTE = "map/{mapId}"
    const val UTILITIES_ROUTE = "utilities/{mapId}/{category}/{side}"
    const val DETAIL_ROUTE = "utility/{utilityId}"
    const val EXECUTE_PACK_ROUTE = "executePack/{packId}"
    const val CREATE_UTILITY = "createUtility"

    fun map(mapId: String): String = "map/$mapId"

    fun utilities(
        mapId: String,
        category: UtilityListCategory,
        side: Side? = null,
    ): String = "utilities/$mapId/${category.routeValue}/${side?.wireValue ?: "any"}"

    fun detail(utilityId: String): String = "utility/$utilityId"

    fun executePack(packId: String): String = "executePack/$packId"

    val topLevel = listOf(
        TopLevelDestination(HOME, "Home", Icons.Outlined.Home),
        TopLevelDestination(FAVORITES, "Favorites", Icons.Outlined.FavoriteBorder),
        TopLevelDestination(PRACTICE, "Practice", Icons.Outlined.Timeline),
        TopLevelDestination(RECENTS, "Recents", Icons.Outlined.AccessTime),
        TopLevelDestination(SETTINGS, "Settings", Icons.Outlined.Settings),
    )
}
