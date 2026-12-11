package com.projectzora.core.sdk

import android.content.Context
import com.projectzora.core.sdk.android.AndroidSDK

object ZoraCore {

    private var locator: ServiceLocator? = null

    fun initialize(
        context: Context
    ) {
        AndroidSDK.initialize(context)

        if (locator == null) {

            locator = ServiceLocator(
                context.applicationContext
            )

        }

    }

    val services: ServiceLocator
        get() = locator
            ?: error(
                "ZoraCore is not initialized."
            )

}