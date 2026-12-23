package com.projectzora.assistant.planner

import com.projectzora.assistant.brain.BrainResponse
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

class TaskPlanner {

    fun createPlan(
        response: BrainResponse
    ): TaskPlan {

        // "none" is the prompt's placeholder for "no action", so it is not a step to execute.
        // Actions with no usable parameter (for example a search with no query) are not run, so the model's own reply is shown.
        val actions = response.actions.filter {
            it.capability.isNotBlank() && it.capability != "none" &&
                it.parameters.values.any { value -> (value as? JsonPrimitive)?.contentOrNull?.isNotBlank() == true }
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