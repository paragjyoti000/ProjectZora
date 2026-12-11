package com.projectzora.assistant.capabilities

data class Capability(

    val name: String,

    val description: String,

    val parameters: List<String>

)