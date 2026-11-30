package com.jaalbol.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import com.jaalbol.app.ui.HomeScreen
import com.jaalbol.app.ui.JaalBolViewModel
import com.jaalbol.app.ui.OnboardingScreen
import com.jaalbol.app.ui.theme.JaalBolTheme

class MainActivity : ComponentActivity() {

    private val viewModel: JaalBolViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            JaalBolTheme {
                val uiState by viewModel.uiState.collectAsState()
                val catchEntries by viewModel.catchEntries.collectAsState()
                val isListening by viewModel.voiceController.isListening.collectAsState()
                val isSpeaking by viewModel.voiceController.isSpeaking.collectAsState()
                val partialTranscript by viewModel.voiceController.partialTranscript.collectAsState()

                val audioPermissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestPermission()
                ) { granted ->
                    if (granted) {
                        viewModel.startVoiceQuery()
                    }
                }

                if (!uiState.onboardingComplete) {
                    OnboardingScreen(
                        onSelectLanguage = { lang ->
                            viewModel.selectLanguage(lang, fromOnboarding = true)
                        }
                    )
                } else {
                    HomeScreen(
                        state = uiState,
                        catchEntries = catchEntries,
                        isListening = isListening,
                        isSpeaking = isSpeaking,
                        partialTranscript = partialTranscript,
                        onMicClick = {
                            if (isListening) {
                                viewModel.stopVoiceQuery()
                            } else {
                                val hasMic = ContextCompat.checkSelfPermission(
                                    this,
                                    Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                                if (hasMic) {
                                    viewModel.startVoiceQuery()
                                } else {
                                    audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            }
                        },
                        onOpenModule = viewModel::openModule,
                        onOpenLanguagePicker = viewModel::openLanguagePicker,
                        onSelectLanguage = { lang ->
                            viewModel.selectLanguage(lang, fromOnboarding = false)
                        },
                        onToggleOffline = viewModel::toggleSimulatedOffline,
                        onSampleQuery = viewModel::handleTranscript,
                        onReplayVoice = viewModel::replayCurrentResponse,
                        onDismissCard = viewModel::dismissResponseCard,
                        onConfirmCatch = viewModel::confirmAndSavePendingCatch,
                        onCancelCatch = viewModel::cancelPendingCatch,
                        onSyncEntries = viewModel::syncPendingEntries,
                        onDeleteEntry = viewModel::deleteEntry
                    )
                }
            }
        }
    }
}
