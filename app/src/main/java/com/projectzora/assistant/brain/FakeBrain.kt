package com.projectzora.assistant.brain

import android.util.Log
import com.projectzora.assistant.memory.ConversationMemory
import com.projectzora.assistant.memory.LongTermMemory
import com.projectzora.assistant.memory.MemoryManager
import com.projectzora.assistant.memory.WorkingMemory
import com.projectzora.assistant.models.ResponseMode
import kotlinx.serialization.json.JsonPrimitive

class FakeBrain : Brain {
    override suspend fun think(
        request: BrainRequest
    ): BrainResponse {

        val input = request.userMessage.trim()

        val lower = input.lowercase()

        if (lower.startsWith("open ") || lower.startsWith("launch ")) {

            val appName = input
                .replaceFirst(Regex("(?i)^open\\s+"), "")
                .replaceFirst(Regex("(?i)^launch\\s+"), "")
                .trim()

            val memoryManager = MemoryManager(
                WorkingMemory(),
                ConversationMemory(),
                LongTermMemory()
            )
            memoryManager.rememberApp(appName)
            Log.d(
                "Memory",
                memoryManager.lastApp().toString()
            )

            return BrainResponse(

                reply = "Opening $appName.",

                responseMode = ResponseMode.CONFIRM,

                actions = listOf(

                    BrainAction(

                        capability = "launch_app",

                        parameters = mapOf(
                            "appName" to JsonPrimitive(appName)
                        )

                    )

                )

            )
        }

        return BrainResponse(

            reply = "I understood: $input",

            responseMode = ResponseMode.NORMAL,

            actions = emptyList()

        )
    }
}