package com.ethiostem.bridge.data

import android.content.Context
import com.ethiostem.bridge.util.CurriculumPackHelper
import com.google.gson.Gson
import com.google.gson.JsonParser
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

        // 1. Auto-load all subject/grade JSON files from assets/curriculum/
        val assetFiles = context.assets.list("curriculum").orEmpty()
            .filter { it.endsWith(".json", ignoreCase = true) }
            .sorted()

        for (fileName in assetFiles) {
            val raw = context.assets.open("curriculum/$fileName").bufferedReader().use { it.readText() }
            parseFlexibleJson(raw).forEach { mergedMap[it.id] = it }
        }

        // 2. Merge any external JSON packs imported by the user
        CurriculumPackHelper.getImportedPackFiles(context).forEach { packFile ->
            parseFlexibleJson(packFile.readText()).forEach { mergedMap[it.id] = it }
        }

        cachedChapters = mergedMap.values.toList()
        return cachedChapters
    }

    fun parseFlexibleJson(rawJson: String): List<StemChapter> {
        return try {
            val trimmed = rawJson.trim()
            if (trimmed.isEmpty()) return emptyList()
            val element = JsonParser.parseString(trimmed)
            val parsed: List<StemChapter> = when {
                element.isJsonArray -> gson.fromJson(element, listType) ?: emptyList()
                element.isJsonObject -> listOfNotNull(gson.fromJson(element, StemChapter::class.java))
                else -> emptyList()
            }
            parsed.filter { it.id.isNotBlank() && it.subject.isNotBlank() && it.grade in 9..12 }
                .map { chapter ->
                    chapter.copy(
                        subject = chapter.subject.trim().replaceFirstChar { it.uppercase() },
                        sections = chapter.sections.orEmpty(),
                        glossary = chapter.glossary.orEmpty()
                    )
                }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    fun getChapters(): List<StemChapter> = cachedChapters
}
