package com.projectzora.core.utils

import android.nfc.Tag
import android.util.Log

object ZoraLogger {

    private const val TAG = "ProjectZora"

    fun d(message: String, tag: String = TAG) {

        Log.d(tag, message)

    }

    fun i(message: String, tag: String = TAG) {

        Log.i(tag, message)

    }

    fun e(message: String, tag: String = TAG) {

        Log.e(tag, message)

    }

}