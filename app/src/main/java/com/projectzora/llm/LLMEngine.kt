package com.projectzora.llm

interface LLMEngine {

    suspend fun initialize()

    suspend fun generate(
        prompt: String
    ): String

    fun isLoaded(): Boolean

}