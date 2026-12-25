package com.banku.ioslauncher.ui.components

import android.view.KeyEvent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CellTower
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.ScreenLockRotation
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.banku.ioslauncher.system.IosAccessibilityService
import com.banku.ioslauncher.system.PermissionManager
import com.banku.ioslauncher.system.SystemControlHelper
import com.banku.ioslauncher.ui.theme.IosBlue
import com.banku.ioslauncher.ui.theme.IosGreen
import com.banku.ioslauncher.ui.theme.IosOrange
import com.banku.ioslauncher.ui.theme.IosRed

@Composable
fun ControlCenterOverlay(
    onDismiss: () -> Unit,
    onOpenPermissions: () -> Unit
) {
    val context = LocalContext.current
    var brightness by remember { mutableFloatStateOf(SystemControlHelper.getBrightnessFraction(context)) }
    var volume by remember { mutableFloatStateOf(SystemControlHelper.getMediaVolumeFraction(context)) }
    var flashlightOn by remember { mutableStateOf(false) }
    var autoRotateOn by remember { mutableStateOf(SystemControlHelper.isAutoRotateEnabled(context)) }
    val wifiConnected = remember { SystemControlHelper.isWifiConnected(context) }

    // Immediately dismiss Android/Moto notification shade if it peeked in during swipe
    LaunchedEffect(Unit) {
        IosAccessibilityService.instance?.dismissNotificationShade()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xF008080E))
            .pointerInput(Unit) {
                var dragY = 0f
                detectVerticalDragGestures(
                    onDragStart = { dragY = 0f },
                    onVerticalDrag = { _, delta -> dragY += delta },
                    onDragEnd = {
                        if (dragY < -80f) onDismiss()
                    }
                )
            }
            .clickable { onDismiss() }
            .navigationBarsPadding()
            .padding(horizontal = 22.dp, vertical = 34.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = false) {},
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Control Center",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Done",
                    color = IosBlue,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onDismiss() }
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            // Row 1: Connectivity 2x2 Tile + Media Tile
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(152.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(Color(0x99282832))
                        .border(0.75.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(28.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        RoundControlButton(
                            icon = Icons.Rounded.AirplanemodeActive,
                            active = false,
                            activeColor = IosOrange,
                            onClick = { SystemControlHelper.openAirplaneSettings(context) }
                        )
                        RoundControlButton(
                            icon = Icons.Rounded.CellTower,
                            active = true,
                            activeColor = IosGreen,
                            onClick = { SystemControlHelper.openWifiPanel(context) }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        RoundControlButton(
                            icon = Icons.Rounded.Wifi,
                            active = wifiConnected,
                            activeColor = IosBlue,
                            onClick = { SystemControlHelper.openWifiPanel(context) }
                        )
                        RoundControlButton(
                            icon = Icons.Rounded.Bluetooth,
                            active = true,
                            activeColor = IosBlue,
                            onClick = { SystemControlHelper.openBluetoothSettings(context) }
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(152.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(Color(0x99282832))
                        .border(0.75.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(28.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Now Playing",
                        color = Color.White.copy(alpha = 0.65f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "Media",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipPrevious,
                            contentDescription = "Previous",
                            tint = Color.White,
                            modifier = Modifier
                                .size(28.dp)
                                .clickable {
                                    SystemControlHelper.sendMediaKey(context, KeyEvent.KEYCODE_MEDIA_PREVIOUS)
                                }
                        )
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Play Pause",
                            tint = Color.White,
                            modifier = Modifier
                                .size(34.dp)
                                .clickable {
                                    SystemControlHelper.sendMediaKey(context, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
                                }
                        )
                        Icon(
                            imageVector = Icons.Rounded.SkipNext,
                            contentDescription = "Next",
                            tint = Color.White,
                            modifier = Modifier
                                .size(28.dp)
                                .clickable {
                                    SystemControlHelper.sendMediaKey(context, KeyEvent.KEYCODE_MEDIA_NEXT)
                                }
                        )
                    }
                }
            }

            // Row 2: Left 2x2 Quick Tiles + Right Authentic iOS Vertical Brightness & Volume Pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SquareControlTile(
                            icon = if (flashlightOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                            label = "Torch",
                            active = flashlightOn,
                            activeColor = IosBlue,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                val next = !flashlightOn
                                if (SystemControlHelper.toggleFlashlight(context, next)) {
                                    flashlightOn = next
                                }
                            }
                        )
                        SquareControlTile(
                            icon = if (autoRotateOn) Icons.Rounded.ScreenRotation else Icons.Rounded.ScreenLockRotation,
                            label = if (autoRotateOn) "Rotate" else "Locked",
                            active = !autoRotateOn,
                            activeColor = IosRed,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                autoRotateOn = SystemControlHelper.toggleAutoRotate(context)
                            }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SquareControlTile(
                            icon = Icons.Rounded.Lock,
                            label = "Lock",
                            active = false,
                            activeColor = IosBlue,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                onDismiss()
                                SystemControlHelper.lockScreen(context)
                            }
                        )
                        SquareControlTile(
                            icon = Icons.Rounded.CameraAlt,
                            label = "Camera",
                            active = false,
                            activeColor = IosBlue,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                onDismiss()
                                SystemControlHelper.openCamera(context)
                            }
                        )
                    }
                }

                // Authentic iOS Vertical Pill Sliders (Brightness + Volume)
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(168.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    IosVerticalSliderPill(
                        value = brightness,
                        icon = Icons.Rounded.Brightness6,
                        modifier = Modifier.weight(1f),
                        onValueChange = { next ->
                            brightness = next
                            if (!SystemControlHelper.setBrightnessFraction(context, next)) {
                                PermissionManager.openWriteSettingsPermission(context)
                            }
                        }
                    )
                    IosVerticalSliderPill(
                        value = volume,
                        icon = Icons.Rounded.VolumeUp,
                        modifier = Modifier.weight(1f),
                        onValueChange = { next ->
                            volume = next
                            SystemControlHelper.setMediaVolumeFraction(context, next)
                        }
                    )
                }
            }

            // Row 3: Settings & iOS Permissions Setup
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0x99282832))
                        .border(0.75.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(20.dp))
                        .clickable {
                            onDismiss()
                            SystemControlHelper.openSystemSettings(context)
                        }
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Rounded.Settings, contentDescription = null, tint = Color.White)
                    Text("Settings", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(IosBlue.copy(alpha = 0.88f))
                        .clickable {
                            onDismiss()
                            onOpenPermissions()
                        }
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Rounded.Tune, contentDescription = null, tint = Color.White)
                    Text("iOS Setup", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun IosVerticalSliderPill(
    value: Float,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onValueChange: (Float) -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(26.dp))
            .background(Color(0x99282832))
            .border(0.75.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(26.dp))
            .pointerInput(value) {
                detectVerticalDragGestures { _, dragAmount ->
                    val delta = -dragAmount / size.height.toFloat().coerceAtLeast(1f)
                    onValueChange((value + delta).coerceIn(0.05f, 1f))
                }
            },
        contentAlignment = Alignment.BottomCenter
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(value.coerceIn(0.05f, 1f))
                .background(Color.White.copy(alpha = 0.92f))
        )
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (value > 0.22f) Color(0xFF1C1C1E) else Color.White,
            modifier = Modifier
                .padding(bottom = 16.dp)
                .size(24.dp)
        )
    }
}

@Composable
private fun RoundControlButton(
    icon: ImageVector,
    active: Boolean,
    activeColor: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(52.dp)
            .clip(CircleShape)
            .background(if (active) activeColor else Color.White.copy(alpha = 0.16f))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
private fun SquareControlTile(
    icon: ImageVector,
    label: String,
    active: Boolean,
    activeColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .height(78.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(if (active) Color.White else Color(0x99282832))
            .border(0.75.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(24.dp))
            .clickable { onClick() },
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (active) activeColor else Color.White,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            color = if (active) Color.Black else Color.White.copy(alpha = 0.85f),
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
