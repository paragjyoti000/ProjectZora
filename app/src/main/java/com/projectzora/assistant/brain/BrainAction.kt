package com.projectzora.assistant.brain

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

@Serializable
data class BrainAction(

    val id: String = "",

    val capability: String,

    val parameters: Map<String, JsonElement> = emptyMap(),

    val priority: Int = 0,

    val waitForCompletion: Boolean = true

) {

    /** Returns the named parameter as a string, or null if it is missing or not a primitive value. */
    fun stringParam(name: String): String? {

        return (parameters[name] as? JsonPrimitive)?.contentOrNull

    }

}