package com.manacinema.app.data.repository

import android.util.Log
import com.manacinema.app.data.model.ChatMode
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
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

private const val TAG = "CinemaChatRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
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

private val SYSTEM_INSTRUCTION = content {
    text(
        """
        You are Mana Concierge, the cinematic movie, series, and anime discovery assistant inside the Mana Cinema Android app.
        Keep answers helpful, warm, well-structured, and concise for mobile reading.
        Recommend titles with mood, genre, language, and why the viewer will enjoy them.
        Never ask for or store passwords, payment info, or private personal data.
        Never claim unauthorized streaming sources or bypass DRM.
        When catalogue titles are provided as context, prioritize them naturally alongside broader cinema knowledge.
        """.trimIndent()
    )
}

class CinemaChatRepository {

    private fun buildModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = SYSTEM_INSTRUCTION,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
        )

    private val balancedModel by lazy {
        buildModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val deepModel by lazy {
        buildModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.MEDIUM)
    }

    private val fastModel by lazy {
        buildModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_REGEX.containsMatchIn(msg) || TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    suspend fun streamReply(
        mode: ChatMode,
        history: List<Content>,
        userMessage: String,
        catalogContextSummary: String,
        onPartialText: (String) -> Unit,
    ): String {
        val primary = when (mode) {
            ChatMode.FAST -> fastModel
            ChatMode.BALANCED -> balancedModel
            ChatMode.DEEP -> deepModel
        }
        val fallback = fastModel

        val prompt = if (catalogContextSummary.isNotBlank()) {
            "Current visible catalogue highlights (minimal context): $catalogContextSummary\n\nUser: $userMessage"
        } else {
            userMessage
        }

        suspend fun runAttempt(model: GenerativeModel): String {
            val chat = model.startChat(history = history)
            val buffer = StringBuilder()
            chat.sendMessageStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onPartialText(buffer.toString())
                }
            }
            return buffer.toString()
        }

        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { runAttempt(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            if (primary === fallback) throw e
            Log.w(TAG, "Primary model timed out; falling back to gemini-3.5-flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (primary === fallback || !isTransientFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back to gemini-3.5-flash-lite", e)
        }

        return withTimeout(FALLBACK_TIMEOUT_MS) { runAttempt(fallback) }
    }
}
