package com.banku.ioslauncher.system

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.core.content.ContextCompat

data class PermissionStatus(
    val isDefaultHome: Boolean,
    val canDrawOverlays: Boolean,
    val isAccessibilityEnabled: Boolean,
    val isNotificationAccessEnabled: Boolean,
    val canWriteSettings: Boolean,
    val isIosKeyboardEnabled: Boolean,
    val hasRuntimePermissions: Boolean
) {
    val grantedCount: Int
        get() = listOf(
            isDefaultHome,
            canDrawOverlays,
            isAccessibilityEnabled,
            isNotificationAccessEnabled,
            canWriteSettings,
            isIosKeyboardEnabled,
            hasRuntimePermissions
        ).count { it }

    val totalCount: Int get() = 7
}

object PermissionManager {

    fun getStatus(context: Context): PermissionStatus {
        return PermissionStatus(
            isDefaultHome = isDefaultLauncher(context),
            canDrawOverlays = Settings.canDrawOverlays(context),
            isAccessibilityEnabled = isAccessibilityServiceEnabled(context),
            isNotificationAccessEnabled = isNotificationListenerEnabled(context),
            canWriteSettings = Settings.System.canWrite(context),
            isIosKeyboardEnabled = isIosKeyboardEnabled(context),
            hasRuntimePermissions = hasAllRuntimePermissions(context)
        )
    }

    fun isDefaultLauncher(context: Context): Boolean {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
        }
        val resolveInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.resolveActivity(
                intent,
                PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong())
            )
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
        }
        return resolveInfo?.activityInfo?.packageName == context.packageName
    }

    fun isAccessibilityServiceEnabled(context: Context): Boolean {
        if (IosAccessibilityService.instance != null) return true
        val expected = "${context.packageName}/${IosAccessibilityService::class.java.name}"
        val enabled = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ).orEmpty()
        return enabled.split(':').any {
            it.equals(expected, ignoreCase = true) ||
                it.endsWith("/${IosAccessibilityService::class.java.name}", ignoreCase = true)
        }
    }

    fun isNotificationListenerEnabled(context: Context): Boolean {
        val listeners = Settings.Secure.getString(
            context.contentResolver,
            "enabled_notification_listeners"
        ).orEmpty()
        return listeners.contains(context.packageName)
    }

    fun isIosKeyboardEnabled(context: Context): Boolean {
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
            ?: return false
        return imm.enabledInputMethodList.any { it.packageName == context.packageName }
    }

    fun hasAllRuntimePermissions(context: Context): Boolean {
        val camOk = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
        val notifOk = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
        return camOk && notifOk
    }

    fun requiredRuntimePermissions(): Array<String> {
        return buildList {
            add(Manifest.permission.CAMERA)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }.toTypedArray()
    }

    fun openHomeSettings(context: Context) {
        launchSafe(context, Intent(Settings.ACTION_HOME_SETTINGS))
    }

    fun openOverlaySettings(context: Context) {
        launchSafe(
            context,
            Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}"))
        )
    }

    fun openAccessibilitySettings(context: Context) {
        launchSafe(context, Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
    }

    fun openNotificationListenerSettings(context: Context) {
        launchSafe(context, Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
    }

    fun openWriteSettingsPermission(context: Context) {
        launchSafe(
            context,
            Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, Uri.parse("package:${context.packageName}"))
        )
    }

    fun openKeyboardSettings(context: Context) {
        if (isIosKeyboardEnabled(context)) {
            val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
            imm?.showInputMethodPicker()
        } else {
            launchSafe(context, Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        }
    }

    fun openGestureNavigationSettings(context: Context) {
        launchSafe(context, Intent(Settings.ACTION_SETTINGS))
    }

    private fun launchSafe(context: Context, intent: Intent) {
        try {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } catch (_: Throwable) {
            val fallback = Intent(Settings.ACTION_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(fallback)
        }
    }
}
