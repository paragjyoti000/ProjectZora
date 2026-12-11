package com.projectzora.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.projectzora.data.settings.AISettings
import androidx.core.content.edit
import com.projectzora.assistant.conversation.SystemPrompt

class SettingsRepositoryImpl(

    context: Context

) : SettingsRepository {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(
            "zora_settings",
            Context.MODE_PRIVATE
        )

    override suspend fun getAISettings(): AISettings {

        return AISettings(

            modelFolderUri = prefs.getString("modelFolderUri", "") ?: "",

            modelPath = prefs.getString("modelPath", "") ?: "",

            selectedModel = prefs.getString("selectedModel", "") ?: "",

            temperature = prefs.getFloat("temperature", 0.3f),

            maxTokens = prefs.getInt("maxTokens", 512),

            contextSize = prefs.getInt("contextSize", 8192),

            systemPrompt = prefs.getString("systemPrompt", SystemPrompt.PROMPT) ?: SystemPrompt.PROMPT

        )

    }

    override suspend fun saveAISettings(

        settings: AISettings

    ) {

        prefs.edit {

            putString("modelFolderUri", settings.modelFolderUri)

                .putString("modelPath", settings.modelPath)

                .putString("selectedModel", settings.selectedModel)

                .putFloat("temperature", settings.temperature)

                .putInt("maxTokens", settings.maxTokens)

                .putInt("contextSize", settings.contextSize)

                .putString("systemPrompt", settings.systemPrompt)

        }

    }

}