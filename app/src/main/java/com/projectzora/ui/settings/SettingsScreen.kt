package com.projectzora.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.projectzora.assistant.conversation.SystemPrompt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
    onSelectModelFolder: () -> Unit
) {
    val state by viewModel.state.collectAsState()

    var maxTokensText by remember { mutableStateOf(state.ai.maxTokens.toString()) }

    var systemPromptText by remember { mutableStateOf(state.ai.systemPrompt) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Text("Model", style = MaterialTheme.typography.titleMedium)

            Text(
                text = if (state.ai.modelPath.isBlank()) {
                    "No model selected. Choose a folder that contains a .gguf model file."
                } else {
                    "Selected: ${state.ai.selectedModel}"
                },
                style = MaterialTheme.typography.bodyMedium
            )

            Button(
                onClick = onSelectModelFolder,
                enabled = !state.isImporting
            ) {
                Text(if (state.isImporting) "Importing model..." else "Select GGUF Model Folder")
            }

            HorizontalDivider()

            Text("Response", style = MaterialTheme.typography.titleMedium)

            OutlinedTextField(
                value = maxTokensText,
                onValueChange = { maxTokensText = it },
                label = { Text("Max response tokens") },
                supportingText = {
                    Text("${SettingsViewModel.MIN_MAX_TOKENS} to ${SettingsViewModel.MAX_MAX_TOKENS}")
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = { viewModel.saveMaxTokens(maxTokensText) },
                modifier = Modifier.align(Alignment.End)
            ) {
                Text("Save response length")
            }

            Text(
                text = "Temperature (${state.ai.temperature}) and context size (${state.ai.contextSize}) " +
                        "are fixed by the on-device engine and cannot be changed yet.",
                style = MaterialTheme.typography.bodySmall
            )

            HorizontalDivider()

            Text("System prompt", style = MaterialTheme.typography.titleMedium)

            OutlinedTextField(
                value = systemPromptText,
                onValueChange = { systemPromptText = it },
                label = { Text("System prompt") },
                minLines = 4,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = {
                        viewModel.resetSystemPrompt()
                        systemPromptText = SystemPrompt.PROMPT
                    }
                ) {
                    Text("Reset to default")
                }
                Button(onClick = { viewModel.saveSystemPrompt(systemPromptText) }) {
                    Text("Save prompt")
                }
            }

            state.statusMessage?.let {
                Text(it, color = MaterialTheme.colorScheme.primary)
            }

            state.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }

        }
    }
}