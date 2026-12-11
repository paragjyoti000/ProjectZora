package com.projectzora.assistant.planner

import com.projectzora.assistant.brain.BrainAction

data class TaskStep(

    val id: Int,

    val title: String,

    val action: BrainAction,

    val dependsOn: Int? = null,

    val optional: Boolean = false,

    val retryCount: Int = 0

)