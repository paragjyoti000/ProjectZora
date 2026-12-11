package com.projectzora.assistant.brain

import com.projectzora.assistant.conversation.PromptBuilder
import com.projectzora.assistant.models.ResponseMode
import com.projectzora.core.utils.ZoraLogger
import com.projectzora.llm.LLMEngine
import com.projectzora.llm.parser.JsonCleaner
import kotlinx.serialization.json.Json

class GammaBrain(

    private val llm: LLMEngine,

    private val promptBuilder: PromptBuilder

) : Brain {

    private val json = Json { ignoreUnknownKeys = true; coerceInputValues = true }

    /**
     * Errors from the LLM (for example, no model loaded) are propagated to the caller.
     * Malformed model output is converted into a safe fallback response.
     */
    override suspend fun think(

        request: BrainRequest

    ): BrainResponse {

        val prompt =

            promptBuilder.buildPrompt(

                request.userMessage

            )

        val raw =

            llm.generate(prompt)

        val cleaned =

            JsonCleaner.extract(raw)


        return try {

            json.decodeFromString<BrainResponse>(
                cleaned
            )

        } catch (e: Exception) {

            // Only the exception type is logged; the raw model output may contain user content.
            ZoraLogger.e("Brain response was not valid JSON: ${e::class.java.simpleName}", "GammaBrain.kt")

            // A small model sometimes answers in plain text. Show that text rather than a generic error.
            val plain = raw.trim()

            BrainResponse(

                reply = if (plain.isNotEmpty() && !plain.contains('{')) plain
                    else "Sorry, I couldn't understand that.",

                responseMode = ResponseMode.ERROR_ONLY,

                actions = emptyList()

            )

        }

    }

}
