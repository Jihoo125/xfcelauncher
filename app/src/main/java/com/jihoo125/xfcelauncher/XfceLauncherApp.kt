package com.jihoo125.xfcelauncher

import android.app.Application
import com.jihoo125.xfcelauncher.data.db.LauncherDatabase
import com.jihoo125.xfcelauncher.data.prefs.LauncherPreferences
import com.jihoo125.xfcelauncher.data.repo.AppRepository
import com.jihoo125.xfcelauncher.data.repo.FileRepository
import com.jihoo125.xfcelauncher.data.repo.SystemStatusRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class XfceLauncherApp : Application() {
    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    lateinit var database: LauncherDatabase
        private set
    lateinit var preferences: LauncherPreferences
        private set
    lateinit var appRepository: AppRepository
        private set
    lateinit var systemStatusRepository: SystemStatusRepository
        private set
    lateinit var fileRepository: FileRepository
        private set

    override fun onCreate() {
        super.onCreate()
        database = LauncherDatabase.getInstance(this)
        preferences = LauncherPreferences(this)
        fileRepository = FileRepository(this)
        systemStatusRepository = SystemStatusRepository(this)
        appRepository = AppRepository(this) { removedPackage ->
            applicationScope.launch {
                database.desktopItemDao().deleteShortcutsForPackage("$removedPackage/%")
                database.appUsageDao().deleteByPackage(removedPackage)
            }
        }
        appRepository.registerPackageReceiver()
        appRepository.refreshAppsAsync()
    }
}
