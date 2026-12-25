package com.banku.ioslauncher.system

import android.Manifest
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.ContextCompat

data class PermissionStatus(
    val isDefaultHome: Boolean,
    val canDrawOverlays: Boolean,
    val isAccessibilityEnabled: Boolean,
    val isDeviceAdminEnabled: Boolean,
    val isNotificationAccessEnabled: Boolean,
    val canWriteSettings: Boolean,
    val hasRuntimePermissions: Boolean
) {
    val grantedCount: Int
        get() = listOf(
            isDefaultHome,
            canDrawOverlays,
            isAccessibilityEnabled,
            isDeviceAdminEnabled,
            isNotificationAccessEnabled,
            canWriteSettings,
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
            isDeviceAdminEnabled = isDeviceAdminActive(context),
            isNotificationAccessEnabled = isNotificationListenerEnabled(context),
            canWriteSettings = Settings.System.canWrite(context),
            hasRuntimePermissions = hasAllRuntimePermissions(context)
        )
    }

    fun isDefaultLauncher(context: Context): Boolean {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
        }
        val resolveInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.resolveActivity(intent, PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong()))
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

    fun isDeviceAdminActive(context: Context): Boolean {
        val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as? DevicePolicyManager
            ?: return false
        val admin = ComponentName(context, IosDeviceAdminReceiver::class.java)
        return dpm.isAdminActive(admin)
    }

    fun isNotificationListenerEnabled(context: Context): Boolean {
        val listeners = Settings.Secure.getString(
            context.contentResolver,
            "enabled_notification_listeners"
        ).orEmpty()
        return listeners.contains(context.packageName)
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
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:${context.packageName}")
        )
        launchSafe(context, intent)
    }

    fun openAccessibilitySettings(context: Context) {
        launchSafe(context, Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
    }

    fun openDeviceAdminPrompt(context: Context) {
        val admin = ComponentName(context, IosDeviceAdminReceiver::class.java)
        val intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
            putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, admin)
            putExtra(
                DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                "Enable Screen Lock Admin so iOS Control Center and double-tap can lock your phone instantly."
            )
        }
        launchSafe(context, intent)
    }

    fun openNotificationListenerSettings(context: Context) {
        launchSafe(context, Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
    }

    fun openWriteSettingsPermission(context: Context) {
        val intent = Intent(
            Settings.ACTION_MANAGE_WRITE_SETTINGS,
            Uri.parse("package:${context.packageName}")
        )
        launchSafe(context, intent)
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
