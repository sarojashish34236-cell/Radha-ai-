package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.RadhaAiService
import com.example.data.db.ChatMessageEntity
import com.example.data.db.CustomCommandEntity
import com.example.data.db.RadhaDatabase
import com.example.data.db.RadhaRepository
import com.example.data.model.AiGenerationState
import com.example.data.model.BuiltInDialogues
import com.example.data.model.CommandActionType
import com.example.data.model.LanguageMode
import com.example.data.model.RadhaMode
import com.example.data.model.SignatureDialogue
import com.example.data.model.VoiceEffectPreset
import com.example.data.model.VoiceSettings
import com.example.voice.RadhaVoiceEngine
import com.example.voice.VoiceEngineState
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "RadhaViewModel"
private const val PREFS_NAME = "radha_ai_prefs"
private const val KEY_MODE = "active_mode"
private const val KEY_LANGUAGE = "active_language"
private const val KEY_FX_PRESET = "fx_preset"
private const val KEY_PITCH = "fx_pitch"
private const val KEY_RATE = "fx_rate"
private const val KEY_BASS = "fx_bass"
private const val KEY_REVERB = "fx_reverb"
private const val KEY_PAUSE = "fx_pause"
private const val KEY_AUTO_SPEAK = "fx_auto_speak"
private const val KEY_VOICE_NAME = "fx_voice_name"

data class RadhaControlState(
    val activeMode: RadhaMode = RadhaMode.VILLAIN,
    val activeLanguage: LanguageMode = LanguageMode.BHOJPURI,
    val voiceSettings: VoiceSettings = VoiceSettings(),
    val aiState: AiGenerationState = AiGenerationState.Idle,
    val freshDialogueLoading: Boolean = false,
    val freshDialogueError: String? = null,
    val dynamicDialogues: List<SignatureDialogue> = BuiltInDialogues,
    val lastTriggeredCommand: String? = null,
    val statusBanner: String? = null
)

class RadhaViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val repository: RadhaRepository
    private val aiService = RadhaAiService()

    private val _controlState = MutableStateFlow(loadInitialState())
    val controlState: StateFlow<RadhaControlState> = _controlState.asStateFlow()

    val messages: StateFlow<List<ChatMessageEntity>>
    val commands: StateFlow<List<CustomCommandEntity>>

    val voiceEngine = RadhaVoiceEngine(application.applicationContext) { spokenText ->
        sendUserInput(spokenText, fromVoice = true)
    }
    val voiceState: StateFlow<VoiceEngineState> = voiceEngine.state

    init {
        val db = RadhaDatabase.getInstance(application)
        repository = RadhaRepository(db.radhaDao())

        messages = repository.messages.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )
        commands = repository.commands.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    private fun loadInitialState(): RadhaControlState {
        val mode = RadhaMode.fromId(prefs.getString(KEY_MODE, RadhaMode.VILLAIN.id))
        val lang = LanguageMode.fromId(prefs.getString(KEY_LANGUAGE, LanguageMode.BHOJPURI.id))
        val preset = VoiceEffectPreset.fromId(
            prefs.getString(KEY_FX_PRESET, VoiceEffectPreset.DEEP_CINEMATIC.id)
        )
        val settings = VoiceSettings(
            preset = preset,
            pitch = prefs.getFloat(KEY_PITCH, preset.pitch),
            speechRate = prefs.getFloat(KEY_RATE, preset.rate),
            bassBoost = prefs.getFloat(KEY_BASS, preset.bassBoost),
            reverbLevel = prefs.getFloat(KEY_REVERB, preset.reverbLevel),
            dramaticPause = prefs.getBoolean(KEY_PAUSE, preset.dramaticPause),
            autoSpeak = prefs.getBoolean(KEY_AUTO_SPEAK, true),
            preferredVoiceName = prefs.getString(KEY_VOICE_NAME, null)
        )
        return RadhaControlState(
            activeMode = mode,
            activeLanguage = lang,
            voiceSettings = settings
        )
    }

    private fun persistSettings(state: RadhaControlState) {
        prefs.edit()
            .putString(KEY_MODE, state.activeMode.id)
            .putString(KEY_LANGUAGE, state.activeLanguage.id)
            .putString(KEY_FX_PRESET, state.voiceSettings.preset.id)
            .putFloat(KEY_PITCH, state.voiceSettings.pitch)
            .putFloat(KEY_RATE, state.voiceSettings.speechRate)
            .putFloat(KEY_BASS, state.voiceSettings.bassBoost)
            .putFloat(KEY_REVERB, state.voiceSettings.reverbLevel)
            .putBoolean(KEY_PAUSE, state.voiceSettings.dramaticPause)
            .putBoolean(KEY_AUTO_SPEAK, state.voiceSettings.autoSpeak)
            .putString(KEY_VOICE_NAME, state.voiceSettings.preferredVoiceName)
            .apply()
    }

    fun selectMode(mode: RadhaMode, announce: Boolean = false) {
        val current = _controlState.value
        val updatedSettings = if (current.voiceSettings.preset != VoiceEffectPreset.CUSTOM) {
            current.voiceSettings.copy(
                pitch = mode.recommendedPitch,
                speechRate = mode.recommendedRate
            )
        } else current.voiceSettings

        val next = current.copy(
            activeMode = mode,
            voiceSettings = updatedSettings,
            statusBanner = "${mode.title} activated"
        )
        _controlState.value = next
        persistSettings(next)

        if (announce && next.voiceSettings.autoSpeak) {
            val announceText = when (mode) {
                RadhaMode.VILLAIN -> "विलेन मोड चालू हो गइल मालिक! अब बोली में दम आ नजर में रौब रही!"
                RadhaMode.ROYAL -> "महारानी के दरबार खुल गइल मालिक! हमार अंदाज थोड़ा अलग बा!"
                RadhaMode.FUNNY -> "हँसी-ठिठोली मोड चालू! अब कड़क भोजपुरी रोस्ट चले वाला बा!"
                RadhaMode.VOICE_CHAT -> "का हो मालिक! राधा आ गइल बिया। बताईं, का बात बा?"
            }
            voiceEngine.speak(announceText, next.voiceSettings, next.activeLanguage)
        }
    }

    fun selectLanguage(language: LanguageMode) {
        val next = _controlState.value.copy(
            activeLanguage = language,
            statusBanner = "Language: ${language.label}"
        )
        _controlState.value = next
        persistSettings(next)
    }

    fun applyVoicePreset(preset: VoiceEffectPreset) {
        val current = _controlState.value
        val next = current.copy(
            voiceSettings = current.voiceSettings.copy(
                preset = preset,
                pitch = preset.pitch,
                speechRate = preset.rate,
                bassBoost = preset.bassBoost,
                reverbLevel = preset.reverbLevel,
                dramaticPause = preset.dramaticPause
            ),
            statusBanner = "Effect: ${preset.label}"
        )
        _controlState.value = next
        persistSettings(next)
    }

    fun updateVoiceSettings(transform: (VoiceSettings) -> VoiceSettings) {
        val current = _controlState.value
        val next = current.copy(voiceSettings = transform(current.voiceSettings))
        _controlState.value = next
        persistSettings(next)
    }

    fun clearBanner() {
        _controlState.update { it.copy(statusBanner = null, lastTriggeredCommand = null) }
    }

    fun clearAiError() {
        if (_controlState.value.aiState is AiGenerationState.Error) {
            _controlState.update { it.copy(aiState = AiGenerationState.Idle) }
        }
    }

    fun sendUserInput(rawInput: String, fromVoice: Boolean = false) {
        val input = rawInput.trim()
        if (input.isEmpty()) return

        viewModelScope.launch {
            val stateSnapshot = _controlState.value
            val matchedCmd = repository.findMatchingCommand(input)

            repository.saveMessage(
                ChatMessageEntity(
                    role = "USER",
                    text = input,
                    modeId = stateSnapshot.activeMode.id,
                    languageId = stateSnapshot.activeLanguage.id
                )
            )

            if (matchedCmd != null) {
                executeMatchedCommand(matchedCmd)
                return@launch
            }

            runGeminiChat(input, stateSnapshot.activeMode, stateSnapshot.activeLanguage)
        }
    }

    private suspend fun executeMatchedCommand(cmd: CustomCommandEntity) {
        repository.markCommandUsed(cmd.id)
        val targetMode = RadhaMode.fromId(cmd.modeId)
        val actionType = CommandActionType.fromId(cmd.actionType)

        _controlState.update {
            it.copy(lastTriggeredCommand = "Command fired: \"${cmd.triggerPhrase}\"")
        }

        when (actionType) {
            CommandActionType.SWITCH_MODE -> {
                selectMode(targetMode, announce = false)
                val reply = cmd.responseTemplate.ifBlank {
                    "${targetMode.bhojpuriTagline} — मोड चालू हो गइल मालिक!"
                }
                repository.saveMessage(
                    ChatMessageEntity(
                        role = "RADHA",
                        text = reply,
                        modeId = targetMode.id,
                        languageId = _controlState.value.activeLanguage.id
                    )
                )
                if (_controlState.value.voiceSettings.autoSpeak) {
                    voiceEngine.speak(
                        reply,
                        _controlState.value.voiceSettings,
                        _controlState.value.activeLanguage
                    )
                }
            }

            CommandActionType.SPEAK_DIALOGUE -> {
                val reply = cmd.responseTemplate
                repository.saveMessage(
                    ChatMessageEntity(
                        role = "RADHA",
                        text = reply,
                        modeId = targetMode.id,
                        languageId = _controlState.value.activeLanguage.id
                    )
                )
                voiceEngine.speak(
                    reply,
                    _controlState.value.voiceSettings,
                    _controlState.value.activeLanguage
                )
            }

            CommandActionType.ASK_AI -> {
                runGeminiChat(
                    cmd.responseTemplate,
                    targetMode,
                    _controlState.value.activeLanguage
                )
            }
        }
    }

    private suspend fun runGeminiChat(
        prompt: String,
        mode: RadhaMode,
        language: LanguageMode
    ) {
        _controlState.update { it.copy(aiState = AiGenerationState.Loading) }
        try {
            val recentHistory = messages.value
                .takeLast(12)
                .map { msg ->
                    val role = if (msg.role == "USER") "user" else "model"
                    content(role) { text(msg.text) }
                }

            val fullReply = aiService.streamReply(
                history = recentHistory,
                userMessage = prompt,
                mode = mode,
                language = language,
                onPartialText = { partial ->
                    _controlState.update {
                        it.copy(aiState = AiGenerationState.Streaming(partial))
                    }
                }
            )

            if (fullReply.isNotBlank()) {
                repository.saveMessage(
                    ChatMessageEntity(
                        role = "RADHA",
                        text = fullReply,
                        modeId = mode.id,
                        languageId = language.id
                    )
                )
                _controlState.update { it.copy(aiState = AiGenerationState.Idle) }
                if (_controlState.value.voiceSettings.autoSpeak) {
                    voiceEngine.speak(fullReply, _controlState.value.voiceSettings, language)
                }
            } else {
                _controlState.update {
                    it.copy(aiState = AiGenerationState.Error("Radha stayed silent. Please try again."))
                }
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Gemini chat timed out", e)
            _controlState.update {
                it.copy(aiState = AiGenerationState.Error("Response timed out. Please try again."))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Gemini chat failed", e)
            _controlState.update {
                it.copy(
                    aiState = AiGenerationState.Error(
                        e.localizedMessage ?: "Failed to connect to Radha AI."
                    )
                )
            }
        }
    }

    fun playDialogue(dialogue: SignatureDialogue, saveToChat: Boolean = false) {
        voiceEngine.speak(dialogue.text, _controlState.value.voiceSettings, dialogue.language)
        if (saveToChat) {
            viewModelScope.launch {
                repository.saveMessage(
                    ChatMessageEntity(
                        role = "RADHA",
                        text = dialogue.text,
                        modeId = dialogue.mode.id,
                        languageId = dialogue.language.id
                    )
                )
            }
        }
    }

    fun speakMessage(text: String, languageId: String? = null) {
        val lang = languageId?.let { LanguageMode.fromId(it) } ?: _controlState.value.activeLanguage
        voiceEngine.speak(text, _controlState.value.voiceSettings, lang)
    }

    fun generateFreshDialogue() {
        val state = _controlState.value
        if (state.freshDialogueLoading) return
        viewModelScope.launch {
            _controlState.update {
                it.copy(freshDialogueLoading = true, freshDialogueError = null)
            }
            try {
                val created = aiService.generateSignatureDialogue(
                    mode = state.activeMode,
                    language = state.activeLanguage
                )
                val newItem = SignatureDialogue(
                    id = "gen_${System.currentTimeMillis()}",
                    title = created.title,
                    text = created.dialogue,
                    mode = state.activeMode,
                    language = state.activeLanguage
                )
                _controlState.update {
                    it.copy(
                        freshDialogueLoading = false,
                        dynamicDialogues = listOf(newItem) + it.dynamicDialogues
                    )
                }
                if (state.voiceSettings.autoSpeak) {
                    voiceEngine.speak(created.dialogue, state.voiceSettings, state.activeLanguage)
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Dialogue generation timed out", e)
                _controlState.update {
                    it.copy(
                        freshDialogueLoading = false,
                        freshDialogueError = "Dialogue generation timed out. Try again."
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Dialogue generation failed", e)
                _controlState.update {
                    it.copy(
                        freshDialogueLoading = false,
                        freshDialogueError = e.localizedMessage ?: "Failed to generate dialogue."
                    )
                }
            }
        }
    }

    fun toggleMessageFavorite(message: ChatMessageEntity) {
        viewModelScope.launch {
            repository.toggleFavorite(message.id, message.isFavorite)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            voiceEngine.stopSpeaking()
            repository.clearMessages()
            repository.ensureSeeded()
            _controlState.update { it.copy(statusBanner = "History cleared") }
        }
    }

    fun saveCustomCommand(
        existingId: Long = 0,
        triggerPhrase: String,
        responseTemplate: String,
        mode: RadhaMode,
        actionType: CommandActionType
    ) {
        val cleanTrigger = triggerPhrase.trim()
        val cleanResponse = responseTemplate.trim()
        if (cleanTrigger.isEmpty() || cleanResponse.isEmpty()) return

        viewModelScope.launch {
            val entity = CustomCommandEntity(
                id = existingId,
                triggerPhrase = cleanTrigger,
                responseTemplate = cleanResponse,
                modeId = mode.id,
                actionType = actionType.id,
                isEnabled = true
            )
            if (existingId == 0L) {
                repository.saveCommand(entity)
            } else {
                repository.updateCommand(entity)
            }
            _controlState.update { it.copy(statusBanner = "Saved \"$cleanTrigger\"") }
        }
    }

    fun toggleCommandEnabled(command: CustomCommandEntity) {
        viewModelScope.launch {
            repository.setCommandEnabled(command.id, !command.isEnabled)
        }
    }

    fun deleteCommand(command: CustomCommandEntity) {
        viewModelScope.launch {
            repository.deleteCommand(command)
            _controlState.update { it.copy(statusBanner = "Deleted \"${command.triggerPhrase}\"") }
        }
    }

    fun testCommand(command: CustomCommandEntity) {
        viewModelScope.launch {
            executeMatchedCommand(command)
        }
    }

    fun startVoiceListening() {
        voiceEngine.startListening(_controlState.value.activeLanguage)
    }

    fun stopVoiceListening() {
        voiceEngine.stopListening()
    }

    override fun onCleared() {
        super.onCleared()
        voiceEngine.release()
    }
}
