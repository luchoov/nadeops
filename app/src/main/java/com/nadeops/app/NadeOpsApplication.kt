package com.nadeops.app

import android.app.Application
import com.nadeops.app.core.AppContainer

class NadeOpsApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

