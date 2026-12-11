package com.projectzora.assistant.brain

import kotlinx.serialization.Serializable

@Serializable
data class BrainAction(

    val id: String = "",

    val capability: String,

    val parameters: Map<String,String> = emptyMap(),

    val priority: Int = 0,

    val waitForCompletion: Boolean = true

)