package com.projectzora.assistant.planner

import com.projectzora.assistant.skills.SkillManager
import com.projectzora.assistant.skills.SkillResult

data class StepResult(

    val step: TaskStep,

    val result: SkillResult

)

class TaskExecutor(

    private val skillManager: SkillManager

) {

    suspend fun execute(

        plan: TaskPlan

    ): List<StepResult> {

        return plan.steps.map { step ->

            StepResult(

                step = step,

                result = skillManager.execute(step.action)

            )

        }

    }

}