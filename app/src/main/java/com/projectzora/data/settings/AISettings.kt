package com.projectzora.data.settings

import com.projectzora.assistant.conversation.SystemPrompt

data class AISettings(

    val modelFolderUri: String = "",

    val modelPath: String = "",

    val selectedModel: String = "",

    val temperature: Float = 0.3f,

    val maxTokens: Int = 512,

    val contextSize: Int = 8192,

    val systemPrompt: String = SystemPrompt.PROMPT

)