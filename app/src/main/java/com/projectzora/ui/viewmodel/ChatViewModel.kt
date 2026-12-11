package com.projectzora.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.projectzora.ui.chat.ChatMessage
import com.projectzora.ui.chat.Sender
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class ChatViewModel : ViewModel() {

    private val _messages =
        MutableStateFlow<List<ChatMessage>>(emptyList())

    val messages = _messages.asStateFlow()

    fun addUserMessage(text: String) {

        _messages.value += ChatMessage(

            sender = Sender.USER,

            text = text

        )

    }

    fun addAssistantMessage(text: String) {

        _messages.value += ChatMessage(

            sender = Sender.ASSISTANT,

            text = text

        )

    }
}