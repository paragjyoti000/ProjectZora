package com.projectzora.assistant.memory

data class MemoryItem(

    val key: String,

    val value: String,

    val importance: Int = 1

)

class LongTermMemory {

    private val memories = mutableMapOf<String, MemoryItem>()

    fun remember(

        key: String,

        value: String,

        importance: Int = 1

    ) {

        memories[key] = MemoryItem(

            key,

            value,

            importance

        )

    }

    fun recall(

        key: String

    ): String? {

        return memories[key]?.value

    }

    fun forget(

        key: String

    ) {

        memories.remove(key)

    }

    fun getAll(): List<MemoryItem> {

        return memories.values.toList()

    }

}