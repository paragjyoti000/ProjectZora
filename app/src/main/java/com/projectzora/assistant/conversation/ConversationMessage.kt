package com.projectzora.assistant.conversation

enum class Role {

    SYSTEM,
    USER,
    ASSISTANT

}

data class ConversationMessage(

    val role: Role,

    val content: String,

    val timestamp: Long = System.currentTimeMillis()

)