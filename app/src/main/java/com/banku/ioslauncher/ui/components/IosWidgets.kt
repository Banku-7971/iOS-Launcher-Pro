package com.banku.ioslauncher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.banku.ioslauncher.system.SystemControlHelper
import com.banku.ioslauncher.ui.theme.IosBlue
import com.banku.ioslauncher.ui.theme.IosGreen
import com.banku.ioslauncher.ui.theme.IosOrange
import com.banku.ioslauncher.ui.theme.IosRed
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun IosHomeWidgetsRow(
    grantedPermissions: Int,
    totalPermissions: Int,
    onOpenPermissions: () -> Unit,
    onCycleWallpaper: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var dayOfWeek by remember { mutableStateOf("") }
    var dayNumber by remember { mutableStateOf("") }
    var monthName by remember { mutableStateOf("") }
    var batteryPct by remember { mutableIntStateOf(100) }
    var charging by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val dowFmt = SimpleDateFormat("EEEE", Locale.getDefault())
        val dayFmt = SimpleDateFormat("d", Locale.getDefault())
        val monFmt = SimpleDateFormat("MMMM", Locale.getDefault())
        while (true) {
            val now = Date()
            dayOfWeek = dowFmt.format(now).uppercase()
            dayNumber = dayFmt.format(now)
            monthName = monFmt.format(now)
            batteryPct = SystemControlHelper.getBatteryPercent(context)
            charging = SystemControlHelper.isCharging(context)
            delay(10_000)
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Calendar Widget (iOS style)
        Column(
            modifier = Modifier
                .weight(1f)
                .height(148.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xD91E1E24), Color(0xCC121216))
                    )
                )
                .border(0.75.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(24.dp))
                .clickable { onCycleWallpaper() }
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = dayOfWeek.take(9),
                    color = IosRed,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Icon(
                    imageVector = Icons.Rounded.Wallpaper,
                    contentDescription = "Change Wallpaper",
                    tint = Color.White.copy(alpha = 0.55f),
                    modifier = Modifier.size(15.dp)
                )
            }
            Column {
                Text(
                    text = dayNumber,
                    color = Color.White,
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Light,
                    lineHeight = 44.sp
                )
                Text(
                    text = "$monthName • Tap for wallpaper",
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 10.sp,
                    maxLines = 1
                )
            }
        }

        // Battery & iOS System Setup Widget
        Column(
            modifier = Modifier
                .weight(1f)
                .height(148.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xD918263C), Color(0xCC101826))
                    )
                )
                .border(0.75.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(24.dp))
                .clickable { onOpenPermissions() }
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(if (charging) IosGreen.copy(alpha = 0.25f) else IosBlue.copy(alpha = 0.25f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (charging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                        contentDescription = "Battery",
                        tint = if (charging) IosGreen else IosBlue,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = "Setup",
                    tint = Color.White.copy(alpha = 0.7f),
                    modifier = Modifier.size(18.dp)
                )
            }

            Column {
                Text(
                    text = "$batteryPct%",
                    color = Color.White,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(2.dp))
                val setupColor = if (grantedPermissions == totalPermissions) IosGreen else IosOrange
                Text(
                    text = "iOS Setup: $grantedPermissions/$totalPermissions",
                    color = setupColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
