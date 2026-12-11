package com.projectzora.assistant.skills.system

import android.util.Log
import com.projectzora.assistant.brain.BrainAction
import com.projectzora.assistant.skills.Skill
import com.projectzora.assistant.skills.SkillResult

class EchoPlugin : Skill {

    override val id = "echo"

    override val capabilities = listOf(

        "system.echo"

    )

    override suspend fun execute(

        action: BrainAction

    ): SkillResult {

        Log.d(

            "Zora",

            action.parameters.toString()

        )

        return SkillResult.Success()

    }

}