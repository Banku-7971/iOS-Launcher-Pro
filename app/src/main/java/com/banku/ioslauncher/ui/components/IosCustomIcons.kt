package com.banku.ioslauncher.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.CompassCalibration
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.banku.ioslauncher.model.AppInfo
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class IosCoreIconType {
    PHONE, MESSAGES, SAFARI, CAMERA, PHOTOS, SETTINGS, CLOCK, CALCULATOR, CALENDAR, NOTES, FILES, MUSIC
}

fun matchIosCoreIcon(app: AppInfo): IosCoreIconType? {
    val combined = "${app.packageName} ${app.label}".lowercase()
    return when {
        listOf("dialer", "telecom", "com.android.phone", "com.google.android.dialer").any { it in combined } ||
            app.label.equals("Phone", ignoreCase = true) -> IosCoreIconType.PHONE
        listOf("messaging", "com.google.android.apps.messaging", "com.android.mms").any { it in combined } ||
            app.label.equals("Messages", ignoreCase = true) -> IosCoreIconType.MESSAGES
        listOf("com.android.chrome", "org.mozilla.firefox", "com.brave.browser", "com.opera.browser").any { it in combined } ||
            app.label.equals("Chrome", ignoreCase = true) -> IosCoreIconType.SAFARI
        listOf("camera", "motcamera", "opencamera").any { it in combined } && !combined.contains("scanner") ->
            IosCoreIconType.CAMERA
        listOf("photos", "gallery", "com.google.android.apps.photos").any { it in combined } ->
            IosCoreIconType.PHOTOS
        app.packageName == "com.android.settings" || app.label.equals("Settings", ignoreCase = true) ->
            IosCoreIconType.SETTINGS
        listOf("deskclock", "clock").any { it in combined } && app.label.equals("Clock", ignoreCase = true) ->
            IosCoreIconType.CLOCK
        listOf("calculator").any { it in combined } ->
            IosCoreIconType.CALCULATOR
        listOf("calendar").any { it in combined } ->
            IosCoreIconType.CALENDAR
        listOf("keep", "notes").any { it in combined } && (app.label.contains("Note", true) || app.label.contains("Keep", true)) ->
            IosCoreIconType.NOTES
        listOf("documentsui", "files").any { it in combined } && app.label.equals("Files", ignoreCase = true) ->
            IosCoreIconType.FILES
        listOf("ytmusic", "apple.android.music", "music").any { it in combined } && app.label.contains("Music", true) ->
            IosCoreIconType.MUSIC
        else -> null
    }
}

@Composable
fun IosStyledCoreIcon(
    type: IosCoreIconType,
    modifier: Modifier = Modifier
) {
    when (type) {
        IosCoreIconType.PHONE -> GradientGlyphIcon(
            colors = listOf(Color(0xFF5AF778), Color(0xFF28CD41)),
            icon = Icons.Rounded.Call,
            iconTint = Color.White,
            modifier = modifier
        )
        IosCoreIconType.MESSAGES -> GradientGlyphIcon(
            colors = listOf(Color(0xFF5CF275), Color(0xFF24C93D)),
            icon = Icons.Rounded.ChatBubble,
            iconTint = Color.White,
            modifier = modifier
        )
        IosCoreIconType.SAFARI -> GradientGlyphIcon(
            colors = listOf(Color(0xFF39B5FF), Color(0xFF007AFF)),
            icon = Icons.Rounded.CompassCalibration,
            iconTint = Color.White,
            modifier = modifier
        )
        IosCoreIconType.CAMERA -> GradientGlyphIcon(
            colors = listOf(Color(0xFFE5E5EA), Color(0xFFAEAEB2)),
            icon = Icons.Rounded.CameraAlt,
            iconTint = Color(0xFF1C1C1E),
            modifier = modifier
        )
        IosCoreIconType.PHOTOS -> Box(
            modifier = modifier
                .fillMaxSize()
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(9.dp)) {
                val r = size.minDimension * 0.22f
                val cx = size.width / 2f
                val cy = size.height / 2f
                val d = size.minDimension * 0.24f
                val petals = listOf(
                    Offset(cx, cy - d) to Color(0xFFFF9500),
                    Offset(cx + d, cy) to Color(0xFFFF2D55),
                    Offset(cx, cy + d) to Color(0xFF5856D6),
                    Offset(cx - d, cy) to Color(0xFF34C759)
                )
                petals.forEach { (pos, color) ->
                    drawCircle(color = color.copy(alpha = 0.85f), radius = r, center = pos)
                }
            }
        }
        IosCoreIconType.SETTINGS -> GradientGlyphIcon(
            colors = listOf(Color(0xFFC7C7CC), Color(0xFF636366)),
            icon = Icons.Rounded.Settings,
            iconTint = Color(0xFF1C1C1E),
            modifier = modifier
        )
        IosCoreIconType.CLOCK -> GradientGlyphIcon(
            colors = listOf(Color(0xFF1C1C1E), Color(0xFF000000)),
            icon = Icons.Rounded.Schedule,
            iconTint = Color.White,
            modifier = modifier
        )
        IosCoreIconType.CALCULATOR -> GradientGlyphIcon(
            colors = listOf(Color(0xFF3A3A3C), Color(0xFF1C1C1E)),
            icon = Icons.Rounded.Calculate,
            iconTint = Color(0xFFFF9F0A),
            modifier = modifier
        )
        IosCoreIconType.CALENDAR -> {
            val dow = SimpleDateFormat("EEE", Locale.getDefault()).format(Date()).uppercase()
            val day = SimpleDateFormat("d", Locale.getDefault()).format(Date())
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = dow,
                        color = Color(0xFFFF3B30),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 11.sp
                    )
                    Text(
                        text = day,
                        color = Color(0xFF1C1C1E),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Light,
                        lineHeight = 25.sp
                    )
                }
            }
        }
        IosCoreIconType.NOTES -> GradientGlyphIcon(
            colors = listOf(Color(0xFFFFD60A), Color(0xFFF2F2F7)),
            icon = Icons.Rounded.Description,
            iconTint = Color(0xFF1C1C1E),
            modifier = modifier
        )
        IosCoreIconType.FILES -> GradientGlyphIcon(
            colors = listOf(Color(0xFFFFFFFF), Color(0xFFE5E5EA)),
            icon = Icons.Rounded.Folder,
            iconTint = Color(0xFF007AFF),
            modifier = modifier
        )
        IosCoreIconType.MUSIC -> GradientGlyphIcon(
            colors = listOf(Color(0xFFFF4F79), Color(0xFFFA233B)),
            icon = Icons.Rounded.MusicNote,
            iconTint = Color.White,
            modifier = modifier
        )
    }
}

@Composable
private fun GradientGlyphIcon(
    colors: List<Color>,
    icon: ImageVector,
    iconTint: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(colors)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(32.dp)
        )
    }
}
