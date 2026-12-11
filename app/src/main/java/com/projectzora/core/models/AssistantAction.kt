package com.projectzora.core.models

data class AssistantAction(
    val type: String,
    val params: Map<String, String> = emptyMap()
)