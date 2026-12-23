package com.projectzora.assistant.skills.device

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Environment
import android.os.StatFs
import com.projectzora.assistant.brain.BrainAction
import com.projectzora.assistant.skills.Skill
import com.projectzora.assistant.skills.SkillResult
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Read-only device information: battery, storage, network and time.
 */
class DeviceActivitySkill(

    private val context: Context

) : Skill {

    override val id = "device_activity"

    override val capabilities = listOf(

        "get_battery",
        "get_storage",
        "get_network",
        "get_time",

        "check_battery",
        "battery_level"

    )

    override suspend fun execute(
        action: BrainAction
    ): SkillResult {

        return try {

            when (action.capability) {

                "get_battery", "check_battery", "battery_level" -> battery()

                "get_storage" -> storage()

                "get_network" -> network()

                "get_time" -> time()

                else -> SkillResult.Failure("I don't know how to do ${action.capability}.")

            }

        } catch (e: SecurityException) {

            SkillResult.Failure("Android blocked me from reading that information.")

        }

    }

    private fun battery(): SkillResult {

        // The battery broadcast is sticky, so it can be read without registering a receiver.
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            ?: return SkillResult.Failure("I couldn't read the battery level.")

        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)

        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)

        if (level < 0 || scale <= 0) return SkillResult.Failure("I couldn't read the battery level.")

        val percent = level * 100 / scale

        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)

        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL

        return SkillResult.Success(

            "The battery is at $percent%${if (charging) " and charging" else ", not charging"}."

        )

    }

    private fun storage(): SkillResult {

        val stat = StatFs(Environment.getDataDirectory().path)

        val totalGb = stat.totalBytes / GIGABYTE

        val freeGb = stat.availableBytes / GIGABYTE

        return SkillResult.Success("You have ${format(freeGb)} GB free of ${format(totalGb)} GB.")

    }

    private fun network(): SkillResult {

        val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

        val capabilities = manager.getNetworkCapabilities(manager.activeNetwork)
            ?: return SkillResult.Success("You are not connected to any network.")

        val kind = when {

            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"

            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "mobile data"

            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"

            else -> "another network"

        }

        val internet = if (capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)) "with internet access" else "but has no internet access"

        return SkillResult.Success("You are connected to $kind $internet.")

    }

    private fun time(): SkillResult {

        val now = LocalTime.now().format(DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault()))

        return SkillResult.Success("It's $now.")

    }

    private fun format(gb: Double): String = String.format(Locale.US, "%.1f", gb)

    private companion object {

        const val GIGABYTE = 1_000_000_000.0

    }

}
