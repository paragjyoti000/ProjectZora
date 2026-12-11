package com.projectzora.assistant.skills.app

import android.content.Context
import com.projectzora.assistant.brain.BrainAction
import com.projectzora.assistant.skills.Skill
import com.projectzora.assistant.skills.SkillResult
import com.projectzora.core.sdk.android.AndroidSDK
import com.projectzora.core.sdk.android.resolver.AppResolver
import com.projectzora.core.utils.ZoraLogger

class AppLauncherSkill(

    private val context: Context

) : Skill {

    override val id = "app_launcher"

    override val capabilities = listOf(

        "launch_app",

        // Small models often invent these names for the same action.
        "open_app",
        "open",
        "launch",
        "start_app"

    )

    override fun validate(
        action: BrainAction
    ): String? {

        return if (action.stringParam("appName").isNullOrBlank())
            "No app name was given."
        else null

    }

    override suspend fun execute(
        action: BrainAction
    ): SkillResult {

        val appName = action.stringParam("appName")
            ?: return SkillResult.Failure("No app name was given.")

        ZoraLogger.i("Launch requested for app: $appName")

        val candidates = AppResolver().candidates(appName)

        if (candidates.isEmpty())
            return SkillResult.Failure("I couldn't find an app called $appName.")

        // Try the best match first; fall through to the next candidate if it has no launch intent.
        for (app in candidates) {

            if (AndroidSDK.appManager.launchPackage(app.packageName)) {

                ZoraLogger.i("Launched app: ${app.appName} (${app.packageName})")

                return SkillResult.Success("Opened ${app.appName}.")

            }

        }

        return SkillResult.Failure("I couldn't open $appName.")

    }

}
