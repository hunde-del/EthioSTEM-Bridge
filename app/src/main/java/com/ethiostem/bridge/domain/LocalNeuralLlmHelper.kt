package com.ethiostem.bridge.domain

import android.content.Context
import com.ethiostem.bridge.util.DeviceCapabilityHelper
import com.ethiostem.bridge.util.ModelFileHelper
import com.google.mediapipe.tasks.genai.llminference.LlmInference
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object LocalNeuralLlmHelper {

    private var llmInference: LlmInference? = null

    fun isReady(context: Context): Boolean {
        val status = DeviceCapabilityHelper.getDeviceAiStatus(context)
        return status.supportsNeuralLlm && ModelFileHelper.isModelAvailable(context)
    }

    suspend fun generateStemExplanation(
        context: Context,
        textbookText: String,
        contextTopic: String? = null
    ): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                val modelFile = ModelFileHelper.getModelFile(context)
                if (!ModelFileHelper.isModelAvailable(context)) {
                    return@withContext Result.failure(IllegalStateException("Offline neural model file not found."))
                }

                if (llmInference == null) {
                    val options = LlmInference.LlmInferenceOptions.builder()
                        .setModelPath(modelFile.absolutePath)
                        .setMaxTokens(256)
                        .build()
                    llmInference = LlmInference.createFromOptions(context, options)
                }

                val contextClause = if (!contextTopic.isNullOrBlank()) " in the context of '$contextTopic'" else ""
                val prompt = """
                    You are an Ethiopian secondary school STEM tutor. Explain the following science concept$contextClause clearly in 3 simple bullet points for a Grade 9-12 student:
                    "$textbookText"
                """.trimIndent()

                val response = llmInference?.generateResponse(prompt).orEmpty().trim()
                if (response.isNotEmpty()) {
                    Result.success(response)
                } else {
                    Result.failure(IllegalStateException("Empty response from local neural model."))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    fun close() {
        llmInference?.close()
        llmInference = null
    }
}
