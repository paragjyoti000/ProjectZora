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

    override val capabilities = listOf("search_youtube", "youtube_search", "play_video", "play_youtube_video")

    // The model may name the search text "query", "video" or "title", so any of these is accepted.
    private fun queryOf(action: BrainAction): String? =
        listOf("query", "video", "title").firstNotNullOfOrNull { action.stringParam(it)?.takeIf { value -> value.isNotBlank() } }

    override fun validate(
        action: BrainAction
    ): String? {

        return if (queryOf(action) == null)
            "No search query was given."
        else null

    }

    override suspend fun execute(
        action: BrainAction
    ): SkillResult {

        val query = queryOf(action)
            ?: return SkillResult.Failure("No search query was given.")

        // Covers the official app and variants such as ReVanced, which use a different package name.
        // Some matches (for example a label-only component) cannot be launched, so each one is tried in turn.
        val candidates = AppResolver().candidates("YouTube")

        if (candidates.isEmpty())
            return SkillResult.Failure("I couldn't find YouTube installed.")

        for (app in candidates) {

            val searchIntent = Intent(

                Intent.ACTION_VIEW,

                Uri.parse("https://www.youtube.com/results?search_query=${Uri.encode(query)}")

            )
                .setPackage(app.packageName)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

            if (context.packageManager.resolveActivity(searchIntent, 0) != null) {

                context.startActivity(searchIntent)

                return SkillResult.Success("Searching ${app.appName} for $query.")

            }

        }

        // No app can open a search link, so open the first app that launches and say so rather than failing silently.
        for (app in candidates) {

            if (AndroidSDK.appManager.launchPackage(app.packageName))
                return SkillResult.Success("Opened ${app.appName}. I couldn't search for $query inside it.")

        }

        return SkillResult.Failure("I couldn't open YouTube.")

    }

}
