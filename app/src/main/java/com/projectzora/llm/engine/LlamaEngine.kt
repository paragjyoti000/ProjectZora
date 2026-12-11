package com.projectzora.llm.engine

import android.content.Context
import android.os.Environment
import android.util.Log
import com.projectzora.data.repository.SettingsRepository
import com.projectzora.llm.LLMEngine
import com.arm.aichat.AiChat
import com.arm.aichat.InferenceEngine
import com.arm.aichat.isModelLoaded
import com.projectzora.core.utils.ZoraLogger
import java.io.File

class LlamaEngine(

    private val context: Context,
    private val settings: SettingsRepository

) : LLMEngine {

    private val engine: InferenceEngine =
        AiChat.getInferenceEngine(context)


    private fun defaultModelPath(): String {

        val root = Environment.getExternalStoragePublicDirectory("")

        val modelFile = File(
            root,
            "ZoraAI/Models/llama-3.2-1b-instruct-q4_k_m.gguf"
        )
        if (!modelFile.canRead()) {
            Log.e("InferenceEngine", "File exists but cannot be read. Check storage permissions.")
        }

        return modelFile.absolutePath
    }
    private var initialized = false

    override suspend fun initialize() {

        if (initialized) return

        val config = settings.getAISettings()

        Log.d("ZORA_MODEL", config.modelPath)

        val modelPath =
            config.modelPath.ifBlank { defaultModelPath() }

        require(File(modelPath).exists()) {
            "Model not found:\n$modelPath"
        }


        engine.loadModel(modelPath)

        engine.setSystemPrompt(config.systemPrompt)

        initialized = true
    }

    override suspend fun generate(prompt: String): String {

        if (!initialized) {
            initialize()
        }

        val builder = StringBuilder()

        engine.sendUserPrompt(prompt, 256)
            .collect { builder.append(it) }

        return builder.toString()
    }

    override fun isLoaded(): Boolean {

        return engine.state.value.isModelLoaded

    }

}