package com.projectzora.assistant

import com.projectzora.assistant.brain.Brain
import com.projectzora.assistant.brain.BrainAction
import com.projectzora.assistant.brain.BrainRequest
import com.projectzora.assistant.brain.BrainResponse
import com.projectzora.assistant.memory.MemoryManager
import com.projectzora.assistant.models.ResponseMode
import com.projectzora.assistant.planner.TaskExecutor
import com.projectzora.assistant.planner.TaskPlanner
import com.projectzora.assistant.skills.SkillResult
import com.projectzora.core.utils.ZoraLogger
import kotlinx.serialization.json.JsonPrimitive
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

        // Step 1 - Ask the Brain. History is recorded only after this call so the
        // current message is not sent to the model twice.
        val brainResponse = try {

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

        memoryManager.userMessage(
            userMessage
        )

        // Step 2 - Convert response into a TaskPlan
        val taskPlan = planner.createPlan(
            withInferredAppName(brainResponse, userMessage)
        )

        // Step 3 - Execute all actions and report any failures honestly
        val stepResults = executor.execute(taskPlan)

        val failures = stepResults.mapNotNull {

            (it.result as? SkillResult.Failure)?.reason

        }

        val reply = if (failures.isEmpty()) {

            taskPlan.reply

        } else {

            // The model's reply may claim success before the action runs, so report the real failure instead.
            failures.joinToString(" ")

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

    /**
     * Small on-device models often omit the app name or the launch action. For a plain
     * "open X" request, fill in the missing app name, or add the launch action when the model did not return one.
     */
    private fun withInferredAppName(
        response: BrainResponse,
        userMessage: String
    ): BrainResponse {

        val appName = OPEN_APP_REQUEST.find(userMessage.trim())
            ?.groupValues?.get(1)?.trim()

        if (appName.isNullOrEmpty()) return response

        val hasLaunch = response.actions.any { it.capability in LAUNCH_CAPABILITIES }

        if (!hasLaunch) {

            return response.copy(
                actions = response.actions + BrainAction(
                    capability = "launch_app",
                    parameters = mapOf("appName" to JsonPrimitive(appName))
                )
            )

        }

        return response.copy(
            actions = response.actions.map { action ->

                if (action.capability in LAUNCH_CAPABILITIES && action.stringParam("appName").isNullOrBlank())
                    action.copy(parameters = action.parameters + ("appName" to JsonPrimitive(appName)))
                else action

            }
        )

    }

    private companion object {

        val OPEN_APP_REQUEST = Regex("""(?i)^(?:open|launch|start)\s+(?:the\s+)?(.+?)(?:\s+app)?$""")

        val LAUNCH_CAPABILITIES = setOf("launch_app", "open_app", "open", "launch", "start_app")

    }

}
