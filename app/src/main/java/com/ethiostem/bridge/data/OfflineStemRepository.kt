package com.ethiostem.bridge.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object OfflineStemRepository {

    private var cachedChapters: List<StemChapter> = emptyList()

    fun loadFromAssets(context: Context): List<StemChapter> {
        if (cachedChapters.isNotEmpty()) return cachedChapters

        return try {
            val jsonString = context.assets.open("stem_curriculum.json")
                .bufferedReader()
                .use { it.readText() }

            val listType = object : TypeToken<List<StemChapter>>() {}.type
            cachedChapters = Gson().fromJson(jsonString, listType)
            cachedChapters
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    fun getChapters(): List<StemChapter> = cachedChapters
}
