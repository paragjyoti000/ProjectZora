package com.projectzora.ui.settings

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.projectzora.core.sdk.ZoraCore
import com.projectzora.assistant.conversation.SystemPrompt
import com.projectzora.data.ai.AIResourceManager
import com.projectzora.data.ai.ImportResult
import com.projectzora.data.settings.AISettings
import com.projectzora.data.repository.SettingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SettingsViewModel(

    private val repository: SettingsRepository,

    private val resourceManager: AIResourceManager

) : ViewModel() {

    companion object {

        const val MIN_MAX_TOKENS = 1
        const val MAX_MAX_TOKENS = 4096

        fun factory(context: Context) = viewModelFactory {
            initializer {
                SettingsViewModel(
                    ZoraCore.services.settingsRepository,
                    AIResourceManager(context.applicationContext)
                )
            }
        }

    }

    private val _state =
        MutableStateFlow(SettingsState())

    val state: StateFlow<SettingsState> = _state.asStateFlow()

    init {

        load()

    }

    /**
     * Copies the GGUF model from the picked folder into app storage and selects it.
     * The model is loaded lazily on the next chat message.
     */
    fun importModel(folderUri: Uri) {

        if (_state.value.isImporting) return

        _state.update {
            it.copy(isImporting = true, statusMessage = null, error = null)
        }

        viewModelScope.launch {

            when (val result = withContext(Dispatchers.IO) { resourceManager.importModel(folderUri) }) {

                is ImportResult.Success -> {

                    val updated = _state.value.ai.copy(

                        modelFolderUri = folderUri.toString(),

                        modelPath = result.path,

                        selectedModel = result.name

                    )

                    repository.saveAISettings(updated)

                    _state.update {
                        it.copy(
                            ai = updated,
                            isImporting = false,
                            statusMessage = "${result.name} selected. It will load on your next message."
                        )
                    }

                }

                is ImportResult.Failure -> {

                    _state.update {
                        it.copy(isImporting = false, error = result.reason)
                    }

                }

            }

        }

    }

    /** Saves the response length limit. Returns false and sets an error if the input is invalid. */
    fun saveMaxTokens(input: String): Boolean {

        val value = input.trim().toIntOrNull()

        if (value == null || value !in MIN_MAX_TOKENS..MAX_MAX_TOKENS) {
            _state.update {
                it.copy(
                    statusMessage = null,
                    error = "Max tokens must be a whole number from $MIN_MAX_TOKENS to $MAX_MAX_TOKENS."
                )
            }
            return false
        }

        persist(
            _state.value.ai.copy(maxTokens = value),
            "Response length saved."
        )

        return true

    }

    /** Saves the system prompt. Returns false and sets an error if the prompt is blank. */
    fun saveSystemPrompt(text: String): Boolean {

        if (text.isBlank()) {
            _state.update {
                it.copy(statusMessage = null, error = "The system prompt cannot be empty.")
            }
            return false
        }

        persist(
            _state.value.ai.copy(systemPrompt = text),
            "System prompt saved."
        )

        return true

    }

    fun resetSystemPrompt() {

        persist(
            _state.value.ai.copy(systemPrompt = SystemPrompt.PROMPT),
            "System prompt reset to default."
        )

    }

    private fun persist(

        updated: AISettings,

        message: String

    ) {

        _state.update {
            it.copy(ai = updated, statusMessage = message, error = null)
        }

        viewModelScope.launch {

            repository.saveAISettings(updated)

        }

    }

    private fun load() {

        viewModelScope.launch {

            val settings =
                repository.getAISettings()

            _state.update {
                it.copy(ai = settings)
            }

        }

    }

}