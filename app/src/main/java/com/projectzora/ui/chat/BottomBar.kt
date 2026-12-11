package com.projectzora.ui.chat

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun BottomBar(

    isProcessing: Boolean,

    onMicClicked: () -> Unit,

    onSubmitText: (String) -> Unit

) {

    var text by rememberSaveable { mutableStateOf("") }

    Row(

        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),

        horizontalArrangement = Arrangement.spacedBy(8.dp),

        verticalAlignment = Alignment.CenterVertically

    ) {

        OutlinedTextField(

            value = text,

            onValueChange = { text = it },

            modifier = Modifier.weight(1f),

            placeholder = { Text("Message Zora") },

            maxLines = 4,

            enabled = !isProcessing

        )

        IconButton(

            onClick = {

                val message = text.trim()

                if (message.isNotEmpty()) {

                    onSubmitText(message)

                    text = ""

                }

            },

            enabled = !isProcessing && text.isNotBlank()

        ) {

            Icon(

                Icons.AutoMirrored.Filled.Send,

                contentDescription = "Send"

            )

        }

        FloatingActionButton(

            onClick = onMicClicked

        ) {

            Icon(

                Icons.Default.Mic,

                contentDescription = "Speak"

            )

        }

    }

}
