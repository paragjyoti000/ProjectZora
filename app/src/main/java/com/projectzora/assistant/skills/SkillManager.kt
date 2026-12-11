package com.projectzora.assistant.skills

import com.projectzora.assistant.brain.BrainAction

class SkillManager(

    private val skills: List<Skill>

) {

    suspend fun execute(
        action: BrainAction
    ): Boolean {

        skills.forEach {

            if (
                action.capability in it.capabilities
            ) {

                return it.execute(action)

            }

        }

        return false
    }
}