package com.jarvis.assistant.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.jarvis.assistant.ui.JarvisUiState
import com.jarvis.assistant.ui.components.ConnectionPill
import com.jarvis.assistant.ui.components.JarvisCard
import com.jarvis.assistant.ui.components.JarvisDivider
import com.jarvis.assistant.ui.theme.JarvisSpacing
import com.jarvis.assistant.ui.components.ScreenHeader
import com.jarvis.assistant.ui.components.SectionLabel
import com.jarvis.assistant.ui.components.SegmentedOptions
import com.jarvis.assistant.ui.components.SettingSwitchRow
import com.jarvis.assistant.ui.theme.JarvisAmber
import com.jarvis.assistant.ui.theme.JarvisCyan
import com.jarvis.assistant.ui.theme.JarvisDanger
import com.jarvis.assistant.ui.theme.JarvisDark
import com.jarvis.assistant.ui.theme.JarvisGreen
import com.jarvis.assistant.ui.theme.JarvisOutline
import com.jarvis.assistant.ui.theme.JarvisSurfaceElevated
import com.jarvis.assistant.ui.theme.JarvisTextMuted
import com.jarvis.assistant.ui.theme.JarvisTextPrimary
import com.jarvis.assistant.ui.theme.JarvisTextSecondary

@Composable
fun SettingsScreen(
    uiState: JarvisUiState,
    onBack: () -> Unit,
    onUpdateBackendUrl: (String) -> Unit,
    onPingBackend: (String) -> Unit,
    onToggleTts: (Boolean) -> Unit,
    onSelectSpeechRate: (Float) -> Unit,
    onSelectWakeSensitivity: (String) -> Unit,
    onClearHistory: () -> Unit
) {
    var urlInput by remember(uiState.backendUrl) { mutableStateOf(uiState.backendUrl) }
    var showClearDialog by remember { mutableStateOf(false) }

    val presets = listOf(
        "Render Cloud" to "https://and9-1.onrender.com",
        "Emulator" to "http://10.0.2.2:8000",
        "Localhost" to "http://127.0.0.1:8000"
    )
    val rates = listOf(0.8f to "0.8x", 1.0f to "1.0x", 1.2f to "1.2x", 1.5f to "1.5x")
    val rateLabels = rates.map { it.second }
    val selectedRate = rates.firstOrNull { it.first == uiState.speechRate }?.second ?: "1.0x"

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("Clear conversation memory?", color = JarvisTextPrimary) },
            text = {
                Text(
                    "This removes all stored conversation turns from local memory.",
                    color = JarvisTextSecondary
                )
            },
            containerColor = JarvisSurfaceElevated,
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearHistory()
                        showClearDialog = false
                    }
                ) {
                    Text("Clear", color = JarvisDanger)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Cancel", color = JarvisTextSecondary)
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        ScreenHeader(
            title = "Settings",
            subtitle = "Gateway, voice and memory",
            onBack = onBack,
            trailing = { ConnectionPill(uiState.connectionState) }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(JarvisSpacing.md)
        ) {
            JarvisCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.Cloud,
                        contentDescription = null,
                        tint = JarvisCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(JarvisSpacing.xs))
                    Text(
                        "Backend gateway",
                        style = MaterialTheme.typography.titleSmall,
                        color = JarvisTextPrimary
                    )
                }

                Spacer(Modifier.height(JarvisSpacing.sm))

                OutlinedTextField(
                    value = urlInput,
                    onValueChange = { urlInput = it },
                    label = { Text("Base URL") },
                    singleLine = true,
                    shape = MaterialTheme.shapes.small,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = JarvisCyan,
                        unfocusedBorderColor = JarvisOutline,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        cursorColor = JarvisCyan,
                        focusedLabelColor = JarvisCyan,
                        unfocusedLabelColor = JarvisTextMuted
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(JarvisSpacing.xs))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(JarvisSpacing.xs)) {
                    items(presets) { (label, presetUrl) ->
                        val isSelected = urlInput == presetUrl
                        FilterChip(
                            selected = isSelected,
                            onClick = { urlInput = presetUrl },
                            label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = JarvisCyan.copy(alpha = 0.16f),
                                selectedLabelColor = JarvisCyan,
                                containerColor = JarvisSurfaceElevated,
                                labelColor = JarvisTextSecondary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = if (isSelected) JarvisCyan else JarvisOutline
                            )
                        )
                    }
                }

                if (uiState.pingResult != null || uiState.isPinging) {
                    Spacer(Modifier.height(JarvisSpacing.xs))
                    val online = uiState.pingResult?.contains("Online") == true
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = if (online) {
                            JarvisGreen.copy(alpha = 0.10f)
                        } else {
                            JarvisAmber.copy(alpha = 0.10f)
                        },
                        border = BorderStroke(
                            1.dp,
                            (if (online) JarvisGreen else JarvisAmber).copy(alpha = 0.4f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            if (uiState.isPinging) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = JarvisCyan
                                )
                                Spacer(Modifier.width(JarvisSpacing.xs))
                                Text(
                                    "Testing connection\u2026",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = JarvisTextSecondary
                                )
                            } else {
                                Icon(
                                    Icons.Filled.NetworkCheck,
                                    contentDescription = null,
                                    tint = if (online) JarvisGreen else JarvisAmber,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(JarvisSpacing.xs))
                                Text(
                                    uiState.pingResult.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (online) JarvisGreen else JarvisAmber
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(JarvisSpacing.sm))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(JarvisSpacing.xs)
                ) {
                    OutlinedButton(
                        onClick = { onPingBackend(urlInput) },
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, JarvisCyan.copy(alpha = 0.5f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = JarvisCyan),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text("Test ping", style = MaterialTheme.typography.labelLarge)
                    }
                    Button(
                        onClick = { onUpdateBackendUrl(urlInput) },
                        shape = MaterialTheme.shapes.small,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = JarvisCyan,
                            contentColor = JarvisDark
                        ),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text("Save", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            JarvisCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.VolumeUp,
                        contentDescription = null,
                        tint = JarvisCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(JarvisSpacing.xs))
                    Text(
                        "Voice and speech",
                        style = MaterialTheme.typography.titleSmall,
                        color = JarvisTextPrimary
                    )
                }

                SettingSwitchRow(
                    title = "Voice responses",
                    subtitle = "Speak assistant answers aloud",
                    checked = uiState.isTtsEnabled,
                    onCheckedChange = onToggleTts
                )

                JarvisDivider()

                SectionLabel("Speech rate")
                SegmentedOptions(
                    options = rateLabels,
                    selected = selectedRate,
                    onSelect = { label ->
                        rates.firstOrNull { it.second == label }?.first?.let(onSelectSpeechRate)
                    }
                )

                Spacer(Modifier.height(JarvisSpacing.sm))
                SectionLabel("Wake word sensitivity")
                SegmentedOptions(
                    options = listOf("Low", "Balanced", "High"),
                    selected = uiState.wakeSensitivity,
                    onSelect = onSelectWakeSensitivity
                )
            }

            JarvisCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = null,
                        tint = JarvisDanger,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(JarvisSpacing.xs))
                    Text(
                        "Memory and cache",
                        style = MaterialTheme.typography.titleSmall,
                        color = JarvisTextPrimary
                    )
                }
                Spacer(Modifier.height(JarvisSpacing.xs))
                Text(
                    "${uiState.messages.size} conversation turns stored locally.",
                    style = MaterialTheme.typography.bodySmall,
                    color = JarvisTextSecondary
                )
                Spacer(Modifier.height(JarvisSpacing.sm))
                OutlinedButton(
                    onClick = { showClearDialog = true },
                    shape = MaterialTheme.shapes.small,
                    border = BorderStroke(1.dp, JarvisDanger.copy(alpha = 0.5f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = JarvisDanger),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Clear local history", style = MaterialTheme.typography.labelLarge)
                }
            }

            JarvisCard {
                Text(
                    "JARVIS Android Runtime",
                    style = MaterialTheme.typography.labelMedium,
                    color = JarvisCyan
                )
                Spacer(Modifier.height(JarvisSpacing.xxs))
                Text(
                    "Version 1.0.0 \u00b7 Target SDK 34",
                    style = MaterialTheme.typography.bodySmall,
                    color = JarvisTextSecondary
                )
                Text(
                    "Pipeline: on-device voice \u2192 deterministic engine \u2192 cloud brain",
                    style = MaterialTheme.typography.bodySmall,
                    color = JarvisTextSecondary
                )
            }

            Spacer(Modifier.height(JarvisSpacing.lg))
        }
    }
}
