package com.projectzora.data.ai

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import com.projectzora.core.utils.ZoraLogger
import java.io.File
import java.io.IOException

sealed class ImportResult {

    data class Success(val path: String, val name: String) : ImportResult()

    data class Failure(val reason: String) : ImportResult()

}

class AIResourceManager(
    private val context: Context
) {

    /**
     * Copies the first `.gguf` file found in the picked folder into app storage.
     * The copy is written to a temporary `.part` file and only renamed once it is complete and valid.
     * This is blocking I/O and must not run on the main thread.
     */
    fun importModel(folderUri: Uri): ImportResult {

        return try {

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
            ) ?: return ImportResult.Failure("Could not read the selected folder.")

            val match = cursor.use {

                var found: Pair<String, String>? = null

                while (it.moveToNext()) {

                    val documentId = it.getString(0)
                    val name = it.getString(1) ?: continue

                    if (name.endsWith(".gguf", ignoreCase = true)) {
                        found = documentId to name
                        break
                    }

                }

                found

            } ?: return ImportResult.Failure("No .gguf model file was found in the selected folder.")

            val (documentId, name) = match

            val fileUri = DocumentsContract.buildDocumentUriUsingTree(
                folderUri,
                documentId
            )

            val modelsDir = File(context.filesDir, "models").apply { mkdirs() }
            val destination = File(modelsDir, name)
            val partFile = File(modelsDir, "$name.part")

            val input = context.contentResolver.openInputStream(fileUri)
                ?: return ImportResult.Failure("Could not open $name.")

            input.use { source ->
                partFile.outputStream().use { output ->
                    source.copyTo(output)
                }
            }

            validateModelFile(partFile)?.let {
                partFile.delete()
                return ImportResult.Failure(it)
            }

            if (!partFile.renameTo(destination)) {
                partFile.delete()
                return ImportResult.Failure("Could not save $name to app storage.")
            }

            ImportResult.Success(destination.absolutePath, name)

        } catch (e: IOException) {

            ZoraLogger.e("Model import failed: ${e::class.java.simpleName}", "AIResourceManager")
            ImportResult.Failure("Could not copy the model. Check storage and try again.")

        } catch (e: SecurityException) {

            ZoraLogger.e("Model import denied: ${e::class.java.simpleName}", "AIResourceManager")
            ImportResult.Failure("Permission to read the selected folder was denied. Select the folder again.")

        }

    }

    companion object {

        private val GGUF_MAGIC = byteArrayOf('G'.code.toByte(), 'G'.code.toByte(), 'U'.code.toByte(), 'F'.code.toByte())

        /** Returns an error message if [file] is not a usable GGUF model, otherwise null. */
        fun validateModelFile(file: File): String? {

            if (!file.exists() || !file.isFile)
                return "Model file not found: ${file.name}"

            if (!file.canRead())
                return "Model file cannot be read: ${file.name}"

            if (file.length() < GGUF_MAGIC.size)
                return "${file.name} is not a valid GGUF model."

            val header = ByteArray(GGUF_MAGIC.size)
            val read = try {
                file.inputStream().use { it.read(header) }
            } catch (e: IOException) {
                return "Model file cannot be read: ${file.name}"
            }

            if (read != GGUF_MAGIC.size || !header.contentEquals(GGUF_MAGIC))
                return "${file.name} is not a valid GGUF model."

            return null
        }

    }

}
