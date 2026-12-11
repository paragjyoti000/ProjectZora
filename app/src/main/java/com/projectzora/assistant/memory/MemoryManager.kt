package com.projectzora.assistant.memory

class MemoryManager(

    val workingMemory: WorkingMemory,

    val conversationMemory: ConversationMemory,

    val longTermMemory: LongTermMemory

) {

    fun userMessage(

        text: String

    ) {

        conversationMemory.addUserMessage(text)
        println("User: $text")
        println(conversationMemory.getMessages())

    }

    fun assistantMessage(

        text: String

    ) {

        conversationMemory.addAssistantMessage(text)
        println("Assistant: $text")
        println(conversationMemory.getMessages())

    }

    fun rememberApp(

        app: String

    ) {

        workingMemory.lastOpenedApp = app

    }

    fun lastApp(): String? {

        return workingMemory.lastOpenedApp

    }

    fun remember(

        key: String,

        value: String

    ) {

        longTermMemory.remember(

            key,

            value

        )

    }

    fun recall(

        key: String

    ): String? {

        return longTermMemory.recall(key)

    }

    fun debugState(): String {
        return buildString {
            appendLine("Last App: ${workingMemory.lastOpenedApp}")
            appendLine("Conversation Count: ${conversationMemory.getMessages().size}")
            appendLine("Long Term Memories: ${longTermMemory.getAll().size}")
        }
    }

}