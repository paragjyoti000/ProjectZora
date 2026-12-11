package com.projectzora.ui.chat

enum class Sender {
    USER,
    ASSISTANT
}

data class ChatMessage(

    val id: Long = System.currentTimeMillis(),

    val sender: Sender,

    val text: String

)