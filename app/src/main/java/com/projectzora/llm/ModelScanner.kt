package com.projectzora.llm

import android.content.Context
import androidx.documentfile.provider.DocumentFile
import androidx.core.net.toUri


class ModelScanner(

    private val context: Context

) {

    fun scan(
        folderUri: String
    ): List<String> {

        val uri =
            folderUri.toUri()

        val folder =
            DocumentFile.fromTreeUri(
                context,
                uri
            ) ?: return emptyList()

        return folder
            .listFiles()
            .filter {

                it.name
                    ?.endsWith(
                        ".gguf",
                        true
                    ) == true

            }
            .map {

                it.name!!

            }

    }

}