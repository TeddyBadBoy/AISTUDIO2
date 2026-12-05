package com.bmw.carlauncher.viewmodel

import android.app.Application
import android.speech.tts.TextToSpeech
import android.util.Log
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.bmw.carlauncher.ai.BmwCoPilotService
import com.bmw.carlauncher.ai.CoPilotTurn
import com.bmw.carlauncher.model.CockpitUiState
import com.bmw.carlauncher.model.SpeedUnit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.concurrent.atomic.AtomicLong

private const val TAG = "CoPilotViewModel"

@Immutable
data class CoPilotMessage(
    val id: Long,
    val isUser: Boolean,
    val text: String,
    val timestamp: String
)

sealed interface CoPilotRequestState {
    data object Idle : CoPilotRequestState
    data object Loading : CoPilotRequestState
    data class Streaming(val text: String) : CoPilotRequestState
    data class Success(val text: String) : CoPilotRequestState
    data class Error(val message: String, val retryPrompt: String) : CoPilotRequestState
}

@Immutable
data class CoPilotUiState(
    val messages: List<CoPilotMessage> = emptyList(),
    val requestState: CoPilotRequestState = CoPilotRequestState.Idle,
    val autoSpeakEnabled: Boolean = false,
    val isSpeaking: Boolean = false
)

class CoPilotViewModel(application: Application) : AndroidViewModel(application) {

    private val aiService = BmwCoPilotService()
    private val messageIdCounter = AtomicLong(1L)
    private val conversationHistory = mutableListOf<CoPilotTurn>()

    private val _uiState = MutableStateFlow(CoPilotUiState())
    val uiState: StateFlow<CoPilotUiState> = _uiState.asStateFlow()

    private var activeGenerationJob: Job? = null
    private var textToSpeech: TextToSpeech? = null
    private var ttsReady = false

    init {
        textToSpeech = TextToSpeech(application) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val plLocale = Locale("pl", "PL")
                val result = textToSpeech?.setLanguage(plLocale)
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    textToSpeech?.setLanguage(Locale.getDefault())
                }
                ttsReady = true
            }
        }
    }

    fun sendPrompt(
        rawPrompt: String,
        cockpitState: CockpitUiState
    ) {
        val cleanPrompt = rawPrompt.trim()
        if (cleanPrompt.isEmpty()) return

        activeGenerationJob?.cancel()
        stopSpeaking()

        val userMsg = CoPilotMessage(
            id = messageIdCounter.getAndIncrement(),
            isUser = true,
            text = cleanPrompt,
            timestamp = cockpitState.timeText
        )

        val historySnapshot = conversationHistory.toList()
        val promptWithTelemetry = buildTelemetryAwarePrompt(cleanPrompt, cockpitState)

        _uiState.update { current ->
            current.copy(
                messages = current.messages + userMsg,
                requestState = CoPilotRequestState.Loading
            )
        }

        activeGenerationJob = viewModelScope.launch {
            try {
                val replyText = aiService.sendMessageStream(
                    history = historySnapshot,
                    promptWithContext = promptWithTelemetry,
                    onAttemptStarted = {
                        _uiState.update { it.copy(requestState = CoPilotRequestState.Loading) }
                    },
                    onChunk = { accumulated ->
                        _uiState.update { it.copy(requestState = CoPilotRequestState.Streaming(accumulated)) }
                    }
                )

                if (replyText.isNotBlank()) {
                    conversationHistory.add(CoPilotTurn(isUser = true, text = cleanPrompt))
                    conversationHistory.add(CoPilotTurn(isUser = false, text = replyText))
                    val assistantMsg = CoPilotMessage(
                        id = messageIdCounter.getAndIncrement(),
                        isUser = false,
                        text = replyText,
                        timestamp = cockpitState.timeText
                    )
                    _uiState.update { current ->
                        current.copy(
                            messages = current.messages + assistantMsg,
                            requestState = CoPilotRequestState.Success(replyText)
                        )
                    }
                    if (_uiState.value.autoSpeakEnabled) {
                        speakText(replyText)
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            requestState = CoPilotRequestState.Error(
                                message = "Model zwrócił pustą odpowiedź. Spróbuj ponownie.",
                                retryPrompt = cleanPrompt
                            )
                        )
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Gemini Co-Pilot generation timed out after fallback attempt", e)
                _uiState.update {
                    it.copy(
                        requestState = CoPilotRequestState.Error(
                            message = "Przekroczono czas odpowiedzi Gemini. Sprawdź połączenie i spróbuj ponownie.",
                            retryPrompt = cleanPrompt
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gemini Co-Pilot generation failed", e)
                _uiState.update {
                    it.copy(
                        requestState = CoPilotRequestState.Error(
                            message = e.localizedMessage ?: "Błąd połączenia z Gemini AI.",
                            retryPrompt = cleanPrompt
                        )
                    )
                }
            }
        }
    }

    fun retryLastFailed(cockpitState: CockpitUiState) {
        val errorState = _uiState.value.requestState as? CoPilotRequestState.Error ?: return
        sendPrompt(errorState.retryPrompt, cockpitState)
    }

    fun clearConversation() {
        activeGenerationJob?.cancel()
        stopSpeaking()
        conversationHistory.clear()
        _uiState.update {
            it.copy(
                messages = emptyList(),
                requestState = CoPilotRequestState.Idle
            )
        }
    }

    fun toggleAutoSpeak() {
        val next = !_uiState.value.autoSpeakEnabled
        if (!next) {
            stopSpeaking()
        }
        _uiState.update { it.copy(autoSpeakEnabled = next) }
    }

    fun speakMessage(text: String) {
        if (_uiState.value.isSpeaking) {
            stopSpeaking()
        } else {
            speakText(text)
        }
    }

    private fun speakText(text: String) {
        if (!ttsReady) return
        val sanitized = text.replace("*", "").replace("#", "").trim()
        if (sanitized.isEmpty()) return
        textToSpeech?.speak(sanitized, TextToSpeech.QUEUE_FLUSH, null, "bmw_copilot_utterance")
        _uiState.update { it.copy(isSpeaking = true) }
    }

    fun stopSpeaking() {
        textToSpeech?.stop()
        _uiState.update { it.copy(isSpeaking = false) }
    }

    private fun buildTelemetryAwarePrompt(userPrompt: String, state: CockpitUiState): String {
        val unitLabel = if (state.settings.speedUnit == SpeedUnit.KMH) "km/h" else "mph"
        val distUnit = if (state.settings.speedUnit == SpeedUnit.KMH) "km" else "mi"
        val speed = state.gps.displaySpeed(state.settings.speedUnit)
        val tripDist = String.format(Locale.US, "%.1f", state.gps.displayTripDistance(state.settings.speedUnit))
        val targetDist = String.format(Locale.US, "%.0f", state.targetDistanceDisplay())
        val avgSpeed = String.format(Locale.US, "%.0f", state.averageMovingSpeedKmh() * state.settings.speedUnit.factorFromKmh)
        val weatherInfo = state.weather.temperatureC?.let { temp ->
            val cond = state.weather.conditionLabel.ifBlank { "brak opisu" }
            val wind = state.weather.windSpeedKmh?.let { String.format(Locale.US, ", wiatr %.0f km/h", it) } ?: ""
            String.format(Locale.US, "%.1f°C (%s%s)", temp, cond, wind)
        } ?: "brak danych pogodowych"
        val coords = if (state.gps.latitude != null && state.gps.longitude != null) {
            String.format(Locale.US, "%.4f, %.4f", state.gps.latitude, state.gps.longitude)
        } else {
            "brak fixa GPS"
        }

        return buildString {
            appendLine("[KONTEKST KOKPITU BMW X3 F25]")
            appendLine("Godzina: ${state.timeText}, Tryb: ${state.settings.driveMode.name}")
            appendLine("Prędkość: $speed $unitLabel, Śr. prędkość: $avgSpeed $unitLabel")
            appendLine("Przejechano: $tripDist $distUnit / Cel: $targetDist $distUnit")
            appendLine("GPS: $coords, Pogoda: $weatherInfo")
            appendLine("Bateria tabletu: ${state.device.batteryPercent}% (${if (state.device.isCharging) "ładowanie" else "bateria"})")
            appendLine("[PYTANIE KIEROWCY]")
            append(userPrompt)
        }
    }

    override fun onCleared() {
        super.onCleared()
        activeGenerationJob?.cancel()
        textToSpeech?.stop()
        textToSpeech?.shutdown()
        textToSpeech = null
    }
}
