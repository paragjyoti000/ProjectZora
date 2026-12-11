package com.projectzora.assistant.models

data class ActionStep(

    val action: String,

    val parameters: Map<String, String>

)