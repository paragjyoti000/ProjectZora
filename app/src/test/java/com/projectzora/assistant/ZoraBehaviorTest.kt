package com.projectzora.assistant

import com.projectzora.assistant.brain.BrainAction
import com.projectzora.assistant.conversation.PromptBuilder
import com.projectzora.assistant.intent.IntentParser
import com.projectzora.assistant.memory.ConversationMemory
import com.projectzora.assistant.memory.LongTermMemory
import com.projectzora.assistant.memory.MemoryManager
import com.projectzora.assistant.memory.WorkingMemory
import com.projectzora.assistant.skills.Skill
import com.projectzora.assistant.skills.SkillManager
import com.projectzora.assistant.skills.SkillResult
import com.projectzora.core.sdk.android.resolver.FuzzyMatcher
import com.projectzora.llm.parser.JsonCleaner
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ZoraBehaviorTest {

    @Test
    fun jsonCleaner_keepsNestedObjectsAndIgnoresBracesInStrings() {
        val raw = "noise {\"text\":\"}{\",\"inner\":{\"n\":1}} trailing"

        assertEquals("{\"text\":\"}{\",\"inner\":{\"n\":1}}", JsonCleaner.extract(raw))
    }

    @Test
    fun promptBuilder_keepsHistoryWithinBudgetAndDoesNotDuplicateInput() {
        val memory = MemoryManager(WorkingMemory(), ConversationMemory(), LongTermMemory())
        val longText = "x".repeat(500)

        memory.userMessage("oldest $longText")
        memory.assistantMessage("middle $longText")
        memory.userMessage("newest $longText")

        val prompt = PromptBuilder(memory, historyBudgetChars = 1200).buildPrompt("current question")

        assertFalse(prompt.contains("oldest"))
        assertTrue(prompt.contains("newest"))
        assertEquals(1, Regex("current question").findAll(prompt).count())
    }

    @Test
    fun skillManager_reportsUnknownCapabilityAsFailure() = runBlocking {
        val result = SkillManager(emptyList()).execute(BrainAction(capability = "does_not_exist"))

        assertTrue(result is SkillResult.Failure)
    }

    @Test
    fun planner_dropsNoneActionsSoTheyAreNotReportedAsFailures() {
        val response = com.projectzora.assistant.brain.BrainResponse(
            reply = "I can do nothing.",
            responseMode = com.projectzora.assistant.models.ResponseMode.NORMAL,
            actions = listOf(BrainAction(capability = "none"))
        )

        assertTrue(com.projectzora.assistant.planner.TaskPlanner().createPlan(response).steps.isEmpty())
    }

    @Test
    fun fuzzyMatcher_matchesPartialAndSpacingVariants() {
        assertTrue(FuzzyMatcher.score("YouTube", "YouTube ReVanced") >= 20)
        assertEquals(100, FuzzyMatcher.score("app store", "AppStore"))
        assertEquals(0, FuzzyMatcher.score("open", "  "))
    }

    @Test
    fun intentParser_readsNaturalSentences() {
        val youtube = IntentParser.parse("can you please open my YouTube and search a channel").single()
        assertEquals("launch_app", youtube.capability)
        assertEquals("YouTube", youtube.stringParam("appName"))

        val chrome = IntentParser.parse("can you open my Google Chrome").single()
        assertEquals("Google Chrome", chrome.stringParam("appName"))

        val search = IntentParser.parse("can you search keyword in Google").single()
        assertEquals("web_search", search.capability)
        assertEquals("keyword", search.stringParam("query"))

        val youtubeSearch = IntentParser.parse("open my YouTube and search for Kotlin tutorials").single()
        assertEquals("search_youtube", youtubeSearch.capability)
        assertEquals("Kotlin tutorials", youtubeSearch.stringParam("query"))

        assertTrue(IntentParser.parse("who are you").isEmpty())

        val naturalYoutube = IntentParser.parse("give me some YouTube C++ tutorials").single()
        assertEquals("search_youtube", naturalYoutube.capability)
        assertEquals("C++ tutorials", naturalYoutube.stringParam("query"))

        val playVideo = IntentParser.parse("play Kotlin coroutines on YouTube").single()
        assertEquals("search_youtube", playVideo.capability)
        assertEquals("Kotlin coroutines", playVideo.stringParam("query"))

        assertEquals("launch_app", IntentParser.parse("play a video on YouTube").single().capability)
        assertTrue(IntentParser.answer("what are your capabilities") != null)
        assertTrue(IntentParser.answer("what's the current news") != null)
        assertTrue(IntentParser.answer("who are you") == null)
    }

    @Test
    fun intentParser_readsDeviceCommands() {
        assertEquals("scroll_screen", IntentParser.parse("please scroll down").single().capability)
        assertEquals("up", IntentParser.parse("scroll up").single().stringParam("direction"))
        assertEquals("toggle_bluetooth", IntentParser.parse("can you turn on bluetooth").single().capability)
        assertEquals("on", IntentParser.parse("turn on bluetooth").single().stringParam("state"))
        assertEquals("50", IntentParser.parse("set the volume to 50%").single().stringParam("percent"))
        assertEquals("get_battery", IntentParser.parse("what's my battery level").single().capability)
        assertEquals("get_time", IntentParser.parse("what's the time now?").single().capability)
        assertEquals("wifi", IntentParser.parse("open wifi settings").single().stringParam("panel"))
    }

    @Test
    fun planner_keepsParameterlessDeviceActionsButDropsBlankSearches() {
        val response = com.projectzora.assistant.brain.BrainResponse(
            reply = "ok",
            responseMode = com.projectzora.assistant.models.ResponseMode.NORMAL,
            actions = listOf(
                BrainAction(capability = "go_back"),
                BrainAction(
                    capability = "search_youtube",
                    parameters = mapOf("query" to kotlinx.serialization.json.JsonPrimitive(" "))
                )
            )
        )

        val steps = com.projectzora.assistant.planner.TaskPlanner().createPlan(response).steps

        assertEquals(listOf("go_back"), steps.map { it.action.capability })
    }

    @Test
    fun skillManager_doesNotExecuteActionThatFailsValidation() = runBlocking {
        var executed = false
        val skill = object : Skill {
            override val id = "test"
            override val capabilities = listOf("test_cap")
            override fun validate(action: BrainAction): String? = "missing parameter"
            override suspend fun execute(action: BrainAction): SkillResult {
                executed = true
                return SkillResult.Success()
            }
        }

        val result = SkillManager(listOf(skill)).execute(BrainAction(capability = "test_cap"))

        assertEquals(SkillResult.Failure("missing parameter"), result)
        assertFalse(executed)
    }
}
