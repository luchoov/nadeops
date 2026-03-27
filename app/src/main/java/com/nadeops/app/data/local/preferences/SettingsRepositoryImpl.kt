package com.nadeops.app.data.local.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.dataStore
import com.nadeops.app.domain.model.AppSettings
import com.nadeops.app.domain.model.DefaultFilters
import com.nadeops.app.domain.model.Side
import com.nadeops.app.domain.model.SortMode
import com.nadeops.app.domain.model.ThemePreference
import com.nadeops.app.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.userPreferencesDataStore: DataStore<UserPreferencesProto> by dataStore(
    fileName = "user_preferences.pb",
    serializer = UserPreferencesSerializer,
)

class SettingsRepositoryImpl(
    context: Context,
) : SettingsRepository {
    private val dataStore = context.userPreferencesDataStore

    override val settings: Flow<AppSettings> = dataStore.data.map { preferences ->
        AppSettings(
            theme = preferences.theme.toDomain(),
            autoplayVideo = preferences.autoplayVideo,
            muteVideo = preferences.muteVideo,
            defaultFilters = DefaultFilters(
                side = preferences.defaultSide.toDomain(),
                onlyInstants = preferences.defaultOnlyInstants,
                contextTags = preferences.defaultContextTags
                    .map(String::trim)
                    .filter(String::isNotBlank),
            ),
            sortMode = preferences.sortMode.toDomain(),
        )
    }

    override suspend fun setTheme(themePreference: ThemePreference) {
        dataStore.updateData { current -> current.copy(theme = themePreference.toProto()) }
    }

    override suspend fun setAutoplayVideo(enabled: Boolean) {
        dataStore.updateData { current -> current.copy(autoplayVideo = enabled) }
    }

    override suspend fun setMuteVideo(enabled: Boolean) {
        dataStore.updateData { current -> current.copy(muteVideo = enabled) }
    }

    override suspend fun setDefaultSide(side: Side?) {
        dataStore.updateData { current -> current.copy(defaultSide = side.toProto()) }
    }

    override suspend fun setDefaultOnlyInstants(enabled: Boolean) {
        dataStore.updateData { current -> current.copy(defaultOnlyInstants = enabled) }
    }

    override suspend fun setDefaultContextTags(tags: List<String>) {
        val normalized = tags.map(String::trim).filter(String::isNotBlank).distinct()
        dataStore.updateData { current -> current.copy(defaultContextTags = normalized) }
    }

    override suspend fun setSortMode(sortMode: SortMode) {
        dataStore.updateData { current -> current.copy(sortMode = sortMode.toProto()) }
    }
}

private fun ThemePreference.toProto(): ThemePreferenceProto = when (this) {
    ThemePreference.SYSTEM -> ThemePreferenceProto.SYSTEM
    ThemePreference.LIGHT -> ThemePreferenceProto.LIGHT
    ThemePreference.DARK -> ThemePreferenceProto.DARK
}

private fun ThemePreferenceProto.toDomain(): ThemePreference = when (this) {
    ThemePreferenceProto.LIGHT -> ThemePreference.LIGHT
    ThemePreferenceProto.SYSTEM -> ThemePreference.SYSTEM
    ThemePreferenceProto.DARK -> ThemePreference.DARK
}

private fun Side?.toProto(): DefaultSideProto = when (this) {
    Side.T -> DefaultSideProto.T
    Side.CT -> DefaultSideProto.CT
    Side.GENERAL -> DefaultSideProto.GENERAL
    null -> DefaultSideProto.ANY
}

private fun DefaultSideProto.toDomain(): Side? = when (this) {
    DefaultSideProto.T -> Side.T
    DefaultSideProto.CT -> Side.CT
    DefaultSideProto.GENERAL -> Side.GENERAL
    DefaultSideProto.ANY -> null
}

private fun SortMode.toProto(): SortModeProto = when (this) {
    SortMode.MAP_ORDER -> SortModeProto.MAP_ORDER
    SortMode.NAME -> SortModeProto.NAME
    SortMode.DIFFICULTY -> SortModeProto.DIFFICULTY
    SortMode.RECENT -> SortModeProto.RECENT
}

private fun SortModeProto.toDomain(): SortMode = when (this) {
    SortModeProto.NAME -> SortMode.NAME
    SortModeProto.DIFFICULTY -> SortMode.DIFFICULTY
    SortModeProto.RECENT -> SortMode.RECENT
    SortModeProto.MAP_ORDER -> SortMode.MAP_ORDER
}
