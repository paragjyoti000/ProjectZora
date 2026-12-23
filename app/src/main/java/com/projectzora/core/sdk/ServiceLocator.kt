package com.projectzora.core.sdk

import android.content.Context
import com.projectzora.assistant.AssistantManager
import com.projectzora.assistant.brain.FakeBrain
import com.projectzora.assistant.brain.GammaBrain
import com.projectzora.assistant.conversation.PromptBuilder
import com.projectzora.assistant.memory.ConversationMemory
import com.projectzora.assistant.memory.LongTermMemory
import com.projectzora.assistant.memory.MemoryManager
import com.projectzora.assistant.memory.WorkingMemory
import com.projectzora.assistant.planner.TaskExecutor
import com.projectzora.assistant.planner.TaskPlanner
import com.projectzora.assistant.skills.SkillManager
import com.projectzora.assistant.skills.app.AppLauncherSkill
import com.projectzora.assistant.skills.app.YouTubeSearchSkill
import com.projectzora.assistant.skills.device.AccessibilityControlSkill
import com.projectzora.assistant.skills.device.DeviceActivitySkill
import com.projectzora.assistant.skills.device.DeviceSettingsSkill
import com.projectzora.assistant.skills.system.EchoPlugin
import com.projectzora.assistant.skills.web.WebSearchSkill
import com.projectzora.data.repository.SettingsRepository
import com.projectzora.data.repository.SettingsRepositoryImpl
import com.projectzora.llm.engine.LlamaEngine
import com.projectzora.voice.stt.SpeechRecognizerManager
import com.projectzora.voice.tts.TTSEngine

class ServiceLocator(
    context: Context
) {

    val stt by lazy {
        SpeechRecognizerManager(context)
    }

    val tts by lazy {
        TTSEngine(context)
    }

    val settingsRepository by lazy {
        SettingsRepositoryImpl(context)
    }

    val brain by lazy {

        GammaBrain(

            llm = LlamaEngine(
                context,
                settingsRepository
            ),

            promptBuilder = PromptBuilder(memoryManager)

        )

    }

    val skillManager by lazy {
        SkillManager(
            skills = listOf(
                AppLauncherSkill(context),
                YouTubeSearchSkill(context),
                WebSearchSkill(context),
                DeviceSettingsSkill(context),
                DeviceActivitySkill(context),
                AccessibilityControlSkill(context),
                EchoPlugin()
            )
        )
    }

    val planner by lazy {
        TaskPlanner()
    }

    val executor by lazy {
        TaskExecutor(skillManager)
    }

    val memoryManager by lazy {
        MemoryManager(
            workingMemory = WorkingMemory(),
            conversationMemory = ConversationMemory(),
            longTermMemory = LongTermMemory()
        )
    }

    val assistant by lazy {
        AssistantManager(
            tts = tts,
            brain = brain,
            planner = planner,
            executor = executor,
            memoryManager = memoryManager
        )
    }


}