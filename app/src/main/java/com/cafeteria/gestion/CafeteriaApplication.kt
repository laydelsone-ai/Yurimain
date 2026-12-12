package com.cafeteria.gestion

import android.app.Application
import com.cafeteria.gestion.data.CafeRepository
import com.cafeteria.gestion.data.SessionStore
import com.cafeteria.gestion.data.local.CafeDatabase
import com.cafeteria.gestion.data.remote.ApiClient
import com.cafeteria.gestion.sync.SalesSyncScheduler

class CafeteriaApplication : Application() {
    lateinit var database: CafeDatabase
        private set
    lateinit var sessionStore: SessionStore
        private set
    lateinit var settingsStore: com.cafeteria.gestion.data.AppSettingsStore
        private set
    lateinit var apiClient: ApiClient
        private set
    lateinit var repository: CafeRepository
        private set

    override fun onCreate() {
        super.onCreate()
        database = CafeDatabase.get(this)
        sessionStore = SessionStore(this)
        settingsStore = com.cafeteria.gestion.data.AppSettingsStore(this)
        apiClient = ApiClient(sessionStore)
        repository = CafeRepository(database, sessionStore, apiClient, contentResolver, this)
        SalesSyncScheduler.ensurePeriodic(this)
        // If a staff session and queued offline operations exist, attempt delivery on app restart.
        // WorkManager waits for network connectivity and retries transient failures.
        SalesSyncScheduler.enqueueNow(this)
    }

}
