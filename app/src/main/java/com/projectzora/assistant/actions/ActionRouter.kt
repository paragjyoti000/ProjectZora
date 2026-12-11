package com.projectzora.assistant.actions

class ActionRouter {

    fun canHandleLocally(
        intent: AssistantIntent
    ): Boolean {

        return when (

            intent.action

        ) {

            AssistantActionType.OPEN_APP,

            AssistantActionType.SEARCH,

            AssistantActionType.MEDIA,

            AssistantActionType.DEVICE -> true

            else -> false

        }

    }

}