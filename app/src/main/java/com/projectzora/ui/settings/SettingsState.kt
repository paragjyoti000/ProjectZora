package com.projectzora.ui.settings

import com.projectzora.data.settings.AISettings

data class SettingsState(

    val ai: AISettings = AISettings(),

    val availableModels: List<String> = emptyList(),

    val isLoading: Boolean = false,

    val error: String? = null

)