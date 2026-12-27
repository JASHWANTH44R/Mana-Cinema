package com.manacinema.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.manacinema.app.data.model.ChatMessage
import com.manacinema.app.data.model.ChatMode
import com.manacinema.app.data.model.ChatRole
import com.manacinema.app.ui.theme.ManaBackground
import com.manacinema.app.ui.theme.ManaBorder
import com.manacinema.app.ui.theme.ManaErrorContainer
import com.manacinema.app.ui.theme.ManaHighlightCyan
import com.manacinema.app.ui.theme.ManaPrimary
import com.manacinema.app.ui.theme.ManaSurface
import com.manacinema.app.ui.theme.ManaSurfaceElevated
import com.manacinema.app.ui.theme.ManaTextPrimary
import com.manacinema.app.ui.theme.ManaTextSecondary

private val QUICK_PROMPTS = listOf(
    "Best sci-fi thrillers like Interstellar",
    "Top Indian action movies to watch tonight",
    "Short bingeable anime series",
    "Compare two crime dramas for weekend",
)

@Composable
fun CinemaChatScreen(
    messages: List<ChatMessage>,
    selectedMode: ChatMode,
    isSending: Boolean,
    catalogContext: String,
    onSelectMode: (ChatMode) -> Unit,
    onSendMessage: (String, String) -> Unit,
    onClearChat: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    var draft by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size, messages.lastOrNull()?.text?.length) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ManaBackground)
            .imePadding(),
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("chat_back_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = ManaTextPrimary)
            }
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(ManaPrimary.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.AutoAwesome, null, tint = ManaHighlightCyan, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Mana Concierge", style = MaterialTheme.typography.titleMedium, color = ManaTextPrimary)
                Text(
                    "${selectedMode.label} • ${selectedMode.subtitle}",
                    style = MaterialTheme.typography.labelSmall,
                    color = ManaTextSecondary,
                )
            }
            IconButton(onClick = onClearChat, modifier = Modifier.testTag("chat_clear_button")) {
                Icon(Icons.Rounded.DeleteSweep, "Clear chat", tint = ManaTextSecondary)
            }
        }

        // Model tier selector
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(ChatMode.entries) { mode ->
                FilterChip(
                    selected = selectedMode == mode,
                    onClick = { onSelectMode(mode) },
                    label = { Text(mode.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ManaPrimary,
                        selectedLabelColor = Color.White,
                        containerColor = ManaSurfaceElevated,
                        labelColor = ManaTextSecondary,
                    ),
                )
            }
        }

        // Scrollable chat thread
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(messages, key = { it.id }) { msg ->
                ChatBubble(msg)
            }
        }

        // Quick suggestions when chat is fresh
        if (messages.size <= 2) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(QUICK_PROMPTS) { prompt ->
                    Surface(
                        color = ManaSurface,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, ManaBorder),
                        onClick = {
                            if (!isSending) onSendMessage(prompt, catalogContext)
                        },
                    ) {
                        Text(
                            text = prompt,
                            style = MaterialTheme.typography.labelSmall,
                            color = ManaTextPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        )
                    }
                }
            }
        }

        // Composer
        Surface(
            color = ManaSurface,
            tonalElevation = 4.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text("Ask for movie recommendations...", color = ManaTextSecondary) },
                    singleLine = false,
                    maxLines = 4,
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = ManaSurfaceElevated,
                        unfocusedContainerColor = ManaSurfaceElevated,
                        focusedBorderColor = ManaPrimary,
                        unfocusedBorderColor = ManaBorder,
                        focusedTextColor = ManaTextPrimary,
                        unfocusedTextColor = ManaTextPrimary,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_input_field"),
                )
                Surface(
                    color = if (draft.isNotBlank() && !isSending) ManaPrimary else ManaSurfaceElevated,
                    shape = CircleShape,
                    onClick = {
                        val toSend = draft.trim()
                        if (toSend.isNotEmpty() && !isSending) {
                            draft = ""
                            onSendMessage(toSend, catalogContext)
                        }
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("chat_send_button"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (isSending) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp),
                            )
                        } else {
                            Icon(
                                Icons.AutoMirrored.Rounded.Send,
                                contentDescription = "Send",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(message: ChatMessage) {
    val isUser = message.role == ChatRole.USER
    val isError = message.role == ChatRole.ERROR
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
    ) {
        Surface(
            color = when {
                isUser -> ManaPrimary
                isError -> ManaErrorContainer
                else -> ManaSurface
            },
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (isUser) 18.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 18.dp,
            ),
            border = if (isUser) null else BorderStroke(1.dp, if (isError) ManaPrimary else ManaBorder),
            modifier = Modifier.widthIn(max = 320.dp),
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                if (message.streaming && message.text.isEmpty()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        CircularProgressIndicator(color = ManaHighlightCyan, strokeWidth = 2.dp, modifier = Modifier.size(14.dp))
                        Text("Thinking...", style = MaterialTheme.typography.bodySmall, color = ManaTextSecondary)
                    }
                } else {
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isError) Color(0xFFFFD6DC) else Color.White,
                    )
                    if (message.streaming) {
                        Spacer(Modifier.height(4.dp))
                        Text("● streaming", style = MaterialTheme.typography.labelSmall, color = ManaHighlightCyan)
                    }
                }
            }
        }
    }
}
