package com.projectzora.assistant.brain

import com.projectzora.assistant.models.ResponseMode
import kotlinx.serialization.Serializable

@Serializable
data class BrainResponse(

    val reply: String = "",

    val responseMode: ResponseMode = ResponseMode.NORMAL,

    val actions: List<BrainAction> = emptyList(),

    val confidence: Float? = 1f,

    val reasoning: String? = null

)

