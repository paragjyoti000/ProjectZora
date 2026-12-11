package com.projectzora.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.util.copy
import com.projectzora.data.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class SettingsViewModel(

    private val repository: SettingsRepository

) : ViewModel() {

    private val _state =
        MutableStateFlow(SettingsState())

    val state: StateFlow<SettingsState>
        get() = _state

    init {

        load()

    }

    fun saveModel(

        folderUri: String,

        modelPath: String,

        modelName: String

    ) {

        val updated =
            _state.value.ai.copy(

                modelFolderUri = folderUri,

                modelPath = modelPath,

                selectedModel = modelName

            )

        _state.value =
            _state.value.copy(ai = updated)

        viewModelScope.launch {

            repository.saveAISettings(updated)

        }

    }

    private fun load() {

        viewModelScope.launch {

            val settings =
                repository.getAISettings()

            _state.value =
                _state.value.copy(
                    ai = settings
                )

        }

    }
    fun saveFolder(

        uri: String

    ) {

        val current = _state.value.ai

        val updated = current.copy(

            modelFolderUri = uri

        )

        _state.value =

            _state.value.copy(

                ai = updated

            )

        viewModelScope.launch {

            repository.saveAISettings(updated)

        }

    }



}