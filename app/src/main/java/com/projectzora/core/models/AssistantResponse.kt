package com.projectzora.core.models

data class AssistantResponse(
    val reply: String,
    val actions: List<AssistantAction> = emptyList()
)