package com.projectzora.assistant

interface AssistantEngine {

    suspend fun process(
        prompt: String
    ): String

}