package com.jaalbol.app.model

enum class AppLanguage(
    val code: String,
    val localeTag: String,
    val nativeName: String,
    val englishName: String,
    val regionHint: String
) {
    BENGALI("bn", "bn-IN", "বাংলা", "Bengali", "Digha • Sundarbans • Hooghly"),
    MALAYALAM("ml", "ml-IN", "മലയാളം", "Malayalam", "Kochi • Neendakara • Kozhikode"),
    KANNADA("kn", "kn-IN", "ಕನ್ನಡ", "Kannada", "Malpe • Mangaluru • Karwar"),
    TAMIL("ta", "ta-IN", "தமிழ்", "Tamil", "Rameswaram • Nagapattinam • Chennai"),
    ENGLISH("en", "en-IN", "English", "English", "All Coastal Harbours")
}

enum class SafetyLevel {
    SAFE,
    CAUTION,
    DO_NOT_SAIL,
    UNAVAILABLE
}

data class HarbourInfo(
    val id: String,
    val name: String,
    val state: String,
    val aliases: List<String>,
    val nearbyHarbourIds: List<String>
)

data class HarbourWeather(
    val harbourId: String,
    val harbourName: String,
    val state: String,
    val windSpeedKmh: Int,
    val waveHeightMeters: Double,
    val rainfallMm: Int,
    val safetyLevel: SafetyLevel,
    val warningNote: String,
    val updatedAtLabel: String,
    val isCached: Boolean = true
)

data class FishSpecies(
    val id: String,
    val displayName: String,
    val aliases: List<String>
)

data class FishPriceQuote(
    val fishId: String,
    val fishName: String,
    val harbourId: String,
    val harbourName: String,
    val pricePerKgInr: Int,
    val updatedAtLabel: String
)

data class PriceComparisonResult(
    val fishName: String,
    val primaryQuote: FishPriceQuote?,
    val bestNearbyQuote: FishPriceQuote?,
    val allQuotes: List<FishPriceQuote>
)

data class CatchDraft(
    val fishName: String,
    val quantityKg: Double,
    val pricePerKgInr: Int,
    val totalInr: Int,
    val harbourName: String,
    val rawTranscript: String
)

enum class VoiceIntent {
    SEA_SAFETY,
    FISH_PRICE,
    LOG_CATCH,
    CONFIRM_YES,
    CONFIRM_NO,
    UNKNOWN
}

enum class ConfidenceLevel {
    HIGH,
    MEDIUM,
    LOW
}

data class VoiceParseResult(
    val intent: VoiceIntent,
    val confidence: ConfidenceLevel,
    val rawTranscript: String,
    val harbourId: String? = null,
    val fishId: String? = null,
    val quantityKg: Double? = null,
    val pricePerKgInr: Int? = null,
    val needsConfirmation: Boolean = false,
    val clarificationHint: String? = null
)

enum class AppModule {
    HOME,
    SAFETY,
    PRICES,
    EARNINGS
}

sealed interface AssistantResponseCard {
    data class SafetyCard(
        val weather: HarbourWeather?,
        val requestedHarbourName: String,
        val spokenMessage: String
    ) : AssistantResponseCard

    data class PriceCard(
        val comparison: PriceComparisonResult,
        val spokenMessage: String
    ) : AssistantResponseCard

    data class CatchConfirmCard(
        val draft: CatchDraft,
        val spokenMessage: String
    ) : AssistantResponseCard

    data class InfoCard(
        val title: String,
        val body: String,
        val isWarning: Boolean = false
    ) : AssistantResponseCard
}
