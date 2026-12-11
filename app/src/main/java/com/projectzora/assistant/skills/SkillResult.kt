package com.projectzora.assistant.skills

sealed class SkillResult {

    data class Success(val message: String? = null) : SkillResult()

    data class Failure(val reason: String) : SkillResult()

}
