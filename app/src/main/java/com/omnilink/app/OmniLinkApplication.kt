package com.omnilink.app

import android.app.Application
import com.omnilink.app.di.AppContainer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class OmniLinkApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        container.appScope.launch(Dispatchers.IO) {
            container.seedDatabaseIfNeeded()
        }
    }
}
