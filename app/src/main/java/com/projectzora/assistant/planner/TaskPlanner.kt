package com.projectzora.assistant.planner

import com.projectzora.assistant.brain.BrainResponse

class TaskPlanner {

    fun createPlan(
        response: BrainResponse
    ): TaskPlan {

        // "none" is the prompt's placeholder for "no action", so it is not a step to execute.
        val actions = response.actions.filter {
            it.capability.isNotBlank() && it.capability != "none"
        }

        val steps = actions.mapIndexed { index, action ->

            TaskStep(

                id = index + 1,

                title = action.capability,

                action = action

            )

        }

        return TaskPlan(

            reply = response.reply,

            steps = steps

        )

    }

}