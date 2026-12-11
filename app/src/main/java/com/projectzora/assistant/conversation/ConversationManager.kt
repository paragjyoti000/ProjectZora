package com.projectzora.assistant.conversation

class ConversationManager {

    private val history =
        mutableListOf<ConversationMessage>()

    fun addUser(text: String) {

        history.add(

            ConversationMessage(

                Role.USER,
                text

            )

        )

    }

    fun addAssistant(text: String) {

        history.add(

            ConversationMessage(

                Role.ASSISTANT,
                text

            )

        )

    }

    fun getHistory(): List<ConversationMessage> {

        return history

    }

    fun clear() {

        history.clear()

    }

}