package com.nadeops.app.core

import android.content.Context
import com.nadeops.app.data.local.db.NadeOpsDatabase
import com.nadeops.app.data.local.preferences.SettingsRepositoryImpl
import com.nadeops.app.data.repository.AssetSeedManager
import com.nadeops.app.data.repository.ContentRepositoryImpl
import com.nadeops.app.domain.repository.ContentRepository
import com.nadeops.app.domain.repository.SettingsRepository

class AppContainer(
    context: Context,
) {
    private val appContext = context.applicationContext
    private val database = NadeOpsDatabase.create(appContext)
    private val seedManager = AssetSeedManager(appContext, database)

    val contentRepository: ContentRepository = ContentRepositoryImpl(
        appContext = appContext,
        database = database,
        seedManager = seedManager,
    )
    val settingsRepository: SettingsRepository = SettingsRepositoryImpl(appContext)
}
