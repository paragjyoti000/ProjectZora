package com.projectzora.assistant.planner

import com.projectzora.assistant.brain.BrainResponse
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

class TaskPlanner {

    private companion object {

        // Actions that take no required parameter, so an empty parameter map is valid for them.
        val parameterlessCapabilities = setOf(
            "go_back", "go_home", "open_notifications", "open_quick_settings", "scroll_screen",
            "open_settings", "toggle_wifi", "toggle_bluetooth",
            "get_battery", "get_storage", "get_network", "get_time"
        )

    }

    fun createPlan(
        response: BrainResponse
    ): TaskPlan {

        // "none" is the prompt's placeholder for "no action", so it is not a step to execute.
        // Actions that need a parameter but have none usable (for example a search with no query) are not run, so the model's own reply is shown.
        val actions = response.actions.filter {
            it.capability.isNotBlank() && it.capability != "none" &&
                (it.capability in parameterlessCapabilities ||
                    it.parameters.values.any { value -> (value as? JsonPrimitive)?.contentOrNull?.isNotBlank() == true })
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