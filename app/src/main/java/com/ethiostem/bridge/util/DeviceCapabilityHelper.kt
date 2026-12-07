package com.ethiostem.bridge.util

import android.app.ActivityManager
import android.content.Context
import java.io.File
import java.util.Locale

data class DeviceAiStatus(
    val totalRamGb: Double,
    val availableRamGb: Double,
    val supportsNeuralLlm: Boolean,
    val isModelDownloaded: Boolean,
    val statusLabel: String
)

object DeviceCapabilityHelper {

    private const val MIN_REQUIRED_RAM_GB = 5.2 // Safely targets 6GB+ RAM devices for Gemma 1B/2B
    private const val MODEL_FILENAME = "gemma_stem_offline.task"

    fun getDeviceAiStatus(context: Context): DeviceAiStatus {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memoryInfo = ActivityManager.MemoryInfo()
        activityManager.getMemoryInfo(memoryInfo)

        val totalRamGb = memoryInfo.totalMem / (1024.0 * 1024.0 * 1024.0)
        val availableRamGb = memoryInfo.availMem / (1024.0 * 1024.0 * 1024.0)
        val supportsNeuralLlm = totalRamGb >= MIN_REQUIRED_RAM_GB

        val modelFile = File(context.filesDir, "ai_models/$MODEL_FILENAME")
        val isModelDownloaded = modelFile.exists() && modelFile.length() > 10_000_000L

        val formattedTotal = String.format(Locale.US, "%.1f GB", totalRamGb)
        val statusLabel = when {
            !supportsNeuralLlm -> "Lite Hybrid Mode ($formattedTotal RAM • Fast Offline Engine)"
            isModelDownloaded -> "Neural LLM Active ($formattedTotal RAM • Gemma Ready)"
            else -> "Neural LLM Capable ($formattedTotal RAM • Base Pack Active)"
        }

        return DeviceAiStatus(
            totalRamGb = totalRamGb,
            availableRamGb = availableRamGb,
            supportsNeuralLlm = supportsNeuralLlm,
            isModelDownloaded = isModelDownloaded,
            statusLabel = statusLabel
        )
    }

    fun getModelFilePath(context: Context): File {
        val dir = File(context.filesDir, "ai_models").apply { mkdirs() }
        return File(dir, MODEL_FILENAME)
    }
}
