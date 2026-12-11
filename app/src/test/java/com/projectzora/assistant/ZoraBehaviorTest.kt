package com.projectzora.assistant

import com.projectzora.assistant.brain.BrainAction
import com.projectzora.assistant.conversation.PromptBuilder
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
