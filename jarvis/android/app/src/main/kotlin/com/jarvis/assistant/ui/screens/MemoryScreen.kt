package com.jarvis.assistant.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.jarvis.assistant.memory.MessageLog
import com.jarvis.assistant.ui.JarvisUiState
import com.jarvis.assistant.ui.components.EmptyState
import com.jarvis.assistant.ui.theme.JarvisSpacing
import com.jarvis.assistant.ui.components.MetricChip
import com.jarvis.assistant.ui.components.ScreenHeader
import com.jarvis.assistant.ui.components.StatusBadge
import com.jarvis.assistant.ui.theme.JarvisBlue
import com.jarvis.assistant.ui.theme.JarvisCard
import com.jarvis.assistant.ui.theme.JarvisCyan
import com.jarvis.assistant.ui.theme.JarvisDanger
import com.jarvis.assistant.ui.theme.JarvisGreen
import com.jarvis.assistant.ui.theme.JarvisOutline
import com.jarvis.assistant.ui.theme.JarvisSurface
import com.jarvis.assistant.ui.theme.JarvisSurfaceElevated
import com.jarvis.assistant.ui.theme.JarvisTextMuted
import com.jarvis.assistant.ui.theme.JarvisTextPrimary
import com.jarvis.assistant.ui.theme.JarvisTextSecondary
import com.jarvis.assistant.ui.theme.LocalReducedMotion
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MemoryScreen(
    uiState: JarvisUiState,
    onBack: () -> Unit,
    onDeleteMessage: (Long) -> Unit,
    onClearHistory: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var showClearDialog by remember { mutableStateOf(false) }

    val filteredMessages = remember(uiState.messages, searchQuery) {
        if (searchQuery.isBlank()) {
            uiState.messages
        } else {
            uiState.messages.filter { it.text.contains(searchQuery, ignoreCase = true) }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("Clear all memories?", color = JarvisTextPrimary) },
            text = {
                Text(
                    "This removes every stored conversation turn from local memory.",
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
                    Text("Clear all", color = JarvisDanger)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Cancel", color = JarvisTextSecondary)
                }
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        ScreenHeader(
            title = "Memory",
            subtitle = "Stored conversation context",
            onBack = onBack,
            trailing = { StatusBadge("Local", JarvisGreen) }
        )

        Row(
            modifier = Modifier.fillMaxWidth().padding(top = JarvisSpacing.xxs),
            horizontalArrangement = Arrangement.spacedBy(JarvisSpacing.xs)
        ) {
            MetricChip(
                label = "Turns",
                value = uiState.messages.size.toString(),
                modifier = Modifier.weight(1f)
            )
            MetricChip(
                label = "Matching",
                value = filteredMessages.size.toString(),
                modifier = Modifier.weight(1f)
            )
            if (uiState.messages.isNotEmpty()) {
                TextButton(onClick = { showClearDialog = true }) {
                    Text("Clear", color = JarvisDanger)
                }
            }
        }

        Spacer(Modifier.height(JarvisSpacing.sm))

        KnowledgeGraphCard(uiState = uiState)

        Spacer(Modifier.height(JarvisSpacing.sm))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = {
                Text(
                    "Search memories and facts\u2026",
                    style = MaterialTheme.typography.bodySmall,
                    color = JarvisTextMuted
                )
            },
            leadingIcon = {
                Icon(
                    Icons.Filled.Search,
                    contentDescription = null,
                    tint = JarvisCyan,
                    modifier = Modifier.size(18.dp)
                )
            },
            singleLine = true,
            shape = MaterialTheme.shapes.medium,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = JarvisCyan,
                unfocusedBorderColor = JarvisOutline,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                cursorColor = JarvisCyan,
                focusedContainerColor = JarvisSurface,
                unfocusedContainerColor = JarvisSurface
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(JarvisSpacing.sm))

        if (filteredMessages.isEmpty()) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                EmptyState(
                    icon = Icons.Filled.Storage,
                    title = if (searchQuery.isBlank()) "No memories yet" else "No matches",
                    message = if (searchQuery.isBlank()) {
                        "Talk to JARVIS to build up local context."
                    } else {
                        "Try a different search term."
                    }
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(JarvisSpacing.xs),
                contentPadding = PaddingValues(bottom = JarvisSpacing.lg),
                modifier = Modifier.fillMaxWidth().weight(1f)
            ) {
                items(filteredMessages.reversed(), key = { it.timestamp }) { msg ->
                    MemoryItemCard(
                        message = msg,
                        onDelete = { onDeleteMessage(msg.timestamp) }
                    )
                }
            }
        }
    }
}

@Composable
fun KnowledgeGraphCard(uiState: JarvisUiState) {
    val reducedMotion = LocalReducedMotion.current
    val transition = if (!reducedMotion) {
        rememberInfiniteTransition(label = "memoryGraph")
    } else {
        null
    }
    val pulse = if (transition != null) {
        transition.animateFloat(
            initialValue = 0.55f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                tween(2200, easing = FastOutSlowInEasing),
                RepeatMode.Reverse
            ),
            label = "memoryPulse"
        ).value
    } else {
        1f
    }

    Surface(
        shape = MaterialTheme.shapes.large,
        color = JarvisCard,
        border = androidx.compose.foundation.BorderStroke(1.dp, JarvisOutline),
        modifier = Modifier.fillMaxWidth().height(170.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val node1 = Offset(w * 0.22f, h * 0.36f)
                val node2 = Offset(w * 0.50f, h * 0.22f)
                val node3 = Offset(w * 0.78f, h * 0.38f)
                val node4 = Offset(w * 0.34f, h * 0.74f)
                val node5 = Offset(w * 0.68f, h * 0.72f)

                val lineColor = JarvisCyan.copy(alpha = 0.28f * pulse)
                listOf(
                    node1 to node2,
                    node2 to node3,
                    node1 to node4,
                    node2 to node4,
                    node2 to node5,
                    node4 to node5,
                    node3 to node5
                ).forEach { (start, end) ->
                    drawLine(lineColor, start, end, strokeWidth = 1.5.dp.toPx())
                }

                listOf(
                    node1 to JarvisBlue,
                    node2 to JarvisCyan,
                    node3 to JarvisCyan,
                    node4 to JarvisGreen,
                    node5 to JarvisGreen
                ).forEach { (node, color) ->
                    drawCircle(color = color.copy(alpha = 0.18f), radius = 10.dp.toPx(), center = node)
                    drawCircle(color = color.copy(alpha = 0.9f * pulse), radius = 3.dp.toPx(), center = node)
                }
            }

            Box(modifier = Modifier.fillMaxSize().padding(10.dp)) {
                GraphNodeBadge(
                    label = "You",
                    color = JarvisBlue,
                    modifier = Modifier.align(Alignment.TopStart).padding(start = 8.dp, top = 14.dp)
                )
                GraphNodeBadge(
                    label = "JARVIS",
                    color = JarvisCyan,
                    modifier = Modifier.align(Alignment.TopCenter).padding(top = 2.dp)
                )
                GraphNodeBadge(
                    label = "Local memory",
                    color = JarvisGreen,
                    modifier = Modifier.align(Alignment.BottomStart).padding(start = 16.dp, bottom = 12.dp)
                )
                GraphNodeBadge(
                    label = "${uiState.messages.size} turns",
                    color = JarvisGreen,
                    modifier = Modifier.align(Alignment.BottomEnd).padding(end = 12.dp, bottom = 10.dp)
                )
            }
        }
    }
}

@Composable
fun GraphNodeBadge(label: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = color.copy(alpha = 0.14f),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.4f)),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(color))
            Spacer(Modifier.width(5.dp))
            Text(
                label,
                color = JarvisTextPrimary,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun MemoryItemCard(message: MessageLog, onDelete: () -> Unit) {
    val isUser = message.role == "user"
    val accent = if (isUser) JarvisBlue else JarvisCyan
    val timeStr = remember(message.timestamp) {
        SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(message.timestamp))
    }

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = JarvisCard,
        border = androidx.compose.foundation.BorderStroke(1.dp, JarvisOutline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(start = 14.dp, top = 12.dp, end = 4.dp, bottom = 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusBadge(if (isUser) "User" else "JARVIS", accent)
                Spacer(Modifier.width(JarvisSpacing.xs))
                Text(
                    timeStr,
                    style = MaterialTheme.typography.labelSmall,
                    color = JarvisTextMuted,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDelete, modifier = Modifier.size(44.dp)) {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = "Delete memory",
                        tint = JarvisDanger.copy(alpha = 0.8f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(Modifier.height(JarvisSpacing.xxs))
            Text(
                message.text,
                style = MaterialTheme.typography.bodySmall,
                color = JarvisTextPrimary
            )
            Spacer(Modifier.height(JarvisSpacing.xxs))
        }
    }
}
