package com.projectzora.assistant.agent

data class PlanStep(

    val id: Int,

    val action: String,

    val parameters: Map<String, String>

)