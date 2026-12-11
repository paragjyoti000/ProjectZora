package com.projectzora.data.repository

import com.projectzora.data.settings.AISettings

interface SettingsRepository {

    suspend fun getAISettings(): AISettings

    suspend fun saveAISettings(
        settings: AISettings
    )

}