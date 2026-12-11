package com.projectzora.ui.chat

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBar(
    onSettingsClick: () -> Unit
) {

    TopAppBar(

        title = {

            Text("Zora")

        },

        actions = {

            IconButton(

                onClick = onSettingsClick

            ) {

                Icon(

                    Icons.Default.Settings,

                    null

                )

            }

        }

    )

}