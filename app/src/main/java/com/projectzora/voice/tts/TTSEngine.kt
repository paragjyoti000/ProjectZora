package com.projectzora.voice.tts

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

class TTSEngine(
    context: Context
) {

    private var tts: TextToSpeech? = null

    init {
        // Initialize TextToSpeech and handle the callback safely
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                // Safely assign the language using the initialized tts instance
                tts?.language = Locale.US
            }
        }
    }

    fun speak(text: String) {
        if (text.isBlank()) return
        tts?.speak(
            text,
            TextToSpeech.QUEUE_FLUSH,
            null,
            "zora_reply"
        )
    }
}