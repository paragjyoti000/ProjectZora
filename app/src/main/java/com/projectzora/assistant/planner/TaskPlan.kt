package com.projectzora.assistant.planner

data class TaskPlan(

    val reply: String,

    val steps: List<TaskStep>,

    val silent: Boolean = false,

    val confidence: Float = 1f,

    val requiresConfirmation: Boolean = false

)