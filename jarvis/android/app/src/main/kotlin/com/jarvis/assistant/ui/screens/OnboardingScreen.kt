package com.jarvis.assistant.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.jarvis.assistant.ui.components.PermissionCard
import com.jarvis.assistant.ui.components.PrimaryButton
import com.jarvis.assistant.ui.components.ScreenTopBar
import com.jarvis.assistant.ui.permissions.AllPermissions
import com.jarvis.assistant.ui.permissions.GrantKind
import com.jarvis.assistant.ui.permissions.JarvisPermission
import com.jarvis.assistant.ui.theme.JarvisCyan
import com.jarvis.assistant.ui.theme.JarvisGreen
import com.jarvis.assistant.ui.theme.JarvisOutline
import com.jarvis.assistant.ui.theme.JarvisSpacing
import com.jarvis.assistant.ui.theme.JarvisTextMuted
import com.jarvis.assistant.ui.theme.JarvisTextSecondary

@Composable
fun OnboardingScreen(
    permissionState: com.jarvis.assistant.permissions.PermissionState,
    onRefresh: () -> Unit,
    onContinue: () -> Unit
) {
    val context = LocalContext.current

    val grantedById = mapOf(
        "microphone" to permissionState.isMicrophoneGranted,
        "notifications" to permissionState.isNotificationGranted,
        "accessibility" to permissionState.isAccessibilityGranted,
        "battery" to permissionState.isBatteryOptimizationIgnored,
        "camera" to permissionState.isCameraGranted,
        "call_phone" to permissionState.isCallPhoneGranted,
        "contacts" to permissionState.isContactsGranted,
        "sms" to permissionState.isSmsGranted,
        "digital_assistant" to permissionState.isDigitalAssistant
    )

    val runtimeLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        onRefresh()
    }

    fun requestRuntime(perms: List<JarvisPermission>) {
        val androidPerms = perms.mapNotNull { it.androidPermission }
            .distinct()
            .filter { it.isNotBlank() }
        if (androidPerms.isNotEmpty()) {
            runtimeLauncher.launch(androidPerms.toTypedArray())
        }
    }

    fun openSettings(action: String) {
        if (action == "ROLE_ASSISTANT") {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                runCatching {
                    val roleManager = context.getSystemService(android.app.role.RoleManager::class.java)
                    val intent = roleManager.createRequestRoleIntent(android.app.role.RoleManager.ROLE_ASSISTANT)
                    context.startActivity(intent)
                }
            } else {
                runCatching {
                    val intent = Intent(Settings.ACTION_VOICE_INPUT_SETTINGS).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK
                    }
                    context.startActivity(intent)
                }
            }
            return
        }
        runCatching {
            val intent = Intent(action).apply {
                if (action == Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS) {
                    data = Uri.parse("package:${context.packageName}")
                }
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        }
    }

    fun onGrant(permission: JarvisPermission) {
        if (permission.grant == GrantKind.RUNTIME) {
            requestRuntime(listOf(permission))
        } else {
            permission.settingsAction?.let { openSettings(it) }
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        Spacer(Modifier.height(JarvisSpacing.md))

        ScreenTopBar(
            title = "Welcome to JARVIS",
            subtitle = "Grant access below to activate your always-ready assistant."
        )

        val granted = permissionState.grantedCount
        val total = AllPermissions.list.size
        val progress = if (total > 0) granted.toFloat() / total else 0f

        Row(
            modifier = Modifier.fillMaxWidth().padding(top = JarvisSpacing.xs),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LinearProgressIndicator(
                progress = { progress },
                color = if (permissionState.allRequiredGranted) JarvisGreen else JarvisCyan,
                trackColor = JarvisOutline,
                modifier = Modifier.weight(1f).height(8.dp).clip(RoundedCornerShape(999.dp))
            )
            Spacer(Modifier.width(JarvisSpacing.sm))
            Text(
                text = "$granted/$total",
                style = MaterialTheme.typography.labelMedium,
                color = JarvisTextSecondary
            )
        }

        Text(
            text = if (permissionState.allRequiredGranted) {
                "All required access granted."
            } else {
                "Required permissions are marked below."
            },
            style = MaterialTheme.typography.bodySmall,
            color = JarvisTextMuted,
            modifier = Modifier.padding(top = JarvisSpacing.xs)
        )

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(JarvisSpacing.xs),
            contentPadding = PaddingValues(vertical = JarvisSpacing.md),
            modifier = Modifier.weight(1f).fillMaxWidth()
        ) {
            items(AllPermissions.list) { perm ->
                PermissionCard(
                    permission = perm,
                    granted = grantedById[perm.id] == true,
                    onGrant = { onGrant(perm) }
                )
            }
        }

        PrimaryButton(
            text = if (permissionState.allRequiredGranted) {
                "Continue"
            } else {
                "Grant required permissions ($granted/$total)"
            },
            onClick = {
                onRefresh()
                if (permissionState.allRequiredGranted) onContinue()
            },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(JarvisSpacing.md))

        LaunchedEffect(permissionState.allRequiredGranted) {
            if (permissionState.allRequiredGranted) onContinue()
        }
    }
}
