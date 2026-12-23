package com.projectzora.assistant.skills.web

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.projectzora.assistant.brain.BrainAction
import com.projectzora.assistant.skills.Skill
import com.projectzora.assistant.skills.SkillResult

class WebSearchSkill(

    private val context: Context

) : Skill {

    override val id = "web_search"

    override val capabilities = listOf("web_search", "search_web", "google_search")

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

        val intent = Intent(

            Intent.ACTION_VIEW,

            Uri.parse("https://www.google.com/search?q=${Uri.encode(query)}")

        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        return try {

            context.startActivity(intent)

            SkillResult.Success("Searching Google for $query.")

        } catch (e: ActivityNotFoundException) {

            SkillResult.Failure("I couldn't open a browser to search for $query.")

        }

    }

}
