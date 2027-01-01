package com.ethiostem.bridge.util

import android.content.Context
import java.io.File

object ModelFileHelper {
    const val MODEL_FILE_NAME = "gemma_stem_offline.task"

    fun getModelFile(context: Context): File {
        return File(context.filesDir, MODEL_FILE_NAME)
    }

    fun isModelAvailable(context: Context): Boolean {
        val file = getModelFile(context)
        return file.exists() && file.length() > 0
    }
}
