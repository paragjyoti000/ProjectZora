package com.projectzora.assistant.skills.device

import android.accessibilityservice.AccessibilityService
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.provider.Settings
import com.projectzora.assistant.brain.BrainAction
import com.projectzora.assistant.skills.Skill
import com.projectzora.assistant.skills.SkillResult
import com.projectzora.core.sdk.android.accessibility.ZoraAccessibilityService

/**
 * Screen actions (scroll, back, home, tap text) that need the user-enabled accessibility service.
 */
class AccessibilityControlSkill(

    private val context: Context

) : Skill {

    override val id = "accessibility_control"

    override val capabilities = listOf(

        "scroll_screen",
        "go_back",
        "go_home",
        "open_notifications",
        "open_quick_settings",
        "tap_text",

        // Small models often invent these names for the same actions.
        "scroll",
        "press_back",
        "go_to_home",
        "click_text"

    )

    override fun validate(
        action: BrainAction
    ): String? {

        val isTap = action.capability == "tap_text" || action.capability == "click_text"

        return if (isTap && action.stringParam("text").isNullOrBlank())
            "No text to tap was given."
        else null

    }

    override suspend fun execute(
        action: BrainAction
    ): SkillResult {

        val service = ZoraAccessibilityService.instance
            ?: return needsAccessibility()

        return when (action.capability) {

            "scroll_screen", "scroll" -> {

                val down = action.stringParam("direction")?.lowercase() != "up"

                if (service.swipe(down)) SkillResult.Success("Scrolled ${if (down) "down" else "up"}.")
                else SkillResult.Failure("I couldn't scroll this screen.")

            }

            "go_back", "press_back" -> performGlobal(service, AccessibilityService.GLOBAL_ACTION_BACK, "Went back.", "I couldn't go back.")

            "go_home", "go_to_home" -> performGlobal(service, AccessibilityService.GLOBAL_ACTION_HOME, "Went to the home screen.", "I couldn't go to the home screen.")

            "open_notifications" -> performGlobal(service, AccessibilityService.GLOBAL_ACTION_NOTIFICATIONS, "Opened notifications.", "I couldn't open notifications.")

            "open_quick_settings" -> performGlobal(service, AccessibilityService.GLOBAL_ACTION_QUICK_SETTINGS, "Opened quick settings.", "I couldn't open quick settings.")

            "tap_text", "click_text" -> {

                val text = action.stringParam("text").orEmpty()

                if (service.clickText(text)) SkillResult.Success("Tapped $text.")
                else SkillResult.Failure("I couldn't find \"$text\" on the screen.")

            }

            else -> SkillResult.Failure("I don't know how to do ${action.capability}.")

        }

    }

    private fun performGlobal(

        service: ZoraAccessibilityService,

        globalAction: Int,

        successMessage: String,

        failureMessage: String

    ): SkillResult {

        return if (service.performGlobalAction(globalAction)) SkillResult.Success(successMessage)
        else SkillResult.Failure(failureMessage)

    }

    private fun needsAccessibility(): SkillResult {

        // Opening the settings page here saves the user from searching for it. They still have to turn Zora on.
        try {

            context.startActivity(

                Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

            )

        } catch (e: ActivityNotFoundException) {

            // No settings screen to open; the message below still explains what to do.

        }

        return SkillResult.Failure(

            "I need accessibility access for this. I opened Accessibility settings, so turn on Zora assistant and try again."

        )

    }

}
