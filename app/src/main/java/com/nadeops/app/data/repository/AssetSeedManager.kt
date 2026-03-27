package com.nadeops.app.data.repository

import android.content.Context
import android.util.Log
import androidx.room.withTransaction
import com.nadeops.app.BuildConfig
import com.nadeops.app.data.local.db.NadeOpsDatabase
import com.nadeops.app.data.local.db.entity.ExecutePackEntity
import com.nadeops.app.data.local.db.entity.ExecutePackItemEntity
import com.nadeops.app.data.local.db.entity.MapEntity
import com.nadeops.app.data.local.db.entity.SeedStateEntity
import com.nadeops.app.data.local.db.entity.UtilityEntity
import com.nadeops.app.data.local.db.entity.UtilityMediaEntity
import com.nadeops.app.data.local.db.entity.UtilityTagCrossRef
import com.nadeops.app.domain.model.Difficulty
import com.nadeops.app.domain.model.LearningStatus
import com.nadeops.app.domain.model.MediaType
import com.nadeops.app.domain.model.Side
import com.nadeops.app.domain.model.UtilityType
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

class AssetSeedManager(
    private val context: Context,
    private val database: NadeOpsDatabase,
    private val json: Json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
        coerceInputValues = true
    },
) {
    suspend fun seedIfNeeded(force: Boolean = false) {
        if (force) {
            database.clearAllTables()
        } else {
            val currentState = database.seedStateDao().getById()
            if (currentState?.contentVersion == BuildConfig.ASSET_SEED_VERSION &&
                database.utilityDao().getUtilitiesOnce().isNotEmpty()
            ) {
                return
            }
        }

        val mapPayload = readAsset<MapsSeedPayload>("content/maps.json")
        val utilityPayload = readAsset<UtilitiesSeedPayload>("content/utilities.json")
        val executePayload = readAsset<ExecutePacksSeedPayload>("content/execute_packs.json")
        val targetVersion = maxOf(
            BuildConfig.ASSET_SEED_VERSION,
            mapPayload.contentVersion,
            utilityPayload.contentVersion,
            executePayload.contentVersion,
        )

        val mapEntities = mapPayload.maps
            .asSequence()
            .map { it.toEntity() }
            .filter { it.id.isNotBlank() && it.name.isNotBlank() && it.imageAsset.isNotBlank() }
            .distinctBy { it.id }
            .sortedBy { it.orderIndex }
            .toList()
        val validMapIds = mapEntities.map(MapEntity::id).toSet()

        val existingUtilities = database.utilityDao().getUtilitiesOnce().associateBy { it.id }
        val utilityEntities = utilityPayload.utilities
            .asSequence()
            .filter { it.id.isNotBlank() && it.mapId in validMapIds }
            .distinctBy { it.id }
            .map { seed ->
                val seeded = seed.toEntity()
                val existing = existingUtilities[seed.id]
                if (existing != null) {
                    seeded.copy(
                        isFavorite = existing.isFavorite,
                        learningStatus = existing.learningStatus,
                    )
                } else {
                    seeded
                }
            }
            .toList()
        val validUtilityIds = utilityEntities.map(UtilityEntity::id).toSet()

        val mediaEntities = utilityPayload.utilities
            .filter { it.id in validUtilityIds }
            .flatMap { utility ->
                utility.media
                    .filter { it.assetPath.isNotBlank() }
                    .mapIndexed { index, media ->
                        UtilityMediaEntity(
                            id = media.id.ifBlank { "${utility.id}_media_$index" },
                            utilityId = utility.id,
                            type = MediaType.fromRaw(media.type),
                            assetPath = media.assetPath,
                            orderIndex = media.orderIndex,
                        )
                    }
            }

        val tagEntities = utilityPayload.utilities
            .filter { it.id in validUtilityIds }
            .flatMap { utility ->
                utility.tags
                    .map(::normalizeTag)
                    .filter(String::isNotBlank)
                    .distinct()
                    .map { tag -> UtilityTagCrossRef(utilityId = utility.id, tag = tag) }
            }

        val executePackEntities = executePayload.executePacks
            .asSequence()
            .filter { it.id.isNotBlank() && it.mapId in validMapIds }
            .distinctBy { it.id }
            .map {
                ExecutePackEntity(
                    id = it.id,
                    mapId = it.mapId,
                    side = Side.fromRaw(it.side),
                    name = it.name.ifBlank { "Execute Pack" },
                )
            }
            .toList()
        val validPackIds = executePackEntities.map(ExecutePackEntity::id).toSet()

        val executePackItemEntities = executePayload.executePacks
            .filter { it.id in validPackIds }
            .flatMap { pack ->
                pack.items
                    .filter { it.utilityId in validUtilityIds }
                    .map {
                        ExecutePackItemEntity(
                            packId = pack.id,
                            utilityId = it.utilityId,
                            orderIndex = it.orderIndex,
                        )
                    }
            }

        database.withTransaction {
            if (mapEntities.isNotEmpty()) {
                database.mapDao().deleteMissing(mapEntities.map(MapEntity::id))
                database.mapDao().upsertAll(mapEntities)
            }

            if (utilityEntities.isNotEmpty()) {
                database.utilityDao().deleteMissing(utilityEntities.map(UtilityEntity::id))
                database.utilityDao().upsertAll(utilityEntities)
            }

            database.utilityMediaDao().deleteAll()
            if (mediaEntities.isNotEmpty()) {
                database.utilityMediaDao().upsertAll(mediaEntities)
            }

            database.utilityTagDao().deleteAll()
            if (tagEntities.isNotEmpty()) {
                database.utilityTagDao().upsertAll(tagEntities)
            }

            database.executePackItemDao().deleteAll()
            database.executePackDao().deleteAll()
            if (executePackEntities.isNotEmpty()) {
                database.executePackDao().upsertAll(executePackEntities)
            }
            if (executePackItemEntities.isNotEmpty()) {
                database.executePackItemDao().upsertAll(executePackItemEntities)
            }

            database.seedStateDao().upsert(
                SeedStateEntity(
                    contentVersion = targetVersion,
                    seededAt = System.currentTimeMillis(),
                ),
            )
        }
    }

    private fun SeedMapDto.toEntity(): MapEntity = MapEntity(
        id = id,
        name = name,
        imageAsset = imageAsset,
        orderIndex = orderIndex,
    )

    private fun SeedUtilityDto.toEntity(): UtilityEntity = UtilityEntity(
        id = id,
        mapId = mapId,
        side = Side.fromRaw(side),
        utilityType = UtilityType.fromRaw(utilityType),
        name = name.ifBlank { id },
        description = description.trim(),
        startZone = startZone.trim(),
        targetZone = targetZone.trim(),
        technique = technique.trim(),
        difficulty = Difficulty.fromRaw(difficulty),
        timing = timing.trim(),
        isInstant = isInstant,
        isFavorite = isFavorite,
        learningStatus = LearningStatus.fromRaw(learningStatus),
    )

    private inline fun <reified T> readAsset(path: String): T = context.assets.open(path)
        .bufferedReader()
        .use { reader ->
            try {
                json.decodeFromString<T>(reader.readText())
            } catch (throwable: Throwable) {
                Log.e("AssetSeedManager", "Failed to parse $path", throwable)
                throw throwable
            }
        }

    private fun normalizeTag(raw: String): String = raw
        .trim()
        .lowercase()
        .replace(" ", "_")
        .replace("-", "_")
}
