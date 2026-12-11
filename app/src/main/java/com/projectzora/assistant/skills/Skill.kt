package com.projectzora.assistant.skills

import com.projectzora.assistant.brain.BrainAction

interface Skill {

    val id: String

    val capabilities: List<String>

    suspend fun execute(
        action: BrainAction
    ): Boolean

}