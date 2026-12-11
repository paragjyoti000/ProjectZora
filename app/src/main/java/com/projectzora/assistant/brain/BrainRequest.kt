package com.projectzora.assistant.brain

data class BrainRequest(

    val userMessage: String,

    val conversationHistory: List<String> = emptyList(),

    val availableCapabilities: List<String> = emptyList()

)