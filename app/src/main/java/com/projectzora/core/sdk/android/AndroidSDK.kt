package com.projectzora.core.sdk.android

import android.content.Context

object AndroidSDK {

    lateinit var appManager: AppManager
        private set

    lateinit var deviceManager: DeviceManager
        private set

    lateinit var settingsManager: SettingsManager
        private set

    lateinit var permissionManager: PermissionManager
        private set

    fun initialize(context: Context) {

        val appContext = context.applicationContext

        appManager = AppManager(appContext)
        deviceManager = DeviceManager(appContext)
        settingsManager = SettingsManager(appContext)
        permissionManager = PermissionManager(appContext)

        appManager.scanInstalledApps()
    }
}