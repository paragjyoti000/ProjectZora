package com.projectzora.voice.stt

interface STTEngine {
    fun startListening(
        onResult: (String) -> Unit
    )
}