package com.projectzora.assistant.response

import com.projectzora.assistant.models.ExecutionPlan
import com.projectzora.assistant.models.ResponseMode
import com.projectzora.voice.tts.TTSEngine

class ResponseManager(

    private val tts: TTSEngine

) {

    fun respond(

        plan: ExecutionPlan

    ) {

        when (

            plan.responseMode

        ) {

            ResponseMode.NORMAL ->

                plan.reply?.let {

                    tts.speak(it)

                }

            ResponseMode.SILENT -> {

                // Do nothing

            }

            ResponseMode.CONFIRM ->

                plan.reply?.let {

                    tts.speak(it)

                }

            ResponseMode.TEXT_ONLY -> {}

            ResponseMode.ERROR_ONLY -> {}

            ResponseMode.PROGRESS -> {}

        }

    }

}