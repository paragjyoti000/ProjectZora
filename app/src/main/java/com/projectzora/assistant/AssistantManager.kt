package com.projectzora.assistant

import com.projectzora.assistant.brain.Brain
import com.projectzora.assistant.brain.BrainRequest
import com.projectzora.assistant.memory.MemoryManager
import com.projectzora.assistant.models.ResponseMode
import com.projectzora.assistant.planner.TaskExecutor
import com.projectzora.assistant.planner.TaskPlanner
import com.projectzora.core.utils.ZoraLogger
import com.projectzora.voice.tts.TTSEngine

class AssistantManager(

    private val tts: TTSEngine,

    private val brain: Brain,

    private val planner: TaskPlanner,

    private val executor: TaskExecutor,

    private val memoryManager: MemoryManager

) {

    suspend fun processUserMessage(
        userMessage: String
    ): String {

        if (userMessage.startsWith("remember ")) {

            val text = userMessage.removePrefix("remember ")

            memoryManager.remember(
                "test",
                text
            )

            return "I'll remember that."
        }

        if (userMessage == "what did you remember") {

            return memoryManager.recall("test")
                ?: "Nothing remembered."
        }

        memoryManager.userMessage(
            userMessage
        )

        // Step 1 - Ask the Brain
        val brainResponse = brain.think(

            BrainRequest(

                userMessage = userMessage

            )

        )

        ZoraLogger.i(brainResponse.reply)

        memoryManager.assistantMessage(
            brainResponse.reply
        )

        // Step 2 - Convert response into a TaskPlan
        val taskPlan = planner.createPlan(
            brainResponse
        )

        // Step 3 - Execute all actions
        executor.execute(taskPlan)

        // Step 4 - Speak only if required
        when (brainResponse.responseMode) {

            ResponseMode.NORMAL,
            ResponseMode.CONFIRM -> {

                tts.speak(
                    taskPlan.reply
                )

            }

            ResponseMode.SILENT,
            ResponseMode.TEXT_ONLY,
            ResponseMode.ERROR_ONLY,
            ResponseMode.PROGRESS -> {
                // No speech
            }

        }

        // Step 5 - Return reply for UI
        return taskPlan.reply

    }

}