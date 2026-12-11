package com.projectzora.assistant.conversation

import com.projectzora.assistant.memory.MemoryManager

class PromptBuilder(

    private val memory: MemoryManager

) {

    fun buildPrompt(

        userInput: String

    ): String {

        val history = buildString {

            memory.conversationMemory
                .getMessages()
                .takeLast(10)
                .forEach {

                    append("${it.role}: ${it.message}\n")

                }

        }

        val lastApp = memory.lastApp() ?: "None"

        return """
App:$lastApp

History:
$history

User:
$userInput
""".trimIndent()

    }

}