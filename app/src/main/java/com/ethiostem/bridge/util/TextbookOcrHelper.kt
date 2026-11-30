package com.ethiostem.bridge.util

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.io.File

object TextbookOcrHelper {

    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    fun createTempImageUri(context: Context): Uri {
        val scanDir = File(context.cacheDir, "scans").apply { mkdirs() }
        val tempFile = File(scanDir, "textbook_scan_${System.currentTimeMillis()}.jpg")
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            tempFile
        )
    }

    fun extractTextFromUri(
        context: Context,
        imageUri: Uri,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        try {
            val image = InputImage.fromFilePath(context, imageUri)
            recognizer.process(image)
                .addOnSuccessListener { visionText ->
                    val cleanedText = visionText.text
                        .replace("\n", " ")
                        .replace(Regex("\\s+"), " ")
                        .trim()
                    if (cleanedText.isNotEmpty()) {
                        onSuccess(cleanedText)
                    } else {
                        onError("No readable English text detected. Try holding the camera steady in good light.")
                    }
                }
                .addOnFailureListener { e ->
                    onError("Scan failed: ${e.localizedMessage ?: "Unknown error"}")
                }
        } catch (e: Exception) {
            onError("Could not read captured photo: ${e.localizedMessage ?: "Unknown error"}")
        }
    }
}
