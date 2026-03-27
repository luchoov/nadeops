package com.nadeops.app.domain.repository

import com.nadeops.app.domain.model.AppSettings
import com.nadeops.app.domain.model.ExecutePack
import com.nadeops.app.domain.model.GameMap
import com.nadeops.app.domain.model.LearningStatus
import com.nadeops.app.domain.model.NewUtilityInput
import com.nadeops.app.domain.model.Side
import com.nadeops.app.domain.model.SortMode
import com.nadeops.app.domain.model.ThemePreference
import com.nadeops.app.domain.model.UtilityDetail
import com.nadeops.app.domain.model.UtilitySummary
import kotlinx.coroutines.flow.Flow

interface ContentRepository {
    fun observeMaps(): Flow<List<GameMap>>
    fun observeUtilities(): Flow<List<UtilitySummary>>
    fun observeUtilityDetail(utilityId: String): Flow<UtilityDetail?>
    fun observeExecutePacks(): Flow<List<ExecutePack>>

    suspend fun seedIfNeeded(force: Boolean = false)
    suspend fun resetAndReseed()
    suspend fun toggleFavorite(utilityId: String)
    suspend fun updateLearningStatus(utilityId: String, status: LearningStatus)
    suspend fun savePersonalNote(utilityId: String, text: String)
    suspend fun markViewed(utilityId: String, viewedAt: Long = System.currentTimeMillis())
    suspend fun addUtility(input: NewUtilityInput, mediaUris: List<String>): String
}

interface SettingsRepository {
    val settings: Flow<AppSettings>

    suspend fun setTheme(themePreference: ThemePreference)
    suspend fun setAutoplayVideo(enabled: Boolean)
    suspend fun setMuteVideo(enabled: Boolean)
    suspend fun setDefaultSide(side: Side?)
    suspend fun setDefaultOnlyInstants(enabled: Boolean)
    suspend fun setDefaultContextTags(tags: List<String>)
    suspend fun setSortMode(sortMode: SortMode)
}
