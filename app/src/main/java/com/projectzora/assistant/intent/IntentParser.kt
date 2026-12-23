package com.projectzora.assistant.intent

import com.projectzora.assistant.brain.BrainAction
import kotlinx.serialization.json.JsonPrimitive

/**
 * Reads device commands written as natural sentences, for example
 * "can you please open my YouTube and search a channel". Returns no actions when the
 * sentence is not a recognised device command, so the message goes to the model instead.
 */
object IntentParser {

    private val youtubeSearchInApp = Regex("""(?i)\bsearch\s+(?:for\s+)?(.+?)\s+(?:on|in)\s+(?:my\s+|the\s+)?youtube\b""")
    private val youtubeSearchAfterOpen = Regex("""(?i)\byoutube\b.*?\bsearch\s+(?:for\s+)?(.+?)[.?!]?$""")
    private val youtubeSearchDirect = Regex("""(?i)\bsearch\s+youtube\s+(?:for\s+)?(.+?)[.?!]?$""")

    // "give me some YouTube C++ tutorials", "show YouTube videos about cooking"
    private val youtubeNaturalAfterYoutube = Regex("""(?i)\b(?:give|show|find|get|play|watch|search|look\s+up)\s+(?:me\s+)?(?:some\s+|a\s+|an\s+)?youtube\s+(?:videos?\s+)?(?:about\s+|of\s+|for\s+)?(.+?)[.?!]?$""")

    // "play C++ tutorials on YouTube", "play a video on YouTube"
    private val youtubePlayOn = Regex("""(?i)\bplay\s+(?:a\s+|an\s+|some\s+)?(?:videos?\s+(?:about|of|on)\s+)?(.+?)\s+(?:on|in|from)\s+(?:my\s+|the\s+)?youtube\b""")

    private val capabilityQuestion = Regex("""(?i)\bwhat\s+(?:are|can)\s+(?:your|you)\s+(?:capabilities|abilities|features|do)\b|\bwhat\s+can\s+you\s+do\b""")

    private val liveInfoQuestion = Regex("""(?i)\b(?:news|weather)\b""")

    private val webSearchInGoogle = Regex("""(?i)\bsearch\s+(?:for\s+)?(.+?)\s+(?:on|in|with|using)\s+(?:the\s+)?(?:google|web|internet|browser)\b""")
    private val webSearchDirect = Regex("""(?i)\bsearch\s+google\s+(?:for\s+)?(.+?)[.?!]?$""")

    private val scrollScreen = Regex("""(?i)\bscroll\b(?:\s+(up|down))?""")
    private val goBack = Regex("""(?i)\b(?:go|navigate)\s+back\b|\bpress\s+back\b""")
    private val goHome = Regex("""(?i)\bgo\s+(?:to\s+)?home\b|\bpress\s+home\b""")
    private val openNotifications = Regex("""(?i)\b(?:open|show|pull\s+down|check)\s+(?:my\s+|the\s+)?notifications?\b""")
    private val openQuickSettings = Regex("""(?i)\b(?:open|show|pull\s+down)\s+(?:the\s+)?quick\s+settings?\b""")

    // "open wifi settings" opens a panel; "open settings" opens the main settings page.
    private val openSettingsPanel = Regex("""(?i)\b(?:open|show|go\s+to)\s+(?:the\s+)?(?:(wi-?fi|bluetooth|display|sound|battery|location|airplane\s+mode)\s+)?settings\b""")

    private val toggleConnection = Regex("""(?i)\b(?:turn|switch)\s+(on|off)\s+(?:the\s+)?(wi-?fi|bluetooth)\b""")
    private val setVolume = Regex("""(?i)\b(?:set|change|make)\s+(?:the\s+)?(?:media\s+|music\s+)?volume\s+(?:to\s+)?(\d{1,3})\s*%?""")
    private val batteryQuestion = Regex("""(?i)\bbattery\b""")
    private val storageQuestion = Regex("""(?i)\b(?:storage|disk\s+space|free\s+space)\b""")
    private val networkQuestion = Regex("""(?i)\b(?:network|internet|connection|wi-?fi)\s+(?:status|connection|connected)\b|\bam\s+i\s+(?:connected|online)\b""")
    private val timeQuestion = Regex("""(?i)\bwhat(?:'s|\s+is)?\s+(?:the\s+)?time(?:\s+(?:now|right\s+now))?\s*[?.!]?$|\bcurrent\s+time\b""")

    private val openApp = Regex("""(?i)\b(?:open|launch|start|run)\s+(.+?)(?:\s+(?:and|then|please|for)\b.*)?[.?!]?$""")

    // A search with one of these as its whole subject has no real query, so only the app is opened.
    private val genericWords = setOf("channel", "channels", "video", "videos", "something", "anything", "stuff", "one")

    fun parse(message: String): List<BrainAction> {

        val text = message.trim()

        if (text.isEmpty()) return emptyList()

        youtubeSearchInApp.find(text)?.let { return youtubeAction(it.groupValues[1]) }
        youtubeSearchAfterOpen.find(text)?.let { return youtubeAction(it.groupValues[1]) }
        youtubeSearchDirect.find(text)?.let { return youtubeAction(it.groupValues[1]) }
        youtubeNaturalAfterYoutube.find(text)?.let { return youtubeAction(it.groupValues[1]) }
        youtubePlayOn.find(text)?.let { return youtubeAction(it.groupValues[1]) }

        (webSearchInGoogle.find(text) ?: webSearchDirect.find(text))?.let {

            val query = cleanQuery(it.groupValues[1])

            if (query != null) return listOf(action("web_search", "query", query))

        }

        deviceAction(text)?.let { return it }

        // Checked after the searches so "search for open source projects" is not read as "open source".
        openApp.find(text)?.let {

            val appName = cleanAppName(it.groupValues[1])

            if (appName != null) return listOf(action("launch_app", "appName", appName))

        }

        return emptyList()

    }

    /**
     * Answers questions the device can answer without the model, such as what Zora can do.
     * Returns null when the message is not one of these questions.
     */
    fun answer(message: String): String? {

        val text = message.trim()

        return when {

            capabilityQuestion.containsMatchIn(text) ->
                "I can open apps on this phone, search YouTube (I open the search in the YouTube app) and " +
                    "search Google (I open the results in the browser). I can also answer simple questions " +
                    "on the device."

            liveInfoQuestion.containsMatchIn(text) ->
                "I work offline, so I can't check live news or weather yet. " +
                    "Ask me to search Google for it and I'll open the results in the browser."

            else -> null

        }

    }

    /** Reads device commands (screen, settings, volume and device information). Returns null when none match. */
    private fun deviceAction(text: String): List<BrainAction>? {

        scrollScreen.find(text)?.let {

            return listOf(action("scroll_screen", "direction", it.groupValues[1].ifEmpty { "down" }))

        }

        if (goBack.containsMatchIn(text)) return listOf(command("go_back"))

        if (goHome.containsMatchIn(text)) return listOf(command("go_home"))

        if (openNotifications.containsMatchIn(text)) return listOf(command("open_notifications"))

        if (openQuickSettings.containsMatchIn(text)) return listOf(command("open_quick_settings"))

        openSettingsPanel.find(text)?.let {

            val panel = it.groupValues[1]

            return listOf(if (panel.isEmpty()) command("open_settings") else action("open_settings", "panel", panel))

        }

        toggleConnection.find(text)?.let {

            val capability = if (it.groupValues[2].lowercase().startsWith("wi")) "toggle_wifi" else "toggle_bluetooth"

            return listOf(action(capability, "state", it.groupValues[1].lowercase()))

        }

        setVolume.find(text)?.let { return listOf(action("set_volume", "percent", it.groupValues[1])) }

        if (batteryQuestion.containsMatchIn(text)) return listOf(command("get_battery"))

        if (storageQuestion.containsMatchIn(text)) return listOf(command("get_storage"))

        if (networkQuestion.containsMatchIn(text)) return listOf(command("get_network"))

        if (timeQuestion.containsMatchIn(text)) return listOf(command("get_time"))

        return null

    }

    private fun command(capability: String) = BrainAction(capability = capability)

    private fun youtubeAction(rawQuery: String): List<BrainAction> {

        val query = cleanQuery(rawQuery)
            ?: return listOf(action("launch_app", "appName", "YouTube"))

        return listOf(action("search_youtube", "query", query))

    }

    private fun cleanQuery(raw: String): String? {

        val query = raw.trim()
            .trimEnd('.', '?', '!', ',')
            .replace(Regex("""(?i)^(?:a|an|the|some|my)\s+"""), "")
            .trim()

        return query.takeIf { it.isNotEmpty() && it.lowercase() !in genericWords }

    }

    private fun cleanAppName(raw: String): String? {

        return raw.trim()
            .trimEnd('.', '?', '!', ',')
            .replace(Regex("""(?i)^(?:my|the|a|an)\s+"""), "")
            .replace(Regex("""(?i)\s+(?:app|application)$"""), "")
            .trim()
            .takeIf { it.isNotEmpty() }

    }

    private fun action(capability: String, key: String, value: String) = BrainAction(

        capability = capability,

        parameters = mapOf(key to JsonPrimitive(value))

    )

}
