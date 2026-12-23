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

    private val webSearchInGoogle = Regex("""(?i)\bsearch\s+(?:for\s+)?(.+?)\s+(?:on|in|with|using)\s+(?:the\s+)?(?:google|web|internet|browser)\b""")
    private val webSearchDirect = Regex("""(?i)\bsearch\s+google\s+(?:for\s+)?(.+?)[.?!]?$""")

    private val openApp = Regex("""(?i)\b(?:open|launch|start|run)\s+(.+?)(?:\s+(?:and|then|please|for)\b.*)?[.?!]?$""")

    // A search with one of these as its whole subject has no real query, so only the app is opened.
    private val genericWords = setOf("channel", "channels", "video", "videos", "something", "anything", "stuff", "one")

    fun parse(message: String): List<BrainAction> {

        val text = message.trim()

        if (text.isEmpty()) return emptyList()

        youtubeSearchInApp.find(text)?.let { return youtubeAction(it.groupValues[1]) }
        youtubeSearchAfterOpen.find(text)?.let { return youtubeAction(it.groupValues[1]) }
        youtubeSearchDirect.find(text)?.let { return youtubeAction(it.groupValues[1]) }

        (webSearchInGoogle.find(text) ?: webSearchDirect.find(text))?.let {

            val query = cleanQuery(it.groupValues[1])

            if (query != null) return listOf(action("web_search", "query", query))

        }

        // Checked after the searches so "search for open source projects" is not read as "open source".
        openApp.find(text)?.let {

            val appName = cleanAppName(it.groupValues[1])

            if (appName != null) return listOf(action("launch_app", "appName", appName))

        }

        return emptyList()

    }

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
