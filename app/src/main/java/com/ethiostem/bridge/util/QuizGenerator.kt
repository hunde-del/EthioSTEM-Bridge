package com.ethiostem.bridge.util

import com.ethiostem.bridge.data.QuizQuestion
import com.ethiostem.bridge.data.StemChapter

object QuizGenerator {

    fun generateQuestionsForChapter(chapter: StemChapter): List<QuizQuestion> {
        if (!chapter.quizzes.isNullOrEmpty()) {
            return chapter.quizzes
        }

        val questions = mutableListOf<QuizQuestion>()

        // 1. Generate questions from Glossary terms
        val allTerms = chapter.glossary
        for ((index, term) in allTerms.withIndex()) {
            if (questions.size >= 5) break

            val distractors = allTerms.filter { it.termEn != term.termEn }.shuffled().take(3)
            if (distractors.size < 3) continue

            val optionsEnList = (distractors.map { it.termEn } + term.termEn).shuffled()
            val optionsAmList = optionsEnList.map { opt ->
                allTerms.find { it.termEn == opt }?.termAm ?: opt
            }
            val optionsOmList = optionsEnList.map { opt ->
                allTerms.find { it.termEn == opt }?.termOm ?: opt
            }
            val correctIdx = optionsEnList.indexOf(term.termEn)

            questions.add(
                QuizQuestion(
                    questionId = "glossary_$index",
                    questionEn = "Which term is defined as: \"${term.definitionEn}\"?",
                    questionAm = "የትኛው ሳይንሳዊ ቃል ትርጉሙ፦ \"${term.definitionAm}\" ነው?",
                    questionOm = "Jechi saayinsii isa kamtu ibsa kana qaba: \"${term.definitionOm}\"?",
                    optionsEn = optionsEnList,
                    optionsAm = optionsAmList,
                    optionsOm = optionsOmList,
                    correctOptionIndex = correctIdx,
                    explanationEn = "${term.termEn}: ${term.definitionEn}",
                    explanationAm = "${term.termAm}፦ ${term.definitionAm}",
                    explanationOm = "${term.termOm}: ${term.definitionOm}"
                )
            )
        }

        // 2. Generate questions from Sections Key Takeaways if needed
        for ((index, section) in chapter.sections.withIndex()) {
            if (questions.size >= 5) break

            val distractors = listOf(
                "Increases inversely without energy transformation.",
                "Remains constant regardless of external forces.",
                "Decreases to zero in all physical processes."
            )
            val correctTakeaway = section.keyTakeawayEn
            val optionsEnList = (distractors + correctTakeaway).shuffled()
            val correctIdx = optionsEnList.indexOf(correctTakeaway)

            val optionsAmList = optionsEnList.map { opt ->
                if (opt == correctTakeaway) "💡 ${section.headingEn} (${section.explanationAm.take(30)}...)"
                else "በሂደቱ ውስጥ ምንም አይነት የኃይል ለውጥ አይኖረውም።"
            }
            val optionsOmList = optionsEnList.map { opt ->
                if (opt == correctTakeaway) "💡 ${section.headingEn} (${section.explanationOm.take(30)}...)"
                else "Adeemsa kana keessatti jijjiiramni anniisaa hin jiru."
            }

            questions.add(
                QuizQuestion(
                    questionId = "section_$index",
                    questionEn = "What is the key takeaway for \"${section.headingEn}\"?",
                    questionAm = "ስለ \"${section.headingEn}\" የተሰጠው ዋና ቁልፍ ሃሳብ ምንድን ነው?",
                    questionOm = "Mata-duree \"${section.headingEn}\" tiif yaadni ijoon maali?",
                    optionsEn = optionsEnList,
                    optionsAm = optionsAmList,
                    optionsOm = optionsOmList,
                    correctOptionIndex = correctIdx,
                    explanationEn = "Key Takeaway: ${section.keyTakeawayEn}",
                    explanationAm = "ዋና ሃሳብ፦ ${section.explanationAm}",
                    explanationOm = "Yaada Ijoo: ${section.explanationOm}"
                )
            )
        }

        return questions
    }
}
