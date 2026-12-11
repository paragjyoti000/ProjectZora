package com.projectzora.ui.screens

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import com.projectzora.ui.chat.BottomBar
import com.projectzora.ui.chat.ChatList
import com.projectzora.ui.chat.TopBar
import com.projectzora.ui.viewmodel.ChatViewModel

@Composable
fun ChatScreen(
    viewModel: ChatViewModel,
    onMicClicked: () -> Unit,
    onSubmitText: (String) -> Unit,
    onSettingsClick: () -> Unit
) {
    val messages = viewModel.messages.collectAsState().value

    val isProcessing = viewModel.isProcessing.collectAsState().value

    Surface(
        modifier = Modifier.fillMaxSize()
    ) {
        Scaffold(
            topBar = { TopBar(onSettingsClick) },

            bottomBar = {
                BottomBar(
                    isProcessing = isProcessing,
                    onMicClicked = onMicClicked,
                    onSubmitText = onSubmitText
                )
            }
        ) { innerPadding ->
            ChatList(
                messages = messages,
                isProcessing = isProcessing,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}