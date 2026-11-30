package com.jaalbol.app.ui

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.jaalbol.app.JaalBolApplication
import com.jaalbol.app.data.SampleCoastalData
import com.jaalbol.app.data.local.CatchEntryEntity
import com.jaalbol.app.model.AppLanguage
import com.jaalbol.app.model.AppModule
import com.jaalbol.app.model.AssistantResponseCard
import com.jaalbol.app.model.CatchDraft
import com.jaalbol.app.model.ConfidenceLevel
import com.jaalbol.app.model.VoiceIntent
import com.jaalbol.app.voice.AndroidVoiceController
import com.jaalbol.app.voice.LocalizedResponder
import com.jaalbol.app.voice.VoiceIntentParser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class JaalBolUiState(
    val onboardingComplete: Boolean = false,
    val selectedLanguage: AppLanguage = AppLanguage.BENGALI,
    val activeModule: AppModule = AppModule.HOME,
    val isOffline: Boolean = false,
    val simulatedOffline: Boolean = false,
    val lastHeardText: String = "",
    val responseCard: AssistantResponseCard? = null,
    val pendingCatchDraft: CatchDraft? = null,
    val showLanguagePicker: Boolean = false
)

class JaalBolViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("jaal_bol_prefs", Context.MODE_PRIVATE)
    private val catchDao = (application as JaalBolApplication).database.catchDao()
    val voiceController = AndroidVoiceController(application)

    private val _uiState = MutableStateFlow(loadInitialState())
    val uiState: StateFlow<JaalBolUiState> = _uiState.asStateFlow()

    val catchEntries: StateFlow<List<CatchEntryEntity>> = catchDao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val connectivityManager =
        application.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            updateNetworkOfflineState(isSystemOffline = false)
        }

        override fun onLost(network: Network) {
            updateNetworkOfflineState(isSystemOffline = !hasActiveInternet())
        }
    }

    init {
        updateNetworkOfflineState(isSystemOffline = !hasActiveInternet())
        runCatching {
            val request = NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build()
            connectivityManager.registerNetworkCallback(request, networkCallback)
        }
    }

    private fun loadInitialState(): JaalBolUiState {
        val savedCode = prefs.getString("language_code", AppLanguage.BENGALI.code)
        val lang = AppLanguage.entries.firstOrNull { it.code == savedCode } ?: AppLanguage.BENGALI
        val done = prefs.getBoolean("onboarding_done", false)
        return JaalBolUiState(
            onboardingComplete = done,
            selectedLanguage = lang
        )
    }

    private fun hasActiveInternet(): Boolean {
        val activeNetwork = connectivityManager.activeNetwork ?: return false
        val caps = connectivityManager.getNetworkCapabilities(activeNetwork) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    private fun updateNetworkOfflineState(isSystemOffline: Boolean) {
        val effectiveOffline = isSystemOffline || _uiState.value.simulatedOffline
        _uiState.value = _uiState.value.copy(isOffline = effectiveOffline)
    }

    fun selectLanguage(language: AppLanguage, fromOnboarding: Boolean = false) {
        prefs.edit()
            .putString("language_code", language.code)
            .putBoolean("onboarding_done", true)
            .apply()

        _uiState.value = _uiState.value.copy(
            selectedLanguage = language,
            onboardingComplete = true,
            showLanguagePicker = false
        )

        if (fromOnboarding) {
            val greeting = LocalizedResponder.welcomeGreeting(language)
            _uiState.value = _uiState.value.copy(
                responseCard = AssistantResponseCard.InfoCard(
                    title = "Jaal Bol • ${language.nativeName}",
                    body = greeting
                )
            )
            voiceController.speak(greeting, language)
        }
    }

    fun openLanguagePicker(show: Boolean) {
        _uiState.value = _uiState.value.copy(showLanguagePicker = show)
    }

    fun openModule(module: AppModule) {
        _uiState.value = _uiState.value.copy(activeModule = module)
    }

    fun toggleSimulatedOffline() {
        val nextSim = !_uiState.value.simulatedOffline
        val effectiveOffline = nextSim || !hasActiveInternet()
        _uiState.value = _uiState.value.copy(
            simulatedOffline = nextSim,
            isOffline = effectiveOffline
        )
    }

    fun dismissResponseCard() {
        _uiState.value = _uiState.value.copy(
            responseCard = null,
            pendingCatchDraft = null
        )
    }

    fun replayCurrentResponse() {
        val lang = _uiState.value.selectedLanguage
        val text = when (val card = _uiState.value.responseCard) {
            is AssistantResponseCard.SafetyCard -> card.spokenMessage
            is AssistantResponseCard.PriceCard -> card.spokenMessage
            is AssistantResponseCard.CatchConfirmCard -> card.spokenMessage
            is AssistantResponseCard.InfoCard -> card.body
            null -> LocalizedResponder.welcomeGreeting(lang)
        }
        voiceController.speak(text, lang)
    }

    fun startVoiceQuery() {
        val state = _uiState.value
        voiceController.startListening(
            language = state.selectedLanguage,
            preferOffline = state.isOffline,
            onFinalResult = { transcript ->
                handleTranscript(transcript)
            },
            onFailure = { errorMessage ->
                _uiState.value = _uiState.value.copy(
                    responseCard = AssistantResponseCard.InfoCard(
                        title = "Voice Input",
                        body = errorMessage,
                        isWarning = true
                    )
                )
            }
        )
    }

    fun stopVoiceQuery() {
        voiceController.stopListening()
    }

    fun handleTranscript(transcript: String) {
        val state = _uiState.value
        val language = state.selectedLanguage
        val awaitingConfirm = state.pendingCatchDraft != null

        _uiState.value = state.copy(lastHeardText = transcript)

        val parsed = VoiceIntentParser.parse(
            transcript = transcript,
            activeLanguage = language,
            awaitingConfirmation = awaitingConfirm
        )

        when (parsed.intent) {
            VoiceIntent.CONFIRM_YES -> {
                confirmAndSavePendingCatch()
                return
            }

            VoiceIntent.CONFIRM_NO -> {
                cancelPendingCatch()
                return
            }

            VoiceIntent.UNKNOWN -> {
                val repeatText = LocalizedResponder.repeatPrompt(language)
                _uiState.value = _uiState.value.copy(
                    responseCard = AssistantResponseCard.InfoCard(
                        title = "Please Repeat",
                        body = "$repeatText\n\nHeard: \"$transcript\"",
                        isWarning = true
                    )
                )
                voiceController.speak(repeatText, language)
                return
            }

            VoiceIntent.SEA_SAFETY -> {
                val harbourId = parsed.harbourId
                    ?: SampleCoastalData.defaultHarbourForLanguage(language).id
                val harbourName = SampleCoastalData.findHarbourById(harbourId)?.name ?: "Selected Harbour"
                val weather = SampleCoastalData.getWeather(harbourId)
                val spoken = LocalizedResponder.safetyResponse(language, weather, harbourName)

                _uiState.value = _uiState.value.copy(
                    activeModule = AppModule.SAFETY,
                    pendingCatchDraft = null,
                    responseCard = AssistantResponseCard.SafetyCard(
                        weather = weather,
                        requestedHarbourName = harbourName,
                        spokenMessage = spoken
                    )
                )
                voiceController.speak(spoken, language)
            }

            VoiceIntent.FISH_PRICE -> {
                val fishId = parsed.fishId ?: SampleCoastalData.defaultFishForLanguage(language).id
                val harbourId = parsed.harbourId ?: SampleCoastalData.defaultHarbourForLanguage(language).id
                val comparison = SampleCoastalData.comparePrices(fishId, harbourId)
                val spoken = LocalizedResponder.priceResponse(language, comparison)

                _uiState.value = _uiState.value.copy(
                    activeModule = AppModule.PRICES,
                    pendingCatchDraft = null,
                    responseCard = AssistantResponseCard.PriceCard(
                        comparison = comparison,
                        spokenMessage = spoken
                    )
                )
                voiceController.speak(spoken, language)
            }

            VoiceIntent.LOG_CATCH -> {
                val qty = parsed.quantityKg
                val price = parsed.pricePerKgInr
                if (qty == null || price == null || parsed.confidence == ConfidenceLevel.LOW) {
                    val clarify = LocalizedResponder.repeatPrompt(language)
                    _uiState.value = _uiState.value.copy(
                        activeModule = AppModule.EARNINGS,
                        responseCard = AssistantResponseCard.InfoCard(
                            title = "Confirm Catch Details",
                            body = "$clarify\nExample: \"I caught 20 kg of Hilsa and sold it for ₹600 per kg\"",
                            isWarning = true
                        )
                    )
                    voiceController.speak(clarify, language)
                    return
                }

                val fishName = SampleCoastalData.findFishById(parsed.fishId)?.displayName
                    ?: SampleCoastalData.defaultFishForLanguage(language).displayName
                val harbourName = SampleCoastalData.findHarbourById(parsed.harbourId)?.name
                    ?: SampleCoastalData.defaultHarbourForLanguage(language).name
                val totalInr = kotlin.math.round(qty * price).toInt()
                val draft = CatchDraft(
                    fishName = fishName,
                    quantityKg = qty,
                    pricePerKgInr = price,
                    totalInr = totalInr,
                    harbourName = harbourName,
                    rawTranscript = transcript
                )
                val confirmSpeech = LocalizedResponder.catchConfirmPrompt(language, draft)

                _uiState.value = _uiState.value.copy(
                    activeModule = AppModule.EARNINGS,
                    pendingCatchDraft = draft,
                    responseCard = AssistantResponseCard.CatchConfirmCard(
                        draft = draft,
                        spokenMessage = confirmSpeech
                    )
                )
                voiceController.speak(confirmSpeech, language)
            }
        }
    }

    fun confirmAndSavePendingCatch() {
        val draft = _uiState.value.pendingCatchDraft ?: return
        val language = _uiState.value.selectedLanguage
        val isOffline = _uiState.value.isOffline

        viewModelScope.launch {
            catchDao.insert(
                CatchEntryEntity(
                    fishName = draft.fishName,
                    quantityKg = draft.quantityKg,
                    pricePerKgInr = draft.pricePerKgInr,
                    totalInr = draft.totalInr,
                    harbourName = draft.harbourName,
                    spokenTranscript = draft.rawTranscript,
                    isSynced = !isOffline
                )
            )
            val savedMsg = LocalizedResponder.savedMessage(language, draft.totalInr, isOffline)
            _uiState.value = _uiState.value.copy(
                pendingCatchDraft = null,
                responseCard = AssistantResponseCard.InfoCard(
                    title = if (isOffline) "Saved Offline (Pending Sync)" else "Catch Saved",
                    body = savedMsg
                )
            )
            voiceController.speak(savedMsg, language)
        }
    }

    fun cancelPendingCatch() {
        _uiState.value = _uiState.value.copy(
            pendingCatchDraft = null,
            responseCard = AssistantResponseCard.InfoCard(
                title = "Cancelled",
                body = "Entry was not saved. Tap the microphone to speak again."
            )
        )
    }

    fun syncPendingEntries() {
        if (_uiState.value.isOffline) {
            _uiState.value = _uiState.value.copy(
                responseCard = AssistantResponseCard.InfoCard(
                    title = "No Network",
                    body = "Still offline. Saved entries stay safe on your phone until signal returns.",
                    isWarning = true
                )
            )
            return
        }
        viewModelScope.launch {
            val count = catchDao.markAllSynced()
            _uiState.value = _uiState.value.copy(
                responseCard = AssistantResponseCard.InfoCard(
                    title = "Sync Complete",
                    body = if (count > 0) "Synced $count offline catch entries." else "All entries are already synced."
                )
            )
        }
    }

    fun deleteEntry(id: Long) {
        viewModelScope.launch {
            catchDao.deleteById(id)
        }
    }

    override fun onCleared() {
        super.onCleared()
        runCatching { connectivityManager.unregisterNetworkCallback(networkCallback) }
        voiceController.release()
    }
}
