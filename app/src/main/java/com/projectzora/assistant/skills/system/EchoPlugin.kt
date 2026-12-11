package com.projectzora.assistant.skills.system

import android.util.Log
import com.projectzora.assistant.brain.BrainAction
import com.projectzora.assistant.skills.Skill

class EchoPlugin : Skill {

    override val id = "echo"

    override val capabilities = listOf(

        "system.echo"

    )

    override suspend fun execute(

        action: BrainAction

    ): Boolean {

        Log.d(

            "Zora",

            action.parameters.toString()

        )

        return true

    }

}