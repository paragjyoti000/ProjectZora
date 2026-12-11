package com.projectzora.assistant.models

import kotlinx.serialization.Serializable

@Serializable
enum class ResponseMode {

    NORMAL,

    SILENT,

    CONFIRM,

    ERROR_ONLY,

    TEXT_ONLY,

    PROGRESS

}