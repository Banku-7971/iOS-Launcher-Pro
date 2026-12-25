package com.banku.ioslauncher.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import com.banku.ioslauncher.model.AppCategory
import com.banku.ioslauncher.model.AppInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AppRepository(private val context: Context) {

    private val iconCache = HashMap<String, ImageBitmap>()

    suspend fun loadInstalledApps(): List<AppInfo> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(intent, 0)
        }

        val selfPackage = context.packageName
        resolveInfos
            .asSequence()
            .filter { it.activityInfo.packageName != selfPackage }
            .distinctBy { "${it.activityInfo.packageName}/${it.activityInfo.name}" }
            .map { info ->
                val pkg = info.activityInfo.packageName
                val act = info.activityInfo.name
                val label = info.loadLabel(pm)?.toString()?.trim().orEmpty().ifEmpty { pkg }
                val cacheKey = "$pkg/$act"
                val iconBitmap = iconCache[cacheKey] ?: try {
                    renderFullBleedIosBitmap(info.loadIcon(pm))
                        .asImageBitmap()
                        .also { iconCache[cacheKey] = it }
                } catch (_: Throwable) {
                    null
                }
                val category = resolveCategory(pm, pkg, label)
                AppInfo(
                    packageName = pkg,
                    activityName = act,
                    label = label,
                    icon = iconBitmap,
                    category = category
                )
            }
            .sortedBy { it.label.lowercase() }
            .toList()
    }

    /**
     * Renders AdaptiveIconDrawable background + foreground full-bleed into a square bitmap
     * so Android's circular mask doesn't leave dark gaps inside the iOS squircle.
     */
    private fun renderFullBleedIosBitmap(drawable: Drawable): Bitmap {
        val size = 144
        if (drawable is AdaptiveIconDrawable) {
            val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            // Expand bounds slightly so adaptive safe-zone padding fills edge-to-edge
            val pad = (size * 0.16f).toInt()
            drawable.background?.let { bg ->
                bg.setBounds(-pad, -pad, size + pad, size + pad)
                bg.draw(canvas)
            }
            drawable.foreground?.let { fg ->
                fg.setBounds(-pad, -pad, size + pad, size + pad)
                fg.draw(canvas)
            }
            return bitmap
        }
        return drawable.toBitmap(width = size, height = size)
    }

    fun pickDefaultDockApps(allApps: List<AppInfo>): List<AppInfo> {
        if (allApps.isEmpty()) return emptyList()
        val picked = mutableListOf<AppInfo>()

        fun pickMatch(predicates: List<String>) {
            val found = allApps.firstOrNull { app ->
                app !in picked && predicates.any { key ->
                    app.packageName.lowercase().contains(key) ||
                        app.label.lowercase().contains(key)
                }
            }
            if (found != null) picked.add(found)
        }

        pickMatch(listOf("dialer", "phone", "telecom", "call"))
        pickMatch(listOf("messaging", "mms", "messages", "whatsapp", "telegram"))
        pickMatch(listOf("chrome", "browser", "firefox", "brave", "opera", "safari"))
        pickMatch(listOf("camera", "motcamera", "opencamera", "gcam"))

        for (app in allApps) {
            if (picked.size >= 4) break
            if (app !in picked) picked.add(app)
        }
        return picked.take(4)
    }

    fun launchApp(app: AppInfo) {
        try {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
                component = ComponentName(app.packageName, app.activityName)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
            }
            context.startActivity(intent)
        } catch (_: Throwable) {
            val fallback = context.packageManager.getLaunchIntentForPackage(app.packageName)
            fallback?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (fallback != null) {
                context.startActivity(fallback)
            }
        }
    }

    fun uninstallApp(packageName: String) {
        try {
            val intent = Intent(Intent.ACTION_DELETE).apply {
                data = Uri.parse("package:$packageName")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (_: Throwable) {
            // Ignore
        }
    }

    private fun resolveCategory(pm: PackageManager, packageName: String, label: String): AppCategory {
        try {
            val appInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getApplicationInfo(packageName, PackageManager.ApplicationInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.getApplicationInfo(packageName, 0)
            }
            when (appInfo.category) {
                ApplicationInfo.CATEGORY_GAME -> return AppCategory.GAMES
                ApplicationInfo.CATEGORY_SOCIAL -> return AppCategory.SOCIAL
                ApplicationInfo.CATEGORY_AUDIO,
                ApplicationInfo.CATEGORY_VIDEO,
                ApplicationInfo.CATEGORY_IMAGE -> return AppCategory.ENTERTAINMENT
                ApplicationInfo.CATEGORY_PRODUCTIVITY -> return AppCategory.PRODUCTIVITY
                ApplicationInfo.CATEGORY_MAPS,
                ApplicationInfo.CATEGORY_NEWS -> return AppCategory.UTILITIES
            }
        } catch (_: Throwable) {
            // Fallback
        }

        val combined = "$packageName $label".lowercase()
        return when {
            listOf("whatsapp", "instagram", "facebook", "snapchat", "telegram", "discord", "twitter", "messenger", "reddit", "threads", "message", "phone", "dialer", "contact").any { it in combined } ->
                AppCategory.SOCIAL
            listOf("youtube", "spotify", "netflix", "music", "video", "gallery", "photos", "camera", "twitch", "prime", "hotstar", "jio", "mxplayer").any { it in combined } ->
                AppCategory.ENTERTAINMENT
            listOf("mail", "gmail", "docs", "sheets", "drive", "calendar", "notes", "keep", "notion", "office", "slack", "teams", "zoom", "meet", "pdf").any { it in combined } ->
                AppCategory.PRODUCTIVITY
            listOf("game", "roblox", "pubg", "bgmi", "minecraft", "clash", "freefire", "codm", "chess", "ludo").any { it in combined } ->
                AppCategory.GAMES
            listOf("settings", "clock", "calc", "files", "chrome", "browser", "maps", "weather", "compass", "recorder", "play", "store", "wallet", "pay").any { it in combined } ->
                AppCategory.UTILITIES
            else -> AppCategory.OTHER
        }
    }
}
