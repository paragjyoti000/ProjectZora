package com.projectzora.core.sdk.android

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import com.projectzora.core.sdk.android.cache.AppCache
import com.projectzora.core.sdk.android.models.InstalledApp
import com.projectzora.core.utils.ZoraLogger

class AppManager(

    private val context: Context

) {

    fun scanInstalledApps() {

        val pm = context.packageManager

        val list = pm.getInstalledApplications(0)

            .map {

                InstalledApp(

                    appName = pm.getApplicationLabel(it).toString(),

                    packageName = it.packageName,

                    isSystem =

                        it.flags and
                                ApplicationInfo.FLAG_SYSTEM != 0

                )

            }

            .sortedBy {

                it.appName

            }

        ZoraLogger.i("Found ${list.size} installed apps")

        AppCache.setApps(list)

    }

    fun launchPackage(

        packageName: String

    ): Boolean {

        val intent =

            context.packageManager

                .getLaunchIntentForPackage(packageName)

                ?: return false

        intent.addFlags(

            Intent.FLAG_ACTIVITY_NEW_TASK

        )

        context.startActivity(intent)

        return true

    }

}