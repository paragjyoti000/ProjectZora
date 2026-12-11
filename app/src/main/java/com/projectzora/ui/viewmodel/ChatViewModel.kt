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

    private val _isProcessing = MutableStateFlow(false)

    val isProcessing = _isProcessing.asStateFlow()

    /** Returns false if a request is already in progress; the caller should ignore the new input. */
    fun beginProcessing(): Boolean {

        if (_isProcessing.value) return false

        _isProcessing.value = true

        return true

    }

    fun endProcessing() {

        _isProcessing.value = false

    }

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