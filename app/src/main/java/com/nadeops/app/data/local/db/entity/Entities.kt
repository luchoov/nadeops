package com.nadeops.app.data.local.db.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.nadeops.app.domain.model.Difficulty
import com.nadeops.app.domain.model.LearningStatus
import com.nadeops.app.domain.model.MediaType
import com.nadeops.app.domain.model.Side
import com.nadeops.app.domain.model.UtilityType

@Entity(tableName = "maps")
data class MapEntity(
    @PrimaryKey val id: String,
    val name: String,
    val imageAsset: String,
    val orderIndex: Int,
)

@Entity(
    tableName = "utilities",
    foreignKeys = [
        ForeignKey(
            entity = MapEntity::class,
            parentColumns = ["id"],
            childColumns = ["mapId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index("mapId"),
        Index("side"),
        Index("utilityType"),
        Index("isInstant"),
        Index("isFavorite"),
        Index("learningStatus"),
        Index("targetZone"),
        Index("startZone"),
        Index(value = ["mapId", "side"]),
    ],
)
data class UtilityEntity(
    @PrimaryKey val id: String,
    val mapId: String,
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
)

@Entity(
    tableName = "utility_media",
    foreignKeys = [
        ForeignKey(
            entity = UtilityEntity::class,
            parentColumns = ["id"],
            childColumns = ["utilityId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("utilityId")],
)
data class UtilityMediaEntity(
    @PrimaryKey val id: String,
    val utilityId: String,
    val type: MediaType,
    val assetPath: String,
    val orderIndex: Int,
)

@Entity(
    tableName = "utility_tags",
    primaryKeys = ["utilityId", "tag"],
    foreignKeys = [
        ForeignKey(
            entity = UtilityEntity::class,
            parentColumns = ["id"],
            childColumns = ["utilityId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("tag")],
)
data class UtilityTagCrossRef(
    val utilityId: String,
    val tag: String,
)

@Entity(
    tableName = "personal_notes",
    foreignKeys = [
        ForeignKey(
            entity = UtilityEntity::class,
            parentColumns = ["id"],
            childColumns = ["utilityId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["utilityId"], unique = true)],
)
data class PersonalNoteEntity(
    @PrimaryKey val id: String,
    val utilityId: String,
    val text: String,
)

@Entity(
    tableName = "recent_views",
    primaryKeys = ["utilityId"],
    foreignKeys = [
        ForeignKey(
            entity = UtilityEntity::class,
            parentColumns = ["id"],
            childColumns = ["utilityId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("viewedAt")],
)
data class RecentViewEntity(
    val utilityId: String,
    val viewedAt: Long,
)

@Entity(
    tableName = "execute_packs",
    foreignKeys = [
        ForeignKey(
            entity = MapEntity::class,
            parentColumns = ["id"],
            childColumns = ["mapId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("mapId"), Index("side")],
)
data class ExecutePackEntity(
    @PrimaryKey val id: String,
    val mapId: String,
    val side: Side,
    val name: String,
)

@Entity(
    tableName = "execute_pack_items",
    primaryKeys = ["packId", "utilityId"],
    foreignKeys = [
        ForeignKey(
            entity = ExecutePackEntity::class,
            parentColumns = ["id"],
            childColumns = ["packId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = UtilityEntity::class,
            parentColumns = ["id"],
            childColumns = ["utilityId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("utilityId"), Index("orderIndex")],
)
data class ExecutePackItemEntity(
    val packId: String,
    val utilityId: String,
    val orderIndex: Int,
)

@Entity(tableName = "seed_state")
data class SeedStateEntity(
    @PrimaryKey val id: String = DEFAULT_ID,
    val contentVersion: Int,
    val seededAt: Long,
) {
    companion object {
        const val DEFAULT_ID: String = "content_seed"
    }
}

class EnumConverters {
    @TypeConverter
    fun fromSide(value: Side): String = value.name

    @TypeConverter
    fun toSide(value: String): Side = Side.fromRaw(value)

    @TypeConverter
    fun fromUtilityType(value: UtilityType): String = value.name

    @TypeConverter
    fun toUtilityType(value: String): UtilityType = UtilityType.fromRaw(value)

    @TypeConverter
    fun fromDifficulty(value: Difficulty): String = value.name

    @TypeConverter
    fun toDifficulty(value: String): Difficulty = Difficulty.fromRaw(value)

    @TypeConverter
    fun fromLearningStatus(value: LearningStatus): String = value.name

    @TypeConverter
    fun toLearningStatus(value: String): LearningStatus = LearningStatus.fromRaw(value)

    @TypeConverter
    fun fromMediaType(value: MediaType): String = value.name

    @TypeConverter
    fun toMediaType(value: String): MediaType = MediaType.fromRaw(value)
}
