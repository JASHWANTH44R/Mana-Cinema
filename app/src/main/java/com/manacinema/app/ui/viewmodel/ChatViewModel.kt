package com.manacinema.app.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.manacinema.app.data.model.ChatMessage
import com.manacinema.app.data.model.ChatMode
import com.manacinema.app.data.model.ChatRole
import com.manacinema.app.data.repository.CinemaChatRepository
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

private const val TAG = "ChatViewModel"

class ChatViewModel(
    private val repository: CinemaChatRepository = CinemaChatRepository(),
) : ViewModel() {

    private val _selectedMode = MutableStateFlow(ChatMode.BALANCED)
    val selectedMode: StateFlow<ChatMode> = _selectedMode.asStateFlow()

    private val _isSending = MutableStateFlow(false)
    val isSending: StateFlow<Boolean> = _isSending.asStateFlow()

    private val _messages = MutableStateFlow(
        listOf(
            ChatMessage(
                id = "welcome",
                role = ChatRole.MODEL,
                text = "Welcome to Mana Cinema. Tell me your mood, favorite actors, or language and I'll curate movies, series, or anime worth watching tonight.",
            )
        )
    )
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val conversationHistory = mutableListOf<Content>()

    fun selectMode(mode: ChatMode) {
        _selectedMode.value = mode
    }

    fun sendMessage(userText: String, catalogContext: String) {
        val trimmed = userText.trim()
        if (trimmed.isEmpty() || _isSending.value) return

        val userMsgId = UUID.randomUUID().toString()
        val assistantMsgId = UUID.randomUUID().toString()

        _isSending.value = true
        _messages.update { current ->
            current +
                ChatMessage(id = userMsgId, role = ChatRole.USER, text = trimmed) +
                ChatMessage(id = assistantMsgId, role = ChatRole.MODEL, text = "", streaming = true)
        }

        viewModelScope.launch {
            try {
                val reply = repository.streamReply(
                    mode = _selectedMode.value,
                    history = conversationHistory.toList(),
                    userMessage = trimmed,
                    catalogContextSummary = catalogContext,
                    onPartialText = { partial ->
                        _messages.update { list ->
                            list.map { msg ->
                                if (msg.id == assistantMsgId) msg.copy(text = partial, streaming = true) else msg
                            }
                        }
                    },
                )

                if (reply.isNotBlank()) {
                    conversationHistory.add(content("user") { text(trimmed) })
                    conversationHistory.add(content("model") { text(reply) })
                    _messages.update { list ->
                        list.map { msg ->
                            if (msg.id == assistantMsgId) msg.copy(text = reply, streaming = false) else msg
                        }
                    }
                } else {
                    replaceWithError(assistantMsgId, "The assistant returned an empty response. Please try again.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Chat request timed out", e)
                replaceWithError(assistantMsgId, "Request timed out. Switch to Fast mode or retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Chat request failed", e)
                replaceWithError(
                    assistantMsgId,
                    e.localizedMessage ?: "Unable to reach Mana Concierge right now."
                )
            } finally {
                _isSending.value = false
            }
        }
    }

    private fun replaceWithError(messageId: String, errorText: String) {
        _messages.update { list ->
            list.map { msg ->
                if (msg.id == messageId) msg.copy(role = ChatRole.ERROR, text = errorText, streaming = false) else msg
            }
        }
    }

    fun clearConversation() {
        conversationHistory.clear()
        _messages.value = listOf(
            ChatMessage(
                id = UUID.randomUUID().toString(),
                role = ChatRole.MODEL,
                text = "Fresh reel queued up! What would you like to watch next?",
            )
        )
    }
}
