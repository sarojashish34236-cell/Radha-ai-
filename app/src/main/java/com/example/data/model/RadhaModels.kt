package com.example.data.model

import androidx.compose.runtime.Immutable

enum class RadhaMode(
    val id: String,
    val title: String,
    val bhojpuriTagline: String,
    val description: String,
    val badge: String,
    val recommendedPitch: Float,
    val recommendedRate: Float
) {
    VILLAIN(
        id = "villain",
        title = "Villain Dialogue",
        bhojpuriTagline = "दमदार विलेन अंदाज",
        description = "Heavy cinematic punchlines, fearless attitude, and thunderous Bhojpuri command.",
        badge = "VILLAIN",
        recommendedPitch = 0.78f,
        recommendedRate = 0.86f
    ),
    ROYAL(
        id = "royal",
        title = "Royal Attitude",
        bhojpuriTagline = "महारानी के ठाठ",
        description = "Majestic, composed, regal delivery with poised wit and unmistakable aura.",
        badge = "ROYAL",
        recommendedPitch = 0.88f,
        recommendedRate = 0.84f
    ),
    FUNNY(
        id = "funny",
        title = "Funny Bhojpuri",
        bhojpuriTagline = "सैवेज कॉमेडी मोड",
        description = "Razor-sharp desi roasts, hilarious village idioms, and witty savage comebacks.",
        badge = "FUNNY",
        recommendedPitch = 1.02f,
        recommendedRate = 1.00f
    ),
    VOICE_CHAT(
        id = "classic",
        title = "Bhojpuri Voice Chat",
        bhojpuriTagline = "बातचीत आ हुकुम",
        description = "Natural everyday Bhojpuri assistant with warm charm and subtle royal flair.",
        badge = "CLASSIC",
        recommendedPitch = 0.94f,
        recommendedRate = 0.94f
    );

    companion object {
        fun fromId(id: String?): RadhaMode =
            entries.firstOrNull { it.id == id } ?: VILLAIN
    }
}

enum class LanguageMode(
    val id: String,
    val label: String,
    val nativeLabel: String,
    val speechLocale: String
) {
    BHOJPURI("bhojpuri", "Pure Bhojpuri", "शुद्ध भोजपुरी", "hi-IN"),
    HINDI("hindi", "Hindi", "हिन्दी", "hi-IN"),
    ENGLISH("english", "English", "English", "en-IN"),
    MIXED("mixed", "Trilingual Mix", "भोजपुरी • हिं • En", "hi-IN");

    companion object {
        fun fromId(id: String?): LanguageMode =
            entries.firstOrNull { it.id == id } ?: BHOJPURI
    }
}

enum class VoiceEffectPreset(
    val id: String,
    val label: String,
    val subtitle: String,
    val pitch: Float,
    val rate: Float,
    val bassBoost: Float, // 0f..1f
    val reverbLevel: Float, // 0f..1f
    val dramaticPause: Boolean
) {
    DEEP_CINEMATIC(
        id = "deep_cinematic",
        label = "Deep Cinematic",
        subtitle = "Slow thunderous theatrical voice",
        pitch = 0.78f,
        rate = 0.85f,
        bassBoost = 0.75f,
        reverbLevel = 0.45f,
        dramaticPause = true
    ),
    VILLAIN_BASS(
        id = "villain_bass",
        label = "Villain Bass",
        subtitle = "Heavy dark boss resonance",
        pitch = 0.70f,
        rate = 0.82f,
        bassBoost = 0.95f,
        reverbLevel = 0.60f,
        dramaticPause = true
    ),
    ROYAL_ECHO(
        id = "royal_echo",
        label = "Royal Echo",
        subtitle = "Grand palace hall aura",
        pitch = 0.86f,
        rate = 0.86f,
        bassBoost = 0.55f,
        reverbLevel = 0.85f,
        dramaticPause = true
    ),
    SAVAGE_CRISP(
        id = "savage_crisp",
        label = "Savage Crisp",
        subtitle = "Sharp punchy roast timing",
        pitch = 0.98f,
        rate = 1.04f,
        bassBoost = 0.35f,
        reverbLevel = 0.15f,
        dramaticPause = false
    ),
    NATURAL_WARM(
        id = "natural_warm",
        label = "Natural Accent",
        subtitle = "Clear everyday Bhojpuri tone",
        pitch = 0.95f,
        rate = 0.94f,
        bassBoost = 0.25f,
        reverbLevel = 0.10f,
        dramaticPause = false
    ),
    CUSTOM(
        id = "custom",
        label = "Custom Studio",
        subtitle = "Your tuned voice signature",
        pitch = 0.84f,
        rate = 0.88f,
        bassBoost = 0.60f,
        reverbLevel = 0.40f,
        dramaticPause = true
    );

    companion object {
        fun fromId(id: String?): VoiceEffectPreset =
            entries.firstOrNull { it.id == id } ?: DEEP_CINEMATIC
    }
}

@Immutable
data class VoiceSettings(
    val preset: VoiceEffectPreset = VoiceEffectPreset.DEEP_CINEMATIC,
    val pitch: Float = VoiceEffectPreset.DEEP_CINEMATIC.pitch,
    val speechRate: Float = VoiceEffectPreset.DEEP_CINEMATIC.rate,
    val bassBoost: Float = VoiceEffectPreset.DEEP_CINEMATIC.bassBoost,
    val reverbLevel: Float = VoiceEffectPreset.DEEP_CINEMATIC.reverbLevel,
    val dramaticPause: Boolean = true,
    val autoSpeak: Boolean = true,
    val preferredVoiceName: String? = null
)

enum class CommandActionType(val id: String, val label: String) {
    SPEAK_DIALOGUE("speak", "Speak Dialogue"),
    ASK_AI("ask_ai", "Ask Radha AI"),
    SWITCH_MODE("switch_mode", "Switch Mode");

    companion object {
        fun fromId(id: String?): CommandActionType =
            entries.firstOrNull { it.id == id } ?: SPEAK_DIALOGUE
    }
}

@Immutable
data class SignatureDialogue(
    val id: String,
    val title: String,
    val text: String,
    val mode: RadhaMode,
    val language: LanguageMode
)

val BuiltInDialogues = listOf(
    SignatureDialogue(
        id = "sig_welcome",
        title = "Grand Entry",
        text = "का हो मालिक! राधा आ गइल बिया। अब बताईं, आज का हुकुम बा?",
        mode = RadhaMode.VILLAIN,
        language = LanguageMode.BHOJPURI
    ),
    SignatureDialogue(
        id = "sig_identity",
        title = "Name & Attitude",
        text = "हमार अंदाज थोड़ा अलग बा, मालिक! नाम याद रखिहें RADHA AI!",
        mode = RadhaMode.ROYAL,
        language = LanguageMode.BHOJPURI
    ),
    SignatureDialogue(
        id = "sig_echo",
        title = "Magnetic Presence",
        text = "जहाँ राधा के आवाज गूंजेला, उहाँ सबके ध्यान अपने आप खिंच जाला!",
        mode = RadhaMode.VILLAIN,
        language = LanguageMode.BHOJPURI
    ),
    SignatureDialogue(
        id = "sig_funny",
        title = "Savage Desi Roast",
        text = "ए मालिक, अतना सीरियस काहे बानी? चेहरा देख के लागत बा कि फोन के बैटरी कम बा कि दिमाग के?",
        mode = RadhaMode.FUNNY,
        language = LanguageMode.BHOJPURI
    ),
    SignatureDialogue(
        id = "sig_royal_en",
        title = "Royal Decree (English)",
        text = "Relax, Boss. When Radha speaks, noise turns into silence. Now tell me what we are conquering today.",
        mode = RadhaMode.ROYAL,
        language = LanguageMode.ENGLISH
    ),
    SignatureDialogue(
        id = "sig_villain_hi",
        title = "Villain Warning (Hindi)",
        text = "सुन लीजिए मालिक, मुकाबला आसान नहीं है — पर जब राधा साथ हो, तो जीत की तारीख हम तय करते हैं!",
        mode = RadhaMode.VILLAIN,
        language = LanguageMode.HINDI
    )
)

sealed interface AiGenerationState {
    data object Idle : AiGenerationState
    data object Loading : AiGenerationState
    data class Streaming(val partialText: String) : AiGenerationState
    data class Error(val message: String) : AiGenerationState
}

enum class RadhaTab(val route: String, val label: String) {
    VOICE("voice", "Voice"),
    MODES("modes", "Modes"),
    COMMANDS("commands", "Commands"),
    EFFECTS("effects", "Effects")
}
