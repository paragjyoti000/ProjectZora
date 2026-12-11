package com.projectzora.ui.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ChatBubble(

    message: ChatMessage

) {

    val isUser =
        message.sender == Sender.USER

    Row(

        modifier = Modifier
            .fillMaxWidth(),

        horizontalArrangement =
            if (isUser)
                Arrangement.End
            else
                Arrangement.Start

    ) {

        Box(

            modifier = Modifier
                .widthIn(max = 280.dp)
                .background(

                    if (isUser)
                        MaterialTheme.colorScheme.primary
                    else
                        MaterialTheme.colorScheme.surfaceVariant,

                    RoundedCornerShape(18.dp)

                )
                .padding(14.dp)

        ) {

            Text(

                text = message.text,

                color =
                    if (isUser)
                        MaterialTheme.colorScheme.onPrimary
                    else
                        MaterialTheme.colorScheme.onSurface

            )

        }

    }

    Spacer(Modifier.height(8.dp))

}