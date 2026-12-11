package com.projectzora.assistant.memory

data class ConversationMessage(

    val role: String,

    val message: String,

    val timestamp: Long = System.currentTimeMillis()

)

class ConversationMemory(

    private val maxMessages: Int = 30

) {

    private val messages = mutableListOf<ConversationMessage>()

    fun addUserMessage(text: String) {

        add(
            ConversationMessage(
                role = "user",
                message = text
            )
        )

    }

    fun addAssistantMessage(text: String) {

        add(
            ConversationMessage(
                role = "assistant",
                message = text
            )
        )

    }

    private fun add(message: ConversationMessage) {

        messages.add(message)

        while (messages.size > maxMessages) {

            messages.removeAt(0)

        }

    }

    fun getMessages(): List<ConversationMessage> {

        return messages.toList()

    }

    fun clear() {

        messages.clear()

    }

}