package com.projectzora.assistant.capabilities

class CapabilityRegistry {

    private val capabilities = mutableListOf<Capability>()

    init {

        register(

            Capability(

                "launch_app",

                "Launch any installed Android application",

                listOf("app")

            )

        )

        register(

            Capability(

                "bluetooth",

                "Enable or disable Bluetooth",

                listOf("state")

            )

        )

        register(

            Capability(

                "wifi",

                "Enable or disable WiFi",

                listOf("state")

            )

        )

        register(

            Capability(

                "battery",

                "Read battery percentage",

                emptyList()

            )

        )

    }

    fun register(capability: Capability) {

        capabilities.add(capability)

    }

    fun all(): List<Capability> = capabilities

}