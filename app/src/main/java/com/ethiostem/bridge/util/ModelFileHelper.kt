package com.ethiostem.bridge.util

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object ModelFileHelper {
    const val MODEL_FILE_NAME = "gemma_stem_offline.task"

    fun getModelFile(context: Context): File {
        return File(context.filesDir, MODEL_FILE_NAME)
    }

    fun isModelAvailable(context: Context): Boolean {
        val file = getModelFile(context)
        return file.exists() && file.length() > 0
    }

    suspend fun importModelFromUri(context: Context, uri: Uri): Result<File> = withContext(Dispatchers.IO) {
        try {
            val destFile = getModelFile(context)
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext Result.failure(Exception("Unable to open selected file."))

            Result.success(destFile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
