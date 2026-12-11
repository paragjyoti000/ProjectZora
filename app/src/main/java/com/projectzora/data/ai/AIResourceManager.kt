package com.projectzora.data.ai

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import java.io.File

class AIResourceManager(
    private val context: Context
) {

    fun importModel(folderUri: Uri): String {

        val children = DocumentsContract.buildChildDocumentsUriUsingTree(
            folderUri,
            DocumentsContract.getTreeDocumentId(folderUri)
        )

        val cursor = context.contentResolver.query(
            children,
            arrayOf(
                DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                DocumentsContract.Document.COLUMN_DISPLAY_NAME
            ),
            null,
            null,
            null
        ) ?: return ""

        cursor.use {

            while (it.moveToNext()) {

                val documentId = it.getString(0)
                val name = it.getString(1)

                if (!name.endsWith(".gguf"))
                    continue

                val fileUri =
                    DocumentsContract.buildDocumentUriUsingTree(
                        folderUri,
                        documentId
                    )

                val destination =
                    File(
                        context.filesDir,
                        "models/$name"
                    )

                destination.parentFile?.mkdirs()

                context.contentResolver.openInputStream(fileUri)?.use { input ->
                    destination.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }

                return destination.absolutePath
            }
        }

        return ""
    }

}