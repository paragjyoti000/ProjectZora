package com.projectzora.assistant.brain

import com.projectzora.assistant.conversation.ConversationManager
import com.projectzora.assistant.conversation.PromptBuilder
import com.projectzora.assistant.models.ResponseMode
import com.projectzora.core.utils.ZoraLogger
import com.projectzora.llm.LLMEngine
import com.projectzora.llm.parser.JsonCleaner
import kotlinx.serialization.json.Json

class GammaBrain(

    private val llm: LLMEngine,

    private val promptBuilder: PromptBuilder,

    private val conversationManager: ConversationManager

) : Brain {

    override suspend fun think(

        request: BrainRequest

    ): BrainResponse {

        conversationManager.addUser(

            request.userMessage

        )

        val prompt =

            promptBuilder.buildPrompt(

                request.userMessage

            )

        val raw =

            llm.generate(prompt)

        val cleaned =

            JsonCleaner.extract(raw)


        return try {
            Json.decodeFromString<BrainResponse>(
                cleaned
            )

        } catch (e: Exception) {
            ZoraLogger.e(e.message.toString(), "GemmaBrain.kt")

            BrainResponse(

                reply = "Sorry, I couldn't understand that.",

                responseMode = ResponseMode.ERROR_ONLY,

                actions = emptyList()

            )

        }

    }

}
