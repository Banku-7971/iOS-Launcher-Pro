package com.banku.ioslauncher.model

import androidx.compose.ui.graphics.ImageBitmap

enum class AppCategory(val title: String) {
    SOCIAL("Social"),
    ENTERTAINMENT("Entertainment"),
    PRODUCTIVITY("Productivity"),
    UTILITIES("Utilities"),
    GAMES("Games"),
    OTHER("Other")
}

data class AppInfo(
    val packageName: String,
    val activityName: String,
    val label: String,
    val icon: ImageBitmap?,
    val category: AppCategory
)

data class NotificationItem(
    val key: String,
    val packageName: String,
    val appName: String,
    val title: String,
    val text: String,
    val postTime: Long
)
