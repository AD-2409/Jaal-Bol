package com.jaalbol.app.voice

import com.jaalbol.app.model.AppLanguage
import com.jaalbol.app.model.ConfidenceLevel
import com.jaalbol.app.model.VoiceIntent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VoiceIntentParserTest {

    @Test
    fun `parses Bengali mixed sea query for Malpe`() {
        val result = VoiceIntentParser.parse(
            transcript = "Aaj Malpe-te samudra kemon?",
            activeLanguage = AppLanguage.BENGALI
        )
        assertEquals(VoiceIntent.SEA_SAFETY, result.intent)
        assertEquals("malpe", result.harbourId)
        assertEquals(ConfidenceLevel.HIGH, result.confidence)
    }

    @Test
    fun `parses code-switched Hindi Bengali English Hilsa price query`() {
        val result = VoiceIntentParser.parse(
            transcript = "Aaj Hilsa ka market price koto?",
            activeLanguage = AppLanguage.BENGALI
        )
        assertEquals(VoiceIntent.FISH_PRICE, result.intent)
        assertEquals("hilsa", result.fishId)
    }

    @Test
    fun `parses Bengali Digha Hilsa price query`() {
        val result = VoiceIntentParser.parse(
            transcript = "Aaj Digha-y ilish-er dam koto?",
            activeLanguage = AppLanguage.BENGALI
        )
        assertEquals(VoiceIntent.FISH_PRICE, result.intent)
        assertEquals("hilsa", result.fishId)
        assertEquals("digha", result.harbourId)
        assertEquals(ConfidenceLevel.HIGH, result.confidence)
    }

    @Test
    fun `parses English catch sale with quantity and price`() {
        val result = VoiceIntentParser.parse(
            transcript = "I caught 20 kg of Hilsa and sold it for ₹600 per kg",
            activeLanguage = AppLanguage.ENGLISH
        )
        assertEquals(VoiceIntent.LOG_CATCH, result.intent)
        assertEquals("hilsa", result.fishId)
        assertEquals(20.0, result.quantityKg ?: 0.0, 0.01)
        assertEquals(600, result.pricePerKgInr)
        assertTrue(result.needsConfirmation)
    }

    @Test
    fun `parses Bengali digits and catch entry`() {
        val result = VoiceIntentParser.parse(
            transcript = "২০ কেজি ইলিশ ৬০০ টাকা বিক্রি",
            activeLanguage = AppLanguage.BENGALI
        )
        assertEquals(VoiceIntent.LOG_CATCH, result.intent)
        assertEquals("hilsa", result.fishId)
        assertEquals(20.0, result.quantityKg ?: 0.0, 0.01)
        assertEquals(600, result.pricePerKgInr)
    }

    @Test
    fun `handles confirmation yes and no when awaiting confirmation`() {
        val yesResult = VoiceIntentParser.parse(
            transcript = "হ্যাঁ সেভ",
            activeLanguage = AppLanguage.BENGALI,
            awaitingConfirmation = true
        )
        assertEquals(VoiceIntent.CONFIRM_YES, yesResult.intent)

        val noResult = VoiceIntentParser.parse(
            transcript = "No cancel",
            activeLanguage = AppLanguage.ENGLISH,
            awaitingConfirmation = true
        )
        assertEquals(VoiceIntent.CONFIRM_NO, noResult.intent)
    }

    @Test
    fun `returns UNKNOWN with LOW confidence for noise or empty input`() {
        val emptyResult = VoiceIntentParser.parse(" ", AppLanguage.TAMIL)
        assertEquals(VoiceIntent.UNKNOWN, emptyResult.intent)
        assertEquals(ConfidenceLevel.LOW, emptyResult.confidence)

        val noiseResult = VoiceIntentParser.parse("hmm uhh noise", AppLanguage.KANNADA)
        assertEquals(VoiceIntent.UNKNOWN, noiseResult.intent)
        assertEquals(ConfidenceLevel.LOW, noiseResult.confidence)
    }
}
