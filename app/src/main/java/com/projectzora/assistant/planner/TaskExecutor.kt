package com.projectzora.assistant.planner

import com.projectzora.assistant.skills.SkillManager

class TaskExecutor(

    private val skillManager: SkillManager

) {

    suspend fun execute(

        plan: TaskPlan

    ) {

        for (step in plan.steps) {

            skillManager.execute(

                step.action

            )

        }

    }

}