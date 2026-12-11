package com.projectzora.assistant.conversation

import com.projectzora.assistant.memory.MemoryManager

class PromptBuilder(

    private val memory: MemoryManager,

    private val historyBudgetChars: Int = 1200

) {

    fun buildPrompt(

        userInput: String

    ): String {

        // Keep the most recent messages that fit within the budget. The current input is never truncated.
        val selected = ArrayDeque<String>()
        var used = 0

        for (message in memory.conversationMemory.getMessages().asReversed()) {

            val line = "${message.role}: ${message.message}\n"

            if (used + line.length > historyBudgetChars) break

            selected.addFirst(line)
            used += line.length

        }

        val history = selected.joinToString("")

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