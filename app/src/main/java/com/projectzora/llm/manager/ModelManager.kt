package com.projectzora.llm.manager

import com.projectzora.llm.LLMEngine

class ModelManager(

    private val engine: LLMEngine

) {

    suspend fun start() {

        if (!engine.isLoaded()) {

            engine.initialize()

        }

    }

    suspend fun stop() {

        // later
    }

}