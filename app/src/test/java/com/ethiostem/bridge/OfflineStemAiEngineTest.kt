package com.ethiostem.bridge

import com.ethiostem.bridge.domain.ChatMessage
import com.ethiostem.bridge.domain.ChatSender
import com.ethiostem.bridge.domain.OfflineStemAiEngine
import org.junit.Assert.*
import org.junit.Test

class OfflineStemAiEngineTest {

    @Test
    fun testInitialGreeting() {
        val response = OfflineStemAiEngine.askQuestion("hi")
        assertTrue(response.titleEn.contains("AI Tutor") || response.titleEn.contains("EthioSTEM"))
        assertTrue(response.answerEn.isNotBlank())
        assertTrue(response.answerAm.isNotBlank())
        assertTrue(response.answerOm.isNotBlank())
    }

    @Test
    fun testFirstTurnConceptMatch() {
        val response = OfflineStemAiEngine.askQuestion("What is Newton's Second Law of Motion?")
        assertTrue(response.titleEn.contains("Newton", ignoreCase = true))
        assertTrue(response.answerEn.contains("F = m * a") || response.answerEn.contains("Force"))
        assertNotNull(response.answerAm)
        assertNotNull(response.answerOm)
    }

    @Test
    fun testMultiTurnPronounResolutionForFormula() {
        // Turn 1: Ask about Newton's Second Law
        val userMsg1 = ChatMessage(sender = ChatSender.USER, textEn = "Tell me about Newton's Second Law of Motion")
        val aiMsg1 = ChatMessage(
            sender = ChatSender.AI,
            title = "Newton's Laws of Motion & Dynamics",
            textEn = "Newton's second law states that Net Force F = m * a.",
            subject = "Physics"
        )

        val history = listOf(userMsg1, aiMsg1)

        // Turn 2: Ask "What is its formula?"
        val userMsg2 = ChatMessage(sender = ChatSender.USER, textEn = "What is its formula?")
        val updatedHistory = history + userMsg2

        val response = OfflineStemAiEngine.askQuestion("What is its formula?", updatedHistory)
        assertTrue("Title or answer should reference Newton or formula", response.answerEn.contains("F = m * a") || response.titleEn.contains("Newton"))
    }

    @Test
    fun testMultiTurnExampleRequest() {
        // Turn 1: Photosynthesis
        val userMsg1 = ChatMessage(sender = ChatSender.USER, textEn = "Explain Photosynthesis")
        val aiMsg1 = ChatMessage(
            sender = ChatSender.AI,
            title = "Photosynthesis & Plant Energetics",
            textEn = "Photosynthesis converts sunlight into glucose and oxygen.",
            subject = "Biology"
        )
        val history = listOf(userMsg1, aiMsg1)

        // Turn 2: "Give an example"
        val response = OfflineStemAiEngine.askQuestion("Give an example", history)
        assertTrue(response.answerEn.contains("Photosynthesis") || response.titleEn.contains("Photosynthesis"))
        assertTrue(response.answerEn.contains("6CO2") || response.answerEn.contains("Light") || response.answerEn.contains("Example"))
    }

    @Test
    fun testDirectPhysicsCalculations() {
        // Force calculation
        val forceResp = OfflineStemAiEngine.askQuestion("F = 10 * 2.5")
        assertTrue(forceResp.answerEn.contains("25"))

        // Velocity calculation
        val velResp = OfflineStemAiEngine.askQuestion("v = 200 / 10")
        assertTrue(velResp.answerEn.contains("20"))

        // Arithmetic calculation
        val mathResp = OfflineStemAiEngine.askQuestion("50 * 4")
        assertTrue(mathResp.answerEn.contains("200"))
    }

    @Test
    fun testNonStemFiltering() {
        val response = OfflineStemAiEngine.askQuestion("how to make pizza")
        assertTrue(response.titleEn.contains("Non-STEM"))
        assertTrue(response.relatedSubject.contains("NON-STEM"))
    }

    @Test
    fun testHistorySummaryMetaQuery() {
        val userMsg1 = ChatMessage(sender = ChatSender.USER, textEn = "Explain Gravity")
        val aiMsg1 = ChatMessage(sender = ChatSender.AI, title = "Gravity & Gravitational Force", textEn = "Gravity attracts masses.", isOfficialCurriculum = true)
        val userMsg2 = ChatMessage(sender = ChatSender.USER, textEn = "What is pH scale?")
        val aiMsg2 = ChatMessage(sender = ChatSender.AI, title = "Acids, Bases & pH Scale", textEn = "pH measures acidity.", isOfficialCurriculum = false)

        val history = listOf(userMsg1, aiMsg1, userMsg2, aiMsg2)

        val response = OfflineStemAiEngine.askQuestion("summarize our chat", history)
        assertTrue(response.titleEn.contains("Conversation Summary"))
        assertTrue(response.answerEn.contains("Gravity"))
        assertTrue(response.answerEn.contains("Acids, Bases & pH Scale"))
    }
}
