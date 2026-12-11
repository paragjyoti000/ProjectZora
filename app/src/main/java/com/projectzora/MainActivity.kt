package com.projectzora

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.projectzora.assistant.AssistantManager
import com.projectzora.core.sdk.ZoraCore
import com.projectzora.ui.screens.ChatScreen
import com.projectzora.ui.settings.SettingsViewModel
import com.projectzora.ui.theme.ProjectZoraTheme
import com.projectzora.ui.viewmodel.ChatViewModel
import com.projectzora.voice.stt.SpeechRecognizerManager
import kotlinx.coroutines.launch
import android.os.Build
import android.os.Environment
import android.provider.Settings
import androidx.core.net.toUri
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.projectzora.ui.navigation.Screen
import com.projectzora.ui.settings.SettingsScreen


class MainActivity : ComponentActivity() {

    private lateinit var stt: SpeechRecognizerManager
    private lateinit var assistantManager: AssistantManager

    private lateinit var chatViewModel: ChatViewModel


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        ZoraCore.initialize(this)

        val services = ZoraCore.services

        stt = services.stt
        assistantManager = services.assistant

        chatViewModel = ViewModelProvider(this)[ChatViewModel::class.java]


        requestAllManifestPermissions()

        setContent {

            ProjectZoraTheme {

                val navController = rememberNavController()

                val settingsViewModel: SettingsViewModel =
                    viewModel(factory = SettingsViewModel.factory(this))

                val folderPicker =
                    rememberLauncherForActivityResult(
                        ActivityResultContracts.OpenDocumentTree()
                    ) { uri ->

                        if (uri != null) {

                            try {

                                contentResolver.takePersistableUriPermission(
                                    uri,
                                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                                )

                            } catch (e: SecurityException) {

                                // Some providers do not allow persisting the grant; the import still works for this session.
                            }

                            settingsViewModel.importModel(uri)

                        }

                    }

                NavHost(

                    navController = navController,

                    startDestination = Screen.Chat.route

                ) {

                    composable(Screen.Chat.route) {

                        ChatScreen(

                            viewModel = chatViewModel,

                            onMicClicked = {

                                startConversation()

                            },

                            onSubmitText = { text ->

                                submitUserText(text)

                            },

                            onSettingsClick = {

                                navController.navigate(
                                    Screen.Settings.route
                                )

                            }

                        )

                    }

                    composable(Screen.Settings.route) {

                        SettingsScreen(

                            viewModel = settingsViewModel,

                            onBack = {

                                navController.popBackStack()

                            },

                            onSelectModelFolder = {

                                folderPicker.launch(null)

                            }

                        )

                    }

                }

            }

        }
    }

    private fun startConversation() {

        stt.startListening { userText ->

            submitUserText(userText)

        }

    }

    /** Adds the user's text to the chat and gets Zora's reply. Ignored while a previous request is running. */
    private fun submitUserText(userText: String) {

        if (userText.isBlank() || !chatViewModel.beginProcessing()) return

        chatViewModel.addUserMessage(userText)

        lifecycleScope.launch {

            try {

                val reply = assistantManager.processUserMessage(userText)

                chatViewModel.addAssistantMessage(reply)

            } catch (e: Exception) {

                chatViewModel.addAssistantMessage("Something went wrong. Please try again.")

            } finally {

                chatViewModel.endProcessing()

            }

        }

    }


    private fun requestAllManifestPermissions() {
        val context = this

        // 1. Parse all permissions declared in AndroidManifest.xml dynamically
        val packageInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(PackageManager.GET_PERMISSIONS.toLong()))
        } else {
            @Suppress("DEPRECATION")
            packageManager.getPackageInfo(packageName, PackageManager.GET_PERMISSIONS)
        }

        val declaredPermissions = packageInfo.requestedPermissions ?: return
        val ungrantedPermissions = mutableListOf<String>()

        for (permission in declaredPermissions) {
            // Skip special system permissions from the standard runtime check
            if (permission == android.Manifest.permission.MANAGE_EXTERNAL_STORAGE) continue

            if (ContextCompat.checkSelfPermission(context, permission) != PackageManager.PERMISSION_GRANTED) {
                ungrantedPermissions.add(permission)
            }
        }

        // 2. Request all ungranted standard/runtime permissions at once
        if (ungrantedPermissions.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, ungrantedPermissions.toTypedArray(), 100)
        }

        // 3. Handle Special Permission: MANAGE_EXTERNAL_STORAGE (Android 11+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R &&
            declaredPermissions.contains(android.Manifest.permission.MANAGE_EXTERNAL_STORAGE)) {

            if (!Environment.isExternalStorageManager()) {
                try {
                    val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION).apply {
                        data = "package:$packageName".toUri()
                    }
                    startActivity(intent)
                } catch (e: Exception) {
                    val intent = Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)
                    startActivity(intent)
                }
            }
        }
    }


}