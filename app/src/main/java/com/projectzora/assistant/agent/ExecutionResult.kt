package com.projectzora.assistant.agent

import com.projectzora.assistant.planner.TaskStep

data class ExecutionResult(

    val success: Boolean,

    val message: String,

    val completedSteps: Int,

    val failedStep: TaskStep?

)