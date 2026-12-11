package com.projectzora.assistant.models

data class ExecutionPlan(

    val responseMode: ResponseMode,

    val reply: String?,

    val actions: List<ActionStep>

)