package com.example.voice

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.util.Log
import com.example.data.model.LanguageMode
import com.example.data.model.VoiceSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Locale
import java.util.UUID

private const val TAG = "RadhaVoiceEngine"

data class VoiceInfo(
    val name: String,
    val displayLabel: String,
    val localeTag: String,
    val isHindiOrIndian: Boolean
)

data class VoiceEngineState(
    val ttsReady: Boolean = false,
    val isSpeaking: Boolean = false,
    val isListening: Boolean = false,
    val rmsNormalized: Float = 0f,
    val partialTranscript: String = "",
    val activeVoiceName: String = "System Default",
    val availableVoices: List<VoiceInfo> = emptyList(),
    val lastError: String? = null
)

class RadhaVoiceEngine(
    private val context: Context,
    private val onSpeechResult: (String) -> Unit
) : TextToSpeech.OnInitListener {

    private val mainHandler = Handler(Looper.getMainLooper())
    private var tts: TextToSpeech? = null
    private var speechRecognizer: SpeechRecognizer? = null
    private var voiceMap: Map<String, Voice> = emptyMap()

    private val _state = MutableStateFlow(VoiceEngineState())
    val state: StateFlow<VoiceEngineState> = _state.asStateFlow()

    init {
        try {
            tts = TextToSpeech(context.applicationContext, this)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize TextToSpeech", e)
            _state.update { it.copy(lastError = "Voice engine unavailable on this device.") }
        }
    }

    override fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS) {
            Log.e(TAG, "TTS init failed with status=$status")
            _state.update {
                it.copy(
                    ttsReady = false,
                    lastError = "Voice playback initialization failed."
                )
            }
            return
        }

        val engine = tts ?: return
        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                mainHandler.post {
                    _state.update { it.copy(isSpeaking = true, lastError = null) }
                }
            }

            override fun onDone(utteranceId: String?) {
                if (utteranceId?.endsWith("_end") == true) {
                    mainHandler.post {
                        _state.update { it.copy(isSpeaking = false, rmsNormalized = 0f) }
                    }
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                mainHandler.post {
                    _state.update { it.copy(isSpeaking = false, rmsNormalized = 0f) }
                }
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                mainHandler.post {
                    _state.update { it.copy(isSpeaking = false, rmsNormalized = 0f) }
                }
            }
        })

        val voices = try {
            engine.voices?.toList().orEmpty()
        } catch (e: Exception) {
            Log.w(TAG, "Could not enumerate voices", e)
            emptyList()
        }

        val sortedVoices = voices.sortedWith(
            compareByDescending<Voice> { isIndianVoice(it) }
                .thenByDescending { it.locale.language == "hi" }
                .thenByDescending { isLikelyFemale(it) }
                .thenBy { it.name }
        )

        voiceMap = sortedVoices.associateBy { it.name }
        val voiceInfos = sortedVoices.take(24).map { v ->
            val localeTag = v.locale.toLanguageTag()
            val langName = v.locale.displayLanguage.ifBlank { localeTag }
            val tagSuffix = if (isLikelyFemale(v)) " • F" else ""
            VoiceInfo(
                name = v.name,
                displayLabel = "${langName} (${v.locale.country.ifBlank { "Global" }})$tagSuffix",
                localeTag = localeTag,
                isHindiOrIndian = isIndianVoice(v)
            )
        }

        val bestDefault = selectBestVoice(sortedVoices, LanguageMode.BHOJPURI, preferredName = null)
        if (bestDefault != null) {
            engine.voice = bestDefault
        } else {
            val hindi = Locale.Builder().setLanguage("hi").setRegion("IN").build()
            engine.setLanguage(hindi)
        }

        _state.update {
            it.copy(
                ttsReady = true,
                availableVoices = voiceInfos,
                activeVoiceName = bestDefault?.let { v ->
                    "${v.locale.displayLanguage} (${v.locale.country})"
                } ?: "Hindi / Default"
            )
        }
    }

    private fun isIndianVoice(voice: Voice): Boolean {
        val lang = voice.locale.language.lowercase()
        val country = voice.locale.country.lowercase()
        return country == "in" || lang == "hi" || lang == "bho" || lang == "mr" || lang == "bn"
    }

    private fun isLikelyFemale(voice: Voice): Boolean {
        val name = voice.name.lowercase()
        return name.contains("female") ||
            name.contains("hia") ||
            name.contains("hic") ||
            name.contains("hie") ||
            name.contains("ena") ||
            name.contains("end") ||
            name.contains("sfg") ||
            name.contains("woman") ||
            (name.contains("in") && !name.contains("male") && !name.contains("hid"))
    }

    private fun selectBestVoice(
        voices: Collection<Voice>,
        language: LanguageMode,
        preferredName: String?
    ): Voice? {
        if (!preferredName.isNullOrBlank()) {
            voiceMap[preferredName]?.let { return it }
        }
        return when (language) {
            LanguageMode.ENGLISH -> voices.firstOrNull {
                it.locale.language == "en" && it.locale.country == "IN" && isLikelyFemale(it)
            } ?: voices.firstOrNull {
                it.locale.language == "en" && isLikelyFemale(it)
            } ?: voices.firstOrNull { it.locale.language == "en" }

            LanguageMode.BHOJPURI, LanguageMode.HINDI, LanguageMode.MIXED -> voices.firstOrNull {
                it.locale.language == "bho"
            } ?: voices.firstOrNull {
                it.locale.language == "hi" && isLikelyFemale(it)
            } ?: voices.firstOrNull {
                it.locale.language == "hi"
            } ?: voices.firstOrNull {
                it.locale.country == "IN" && isLikelyFemale(it)
            }
        } ?: voices.firstOrNull()
    }

    fun speak(
        text: String,
        settings: VoiceSettings,
        language: LanguageMode
    ) {
        val cleanText = text
            .replace("*", "")
            .replace("#", "")
            .replace("_", "")
            .trim()
        if (cleanText.isEmpty()) return

        mainHandler.post {
            val engine = tts
            if (engine == null || !_state.value.ttsReady) {
                _state.update { it.copy(lastError = "Voice playback is still warming up.") }
                return@post
            }

            stopSpeakingInternal()

            val chosen = selectBestVoice(voiceMap.values, language, settings.preferredVoiceName)
            if (chosen != null) {
                engine.voice = chosen
                _state.update {
                    it.copy(
                        activeVoiceName = "${chosen.locale.displayLanguage} (${chosen.locale.country.ifBlank { "Global" }})"
                    )
                }
            }

            // Apply cinematic deep tone and pacing; bass boost slightly deepens perceived weight
            val bassPitchShift = settings.bassBoost * 0.12f
            val finalPitch = (settings.pitch - bassPitchShift).coerceIn(0.55f, 1.45f)
            val reverbRateSlowdown = settings.reverbLevel * 0.06f
            val finalRate = (settings.speechRate - reverbRateSlowdown).coerceIn(0.60f, 1.45f)

            engine.setPitch(finalPitch)
            engine.setSpeechRate(finalRate)

            val baseId = UUID.randomUUID().toString()
            val volume = (0.85f + settings.bassBoost * 0.15f).coerceIn(0.75f, 1.0f)
            val params = Bundle().apply {
                putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, volume)
            }

            val chunks = if (settings.dramaticPause) {
                splitForDrama(cleanText)
            } else {
                listOf(cleanText)
            }

            chunks.forEachIndexed { index, chunk ->
                val isLast = index == chunks.lastIndex
                val utteranceId = if (isLast) "${baseId}_end" else "${baseId}_$index"
                val mode = if (index == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
                engine.speak(chunk, mode, params, utteranceId)

                if (!isLast && settings.dramaticPause) {
                    val pauseMs = (240L + (settings.reverbLevel * 320L).toLong())
                    engine.playSilentUtterance(
                        pauseMs,
                        TextToSpeech.QUEUE_ADD,
                        "${baseId}_pause_$index"
                    )
                }
            }
            _state.update { it.copy(isSpeaking = true, lastError = null) }
        }
    }

    private fun splitForDrama(text: String): List<String> {
        val parts = text
            .split(Regex("(?<=[।!?\\.])\\s+"))
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        return if (parts.isEmpty()) listOf(text) else parts
    }

    fun stopSpeaking() {
        mainHandler.post { stopSpeakingInternal() }
    }

    private fun stopSpeakingInternal() {
        try {
            tts?.stop()
        } catch (e: Exception) {
            Log.w(TAG, "Error stopping TTS", e)
        }
        _state.update { it.copy(isSpeaking = false, rmsNormalized = 0f) }
    }

    fun startListening(language: LanguageMode) {
        mainHandler.post {
            stopSpeakingInternal()
            if (!SpeechRecognizer.isRecognitionAvailable(context)) {
                _state.update {
                    it.copy(
                        isListening = false,
                        lastError = "Speech recognition service is not installed on this device."
                    )
                }
                return@post
            }

            try {
                if (speechRecognizer == null) {
                    speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).also {
                        it.setRecognitionListener(buildRecognitionListener())
                    }
                }
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(
                        RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                        RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                    )
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, language.speechLocale)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, language.speechLocale)
                    putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                    putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
                }
                _state.update {
                    it.copy(isListening = true, partialTranscript = "", lastError = null)
                }
                speechRecognizer?.startListening(intent)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to start listening", e)
                _state.update {
                    it.copy(
                        isListening = false,
                        lastError = "Could not open microphone: ${e.localizedMessage ?: "unknown error"}"
                    )
                }
            }
        }
    }

    fun stopListening() {
        mainHandler.post {
            try {
                speechRecognizer?.stopListening()
            } catch (e: Exception) {
                Log.w(TAG, "Error stopping listener", e)
            }
            _state.update { it.copy(isListening = false, rmsNormalized = 0f) }
        }
    }

    fun clearError() {
        _state.update { it.copy(lastError = null) }
    }

    private fun buildRecognitionListener() = object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) {
            _state.update { it.copy(isListening = true, lastError = null) }
        }

        override fun onBeginningOfSpeech() = Unit

        override fun onRmsChanged(rmsdB: Float) {
            val normalized = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
            _state.update { it.copy(rmsNormalized = normalized) }
        }

        override fun onBufferReceived(buffer: ByteArray?) = Unit

        override fun onEndOfSpeech() {
            _state.update { it.copy(isListening = false, rmsNormalized = 0f) }
        }

        override fun onError(error: Int) {
            val msg = when (error) {
                SpeechRecognizer.ERROR_NO_MATCH -> "Didn't catch that, मालिक. Try speaking again."
                SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No voice heard. Tap mic and speak."
                SpeechRecognizer.ERROR_AUDIO -> "Audio recording issue."
                SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission is required."
                SpeechRecognizer.ERROR_NETWORK,
                SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Network required for speech recognition."
                SpeechRecognizer.ERROR_CLIENT -> null
                else -> "Voice recognition interrupted (code $error)."
            }
            _state.update {
                it.copy(isListening = false, rmsNormalized = 0f, lastError = msg)
            }
        }

        override fun onResults(results: Bundle?) {
            val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            val best = matches?.firstOrNull()?.trim().orEmpty()
            _state.update {
                it.copy(isListening = false, partialTranscript = "", rmsNormalized = 0f)
            }
            if (best.isNotEmpty()) {
                onSpeechResult(best)
            }
        }

        override fun onPartialResults(partialResults: Bundle?) {
            val partial = partialResults
                ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                ?.firstOrNull()
                .orEmpty()
            if (partial.isNotEmpty()) {
                _state.update { it.copy(partialTranscript = partial) }
            }
        }

        override fun onEvent(eventType: Int, params: Bundle?) = Unit
    }

    fun release() {
        mainHandler.post {
            try {
                speechRecognizer?.destroy()
                speechRecognizer = null
            } catch (e: Exception) {
                Log.w(TAG, "Error destroying SpeechRecognizer", e)
            }
            try {
                tts?.stop()
                tts?.shutdown()
                tts = null
            } catch (e: Exception) {
                Log.w(TAG, "Error shutting down TTS", e)
            }
        }
    }
}
