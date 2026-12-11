package com.projectzora.assistant.skills.app

import android.content.Context
import com.projectzora.assistant.brain.BrainAction
import com.projectzora.assistant.skills.Skill
import com.projectzora.core.sdk.android.AndroidSDK
import com.projectzora.core.sdk.android.resolver.AppResolver
import com.projectzora.core.utils.ZoraLogger

class AppLauncherSkill(

    private val context: Context

) : Skill {

    override val id = "app_launcher"

    override val capabilities = listOf(

        "android.app.launch"

    )

    override suspend fun execute(
        action: BrainAction
    ): Boolean {

        val appName =
            action.parameters["appName"]
                ?: return false

        ZoraLogger.i("AppName: ${appName}")

        val app =
            AppResolver().resolve(appName)
                ?: return false

        ZoraLogger.i("Resolved app: ${app.appName} (${app.packageName})")
        ZoraLogger.i("Attempting to launch app: ${app.packageName}")
        return AndroidSDK.appManager.launchPackage(
            app.packageName
        )

    }

}