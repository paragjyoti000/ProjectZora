package com.projectzora.assistant.skills.app

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.projectzora.assistant.brain.BrainAction
import com.projectzora.assistant.skills.Skill
import com.projectzora.assistant.skills.SkillResult
import com.projectzora.core.sdk.android.AndroidSDK
import com.projectzora.core.sdk.android.resolver.AppResolver

class YouTubeSearchSkill(

    private val context: Context

) : Skill {

    override val id = "youtube_search"

    override val capabilities = listOf("search_youtube", "youtube_search")

    override fun validate(
        action: BrainAction
    ): String? {

        return if (action.stringParam("query").isNullOrBlank())
            "No search query was given."
        else null

    }

    override suspend fun execute(
        action: BrainAction
    ): SkillResult {

        val query = action.stringParam("query")
            ?: return SkillResult.Failure("No search query was given.")

        // Covers the official app and variants such as ReVanced, which use a different package name.
        val youtube = AppResolver().candidates("YouTube").firstOrNull()
            ?: return SkillResult.Failure("I couldn't find YouTube installed.")

        val searchIntent = Intent(

            Intent.ACTION_VIEW,

            Uri.parse("https://www.youtube.com/results?search_query=${Uri.encode(query)}")

        )
            .setPackage(youtube.packageName)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        if (context.packageManager.resolveActivity(searchIntent, 0) != null) {

            context.startActivity(searchIntent)

            return SkillResult.Success("Searching ${youtube.appName} for $query.")

        }

        // The app cannot open a search link, so open it and say so rather than failing silently.
        return if (AndroidSDK.appManager.launchPackage(youtube.packageName))
            SkillResult.Success("Opened ${youtube.appName}. I couldn't search for $query inside it.")
        else
            SkillResult.Failure("I couldn't open ${youtube.appName}.")

    }

}
