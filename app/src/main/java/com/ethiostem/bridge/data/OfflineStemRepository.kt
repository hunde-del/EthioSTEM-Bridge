package com.ethiostem.bridge.data

import android.content.Context
import com.ethiostem.bridge.util.CurriculumPackHelper
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object OfflineStemRepository {

    private var cachedChapters: List<StemChapter> = emptyList()
    private val gson = Gson()
    private val listType = object : TypeToken<List<StemChapter>>() {}.type

    fun loadFromAssets(context: Context): List<StemChapter> {
        if (cachedChapters.isNotEmpty()) return cachedChapters
        return reloadAll(context)
    }

    fun reloadAll(context: Context): List<StemChapter> {
        val mergedMap = LinkedHashMap<String, StemChapter>()

        // 1. Load built-in base curriculum from assets
        try {
            val baseJson = context.assets.open("stem_curriculum.json")
                .bufferedReader()
                .use { it.readText() }
            val baseChapters: List<StemChapter> = gson.fromJson(baseJson, listType) ?: emptyList()
            baseChapters.forEach { mergedMap[it.id] = it }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // 2. Merge any external JSON curriculum packs imported by the user
        CurriculumPackHelper.getImportedPackFiles(context).forEach { packFile ->
            try {
                val packJson = packFile.readText()
                val customChapters: List<StemChapter> = gson.fromJson(packJson, listType) ?: emptyList()
                customChapters.forEach { mergedMap[it.id] = it }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        cachedChapters = mergedMap.values.toList()
        return cachedChapters
    }

    fun getChapters(): List<StemChapter> = cachedChapters
}
