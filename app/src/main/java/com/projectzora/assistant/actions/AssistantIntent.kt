package com.projectzora.assistant.actions

data class AssistantIntent(

    val action: AssistantActionType,

    val query: String

)