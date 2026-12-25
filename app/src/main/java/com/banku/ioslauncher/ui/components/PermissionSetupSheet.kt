package com.banku.ioslauncher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PhoneIphone
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.banku.ioslauncher.system.PermissionManager
import com.banku.ioslauncher.system.PermissionStatus
import com.banku.ioslauncher.ui.theme.IosBlue
import com.banku.ioslauncher.ui.theme.IosGreen
import com.banku.ioslauncher.ui.theme.IosOrange

@Composable
fun PermissionSetupSheet(
    status: PermissionStatus,
    dynamicIslandOverlayEnabled: Boolean,
    iosLockScreenEnabled: Boolean,
    onToggleDynamicIslandOverlay: (Boolean) -> Unit,
    onToggleIosLockScreen: (Boolean) -> Unit,
    onRequestRuntimePermissions: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xF20B0B10))
            .navigationBarsPadding()
            .padding(top = 36.dp, start = 18.dp, end = 18.dp, bottom = 20.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "iOS Full System Setup",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${status.grantedCount} of ${status.totalCount} permissions enabled",
                        color = if (status.grantedCount == status.totalCount) IosGreen else IosOrange,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Text(
                    text = "Done",
                    color = IosBlue,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onDismiss() }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                item {
                    PermissionRowCard(
                        icon = Icons.Rounded.Home,
                        title = "Default Home Launcher",
                        subtitle = "Replaces your Android home screen permanently with iOS.",
                        granted = status.isDefaultHome,
                        onClick = { PermissionManager.openHomeSettings(context) }
                    )
                }
                item {
                    PermissionRowCard(
                        icon = Icons.Rounded.Keyboard,
                        title = "iOS Keyboard Pro",
                        subtitle = if (status.isIosKeyboardEnabled)
                            "Enabled! Tap again to switch your active keyboard to iOS Keyboard Pro."
                        else
                            "Turn on iOS Keyboard Pro to get an iPhone keyboard in every app.",
                        granted = status.isIosKeyboardEnabled,
                        onClick = { PermissionManager.openKeyboardSettings(context) }
                    )
                }
                item {
                    PermissionRowCard(
                        icon = Icons.Rounded.PhoneIphone,
                        title = "Hide Android Back Button Bar",
                        subtitle = "Open Settings → Gestures → Navigation mode → Gesture navigation.",
                        granted = false,
                        onClick = { PermissionManager.openGestureNavigationSettings(context) }
                    )
                }
                item {
                    PermissionRowCard(
                        icon = Icons.Rounded.Layers,
                        title = "Display Over Other Apps",
                        subtitle = "Powers system-wide Dynamic Island & iOS Lock Screen.",
                        granted = status.canDrawOverlays,
                        onClick = { PermissionManager.openOverlaySettings(context) }
                    )
                }
                item {
                    PermissionRowCard(
                        icon = Icons.Rounded.AccessibilityNew,
                        title = "Accessibility Service (Lock & Shade)",
                        subtitle = "Handles instant Screen Lock (keeps Face/Fingerprint) & auto-hides Moto shade.",
                        granted = status.isAccessibilityEnabled,
                        onClick = { PermissionManager.openAccessibilitySettings(context) }
                    )
                }
                item {
                    PermissionRowCard(
                        icon = Icons.Rounded.NotificationsActive,
                        title = "Notification Access",
                        subtitle = "Shows live notifications inside Dynamic Island & iOS Lock Screen.",
                        granted = status.isNotificationAccessEnabled,
                        onClick = { PermissionManager.openNotificationListenerSettings(context) }
                    )
                }
                item {
                    PermissionRowCard(
                        icon = Icons.Rounded.Tune,
                        title = "Modify System Settings",
                        subtitle = "Lets Control Center slide screen brightness & rotation lock.",
                        granted = status.canWriteSettings,
                        onClick = { PermissionManager.openWriteSettingsPermission(context) }
                    )
                }
                item {
                    PermissionRowCard(
                        icon = Icons.Rounded.Security,
                        title = "Camera & Notification Permissions",
                        subtitle = "Required for Control Center Flashlight & background iOS services.",
                        granted = status.hasRuntimePermissions,
                        onClick = onRequestRuntimePermissions
                    )
                }
                item {
                    ToggleOptionCard(
                        title = "iOS Lock Screen (Face ID + PIN)",
                        subtitle = "Show iOS Lock Screen on wake and ask Face/Fingerprint first, then PIN.",
                        checked = iosLockScreenEnabled,
                        onCheckedChange = onToggleIosLockScreen
                    )
                }
                item {
                    ToggleOptionCard(
                        title = "Dynamic Island in Other Apps",
                        subtitle = "Float Dynamic Island over other apps (auto-hides on Home Screen).",
                        checked = dynamicIslandOverlayEnabled && status.canDrawOverlays,
                        onCheckedChange = { checked ->
                            if (checked && !status.canDrawOverlays) {
                                PermissionManager.openOverlaySettings(context)
                            } else {
                                onToggleDynamicIslandOverlay(checked)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ToggleOptionCard(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFF1C1C22))
            .border(0.75.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(18.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                color = Color.White.copy(alpha = 0.65f),
                fontSize = 12.sp
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = IosGreen
            )
        )
    }
}

@Composable
private fun PermissionRowCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    granted: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFF1C1C22))
            .border(
                width = 0.75.dp,
                color = if (granted) IosGreen.copy(alpha = 0.4f) else Color.White.copy(alpha = 0.12f),
                shape = RoundedCornerShape(18.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(if (granted) IosGreen.copy(alpha = 0.2f) else IosBlue.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (granted) IosGreen else IosBlue,
                modifier = Modifier.size(22.dp)
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                color = Color.White.copy(alpha = 0.65f),
                fontSize = 12.sp,
                lineHeight = 15.sp
            )
        }

        if (granted) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = "Enabled",
                tint = IosGreen,
                modifier = Modifier.size(22.dp)
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = "Enable",
                tint = Color.White.copy(alpha = 0.5f),
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
