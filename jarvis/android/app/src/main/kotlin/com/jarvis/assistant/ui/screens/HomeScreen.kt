package com.jarvis.assistant.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicNone
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SettingsSuggest
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.jarvis.assistant.ui.JarvisUiState
import com.jarvis.assistant.ui.components.ConnectionPill
import com.jarvis.assistant.ui.components.JarvisBanner
import com.jarvis.assistant.ui.components.JarvisBottomBar
import com.jarvis.assistant.ui.components.JarvisCard
import com.jarvis.assistant.ui.components.JarvisNavItem
import com.jarvis.assistant.ui.components.JarvisToggleChip
import com.jarvis.assistant.ui.components.MetricChip
import com.jarvis.assistant.ui.components.QuickActionCard
import com.jarvis.assistant.ui.components.SectionLabel
import com.jarvis.assistant.ui.components.VoiceOrb
import com.jarvis.assistant.ui.components.voiceStatusText
import com.jarvis.assistant.ui.components.voiceStatusTone
import com.jarvis.assistant.ui.permissions.AllPermissions
import com.jarvis.assistant.ui.theme.JarvisCyan
import com.jarvis.assistant.ui.theme.JarvisSpacing
import com.jarvis.assistant.ui.theme.JarvisTextPrimary
import com.jarvis.assistant.ui.theme.JarvisTextSecondary

@Composable
fun HomeScreen(
    uiState: JarvisUiState,
    onOpenConversation: () -> Unit,
    onOpenProviders: () -> Unit,
    onOpenPermissions: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenMemory: () -> Unit,
    onQuickAction: (String) -> Unit,
    onStartListening: () -> Unit = {},
    onToggleWakeListening: () -> Unit = {},
    onToggleOverlay: () -> Unit = {}
) {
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

    Scaffold(
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        bottomBar = {
            JarvisBottomBar(
                listOf(
                    JarvisNavItem("Home", Icons.Filled.Home, true) {},
                    JarvisNavItem("Memory", Icons.Filled.Storage, false, onOpenMemory),
                    JarvisNavItem("Models", Icons.Filled.Cloud, false, onOpenProviders),
                    JarvisNavItem("Chat", Icons.Filled.ChatBubbleOutline, false, onOpenConversation),
                    JarvisNavItem("Settings", Icons.Filled.Settings, false, onOpenSettings)
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(JarvisSpacing.md))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "JARVIS",
                        style = MaterialTheme.typography.displayLarge,
                        color = JarvisCyan,
                        maxLines = 1
                    )
                    Text(
                        text = "Personal AI assistant",
                        style = MaterialTheme.typography.bodySmall,
                        color = JarvisTextSecondary
                    )
                }
                ConnectionPill(uiState.connectionState)
            }

            if (!uiState.permissionState.allRequiredGranted) {
                Spacer(Modifier.height(JarvisSpacing.md))
                JarvisBanner(
                    title = "Setup required",
                    message = "Tap to grant permissions (${uiState.permissionState.grantedCount}/${AllPermissions.list.size} active)",
                    icon = Icons.Filled.Warning,
                    onClick = onOpenPermissions
                )
            }

            Spacer(Modifier.height(JarvisSpacing.lg))

            Text(
                text = voiceStatusText(uiState.voiceState, uiState.wakeListening)
                    .uppercase(java.util.Locale.getDefault()),
                style = MaterialTheme.typography.labelMedium,
                color = voiceStatusTone(uiState.voiceState),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(JarvisSpacing.sm))

            VoiceOrb(
                voiceState = uiState.voiceState,
                onClick = handleMicClick
            )

            Spacer(Modifier.height(JarvisSpacing.sm))

            Row(
                horizontalArrangement = Arrangement.spacedBy(JarvisSpacing.xs),
                verticalAlignment = Alignment.CenterVertically
            ) {
                JarvisToggleChip(
                    label = if (uiState.wakeListening) "Wake word on" else "Wake word off",
                    icon = Icons.Filled.Mic,
                    active = uiState.wakeListening,
                    onClick = onToggleWakeListening
                )
                JarvisToggleChip(
                    label = if (uiState.isOverlayActive) "Overlay on" else "Floating UI",
                    icon = Icons.Filled.Layers,
                    active = uiState.isOverlayActive,
                    onClick = onToggleOverlay
                )
            }

            Spacer(Modifier.height(JarvisSpacing.lg))

            JarvisCard(onClick = onOpenConversation) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SectionLabel("Assistant", modifier = Modifier.weight(1f))
                    Text(
                        "Open chat",
                        style = MaterialTheme.typography.labelMedium,
                        color = JarvisCyan
                    )
                }
                Text(
                    text = uiState.lastResponse.ifBlank {
                        "Good to see you. What shall we work on today?"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = JarvisTextPrimary,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.height(JarvisSpacing.lg))

            SectionLabel("Quick actions", modifier = Modifier.fillMaxWidth())

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(JarvisSpacing.sm)
            ) {
                QuickActionCard(
                    icon = Icons.Filled.SettingsSuggest,
                    title = "Systems check",
                    subtitle = "Run a device diagnostic",
                    onClick = { onQuickAction("systems check") },
                    modifier = Modifier.weight(1f)
                )
                QuickActionCard(
                    icon = Icons.Filled.Analytics,
                    title = "Analyze data",
                    subtitle = "Summarise your context",
                    onClick = { onQuickAction("analyze data") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(JarvisSpacing.sm))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(JarvisSpacing.sm)
            ) {
                QuickActionCard(
                    icon = Icons.Filled.MicNone,
                    title = "Voice command",
                    subtitle = "Talk to JARVIS",
                    onClick = onOpenConversation,
                    modifier = Modifier.weight(1f)
                )
                QuickActionCard(
                    icon = Icons.Filled.Home,
                    title = "Home control",
                    subtitle = "Devices and routines",
                    onClick = { onQuickAction("home control") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(JarvisSpacing.sm))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(JarvisSpacing.sm)
            ) {
                QuickActionCard(
                    icon = Icons.Filled.CalendarMonth,
                    title = "Schedule",
                    subtitle = "Plan your day",
                    onClick = { onQuickAction("schedule") },
                    modifier = Modifier.weight(1f)
                )
                QuickActionCard(
                    icon = Icons.Filled.Storage,
                    title = "Memory",
                    subtitle = "Browse stored context",
                    onClick = onOpenMemory,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(JarvisSpacing.lg))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(JarvisSpacing.xs)
            ) {
                MetricChip(
                    label = "Provider",
                    value = uiState.activeProvider,
                    modifier = Modifier.weight(1f)
                )
                MetricChip(
                    label = "Environment",
                    value = uiState.environmentProfile,
                    modifier = Modifier.weight(1f)
                )
                MetricChip(
                    label = "SNR",
                    value = "${uiState.audioSnrDb.toInt()} dB",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(JarvisSpacing.xl))
        }
    }
}
