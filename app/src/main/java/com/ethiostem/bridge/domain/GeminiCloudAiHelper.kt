package com.ethiostem.bridge.domain

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import com.ethiostem.bridge.BuildConfig
import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

object GeminiCloudAiHelper {

    private const val PREFS_NAME = "ethiostem_ai_prefs"
    private const val KEY_GEMINI_API_KEY = "gemini_api_key"

    // Gemini model (strictly using gemini-3.5-flash-lite)
    private val SUPPORTED_MODELS = listOf("gemini-3.5-flash-lite")

    fun getApiKey(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedKey = prefs.getString(KEY_GEMINI_API_KEY, "")?.trim().orEmpty()
        return savedKey.ifBlank { BuildConfig.GEMINI_API_KEY }
    }

    fun saveApiKey(context: Context, key: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_GEMINI_API_KEY, key.trim()).apply()
    }

    fun isOnline(context: Context): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    suspend fun generateCloudExplanation(
        context: Context,
        promptText: String,
        contextTopic: String? = null,
        chatHistory: List<ChatMessage> = emptyList()
    ): Result<String> = withContext(Dispatchers.IO) {
        if (!isOnline(context)) {
            Log.w("GeminiRest", "Device is offline.")
            return@withContext Result.failure(IllegalStateException("Device is offline. Please check your internet connection."))
        }

        val apiKey = getApiKey(context)
        if (apiKey.isBlank()) {
            Log.w("GeminiRest", "No API key provided.")
            return@withContext Result.failure(IllegalStateException("No Gemini API key provided."))
        }

        val systemPersona = """
            You are EthioSTEM AI, an advanced, friendly, and highly intelligent generative AI assistant and tutor designed for Ethiopian students (Grades 9-12 Physics, Chemistry, Biology, Mathematics). 
            Provide expert step-by-step explanations, formulas, reasoning, and insights. You can converse in English, አማርኛ (Amharic), and Afaan Oromo.
        """.trimIndent()

        val contentsList = mutableListOf<Map<String, Any>>()

        for (msg in chatHistory.dropLast(1)) {
            val role = if (msg.sender == ChatSender.USER) "user" else "model"
            contentsList.add(
                mapOf(
                    "role" to role,
                    "parts" to listOf(mapOf("text" to msg.textEn))
                )
            )
        }

        val promptWithContext = if (!contextTopic.isNullOrBlank()) {
            "$systemPersona\n\nContext Topic: $contextTopic\nUser Question: $promptText"
        } else {
            "$systemPersona\n\nUser Question: $promptText"
        }

        val currentMessageContent = mapOf(
            "role" to "user",
            "parts" to listOf(mapOf("text" to promptWithContext))
        )
        contentsList.add(currentMessageContent)

        val payload = mapOf("contents" to contentsList)
        val jsonPayload = Gson().toJson(payload)

        var lastError = ""

        for (modelName in SUPPORTED_MODELS) {
            try {
                val urlString =
                    "https://generativelanguage.googleapis.com/v1beta/models/$modelName:generateContent?key=$apiKey"

                val url = URL(urlString)
                val connection = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                    doOutput = true
                    connectTimeout = 15000
                    readTimeout = 30000
                }

                connection.outputStream.use { os ->
                    os.write(jsonPayload.toByteArray(Charsets.UTF_8))
                }

                val responseCode = connection.responseCode
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    val responseString = BufferedReader(InputStreamReader(connection.inputStream, Charsets.UTF_8)).use { br ->
                        val sb = StringBuilder()
                        var str: String? = br.readLine()
                        while (str != null) {
                            sb.append(str)
                            str = br.readLine()
                        }
                        sb.toString()
                    }

                    val jsonObject = Gson().fromJson(responseString, JsonObject::class.java)
                    val candidates = jsonObject.getAsJsonArray("candidates")
                    if (candidates != null && candidates.size() > 0) {
                        val candidate = candidates.get(0).asJsonObject
                        val contentObj = candidate.getAsJsonObject("content")
                        if (contentObj != null) {
                            val parts = contentObj.getAsJsonArray("parts")
                            if (parts != null && parts.size() > 0) {
                                val text = parts.get(0).asJsonObject.get("text")?.asString
                                if (!text.isNullOrBlank()) {
                                    return@withContext Result.success(text.trim())
                                }
                            }
                        }
                    }
                } else {
                    val errorStream = connection.errorStream?.let { BufferedReader(InputStreamReader(it)).readText() } ?: "HTTP $responseCode"
                    Log.w("GeminiRest", "Model $modelName returned error HTTP $responseCode: $errorStream")
                    lastError = "HTTP Error $responseCode: $errorStream"
                }
            } catch (e: Exception) {
                Log.w("GeminiRest", "Exception calling model $modelName", e)
                lastError = e.localizedMessage ?: "Network connection error"
            }
        }

        Result.failure(IllegalStateException("Gemini API request failed ($lastError)"))
    }
}

