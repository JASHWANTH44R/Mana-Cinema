package com.manacinema.app.data.model

import androidx.annotation.Keep

enum class ChatRole {
    USER,
    MODEL,
    ERROR,
}

enum class ChatMode(val label: String, val subtitle: String) {
    FAST("Fast", "Ultra-low latency"),
    BALANCED("Helium", "Smart everyday cinema guide"),
    DEEP("Deep", "Detailed curation & comparisons"),
}

@Keep
data class ChatMessage(
    val id: String,
    val role: ChatRole,
    val text: String,
    val streaming: Boolean = false,
    val timestampMs: Long = System.currentTimeMillis(),
)
