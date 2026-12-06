package com.jarvis.assistant.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.jarvis.assistant.ui.JarvisUiState
import com.jarvis.assistant.ui.components.ConnectionPill
import com.jarvis.assistant.ui.components.EmptyState
import com.jarvis.assistant.ui.components.JarvisCard
import com.jarvis.assistant.ui.theme.JarvisSpacing
import com.jarvis.assistant.ui.components.ScreenHeader
import com.jarvis.assistant.ui.components.StatusBadge
import com.jarvis.assistant.ui.theme.JarvisCyan
import com.jarvis.assistant.ui.theme.JarvisSurfaceElevated
import com.jarvis.assistant.ui.theme.JarvisTextMuted
import com.jarvis.assistant.ui.theme.JarvisTextPrimary
import com.jarvis.assistant.ui.theme.JarvisTextSecondary

@Composable
fun ProvidersScreen(
    uiState: JarvisUiState,
    onBack: () -> Unit,
    onSelectProvider: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        ScreenHeader(
            title = "LLM Providers",
            subtitle = "Choose the model that powers JARVIS",
            onBack = onBack,
            trailing = { ConnectionPill(uiState.connectionState) }
        )

        Surface(
            shape = MaterialTheme.shapes.small,
            color = JarvisSurfaceElevated,
            modifier = Modifier.fillMaxWidth().padding(vertical = JarvisSpacing.xs)
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                Text(
                    "GATEWAY",
                    style = MaterialTheme.typography.labelSmall,
                    color = JarvisTextMuted
                )
                Text(
                    uiState.backendUrl,
                    style = MaterialTheme.typography.bodySmall,
                    color = JarvisTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (uiState.providersLoading) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = JarvisSpacing.sm)
            ) {
                CircularProgressIndicator(
                    strokeWidth = 2.dp,
                    color = JarvisCyan,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(JarvisSpacing.xs))
                Text(
                    "Fetching providers\u2026",
                    style = MaterialTheme.typography.bodySmall,
                    color = JarvisTextSecondary
                )
            }
        }

        if (uiState.providers.isEmpty() && !uiState.providersLoading) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                EmptyState(
                    icon = Icons.Filled.Cloud,
                    title = "No providers found",
                    message = "Check the backend gateway, then try again."
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(JarvisSpacing.xs),
                contentPadding = PaddingValues(vertical = JarvisSpacing.xs),
                modifier = Modifier.weight(1f).fillMaxWidth()
            ) {
                items(uiState.providers) { provider ->
                    ProviderRow(
                        provider = provider,
                        isActive = provider == uiState.activeProvider,
                        model = uiState.activeModel,
                        onClick = { onSelectProvider(provider) }
                    )
                }
            }
        }

        Spacer(Modifier.height(JarvisSpacing.md))
    }
}

@Composable
private fun ProviderRow(
    provider: String,
    isActive: Boolean,
    model: String,
    onClick: () -> Unit
) {
    JarvisCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isActive) {
                    JarvisCyan.copy(alpha = 0.14f)
                } else {
                    JarvisSurfaceElevated
                },
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Filled.Cloud,
                        contentDescription = null,
                        tint = if (isActive) JarvisCyan else JarvisTextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(Modifier.width(JarvisSpacing.sm))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    provider.replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.titleSmall,
                    color = JarvisTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    if (isActive) "Active \u00b7 $model" else "Tap to activate",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isActive) JarvisCyan else JarvisTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (isActive) {
                Spacer(Modifier.width(JarvisSpacing.xs))
                StatusBadge("Active", JarvisCyan)
                Spacer(Modifier.width(JarvisSpacing.xs))
                Icon(
                    Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = JarvisCyan,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
