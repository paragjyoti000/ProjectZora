package com.projectzora.assistant.planner

import com.projectzora.assistant.brain.BrainResponse

class TaskPlanner {

    fun createPlan(
        response: BrainResponse
    ): TaskPlan {

        val steps = response.actions.mapIndexed { index, action ->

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