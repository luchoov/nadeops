package com.nadeops.app.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.nadeops.app.data.local.db.dao.ExecutePackDao
import com.nadeops.app.data.local.db.dao.ExecutePackItemDao
import com.nadeops.app.data.local.db.dao.MapDao
import com.nadeops.app.data.local.db.dao.PersonalNoteDao
import com.nadeops.app.data.local.db.dao.RecentViewDao
import com.nadeops.app.data.local.db.dao.SeedStateDao
import com.nadeops.app.data.local.db.dao.UtilityDao
import com.nadeops.app.data.local.db.dao.UtilityMediaDao
import com.nadeops.app.data.local.db.dao.UtilityTagDao
import com.nadeops.app.data.local.db.entity.EnumConverters
import com.nadeops.app.data.local.db.entity.ExecutePackEntity
import com.nadeops.app.data.local.db.entity.ExecutePackItemEntity
import com.nadeops.app.data.local.db.entity.MapEntity
import com.nadeops.app.data.local.db.entity.PersonalNoteEntity
import com.nadeops.app.data.local.db.entity.RecentViewEntity
import com.nadeops.app.data.local.db.entity.SeedStateEntity
import com.nadeops.app.data.local.db.entity.UtilityEntity
import com.nadeops.app.data.local.db.entity.UtilityMediaEntity
import com.nadeops.app.data.local.db.entity.UtilityTagCrossRef

@Database(
    entities = [
        MapEntity::class,
        UtilityEntity::class,
        UtilityMediaEntity::class,
        UtilityTagCrossRef::class,
        PersonalNoteEntity::class,
        RecentViewEntity::class,
        ExecutePackEntity::class,
        ExecutePackItemEntity::class,
        SeedStateEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
@TypeConverters(EnumConverters::class)
abstract class NadeOpsDatabase : RoomDatabase() {
    abstract fun mapDao(): MapDao
    abstract fun utilityDao(): UtilityDao
    abstract fun utilityMediaDao(): UtilityMediaDao
    abstract fun utilityTagDao(): UtilityTagDao
    abstract fun personalNoteDao(): PersonalNoteDao
    abstract fun recentViewDao(): RecentViewDao
    abstract fun executePackDao(): ExecutePackDao
    abstract fun executePackItemDao(): ExecutePackItemDao
    abstract fun seedStateDao(): SeedStateDao

    companion object {
        fun create(context: Context): NadeOpsDatabase = Room.databaseBuilder(
            context,
            NadeOpsDatabase::class.java,
            "nadeops.db",
        ).fallbackToDestructiveMigrationOnDowngrade().build()
    }
}

