package com.projectzora.assistant.skills.device

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.provider.Settings
import com.projectzora.assistant.brain.BrainAction
import com.projectzora.assistant.skills.Skill
import com.projectzora.assistant.skills.SkillResult

/**
 * Settings panels and media volume. Android does not let apps switch Wi-Fi or Bluetooth on or off,
 * so those requests open the matching panel and say so.
 */
class DeviceSettingsSkill(

    private val context: Context

) : Skill {

    override val id = "device_settings"

    override val capabilities = listOf(

        "open_settings",
        "toggle_wifi",
        "toggle_bluetooth",
        "set_volume",

        "open_wifi_settings",
        "open_bluetooth_settings",
        "change_volume"

    )

    override fun validate(
        action: BrainAction
    ): String? {

        if (action.capability != "set_volume" && action.capability != "change_volume") return null

        return if (parsePercent(action) == null) "No volume level between 0 and 100 was given." else null

    }

    override suspend fun execute(
        action: BrainAction
    ): SkillResult {

        return when (action.capability) {

            "open_settings" -> openPanel(panelAction(action.stringParam("panel")))

            "open_wifi_settings" -> openPanel(Settings.ACTION_WIFI_SETTINGS to "Wi-Fi")

            "open_bluetooth_settings" -> openPanel(Settings.ACTION_BLUETOOTH_SETTINGS to "Bluetooth")

            "toggle_wifi" -> openPanel(Settings.ACTION_WIFI_SETTINGS to "Wi-Fi", explain = true)

            "toggle_bluetooth" -> openPanel(Settings.ACTION_BLUETOOTH_SETTINGS to "Bluetooth", explain = true)

            "set_volume", "change_volume" -> setMediaVolume(parsePercent(action))

            else -> SkillResult.Failure("I don't know how to do ${action.capability}.")

        }

    }

    private fun openPanel(

        panel: Pair<String, String>,

        explain: Boolean = false

    ): SkillResult {

        val (intentAction, name) = panel

        return try {

            context.startActivity(Intent(intentAction).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))

            if (explain) {

                SkillResult.Success(

                    "Android doesn't let me switch $name on or off directly, so I opened $name settings. Tap the switch there."

                )

            } else {

                SkillResult.Success("Opened $name settings.")

            }

        } catch (e: ActivityNotFoundException) {

            SkillResult.Failure("I couldn't open $name settings on this phone.")

        }

    }

    private fun setMediaVolume(percent: Int?): SkillResult {

        if (percent == null) return SkillResult.Failure("No volume level between 0 and 100 was given.")

        val audio = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

        val max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)

        val level = Math.round(max * percent / 100f)

        // FLAG_SHOW_UI shows the volume slider, so the user can see the change.
        audio.setStreamVolume(AudioManager.STREAM_MUSIC, level, AudioManager.FLAG_SHOW_UI)

        return SkillResult.Success("Set media volume to $percent%.")

    }

    private fun parsePercent(action: BrainAction): Int? {

        val percent = action.stringParam("percent")?.trim()?.trimEnd('%')?.toIntOrNull()

        return percent?.takeIf { it in 0..100 }

    }

    private fun panelAction(panel: String?): Pair<String, String> {

        return when (panel?.lowercase()?.replace(" ", "")) {

            "wifi", "wi-fi" -> Settings.ACTION_WIFI_SETTINGS to "Wi-Fi"

            "bluetooth" -> Settings.ACTION_BLUETOOTH_SETTINGS to "Bluetooth"

            "display", "brightness" -> Settings.ACTION_DISPLAY_SETTINGS to "Display"

            "sound", "volume" -> Settings.ACTION_SOUND_SETTINGS to "Sound"

            "battery" -> Settings.ACTION_BATTERY_SAVER_SETTINGS to "Battery"

            "location" -> Settings.ACTION_LOCATION_SOURCE_SETTINGS to "Location"

            "airplane", "airplanemode" -> Settings.ACTION_AIRPLANE_MODE_SETTINGS to "Airplane mode"

            else -> Settings.ACTION_SETTINGS to "device"

        }

    }

}
