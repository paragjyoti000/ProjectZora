package com.projectzora.assistant.dispatcher

import com.projectzora.assistant.executor.ActionExecutor
import com.projectzora.assistant.models.ActionStep

class ActionDispatcher(

    private val executors:

    List<ActionExecutor>

) {

    suspend fun dispatch(

        step: ActionStep

    ): Boolean {

        executors.forEach {

            if (

                it.execute(step)

            ) {

                return true

            }

        }

        return false

    }

}