package com.projectzora.assistant.executor

import com.projectzora.assistant.models.ActionStep

interface ActionExecutor {

    suspend fun execute(

        action: ActionStep

    ): Boolean

}