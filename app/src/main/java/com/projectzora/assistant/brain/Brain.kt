package com.projectzora.assistant.brain

interface Brain {

    suspend fun think(
        request: BrainRequest
    ): BrainResponse

}