package com.jaalbol.app.voice

import com.jaalbol.app.data.SampleCoastalData
import com.jaalbol.app.model.AppLanguage
import com.jaalbol.app.model.ConfidenceLevel
import com.jaalbol.app.model.VoiceIntent
import com.jaalbol.app.model.VoiceParseResult

object VoiceIntentParser {

    private val safetyKeywords = setOf(
        "sea", "weather", "samudra", "samudro", "samundar", "sagar", "storm",
        "wind", "wave", "waves", "rain", "cyclone", "sail", "warning", "alert",
        "mausam", "abhawa", "abohawa", "kadal", "kalavastha", "havamaana",
        "vanilai", "kemon", "safe", "safety",
        "সমুদ্র", "আবহাওয়া", "ঝড়", "ঢেউ", "বাতাস",
        "കടൽ", "കാലാവസ്ഥ", "കാറ്റ്", "തിര",
        "ಸಮುದ್ರ", "ಹವಾಮಾನ", "ಗಾಳಿ", "ಅಲೆ",
        "கடல்", "வானிலை", "காற்று", "அலை"
    )

    private val priceKeywords = setOf(
        "price", "rate", "dam", "daam", "damer", "market", "bazar", "bazaar",
        "koto", "mandi", "vila", "bele", "vilai", "compare", "harbour", "harbor",
        "দাম", "বাজার", "দর", "কত",
        "വില", "മാർക്കറ്റ്", "എത്ര",
        "ಬೆಲೆ", "ಮಾರುಕಟ್ಟೆ", "ಎಷ್ಟು",
        "விலை", "சந்தை", "எவ்வளவு"
    )

    private val catchKeywords = setOf(
        "caught", "catch", "sold", "sell", "sale", "bechlam", "becha", "bikri",
        "dhorechi", "dhorlam", "log", "record", "earn", "earnings", "hisab",
        "hishab", "kg", "kilo", "kilogram", "taka", "rupee", "rupees", "rs",
        "কেজি", "কিলো", "বিক্রি", "ধরেছি", "হিসাব",
        "കിലോ", "വിറ്റു", "പിടിച്ചു",
        "ಕೆಜಿ", "ಮಾರಿದೆ", "ಹಿಡಿದೆ",
        "கிலோ", "விற்றேன்", "பிடித்தேன்"
    )

    private val yesKeywords = setOf(
        "yes", "yeah", "yep", "save", "confirm", "ok", "okay", "sure",
        "haan", "ha", "hyan", "han", "theek", "thik",
        "হ্যাঁ", "হাঁ", "সেভ", "ঠিক",
        "അതെ", "ശരി",
        "ಹೌದು", "ಸರಿ",
        "ஆம்", "சரி"
    )

    private val noKeywords = setOf(
        "no", "nope", "cancel", "stop", "dont", "don't", "na", "nahi", "nahin",
        "না", "বাতিল",
        "വേണ്ട", "അല്ല",
        "ಬೇಡ", "ಇಲ್ಲ",
        "வேண்டாம்", "இல்லை"
    )

    fun parse(
        transcript: String,
        activeLanguage: AppLanguage,
        awaitingConfirmation: Boolean = false
    ): VoiceParseResult {
        val cleaned = normalizeDigits(transcript).trim()
        if (cleaned.length < 2) {
            return VoiceParseResult(
                intent = VoiceIntent.UNKNOWN,
                confidence = ConfidenceLevel.LOW,
                rawTranscript = transcript,
                clarificationHint = "Empty or unclear audio"
            )
        }

        val lower = cleaned.lowercase()
        val tokens = tokenize(lower)

        if (awaitingConfirmation) {
            if (tokens.any { it in yesKeywords }) {
                return VoiceParseResult(
                    intent = VoiceIntent.CONFIRM_YES,
                    confidence = ConfidenceLevel.HIGH,
                    rawTranscript = transcript
                )
            }
            if (tokens.any { it in noKeywords }) {
                return VoiceParseResult(
                    intent = VoiceIntent.CONFIRM_NO,
                    confidence = ConfidenceLevel.HIGH,
                    rawTranscript = transcript
                )
            }
        }

        val harbourId = matchHarbourId(lower, tokens)
        val fishId = matchFishId(lower, tokens)

        val safetyScore = tokens.count { it in safetyKeywords } +
            if (lower.contains("how is the sea") || lower.contains("samudra kemon")) 2 else 0
        val priceScore = tokens.count { it in priceKeywords } +
            if (lower.contains("market price") || lower.contains("dam koto")) 2 else 0
        val catchScore = tokens.count { it in catchKeywords } +
            if (lower.contains("₹") || lower.contains("per kg")) 2 else 0

        // Catch & Earnings logging takes precedence when quantity/price + sell/caught cues exist
        if (catchScore >= 2 || (catchScore >= 1 && (lower.contains("sold") || lower.contains("sell") || lower.contains("caught") || lower.contains("bechlam")))) {
            val (qty, price) = extractQuantityAndPrice(lower)
            if (qty != null && price != null) {
                val resolvedFish = fishId ?: SampleCoastalData.defaultFishForLanguage(activeLanguage).id
                val needsConfirm = fishId == null
                return VoiceParseResult(
                    intent = VoiceIntent.LOG_CATCH,
                    confidence = if (fishId != null) ConfidenceLevel.HIGH else ConfidenceLevel.MEDIUM,
                    rawTranscript = transcript,
                    harbourId = harbourId ?: SampleCoastalData.defaultHarbourForLanguage(activeLanguage).id,
                    fishId = resolvedFish,
                    quantityKg = qty,
                    pricePerKgInr = price,
                    needsConfirmation = true,
                    clarificationHint = if (needsConfirm) "Fish species inferred from region" else null
                )
            }
            return VoiceParseResult(
                intent = VoiceIntent.LOG_CATCH,
                confidence = ConfidenceLevel.LOW,
                rawTranscript = transcript,
                harbourId = harbourId,
                fishId = fishId,
                quantityKg = qty,
                pricePerKgInr = price,
                needsConfirmation = true,
                clarificationHint = "Missing quantity or price per kg"
            )
        }

        if (safetyScore > priceScore && safetyScore > 0) {
            val resolvedHarbour = harbourId ?: SampleCoastalData.defaultHarbourForLanguage(activeLanguage).id
            val confidence = if (harbourId != null) ConfidenceLevel.HIGH else ConfidenceLevel.MEDIUM
            return VoiceParseResult(
                intent = VoiceIntent.SEA_SAFETY,
                confidence = confidence,
                rawTranscript = transcript,
                harbourId = resolvedHarbour,
                needsConfirmation = harbourId == null,
                clarificationHint = if (harbourId == null) "Harbour not heard clearly; using regional default" else null
            )
        }

        if (priceScore > 0 || fishId != null) {
            val resolvedFish = fishId ?: SampleCoastalData.defaultFishForLanguage(activeLanguage).id
            val resolvedHarbour = harbourId ?: SampleCoastalData.defaultHarbourForLanguage(activeLanguage).id
            val confidence = when {
                fishId != null && harbourId != null -> ConfidenceLevel.HIGH
                fishId != null || priceScore >= 2 -> ConfidenceLevel.MEDIUM
                else -> ConfidenceLevel.LOW
            }
            return VoiceParseResult(
                intent = VoiceIntent.FISH_PRICE,
                confidence = confidence,
                rawTranscript = transcript,
                harbourId = resolvedHarbour,
                fishId = resolvedFish,
                needsConfirmation = fishId == null
            )
        }

        if (harbourId != null) {
            return VoiceParseResult(
                intent = VoiceIntent.SEA_SAFETY,
                confidence = ConfidenceLevel.MEDIUM,
                rawTranscript = transcript,
                harbourId = harbourId,
                needsConfirmation = true
            )
        }

        return VoiceParseResult(
            intent = VoiceIntent.UNKNOWN,
            confidence = ConfidenceLevel.LOW,
            rawTranscript = transcript,
            clarificationHint = "Could not identify sea safety, fish price, or catch entry"
        )
    }

    private fun matchHarbourId(lower: String, tokens: List<String>): String? {
        for (harbour in SampleCoastalData.harbours) {
            for (alias in harbour.aliases) {
                if (alias.contains(' ')) {
                    if (lower.contains(alias)) return harbour.id
                } else {
                    if (tokens.any { it == alias || it.startsWith(alias) && it.length <= alias.length + 3 }) {
                        return harbour.id
                    }
                }
            }
        }
        return null
    }

    private fun matchFishId(lower: String, tokens: List<String>): String? {
        for (fish in SampleCoastalData.fishSpecies) {
            for (alias in fish.aliases) {
                if (alias.contains(' ')) {
                    if (lower.contains(alias)) return fish.id
                } else {
                    if (tokens.any { it == alias || (alias.length >= 4 && it.startsWith(alias)) }) {
                        return fish.id
                    }
                }
            }
        }
        return null
    }

    internal fun extractQuantityAndPrice(lower: String): Pair<Double?, Int?> {
        // Look specifically for patterns around kg/kilo and currency/per kg
        val kgRegex = Regex("""(\d+(?:\.\d+)?)\s*(?:kg|kilo|kilogram|kgs|কেজি|কিলো|കിലോ|ಕೆಜಿ|கிலோ)\b""")
        val priceRegex = Regex("""(?:₹|rs\.?|rupees?|for|at|@)\s*(\d+(?:\.\d+)?)|(\d+(?:\.\d+)?)\s*(?:per\s*kg|/|taka|takay|rupees?|rs|টাকা|টাকায়)""")

        val kgMatch = kgRegex.find(lower)
        val qtyFromKg = kgMatch?.groupValues?.getOrNull(1)?.toDoubleOrNull()

        val priceMatches = priceRegex.findAll(lower).mapNotNull { m ->
            val v1 = m.groupValues.getOrNull(1)?.takeIf { it.isNotEmpty() }?.toDoubleOrNull()
            val v2 = m.groupValues.getOrNull(2)?.takeIf { it.isNotEmpty() }?.toDoubleOrNull()
            v1 ?: v2
        }.toList()

        val allNumbers = Regex("""\d+(?:\.\d+)?""").findAll(lower).mapNotNull {
            it.value.toDoubleOrNull()
        }.toList()

        val resolvedQty = qtyFromKg ?: allNumbers.firstOrNull { num ->
            priceMatches.none { kotlin.math.abs(it - num) < 0.001 }
        }
        val resolvedPrice = priceMatches.firstOrNull { num ->
            resolvedQty == null || kotlin.math.abs(num - resolvedQty) > 0.001
        }?.toInt() ?: allNumbers.firstOrNull { num ->
            resolvedQty == null || kotlin.math.abs(num - resolvedQty) > 0.001
        }?.toInt()

        return resolvedQty to resolvedPrice
    }

    private fun tokenize(text: String): List<String> {
        return text
            .replace("₹", " ₹ ")
            .split(Regex("""[\s,?!.;:"'()]+"""))
            .filter { it.isNotBlank() }
    }

    internal fun normalizeDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            val mapped = when (ch) {
                in '০'..'৯' -> ('0' + (ch - '০'))
                in '൦'..'൯' -> ('0' + (ch - '൦'))
                in '೦'..'೯' -> ('0' + (ch - '೦'))
                in '௦'..'௯' -> ('0' + (ch - '௦'))
                else -> ch
            }
            sb.append(mapped)
        }
        return sb.toString()
    }
}
