package com.projectzora.assistant

import com.projectzora.assistant.brain.Brain
import com.projectzora.assistant.brain.BrainRequest
import com.projectzora.assistant.brain.BrainResponse
import com.projectzora.assistant.intent.IntentParser
import com.projectzora.assistant.memory.MemoryManager
import com.projectzora.assistant.models.ResponseMode
import com.projectzora.assistant.planner.TaskExecutor
import com.projectzora.assistant.planner.TaskPlanner
import com.projectzora.assistant.skills.SkillResult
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

        // Step 1 - Understand the request. Device commands are read by rules first, so they work
        // even when the on-device model returns no usable action. Other messages go to the Brain.
        val localActions = IntentParser.parse(userMessage)

        val localAnswer = if (localActions.isEmpty()) IntentParser.answer(userMessage) else null

        val brainResponse = when {

            localActions.isNotEmpty() -> BrainResponse(actions = localActions)

            localAnswer != null -> BrainResponse(reply = localAnswer)

            else -> try {

                brain.think(

                    BrainRequest(

                        userMessage = userMessage

                    )

                )

            } catch (e: kotlin.coroutines.cancellation.CancellationException) {

                throw e

            } catch (e: Exception) {

                ZoraLogger.e("Brain failed: ${e::class.java.simpleName}", "AssistantManager")

                return "Sorry, I couldn't process that: ${e.message ?: "the model is unavailable."}"

            }

        }

        memoryManager.userMessage(
            userMessage
        )

        // Step 2 - Convert response into a TaskPlan
        val taskPlan = planner.createPlan(brainResponse)

        // Step 3 - Execute all actions and report any failures honestly
        val stepResults = executor.execute(taskPlan)

        val failures = stepResults.mapNotNull {

            (it.result as? SkillResult.Failure)?.reason

        }

        val successes = stepResults.mapNotNull {

            (it.result as? SkillResult.Success)?.message

        }

        val reply = when {

            // The model's reply may claim success before the action runs, so report the real failure instead.
            failures.isNotEmpty() -> failures.joinToString(" ")

            // Device commands have no model reply, so the reply describes what was done.
            localActions.isNotEmpty() -> successes.joinToString(" ").ifBlank { "Done." }

            else -> taskPlan.reply

        }

        memoryManager.assistantMessage(
            reply
        )

        // Step 4 - Speak only if required
        when (brainResponse.responseMode) {

            ResponseMode.NORMAL,
            ResponseMode.CONFIRM -> {

                tts.speak(
                    reply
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
        return reply

    }

}
