package com.projectzora.assistant.skills

import com.projectzora.assistant.brain.BrainAction
import com.projectzora.core.utils.ZoraLogger
import kotlin.coroutines.cancellation.CancellationException

class SkillManager(

    private val skills: List<Skill>

) {

    suspend fun execute(
        action: BrainAction
    ): SkillResult {

        val skill = skills.firstOrNull {
            action.capability in it.capabilities
        } ?: return SkillResult.Failure("Unknown capability: ${action.capability}")

        skill.validate(action)?.let {
            return SkillResult.Failure(it)
        }

        return try {

            skill.execute(action)

        } catch (e: CancellationException) {

            throw e

        } catch (e: Exception) {

            ZoraLogger.e("Skill ${skill.id} failed: ${e::class.java.simpleName}", "SkillManager")

            SkillResult.Failure("${action.capability} failed unexpectedly.")

        }

    }
}
