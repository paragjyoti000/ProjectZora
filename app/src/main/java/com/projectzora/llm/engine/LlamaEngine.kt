package com.projectzora.llm.engine

import android.content.Context
import android.util.Log
import com.projectzora.data.repository.SettingsRepository
import com.projectzora.llm.LLMEngine
import com.arm.aichat.AiChat
import com.arm.aichat.InferenceEngine
import com.arm.aichat.isModelLoaded
import com.projectzora.core.utils.ZoraLogger
import com.projectzora.data.ai.AIResourceManager
import com.projectzora.assistant.conversation.SystemPrompt
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.File

class LlamaEngine(

    private val context: Context,
    private val settings: SettingsRepository

) : LLMEngine {

    private val engine: InferenceEngine =
        AiChat.getInferenceEngine(context)

    private val mutex = Mutex()

    // Identifies the model and system prompt currently loaded, so a settings change triggers a reload.
    private var loadedKey: String? = null

    /**
     * Loads the configured model if it is not already loaded with the current settings.
     * Throws [IllegalStateException] with a user-facing message when no usable model is configured.
     */
    private suspend fun ensureLoaded() {

        val config = settings.getAISettings()

        val modelPath = config.modelPath

        if (modelPath.isBlank()) {
            throw IllegalStateException("No model selected. Open Settings to choose a GGUF model.")
        }

        val systemPrompt = config.systemPrompt.ifBlank { SystemPrompt.PROMPT }

        val key = "$modelPath|$systemPrompt"

        val state = engine.state.value

        if (loadedKey == key && state.isModelLoaded) return

        // The engine only accepts cleanUp in ModelReady or Error states.
        if (state is InferenceEngine.State.ModelReady || state is InferenceEngine.State.Error) {
            loadedKey = null
            engine.cleanUp()
        }

        val error = AIResourceManager.validateModelFile(File(modelPath))
        if (error != null) {
            throw IllegalStateException("$error Open Settings to choose a different model.")
        }

        Log.d("ZORA_MODEL", "Loading model ${File(modelPath).name}")

        engine.loadModel(modelPath)

        engine.setSystemPrompt(systemPrompt)

        loadedKey = key

    }

    override suspend fun initialize() {

        mutex.withLock {

            ensureLoaded()

        }

    }

    override suspend fun generate(prompt: String): String = mutex.withLock {

        ensureLoaded()

        val maxTokens = settings.getAISettings().maxTokens

        val builder = StringBuilder()

        engine.sendUserPrompt(prompt, maxTokens)
            .collect { builder.append(it) }

        builder.toString()
    }

    override fun isLoaded(): Boolean {

        return engine.state.value.isModelLoaded

    }

}