package com.nadeops.app.data.local.db.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.nadeops.app.data.local.db.entity.ExecutePackEntity
import com.nadeops.app.data.local.db.entity.ExecutePackItemEntity
import com.nadeops.app.data.local.db.entity.MapEntity
import com.nadeops.app.data.local.db.entity.PersonalNoteEntity
import com.nadeops.app.data.local.db.entity.RecentViewEntity
import com.nadeops.app.data.local.db.entity.SeedStateEntity
import com.nadeops.app.data.local.db.entity.UtilityEntity
import com.nadeops.app.data.local.db.entity.UtilityMediaEntity
import com.nadeops.app.data.local.db.entity.UtilityTagCrossRef
import com.nadeops.app.domain.model.LearningStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface MapDao {
    @Query("SELECT * FROM maps ORDER BY orderIndex ASC, name ASC")
    fun observeMaps(): Flow<List<MapEntity>>

    @Query("SELECT * FROM maps")
    suspend fun getMapsOnce(): List<MapEntity>

    @Upsert
    suspend fun upsertAll(items: List<MapEntity>)

    @Query("DELETE FROM maps WHERE id NOT IN (:mapIds)")
    suspend fun deleteMissing(mapIds: List<String>)
}

@Dao
interface UtilityDao {
    @Query("SELECT * FROM utilities")
    fun observeUtilities(): Flow<List<UtilityEntity>>

    @Query("SELECT * FROM utilities")
    suspend fun getUtilitiesOnce(): List<UtilityEntity>

    @Query("SELECT * FROM utilities WHERE id = :utilityId LIMIT 1")
    suspend fun getUtilityById(utilityId: String): UtilityEntity?

    @Upsert
    suspend fun upsertAll(items: List<UtilityEntity>)

    @Query("DELETE FROM utilities WHERE id NOT IN (:utilityIds)")
    suspend fun deleteMissing(utilityIds: List<String>)

    @Query("UPDATE utilities SET isFavorite = :isFavorite WHERE id = :utilityId")
    suspend fun updateFavorite(utilityId: String, isFavorite: Boolean)

    @Query("UPDATE utilities SET learningStatus = :learningStatus WHERE id = :utilityId")
    suspend fun updateLearningStatus(utilityId: String, learningStatus: LearningStatus)
}

@Dao
interface UtilityMediaDao {
    @Query("SELECT * FROM utility_media ORDER BY utilityId ASC, orderIndex ASC")
    fun observeAllMedia(): Flow<List<UtilityMediaEntity>>

    @Upsert
    suspend fun upsertAll(items: List<UtilityMediaEntity>)

    @Query("DELETE FROM utility_media")
    suspend fun deleteAll()
}

@Dao
interface UtilityTagDao {
    @Query("SELECT * FROM utility_tags")
    fun observeAllTags(): Flow<List<UtilityTagCrossRef>>

    @Upsert
    suspend fun upsertAll(items: List<UtilityTagCrossRef>)

    @Query("DELETE FROM utility_tags")
    suspend fun deleteAll()
}

@Dao
interface PersonalNoteDao {
    @Query("SELECT * FROM personal_notes")
    fun observeAllNotes(): Flow<List<PersonalNoteEntity>>

    @Upsert
    suspend fun upsert(item: PersonalNoteEntity)

    @Query("DELETE FROM personal_notes WHERE utilityId = :utilityId")
    suspend fun deleteByUtilityId(utilityId: String)
}

@Dao
interface RecentViewDao {
    @Query("SELECT * FROM recent_views ORDER BY viewedAt DESC")
    fun observeAllRecentViews(): Flow<List<RecentViewEntity>>

    @Upsert
    suspend fun upsert(item: RecentViewEntity)

    @Query("DELETE FROM recent_views")
    suspend fun deleteAll()
}

@Dao
interface ExecutePackDao {
    @Query("SELECT * FROM execute_packs")
    fun observeExecutePacks(): Flow<List<ExecutePackEntity>>

    @Upsert
    suspend fun upsertAll(items: List<ExecutePackEntity>)

    @Query("DELETE FROM execute_packs")
    suspend fun deleteAll()
}

@Dao
interface ExecutePackItemDao {
    @Query("SELECT * FROM execute_pack_items")
    fun observeExecutePackItems(): Flow<List<ExecutePackItemEntity>>

    @Upsert
    suspend fun upsertAll(items: List<ExecutePackItemEntity>)

    @Query("DELETE FROM execute_pack_items")
    suspend fun deleteAll()
}

@Dao
interface SeedStateDao {
    @Query("SELECT * FROM seed_state WHERE id = :id LIMIT 1")
    suspend fun getById(id: String = SeedStateEntity.DEFAULT_ID): SeedStateEntity?

    @Upsert
    suspend fun upsert(item: SeedStateEntity)
}

