package com.projectzora.core.sdk.android.cache

import com.projectzora.core.sdk.android.models.InstalledApp

object AppCache {

    private val apps = mutableListOf<InstalledApp>()

    fun setApps(list: List<InstalledApp>) {

        apps.clear()

        apps.addAll(list)

    }

    fun getApps(): List<InstalledApp> {

        return apps

    }

}