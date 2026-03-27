package com.nadeops.app.data.repository

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.nadeops.app.data.local.db.NadeOpsDatabase
import com.nadeops.app.data.local.db.entity.MapEntity
import com.nadeops.app.data.local.db.entity.PersonalNoteEntity
import com.nadeops.app.data.local.db.entity.RecentViewEntity
import com.nadeops.app.data.local.db.entity.UtilityEntity
import com.nadeops.app.data.local.db.entity.UtilityMediaEntity
import com.nadeops.app.data.local.db.entity.UtilityTagCrossRef
import com.nadeops.app.domain.model.LearningStatus
import com.nadeops.app.domain.model.MediaType
import com.nadeops.app.domain.model.NewUtilityInput
import com.nadeops.app.domain.model.ExecutePack
import com.nadeops.app.domain.model.GameMap
import com.nadeops.app.domain.model.UtilityDetail
import com.nadeops.app.domain.model.UtilityMedia
import com.nadeops.app.domain.model.UtilitySummary
import com.nadeops.app.domain.repository.ContentRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale
import java.util.UUID

class ContentRepositoryImpl(
    val appContext: Context,
    private val database: NadeOpsDatabase,
    private val seedManager: AssetSeedManager,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ContentRepository {
    override fun observeMaps(): Flow<List<GameMap>> = database.mapDao()
        .observeMaps()
        .map { maps -> maps.map(MapEntity::toDomain) }
        .flowOn(ioDispatcher)

    override fun observeUtilities(): Flow<List<UtilitySummary>> = snapshotFlow()
        .map { snapshot -> snapshot.utilities }
        .flowOn(ioDispatcher)

    override fun observeUtilityDetail(utilityId: String): Flow<UtilityDetail?> = snapshotFlow()
        .map { snapshot -> snapshot.details[utilityId] }
        .flowOn(ioDispatcher)

    override fun observeExecutePacks(): Flow<List<ExecutePack>> = combine(
        snapshotFlow(),
        database.executePackDao().observeExecutePacks(),
        database.executePackItemDao().observeExecutePackItems(),
    ) { snapshot, packs, items ->
        val utilitiesById = snapshot.utilities.associateBy { it.id }
        val mapsById = snapshot.maps.associateBy { it.id }
        val itemsByPack = items.groupBy { it.packId }

        packs.mapNotNull { pack ->
            val map = mapsById[pack.mapId] ?: return@mapNotNull null
            val orderedUtilities = itemsByPack[pack.id]
                .orEmpty()
                .sortedBy { it.orderIndex }
                .mapNotNull { item -> utilitiesById[item.utilityId] }
            ExecutePack(
                id = pack.id,
                mapId = pack.mapId,
                mapName = map.name,
                side = pack.side,
                name = pack.name,
                utilities = orderedUtilities,
            )
        }.sortedWith(compareBy({ it.mapName }, { it.name }))
    }.flowOn(ioDispatcher)

    override suspend fun seedIfNeeded(force: Boolean) = withContext(ioDispatcher) {
        seedManager.seedIfNeeded(force = force)
    }

    override suspend fun resetAndReseed() = withContext(ioDispatcher) {
        seedManager.seedIfNeeded(force = true)
    }

    override suspend fun toggleFavorite(utilityId: String) = withContext(ioDispatcher) {
        val current = database.utilityDao().getUtilityById(utilityId) ?: return@withContext
        database.utilityDao().updateFavorite(utilityId, !current.isFavorite)
    }

    override suspend fun updateLearningStatus(utilityId: String, status: LearningStatus) {
        withContext(ioDispatcher) {
            database.utilityDao().updateLearningStatus(utilityId, status)
        }
    }

    override suspend fun savePersonalNote(utilityId: String, text: String) = withContext(ioDispatcher) {
        val normalized = text.trim()
        if (normalized.isBlank()) {
            database.personalNoteDao().deleteByUtilityId(utilityId)
        } else {
            database.personalNoteDao().upsert(
                PersonalNoteEntity(
                    id = utilityId,
                    utilityId = utilityId,
                    text = normalized,
                ),
            )
        }
    }

    override suspend fun markViewed(utilityId: String, viewedAt: Long) = withContext(ioDispatcher) {
        database.recentViewDao().upsert(
            RecentViewEntity(
                utilityId = utilityId,
                viewedAt = viewedAt,
            ),
        )
    }

    override suspend fun addUtility(
        input: NewUtilityInput,
        mediaUris: List<String>,
    ): String = withContext(ioDispatcher) {
        val utilityId = "custom_${UUID.randomUUID()}"
        val cleanTags = input.tags
            .map(::normalizeTag)
            .filter(String::isNotBlank)
            .distinct()

        val utilityEntity = UtilityEntity(
            id = utilityId,
            mapId = input.mapId,
            side = input.side,
            utilityType = input.utilityType,
            name = input.name.trim(),
            description = input.description.trim(),
            startZone = input.startZone.trim(),
            targetZone = input.targetZone.trim(),
            technique = input.technique.trim(),
            difficulty = input.difficulty,
            timing = input.timing.trim(),
            isInstant = input.isInstant,
            isFavorite = false,
            learningStatus = com.nadeops.app.domain.model.LearningStatus.PENDING,
        )
        database.utilityDao().upsertAll(listOf(utilityEntity))

        val mediaEntities = mediaUris
            .mapIndexedNotNull { index, rawUri ->
                createMediaEntity(
                    utilityId = utilityId,
                    mediaIndex = index,
                    mediaUri = Uri.parse(rawUri),
                )
            }
        if (mediaEntities.isNotEmpty()) {
            database.utilityMediaDao().upsertAll(mediaEntities)
        }

        if (cleanTags.isNotEmpty()) {
            database.utilityTagDao().upsertAll(
                cleanTags.map { tag -> UtilityTagCrossRef(utilityId = utilityId, tag = tag) },
            )
        }

        utilityId
    }

    private fun snapshotFlow(): Flow<CatalogSnapshot> {
        val baseFlow = combine(
            database.mapDao().observeMaps(),
            database.utilityDao().observeUtilities(),
            database.utilityMediaDao().observeAllMedia(),
        ) { maps, utilities, media ->
            Triple(maps, utilities, media)
        }

        return combine(
            baseFlow,
            database.utilityTagDao().observeAllTags(),
            database.personalNoteDao().observeAllNotes(),
            database.recentViewDao().observeAllRecentViews(),
        ) { base, tags, notes, recents ->
            val (maps, utilities, media) = base
        val mapsById = maps.associateBy { it.id }
        val mediaByUtility = media.groupBy(UtilityMediaEntity::utilityId)
        val tagsByUtility = tags.groupBy { it.utilityId }
            .mapValues { (_, values) -> values.map { it.tag }.sorted() }
        val notesByUtility = notes.associateBy { it.utilityId }
        val recentsByUtility = recents.associateBy { it.utilityId }

        val summaries = utilities.mapNotNull { utility ->
            val map = mapsById[utility.mapId] ?: return@mapNotNull null
            UtilitySummary(
                id = utility.id,
                mapId = utility.mapId,
                mapName = map.name,
                mapImageAsset = map.imageAsset,
                mapOrderIndex = map.orderIndex,
                side = utility.side,
                utilityType = utility.utilityType,
                name = utility.name,
                description = utility.description,
                startZone = utility.startZone,
                targetZone = utility.targetZone,
                technique = utility.technique,
                difficulty = utility.difficulty,
                timing = utility.timing,
                isInstant = utility.isInstant,
                isFavorite = utility.isFavorite,
                learningStatus = utility.learningStatus,
                tags = tagsByUtility[utility.id].orEmpty(),
                previewMedia = mediaByUtility[utility.id].orEmpty()
                    .sortedBy { it.orderIndex }
                    .firstOrNull()
                    ?.toDomain(),
                lastViewedAt = recentsByUtility[utility.id]?.viewedAt,
            )
        }.sortedWith(
            compareBy<UtilitySummary>({ it.mapOrderIndex }, { it.mapName }, { it.name.lowercase() }),
        )

        val details = summaries.associate { summary ->
            summary.id to UtilityDetail(
                summary = summary,
                media = mediaByUtility[summary.id]
                    .orEmpty()
                    .sortedBy { it.orderIndex }
                    .map(UtilityMediaEntity::toDomain),
                personalNote = notesByUtility[summary.id]?.text.orEmpty(),
            )
        }

        CatalogSnapshot(
            maps = maps.map(MapEntity::toDomain),
            utilities = summaries,
            details = details,
        )
        }
    }
}

private fun ContentRepositoryImpl.createMediaEntity(
    utilityId: String,
    mediaIndex: Int,
    mediaUri: Uri,
): UtilityMediaEntity? {
    val mimeType = appContext.contentResolver.getType(mediaUri)
    val mediaType = mediaTypeFrom(mimeType, mediaUri)
    val extension = extensionFrom(mimeType, mediaUri)
    val outputDir = File(appContext.filesDir, "user_media/$utilityId").apply { mkdirs() }
    val outputFile = File(outputDir, "media_${mediaIndex + 1}.$extension")

    val inputStream = appContext.contentResolver.openInputStream(mediaUri) ?: return null
    inputStream.use { input ->
        outputFile.outputStream().use { output ->
            input.copyTo(output)
        }
    }

    val displayName = queryDisplayName(mediaUri).ifBlank { "media_${mediaIndex + 1}" }
    val mediaId = "${utilityId}_${displayName.replace(" ", "_").lowercase(Locale.US)}_${mediaIndex + 1}"

    return UtilityMediaEntity(
        id = mediaId,
        utilityId = utilityId,
        type = mediaType,
        assetPath = Uri.fromFile(outputFile).toString(),
        orderIndex = mediaIndex,
    )
}

private fun ContentRepositoryImpl.queryDisplayName(uri: Uri): String = runCatching {
    appContext.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
        ?.use { cursor ->
            val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (index >= 0 && cursor.moveToFirst()) cursor.getString(index) else ""
        }
}.getOrDefault("").orEmpty()

private fun mediaTypeFrom(mimeType: String?, uri: Uri): MediaType {
    if (mimeType?.startsWith("video/") == true) return MediaType.VIDEO
    val candidate = uri.toString().lowercase(Locale.US)
    return if (
        candidate.endsWith(".mp4") ||
        candidate.endsWith(".mov") ||
        candidate.endsWith(".webm") ||
        candidate.endsWith(".mkv")
    ) {
        MediaType.VIDEO
    } else {
        MediaType.IMAGE
    }
}

private fun extensionFrom(mimeType: String?, uri: Uri): String {
    val fromMime = mimeType
        ?.substringAfterLast('/')
        ?.lowercase(Locale.US)
        ?.replace("jpeg", "jpg")
        ?.takeIf(String::isNotBlank)
    if (fromMime != null) return fromMime

    val fromUri = uri.lastPathSegment
        ?.substringAfterLast('.', "")
        ?.lowercase(Locale.US)
        ?.takeIf(String::isNotBlank)
    return fromUri ?: "bin"
}

private fun normalizeTag(raw: String): String = raw
    .trim()
    .lowercase(Locale.US)
    .replace(" ", "_")
    .replace("-", "_")

private data class CatalogSnapshot(
    val maps: List<GameMap>,
    val utilities: List<UtilitySummary>,
    val details: Map<String, UtilityDetail>,
)

private fun MapEntity.toDomain(): GameMap = GameMap(
    id = id,
    name = name,
    imageAsset = imageAsset,
    orderIndex = orderIndex,
)

private fun UtilityMediaEntity.toDomain(): UtilityMedia = UtilityMedia(
    id = id,
    type = type,
    assetPath = assetPath,
    orderIndex = orderIndex,
)
