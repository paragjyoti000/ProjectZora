package com.projectzora.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.projectzora.core.models.ChatMessage

@Composable
fun ChatBubble(message: ChatMessage) {

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement =
        if (message.isUser)
            Arrangement.End
        else
            Arrangement.Start
    ) {

        Box(
            modifier = Modifier
                .padding(8.dp)
                .background(
                    if (message.isUser)
                        MaterialTheme.colorScheme.primary
                    else
                        Color.DarkGray,
                    RoundedCornerShape(16.dp)
                )
                .padding(12.dp)
        ) {

            Text(
                text = message.text,
                color = Color.White
            )
        }
    }
}