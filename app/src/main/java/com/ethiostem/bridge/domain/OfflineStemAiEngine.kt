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

    private val stopWords = setOf(
        "the", "is", "are", "was", "were", "in", "on", "at", "to", "for",
        "of", "and", "or", "a", "an", "that", "this", "with", "as", "by",
        "from", "it", "its", "be", "have", "has", "which", "when", "how", "what"
    )

    fun askQuestion(rawQuery: String): AiExplanationResponse {
        val query = rawQuery.trim()
        if (query.isBlank()) {
            return AiExplanationResponse(
                titleEn = "Scan or Type Any Textbook Text",
                answerEn = "Point your camera at an English science paragraph or type a term (e.g., 'velocity', 'mitochondria', 'pH scale', 'ohm').",
                answerAm = "ካሜራዎን ወደ እንግሊዝኛ የሳይንስ መጽሐፍ ያዙሩ ወይም ቃል ይጻፉ (ለምሳሌ፡ velocity, mitochondria, pH scale)።",
                answerOm = "Kaameeraa kee gara kitaaba saayinsii Ingiliffaatti qabi ykn jecha barreessi (fakkeenyaaf: velocity, mitochondria, pH scale).",
                relatedSubject = "Hybrid Offline AI"
            )
        }

        val lowerQuery = query.lowercase()
        val chapters = OfflineStemRepository.getChapters()

        // Extract meaningful content words from the scanned paragraph
        val queryTokens = lowerQuery
            .replace(Regex("[^a-z0-9\\s]"), " ")
            .split(Regex("\\s+"))
            .filter { it.length > 2 && it !in stopWords }
            .toSet()

        // 1. Find ALL matching glossary terms inside the scanned paragraph
        val matchedTerms = mutableListOf<Triple<String, String, String>>()
        var detectedSubject = "General STEM"

        for (chapter in chapters) {
            for (term in chapter.glossary) {
                val coreTerm = term.termEn.lowercase().substringBefore("(").trim()
                val termWords = coreTerm.split(" ").filter { it.length > 3 }
                if (lowerQuery.contains(coreTerm) || termWords.any { it in queryTokens }) {
                    matchedTerms.add(
                        Triple(
                            "${term.termEn}: ${term.definitionEn}",
                            "${term.termAm}፦ ${term.definitionAm}",
                            "${term.termOm}: ${term.definitionOm}"
                        )
                    )
                    detectedSubject = "Grade ${chapter.grade} ${chapter.subject}"
                }
            }
        }

        // 2. Score textbook sections by keyword overlap so multi-sentence scans find the closest topic
        var bestSectionScore = 0
        var bestSectionTitle = ""
        var bestSectionEn = ""
        var bestSectionAm = ""
        var bestSectionOm = ""

        for (chapter in chapters) {
            for (section in chapter.sections) {
                val sectionText = "${section.headingEn} ${section.bodyEn} ${section.keyTakeawayEn}".lowercase()
                val overlapScore = queryTokens.count { token -> sectionText.contains(token) }
                if (overlapScore > bestSectionScore) {
                    bestSectionScore = overlapScore
                    bestSectionTitle = section.headingEn
                    bestSectionEn = "${section.bodyEn}\n\n💡 Key Idea: ${section.keyTakeawayEn}"
                    bestSectionAm = section.explanationAm
                    bestSectionOm = section.explanationOm
                    if (detectedSubject == "General STEM") {
                        detectedSubject = "Grade ${chapter.grade} ${chapter.subject}"
                    }
                }
            }
        }

        // 3. Built-in Virtual Lab Formula Detection
        if (queryTokens.any { it in setOf("ohm", "voltage", "current", "resistance", "circuit", "ampere") }) {
            return AiExplanationResponse(
                titleEn = "Ohm's Law & Circuits (V = I × R)",
                answerEn = "Electric current (I) increases when Voltage (V) increases, and decreases when Resistance (R) increases. Try testing this live in the Virtual Lab tab!",
                answerAm = "የኦም ህግ (Ohm's Law)፦ ቮልቴጅ (Voltage) ሲጨምር የኤሌክትሪክ ፍሰት (Current) ይጨምራል፤ ተቃውሞ (Resistance) ሲጨምር ግን ፍሰቱ ይቀንሳል። በVirtual Lab ውስጥ በቀጥታ ይሞክሩት!",
                answerOm = "Seera Oom (Ohm's Law): Yeroo voolteejiin (V) dabalu yaa'iinsi elektirikii (I) ni dabala; yeroo ittisi (R) dabalu immoo ni hir'ata. Virtual Lab keessatti yaali!",
                relatedSubject = "Virtual Physics Lab"
            )
        }

        // 4. Combine matched section + detected glossary terms for rich scanned-page breakdown
        if (bestSectionScore >= 1 || matchedTerms.isNotEmpty()) {
            val enBuilder = StringBuilder()
            val amBuilder = StringBuilder()
            val omBuilder = StringBuilder()

            if (bestSectionScore >= 1) {
                enBuilder.append(bestSectionEn)
                amBuilder.append(bestSectionAm)
                omBuilder.append(bestSectionOm)
            }

            if (matchedTerms.isNotEmpty()) {
                if (enBuilder.isNotEmpty()) {
                    enBuilder.append("\n\n📌 Detected Key Terms:\n")
                    amBuilder.append("\n\n📌 የተገኙ ቁልፍ ቃላት፦\n")
                    omBuilder.append("\n\n📌 Jechoota Ijoo Argaman:\n")
                }
                matchedTerms.distinct().forEach { (en, am, om) ->
                    enBuilder.append("• $en\n")
                    amBuilder.append("• $am\n")
                    omBuilder.append("• $om\n")
                }
            }

            return AiExplanationResponse(
                titleEn = if (bestSectionTitle.isNotEmpty()) bestSectionTitle else "Detected STEM Concepts",
                answerEn = enBuilder.toString().trim(),
                answerAm = amBuilder.toString().trim(),
                answerOm = omBuilder.toString().trim(),
                relatedSubject = detectedSubject
            )
        }

        // 5. Smart Fallback: Extracts key scientific words from any unseen paragraph
        val keyExtractedWords = queryTokens.take(6).joinToString(", ")
        return AiExplanationResponse(
            titleEn = "Scanned Text Analyzed (${query.split(" ").size} words)",
            answerEn = "Key words detected: [$keyExtractedWords].\nThis topic isn't in your local Grade 9 pack yet—add its chapter to stem_curriculum.json or enable the Neural AI pack to explain unseen topics.",
            answerAm = "ከተነበበው ጽሑፍ የተለዩ ቁልፍ ቃላት፦ [$keyExtractedWords]።\nይህ ርዕስ ገና በተጫነው የ9ኛ ክፍል መረጃ ውስጥ የለም፤ ተጨማሪ ምዕራፎችን ወደ stem_curriculum.json በመጨመር ማስፋት ይችላሉ።",
            answerOm = "Jechoota ijoo barreeffama irraa argaman: [$keyExtractedWords].\nMata-dureen kun ammaaf kuusaa Kutaa 9ffaa keessa hin jiru; boqonnaawwan dabalataa gara stem_curriculum.json dabaluu dandeessa.",
            relatedSubject = "Scanned Text Summary"
        )
    }
}
