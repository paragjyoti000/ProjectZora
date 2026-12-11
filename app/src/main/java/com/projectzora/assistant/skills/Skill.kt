package com.projectzora.assistant.skills

import com.projectzora.assistant.brain.BrainAction

interface Skill {

    val id: String

    val capabilities: List<String>

    /**
     * Returns an error message if [action] is malformed and must not be executed, otherwise null.
     */
    fun validate(
        action: BrainAction
    ): String? = null

    suspend fun execute(
        action: BrainAction
    ): SkillResult

}