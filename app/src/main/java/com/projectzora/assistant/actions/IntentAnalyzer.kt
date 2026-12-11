package com.projectzora.assistant.actions

class IntentAnalyzer {

    fun analyze(
        text: String
    ): AssistantIntent {

        val input = text.lowercase()

        return when {

            input.startsWith("open ") ->

                AssistantIntent(

                    AssistantActionType.OPEN_APP,

                    input.removePrefix("open ").trim()

                )

            input.startsWith("launch ") ->

                AssistantIntent(

                    AssistantActionType.OPEN_APP,

                    input.removePrefix("launch ").trim()

                )

            input.startsWith("search ") ->

                AssistantIntent(

                    AssistantActionType.SEARCH,

                    input.removePrefix("search ").trim()

                )

            else ->

                AssistantIntent(

                    AssistantActionType.CHAT,

                    text

                )

        }

    }

}