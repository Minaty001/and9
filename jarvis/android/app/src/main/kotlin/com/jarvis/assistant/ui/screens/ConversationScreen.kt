package com.jarvis.assistant.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.jarvis.assistant.ui.JarvisUiState
import com.jarvis.assistant.ui.components.ChatBubble
import com.jarvis.assistant.ui.components.ConnectionPill
import com.jarvis.assistant.ui.components.EmptyState
import com.jarvis.assistant.ui.theme.JarvisSpacing
import com.jarvis.assistant.ui.components.JarvisToggleChip
import com.jarvis.assistant.ui.components.ScreenHeader
import com.jarvis.assistant.ui.theme.JarvisCyan
import com.jarvis.assistant.ui.theme.JarvisDark
import com.jarvis.assistant.ui.theme.JarvisOutline
import com.jarvis.assistant.ui.theme.JarvisSurface
import com.jarvis.assistant.ui.theme.JarvisSurfaceElevated
import com.jarvis.assistant.ui.theme.JarvisTextSecondary
import com.jarvis.assistant.voice.VoiceState

private fun isListening(voiceState: VoiceState): Boolean =
    voiceState == VoiceState.LISTENING ||
        voiceState == VoiceState.COMMAND_LISTENING ||
        voiceState == VoiceState.WAKE ||
        voiceState == VoiceState.ACKNOWLEDGING

@Composable
fun ConversationScreen(
    uiState: JarvisUiState,
    onBack: () -> Unit,
    onSend: (String) -> Unit,
    onStartListening: () -> Unit = {},
    onToggleWakeListening: () -> Unit = {}
) {
    var text by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val listeningNow = isListening(uiState.voiceState)

    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) onStartListening()
    }

    val handleMicClick = {
        if (uiState.permissionState.isMicrophoneGranted) {
            onStartListening()
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    fun submit() {
        val trimmed = text.trim()
        if (trimmed.isNotEmpty()) {
            onSend(trimmed)
            text = ""
        }
    }

    LaunchedEffect(uiState.messages.size) {
        if (uiState.messages.isNotEmpty()) {
            listState.animateScrollToItem(uiState.messages.lastIndex)
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        ScreenHeader(
            title = "Conversation",
            subtitle = "Voice and text commands",
            onBack = onBack,
            trailing = { ConnectionPill(uiState.connectionState) }
        )

        if (uiState.messages.isEmpty()) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                EmptyState(
                    icon = Icons.Filled.ChatBubbleOutline,
                    title = "Ready when you are",
                    message = "Tap the mic to speak, or type a command like \u201copen YouTube\u201d or \u201cturn on torch\u201d."
                )
            }
        } else {
            LazyColumn(
                state = listState,
                verticalArrangement = Arrangement.spacedBy(JarvisSpacing.sm),
                contentPadding = PaddingValues(vertical = JarvisSpacing.sm),
                modifier = Modifier.weight(1f).fillMaxWidth()
            ) {
                items(uiState.messages) { ChatBubble(it) }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(JarvisSpacing.xs),
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                placeholder = {
                    Text(
                        text = if (listeningNow) "Listening\u2026 speak now" else "Type a command\u2026",
                        color = if (listeningNow) JarvisCyan else JarvisTextSecondary
                    )
                },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = JarvisCyan,
                    unfocusedBorderColor = JarvisOutline,
                    cursorColor = JarvisCyan,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedContainerColor = JarvisSurface,
                    unfocusedContainerColor = JarvisSurface
                ),
                modifier = Modifier.weight(1f)
            )

            Surface(
                onClick = { handleMicClick() },
                shape = MaterialTheme.shapes.small,
                color = if (listeningNow) JarvisCyan else JarvisSurfaceElevated,
                border = BorderStroke(1.dp, if (listeningNow) JarvisCyan else JarvisOutline),
                modifier = Modifier.size(56.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Filled.Mic,
                        contentDescription = if (listeningNow) "Listening" else "Speak",
                        tint = if (listeningNow) JarvisDark else JarvisCyan
                    )
                }
            }

            Surface(
                onClick = { submit() },
                enabled = text.isNotBlank(),
                shape = MaterialTheme.shapes.small,
                color = if (text.isNotBlank()) JarvisCyan else JarvisSurfaceElevated,
                border = BorderStroke(1.dp, if (text.isNotBlank()) JarvisCyan else JarvisOutline),
                modifier = Modifier.size(56.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Filled.Send,
                        contentDescription = "Send",
                        tint = if (text.isNotBlank()) JarvisDark else JarvisTextSecondary
                    )
                }
            }
        }

        Spacer(Modifier.height(JarvisSpacing.xs))

        JarvisToggleChip(
            label = if (uiState.wakeListening) {
                "Wake word on \u2014 say \u201cJarvis\u201d"
            } else {
                "Wake word paused"
            },
            icon = Icons.Filled.Mic,
            active = uiState.wakeListening,
            onClick = onToggleWakeListening,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(JarvisSpacing.sm))
    }
}
