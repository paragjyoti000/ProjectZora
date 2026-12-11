package com.projectzora.ui.settings

import com.projectzora.data.settings.AISettings

data class SettingsState(

    val ai: AISettings = AISettings(),

    val isImporting: Boolean = false,

    val statusMessage: String? = null,

    val error: String? = null

)