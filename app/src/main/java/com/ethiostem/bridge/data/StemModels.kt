package com.ethiostem.bridge.data

data class StemChapter(
    val id: String,
    val subject: String,          // e.g., "Physics", "Biology", "Chemistry"
    val grade: Int,               // e.g., 9 or 11
    val titleEn: String,
    val titleAm: String,
    val titleOm: String,
    val sections: List<BilingualSection>,
    val glossary: List<GlossaryTerm>,
    val quizzes: List<QuizQuestion>? = null
)

data class BilingualSection(
    val sectionId: String,
    val headingEn: String,
    val bodyEn: String,
    val explanationAm: String,
    val explanationOm: String,
    val keyTakeawayEn: String
)

data class GlossaryTerm(
    val termEn: String,
    val termAm: String,
    val termOm: String,
    val definitionEn: String,
    val definitionAm: String,
    val definitionOm: String
)

data class QuizQuestion(
    val questionId: String,
    val questionEn: String,
    val questionAm: String,
    val questionOm: String,
    val optionsEn: List<String>,
    val optionsAm: List<String>,
    val optionsOm: List<String>,
    val correctOptionIndex: Int,
    val explanationEn: String,
    val explanationAm: String,
    val explanationOm: String
)
