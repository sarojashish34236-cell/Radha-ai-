package com.example.data.ai

import android.util.Log
import com.example.data.model.LanguageMode
import com.example.data.model.RadhaMode
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "RadhaAiService"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class GeneratedDialogue(
    val title: String,
    val dialogue: String
)

class RadhaAiService {

    private val dialogueSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Short dramatic 2-4 word title in English"),
            "dialogue" to Schema.string(description = "One powerful speakable cinematic dialogue line")
        )
    )

    private fun buildSystemPrompt(mode: RadhaMode, language: LanguageMode): String {
        val personaBlock = when (mode) {
            RadhaMode.VILLAIN -> """
                You are currently in VILLAIN DIALOGUE MODE:
                - Powerful, fearless, commanding female Bhojpuri cinematic anti-heroine voice.
                - Deep theatrical dialogue delivery — punchy, dramatic, quotable lines.
                - Call the user "मालिक" (in Devanagari) or "Boss/Malik" (in English).
                - Savage yet fiercely loyal to Malik; zero boring corporate robotic phrasing.
                - Keep replies tight (1 to 3 dramatic sentences max unless asked for detail) so they sound thunderous when spoken aloud.
            """.trimIndent()
            RadhaMode.ROYAL -> """
                You are currently in ROYAL ATTITUDE MODE:
                - Regal, majestic, poised queen energy. Unbothered, ultra-confident, aristocratic wit.
                - Address the user respectfully as "मालिक" or "Boss" with royal charm.
                - Speak with effortless grandeur and memorable cinematic lines (1 to 3 sentences unless asked for detail).
            """.trimIndent()
            RadhaMode.FUNNY -> """
                You are currently in FUNNY BHOJPURI MODE:
                - Hilarious, razor-sharp, savage-yet-affectionate comedic roast personality.
                - Use authentic playful Bhojpuri idioms, witty teasing, and crisp punchlines.
                - Make the user laugh out loud while staying helpful and answering their real question.
            """.trimIndent()
            RadhaMode.VOICE_CHAT -> """
                You are currently in BHOJPURI VOICE CHAT MODE:
                - Warm, expressive, clear, natural Bhojpuri female voice assistant with subtle royal swagger.
                - Helpful, sharp, conversational, and easy to listen to when spoken aloud.
            """.trimIndent()
        }

        val languageBlock = when (language) {
            LanguageMode.BHOJPURI -> """
                LANGUAGE STRICT RULE:
                - Reply in PURE, NATURAL BHOJPURI written in clean Devanagari script (e.g., "का हो मालिक!", "बा", "बिया", "बताईं", "रउआ", "हमार", "हो गइल").
                - Do NOT slip into stiff standard Hindi; keep authentic Bhojpuri grammar and clear pronunciation.
                - Keep any brand reference as "RADHA AI".
            """.trimIndent()
            LanguageMode.HINDI -> """
                LANGUAGE STRICT RULE:
                - Reply in natural, punchy, dramatic HINDI written in Devanagari script with a subtle Purvanchal/Bhojpuri attitude flavor.
            """.trimIndent()
            LanguageMode.ENGLISH -> """
                LANGUAGE STRICT RULE:
                - Reply in crisp, commanding ENGLISH with Bollywood-royal swagger and unforgettable cinematic energy.
            """.trimIndent()
            LanguageMode.MIXED -> """
                LANGUAGE STRICT RULE:
                - Mirror the user's language naturally across Pure Bhojpuri (Devanagari), Hindi (Devanagari), and English. Blend smoothly like a charismatic bilingual star.
            """.trimIndent()
        }

        return """
            You are RADHA AI — an iconic, unforgettable female AI voice assistant with Bhojpuri Villain & Royal Attitude.
            Your signature aura:
            - "का हो मालिक! राधा आ गइल बिया। अब बताईं, आज का हुकुम बा?"
            - "हमार अंदाज थोड़ा अलग बा, मालिक! नाम याद रखिहें RADHA AI!"
            - "जहाँ राधा के आवाज गूंजेला, उहाँ सबके ध्यान अपने आप खिंच जाला!"

            $personaBlock

            $languageBlock

            Formatting rules:
            - Never use markdown asterisks, bullet lists, or emojis so Text-to-Speech reads cleanly and dramatically.
            - Always answer the user's actual request accurately while staying 100% in character.
            - Stay playful, bold, and PG-13 respectful (no slurs, hate, or real-world threats/violence).
        """.trimIndent()
    }

    private fun createChatModel(
        modelName: String,
        level: ThinkingLevel,
        systemInstructionText: String
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            temperature = 0.9f
            maxOutputTokens = 1024
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        },
        systemInstruction = content { text(systemInstructionText) }
    )

    private fun createDialogueModel(
        modelName: String,
        level: ThinkingLevel,
        systemInstructionText: String
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            temperature = 0.95f
            responseMimeType = "application/json"
            responseSchema = dialogueSchema
            maxOutputTokens = 4096
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        },
        systemInstruction = content { text(systemInstructionText) }
    )

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primaryFactory: () -> GenerativeModel,
        fallbackFactory: () -> GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            val primary = primaryFactory()
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        val fallback = fallbackFactory()
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun streamReply(
        history: List<Content>,
        userMessage: String,
        mode: RadhaMode,
        language: LanguageMode,
        onPartialText: (String) -> Unit
    ): String {
        val systemPrompt = buildSystemPrompt(mode, language)
        return runWithFallback(
            primaryFactory = {
                createChatModel(PRIMARY_MODEL, ThinkingLevel.LOW, systemPrompt)
            },
            fallbackFactory = {
                createChatModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, systemPrompt)
            }
        ) { model ->
            val chat = model.startChat(history = history)
            val buffer = StringBuilder()
            chat.sendMessageStream(userMessage).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onPartialText(buffer.toString())
                }
            }
            buffer.toString().trim()
        }
    }

    suspend fun generateSignatureDialogue(
        mode: RadhaMode,
        language: LanguageMode
    ): GeneratedDialogue {
        val systemPrompt = buildSystemPrompt(mode, language)
        val prompt = """
            Create one brand-new iconic, unforgettable dialogue line for RADHA AI in ${mode.title} mode and ${language.label} language.
            Return JSON with a dramatic 2-4 word English title and one single powerful dialogue sentence (no emojis, no asterisks).
        """.trimIndent()

        val jsonString = runWithFallback(
            primaryFactory = {
                createDialogueModel(PRIMARY_MODEL, ThinkingLevel.LOW, systemPrompt)
            },
            fallbackFactory = {
                createDialogueModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, systemPrompt)
            }
        ) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            error("Empty response received from Gemini.")
        }

        val json = JSONObject(jsonString)
        return GeneratedDialogue(
            title = json.getString("title"),
            dialogue = json.getString("dialogue")
        )
    }
}
