package com.ethiostem.bridge.domain

import com.ethiostem.bridge.data.OfflineStemRepository

data class AiExplanationResponse(
    val titleEn: String,
    val answerEn: String,
    val answerAm: String,
    val answerOm: String,
    val relatedSubject: String
)

object OfflineStemAiEngine {

    fun askQuestion(rawQuery: String): AiExplanationResponse {
        val query = rawQuery.trim().lowercase()
        if (query.isBlank()) {
            return AiExplanationResponse(
                titleEn = "Ask Any STEM Concept",
                answerEn = "Type a science word or paste a textbook sentence (e.g., 'velocity', 'mitochondria', 'ohm', 'scalar', 'ATP').",
                answerAm = "ማንኛውንም የሳይንስ ቃል ወይም ከመጽሐፍ የተወሰደ ዓረፍተ ነገር ያስገቡ (ለምሳሌ፡ velocity, mitochondria, scalar)።",
                answerOm = "Jecha saayinsii ykn hima kitaaba irraa fudhatame barreessi (fakkeenyaaf: velocity, mitochondria, scalar).",
                relatedSubject = "General STEM"
            )
        }

        val chapters = OfflineStemRepository.getChapters()

        // 1. Check Glossary Terms first for exact or partial concept matches
        for (chapter in chapters) {
            for (term in chapter.glossary) {
                if (query.contains(term.termEn.lowercase().substringBefore(" ")) ||
                    term.termEn.lowercase().contains(query)
                ) {
                    return AiExplanationResponse(
                        titleEn = "${term.termEn} (${chapter.subject} G${chapter.grade})",
                        answerEn = term.definitionEn,
                        answerAm = "${term.termAm}፦ ${term.definitionAm}",
                        answerOm = "${term.termOm}: ${term.definitionOm}",
                        relatedSubject = "Grade ${chapter.grade} ${chapter.subject}"
                    )
                }
            }
        }

        // 2. Check Textbook Sections & Paragraphs
        for (chapter in chapters) {
            for (section in chapter.sections) {
                val combinedText = "${section.headingEn} ${section.bodyEn}".lowercase()
                val keywords = query.split(" ").filter { it.length > 3 }
                if (keywords.any { combinedText.contains(it) }) {
                    return AiExplanationResponse(
                        titleEn = section.headingEn,
                        answerEn = "${section.bodyEn}\n\nKey Idea: ${section.keyTakeawayEn}",
                        answerAm = section.explanationAm,
                        answerOm = section.explanationOm,
                        relatedSubject = "Grade ${chapter.grade} ${chapter.subject}"
                    )
                }
            }
        }

        // 3. Built-in Lab Formula & Ohm's Law Check
        if (query.contains("ohm") || query.contains("voltage") || query.contains("current") || query.contains("resistance")) {
            return AiExplanationResponse(
                titleEn = "Ohm's Law (V = I × R)",
                answerEn = "Ohm's Law states that electric current (I) is directly proportional to voltage (V) and inversely proportional to resistance (R).",
                answerAm = "የኦም ህግ (Ohm's Law) የኤሌክትሪክ ፍሰት (Current) ከቮልቴጅ ጋር በቀጥታ እንደሚጨምር እና በተቃውሞ (Resistance) እንደሚቀንስ ይገልጻል።",
                answerOm = "Seerri Oom (Ohm's Law) yaa'iinsi elektirikii (I) voolteejii (V) waliin kallattiin akka dabalu fi ittisa (R) waliin faallaa akka ta'e ibsa.",
                relatedSubject = "Virtual Physics Lab"
            )
        }

        // 4. Helpful Fallback
        return AiExplanationResponse(
            titleEn = "Concept Not Found in Offline Pack Yet",
            answerEn = "Try searching terms from your loaded Grade 9 chapters: 'Distance', 'Displacement', 'Speed', 'Velocity', 'Scalar', 'Vector', 'Mitochondria', 'ATP', or 'Ohm's Law'.",
            answerAm = "እስካሁን በተጫነው የ9ኛ ክፍል መጽሐፍ ውስጥ ያሉ ቃላትን ይሞክሩ፦ Distance, Velocity, Scalar, Vector, Mitochondria, ATP, ወይም Ohm's Law።",
            answerOm = "Jechoota boqonnaa Kutaa 9ffaa fe'aman keessa jiran yaali: Distance, Velocity, Scalar, Vector, Mitochondria, ATP, ykn Ohm's Law.",
            relatedSubject = "Offline Assistant"
        )
    }
}
