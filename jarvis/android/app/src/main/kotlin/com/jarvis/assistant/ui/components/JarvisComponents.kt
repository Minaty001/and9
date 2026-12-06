package com.jarvis.assistant.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.jarvis.assistant.memory.MessageLog
import com.jarvis.assistant.network.ConnectionState
import com.jarvis.assistant.ui.permissions.JarvisPermission
import com.jarvis.assistant.ui.theme.JarvisAmber
import com.jarvis.assistant.ui.theme.JarvisBlue
import com.jarvis.assistant.ui.theme.JarvisCard
import com.jarvis.assistant.ui.theme.JarvisCyan
import com.jarvis.assistant.ui.theme.JarvisDanger
import com.jarvis.assistant.ui.theme.JarvisGreen
import com.jarvis.assistant.ui.theme.JarvisOutline
import com.jarvis.assistant.ui.theme.JarvisOutlineStrong
import com.jarvis.assistant.ui.theme.JarvisSpacing
import com.jarvis.assistant.ui.theme.JarvisSurface
import com.jarvis.assistant.ui.theme.JarvisSurfaceElevated
import com.jarvis.assistant.ui.theme.JarvisTextMuted
import com.jarvis.assistant.ui.theme.JarvisTextPrimary
import com.jarvis.assistant.ui.theme.JarvisTextSecondary
import com.jarvis.assistant.ui.theme.LocalReducedMotion
import com.jarvis.assistant.voice.VoiceState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

fun voiceStatusText(state: VoiceState, wakeListening: Boolean): String = when (state) {
    VoiceState.DISABLED -> "Wake word off"
    VoiceState.WAKE_LISTENING, VoiceState.WAKE -> "Say \u201cHey Jarvis\u201d"
    VoiceState.ACKNOWLEDGING -> "Yes boss\u2026"
    VoiceState.COMMAND_LISTENING, VoiceState.LISTENING -> "Listening\u2026"
    VoiceState.PROCESSING -> "Thinking\u2026"
    VoiceState.SPEAKING -> "Speaking\u2026"
    VoiceState.RECOVERING, VoiceState.ERROR -> "Recovering\u2026"
    VoiceState.IDLE -> if (wakeListening) "Listening for wake word" else "Tap the mic to speak"
}

fun voiceStatusTone(state: VoiceState): Color = when (state) {
    VoiceState.COMMAND_LISTENING, VoiceState.LISTENING, VoiceState.ACKNOWLEDGING -> JarvisCyan
    VoiceState.PROCESSING -> JarvisAmber
    VoiceState.SPEAKING -> JarvisGreen
    VoiceState.ERROR, VoiceState.RECOVERING -> JarvisDanger
    VoiceState.WAKE_LISTENING, VoiceState.WAKE -> JarvisBlue
    else -> JarvisTextSecondary
}

fun isVoiceActive(state: VoiceState): Boolean = state == VoiceState.LISTENING ||
    state == VoiceState.COMMAND_LISTENING ||
    state == VoiceState.ACKNOWLEDGING ||
    state == VoiceState.PROCESSING ||
    state == VoiceState.SPEAKING

@Composable
fun ScreenTopBar(title: String, subtitle: String? = null) {
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = JarvisSpacing.sm)) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = JarvisTextPrimary
        )
        if (subtitle != null) {
            Spacer(Modifier.height(JarvisSpacing.xxs))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = JarvisTextSecondary
            )
        }
    }
}

@Composable
fun ScreenHeader(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = JarvisSpacing.xxs),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = JarvisCyan
                )
            }
            Spacer(Modifier.width(JarvisSpacing.xxs))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = JarvisTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = JarvisTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(JarvisSpacing.xs))
            trailing()
        }
    }
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(Locale.getDefault()),
        style = MaterialTheme.typography.labelMedium,
        color = JarvisTextMuted,
        modifier = modifier.padding(vertical = JarvisSpacing.xs)
    )
}

@Composable
fun ConnectionPill(connectionState: ConnectionState) {
    val (label, color) = when (connectionState) {
        ConnectionState.CONNECTED -> "Online" to JarvisGreen
        ConnectionState.CONNECTING, ConnectionState.RECONNECTING -> "Connecting" to JarvisAmber
        ConnectionState.DISCONNECTED -> "Offline" to JarvisDanger
    }
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = color.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.35f)),
        contentColor = color
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        ) {
            Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(color))
            Spacer(Modifier.width(6.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun JarvisCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = MaterialTheme.shapes.large
    val border = BorderStroke(1.dp, JarvisOutline)
    if (onClick != null) {
        Surface(
            onClick = onClick,
            shape = shape,
            color = JarvisCard,
            border = border,
            modifier = modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(JarvisSpacing.md), content = content)
        }
    } else {
        Surface(
            shape = shape,
            color = JarvisCard,
            border = border,
            modifier = modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(JarvisSpacing.md), content = content)
        }
    }
}

@Composable
fun JarvisBanner(
    title: String,
    message: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tone: Color = JarvisAmber
) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = tone.copy(alpha = 0.10f),
        border = BorderStroke(1.dp, tone.copy(alpha = 0.45f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = tone, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(JarvisSpacing.sm))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = JarvisTextPrimary)
                Text(message, style = MaterialTheme.typography.bodySmall, color = JarvisTextSecondary)
            }
            Text(
                "Review",
                style = MaterialTheme.typography.labelMedium,
                color = tone,
                modifier = Modifier.padding(start = JarvisSpacing.xs)
            )
        }
    }
}

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    icon: ImageVector? = null
) {
    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        shape = MaterialTheme.shapes.small,
        colors = ButtonDefaults.buttonColors(
            containerColor = JarvisCyan,
            contentColor = Color(0xFF00141A),
            disabledContainerColor = JarvisOutlineStrong,
            disabledContentColor = JarvisTextMuted
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        modifier = modifier.fillMaxWidth().heightIn(min = 52.dp)
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = Color(0xFF00141A)
            )
        } else {
            if (icon != null) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(JarvisSpacing.xs))
            }
            Text(text, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
fun StatusBadge(text: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = color.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun MetricChip(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = JarvisSurfaceElevated,
        border = BorderStroke(1.dp, JarvisOutline),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
            Text(
                text = label.uppercase(Locale.getDefault()),
                style = MaterialTheme.typography.labelSmall,
                color = JarvisTextMuted
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodySmall,
                color = JarvisTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun JarvisToggleChip(
    label: String,
    icon: ImageVector,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tint = if (active) JarvisCyan else JarvisTextSecondary
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = if (active) JarvisCyan.copy(alpha = 0.12f) else JarvisSurfaceElevated,
        border = BorderStroke(1.dp, if (active) JarvisCyan.copy(alpha = 0.55f) else JarvisOutline),
        modifier = modifier
            .heightIn(min = 48.dp)
            .selectable(selected = active, role = Role.Switch, onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(7.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (active) JarvisCyan else JarvisTextSecondary,
                maxLines = 1
            )
        }
    }
}

@Composable
fun QuickActionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = JarvisCard,
        border = BorderStroke(1.dp, JarvisOutline),
        modifier = modifier.heightIn(min = 86.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(JarvisCyan.copy(alpha = 0.12f))
            ) {
                Icon(icon, contentDescription = null, tint = JarvisCyan, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(JarvisSpacing.sm))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleSmall,
                    color = JarvisTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = JarvisTextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun VoiceOrb(
    voiceState: VoiceState,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    diameter: androidx.compose.ui.unit.Dp = 196.dp
) {
    val reducedMotion = LocalReducedMotion.current
    val active = isVoiceActive(voiceState)
    val tone = voiceStatusTone(voiceState)
    val status = voiceStatusText(voiceState, wakeListening = false)

    val transition = if (active && !reducedMotion) {
        rememberInfiniteTransition(label = "voiceOrb")
    } else {
        null
    }
    val pulse = if (transition != null) {
        transition.animateFloat(
            initialValue = 0.9f,
            targetValue = 1.08f,
            animationSpec = infiniteRepeatable(
                tween(820, easing = FastOutSlowInEasing),
                RepeatMode.Reverse
            ),
            label = "orbPulse"
        ).value
    } else {
        1f
    }
    val rotation = if (transition != null) {
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(12000, easing = LinearEasing), RepeatMode.Restart),
            label = "orbRotation"
        ).value
    } else {
        0f
    }
    val wave = if (transition != null) {
        transition.animateFloat(
            initialValue = 0f,
            targetValue = (2 * Math.PI).toFloat(),
            animationSpec = infiniteRepeatable(tween(1300, easing = LinearEasing), RepeatMode.Restart),
            label = "orbWave"
        ).value
    } else {
        0f
    }

    val interaction = if (onClick != null) {
        Modifier.clickable(role = Role.Button, onClickLabel = "Tap to speak", onClick = onClick)
    } else {
        Modifier
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(diameter)
            .then(interaction)
            .semantics {
                contentDescription = "JARVIS voice assistant. $status"
                stateDescription = status
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = size.minDimension / 2f
            val glowAlpha = if (active) 0.20f else 0.10f
            val glowRadius = radius * 0.98f * pulse

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(tone.copy(alpha = glowAlpha), Color.Transparent),
                    center = center,
                    radius = glowRadius
                ),
                radius = glowRadius
            )
            drawCircle(
                color = tone.copy(alpha = 0.30f),
                radius = radius * 0.82f,
                style = Stroke(width = 1.5.dp.toPx())
            )
            drawCircle(
                color = tone.copy(alpha = 0.16f),
                radius = radius * 0.62f,
                style = Stroke(width = 1.dp.toPx())
            )

            val barCount = 48
            for (i in 0 until barCount) {
                val angleDeg = (i * 360f / barCount) + (if (active) rotation else 0f)
                val angleRad = Math.toRadians(angleDeg.toDouble()).toFloat()
                val inner = radius * 0.86f
                val factor = if (active) {
                    0.35f + 0.65f * abs(sin(i * 0.55f + wave))
                } else {
                    0.16f
                }
                val outer = inner + radius * 0.10f * factor
                drawLine(
                    color = tone.copy(alpha = if (active) 0.78f else 0.26f),
                    start = Offset(center.x + inner * cos(angleRad), center.y + inner * sin(angleRad)),
                    end = Offset(center.x + outer * cos(angleRad), center.y + outer * sin(angleRad)),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            drawCircle(color = JarvisSurface, radius = radius * 0.42f)
            drawCircle(
                color = tone.copy(alpha = 0.55f),
                radius = radius * 0.42f,
                style = Stroke(width = 1.5.dp.toPx())
            )
            drawCircle(
                color = tone.copy(alpha = 0.10f),
                radius = radius * 0.30f
            )
        }
        Icon(
            imageVector = Icons.Filled.Mic,
            contentDescription = null,
            tint = tone,
            modifier = Modifier.size(diameter * 0.22f)
        )
        // Small pulse ring drawn as a border so it stays inside the measured box.
        Box(
            modifier = Modifier
                .size(diameter * 0.78f)
                .border(
                    width = 1.dp,
                    color = tone.copy(alpha = if (active) 0.18f else 0.08f),
                    shape = CircleShape
                )
        )
    }
}

@Composable
fun ChatBubble(message: MessageLog, modifier: Modifier = Modifier) {
    val isUser = message.role == "user"
    val time = remember(message.timestamp) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(message.timestamp))
    }
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = if (isUser) "YOU" else "JARVIS",
                style = MaterialTheme.typography.labelSmall,
                color = if (isUser) JarvisBlue else JarvisCyan
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = time,
                style = MaterialTheme.typography.labelSmall,
                color = JarvisTextMuted
            )
        }
        Spacer(Modifier.height(4.dp))
        Surface(
            shape = if (isUser) {
                RoundedCornerShape(16.dp, 16.dp, 4.dp, 16.dp)
            } else {
                RoundedCornerShape(16.dp, 16.dp, 16.dp, 4.dp)
            },
            color = if (isUser) JarvisCyan else JarvisCard,
            contentColor = if (isUser) Color(0xFF00141A) else JarvisTextPrimary,
            border = if (isUser) null else BorderStroke(1.dp, JarvisOutline),
            modifier = Modifier.fillMaxWidth(0.88f)
        ) {
            Text(
                text = message.text,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp)
            )
        }
    }
}

@Composable
fun PermissionCard(
    permission: JarvisPermission,
    granted: Boolean,
    onGrant: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = if (granted) JarvisGreen else JarvisCyan
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = JarvisCard,
        border = BorderStroke(1.dp, if (granted) JarvisGreen.copy(alpha = 0.35f) else JarvisOutline),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.12f))
            ) {
                Icon(permission.icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(JarvisSpacing.sm))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        permission.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = JarvisTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (permission.required) {
                        Spacer(Modifier.width(6.dp))
                        StatusBadge("Required", JarvisAmber)
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    permission.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = JarvisTextSecondary,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(JarvisSpacing.xs))
            if (granted) {
                Icon(
                    Icons.Filled.CheckCircle,
                    contentDescription = "Granted",
                    tint = JarvisGreen,
                    modifier = Modifier.size(24.dp)
                )
            } else {
                Button(
                    onClick = onGrant,
                    shape = MaterialTheme.shapes.small,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = JarvisCyan.copy(alpha = 0.16f),
                        contentColor = JarvisCyan
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Grant", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
fun EmptyState(
    icon: ImageVector,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(JarvisSpacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(JarvisCyan.copy(alpha = 0.10f))
                .border(1.dp, JarvisCyan.copy(alpha = 0.30f), CircleShape)
        ) {
            Icon(icon, contentDescription = null, tint = JarvisCyan, modifier = Modifier.size(26.dp))
        }
        Spacer(Modifier.height(JarvisSpacing.md))
        Text(
            title,
            style = MaterialTheme.typography.headlineSmall,
            color = JarvisTextPrimary,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(6.dp))
        Text(
            message,
            style = MaterialTheme.typography.bodyMedium,
            color = JarvisTextSecondary,
            textAlign = TextAlign.Center
        )
        if (action != null) {
            Spacer(Modifier.height(JarvisSpacing.md))
            action()
        }
    }
}

data class JarvisNavItem(
    val label: String,
    val icon: ImageVector,
    val selected: Boolean,
    val onClick: () -> Unit
)

@Composable
fun JarvisBottomBar(items: List<JarvisNavItem>) {
    NavigationBar(
        containerColor = JarvisSurface.copy(alpha = 0.98f),
        tonalElevation = 0.dp,
        modifier = Modifier.border(width = 1.dp, color = JarvisOutline)
    ) {
        items.forEach { item ->
            NavigationBarItem(
                selected = item.selected,
                onClick = item.onClick,
                icon = {
                    Icon(item.icon, contentDescription = null, modifier = Modifier.size(24.dp))
                },
                label = {
                    Text(
                        item.label,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                alwaysShowLabel = true,
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = JarvisCyan,
                    selectedTextColor = JarvisCyan,
                    indicatorColor = JarvisCyan.copy(alpha = 0.14f),
                    unselectedIconColor = JarvisTextMuted,
                    unselectedTextColor = JarvisTextMuted
                )
            )
        }
    }
}

@Composable
fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = JarvisTextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = JarvisTextSecondary)
        }
        Spacer(Modifier.width(JarvisSpacing.sm))
        Switch(
            checked = checked,
            onCheckedChange = null,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color(0xFF00141A),
                checkedTrackColor = JarvisCyan,
                uncheckedThumbColor = JarvisTextMuted,
                uncheckedTrackColor = JarvisSurfaceElevated,
                uncheckedBorderColor = JarvisOutlineStrong
            )
        )
    }
}

@Composable
fun SegmentedOptions(
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth().selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(JarvisSpacing.xs)
    ) {
        options.forEach { option ->
            val isSelected = option == selected
            Surface(
                shape = MaterialTheme.shapes.small,
                color = if (isSelected) JarvisCyan.copy(alpha = 0.14f) else JarvisSurfaceElevated,
                border = BorderStroke(1.dp, if (isSelected) JarvisCyan.copy(alpha = 0.55f) else JarvisOutline),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .selectable(
                        selected = isSelected,
                        role = Role.RadioButton,
                        onClick = { onSelect(option) }
                    )
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        option,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isSelected) JarvisCyan else JarvisTextSecondary,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun JarvisDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(
        modifier = modifier.padding(vertical = JarvisSpacing.sm),
        thickness = 1.dp,
        color = JarvisOutline.copy(alpha = 0.6f)
    )
}
