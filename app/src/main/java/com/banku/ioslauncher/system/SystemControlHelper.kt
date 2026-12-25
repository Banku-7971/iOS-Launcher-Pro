package com.banku.ioslauncher.system

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.provider.MediaStore
import android.provider.Settings
import android.view.KeyEvent
import android.widget.Toast

object SystemControlHelper {

    fun getBrightnessFraction(context: Context): Float {
        return try {
            val raw = Settings.System.getInt(
                context.contentResolver,
                Settings.System.SCREEN_BRIGHTNESS,
                128
            )
            (raw / 255f).coerceIn(0.05f, 1f)
        } catch (_: Throwable) {
            0.5f
        }
    }

    fun setBrightnessFraction(context: Context, fraction: Float): Boolean {
        if (!Settings.System.canWrite(context)) return false
        return try {
            Settings.System.putInt(
                context.contentResolver,
                Settings.System.SCREEN_BRIGHTNESS_MODE,
                Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL
            )
            val value = (fraction.coerceIn(0.05f, 1f) * 255).toInt()
            Settings.System.putInt(
                context.contentResolver,
                Settings.System.SCREEN_BRIGHTNESS,
                value
            )
            true
        } catch (_: Throwable) {
            false
        }
    }

    fun getMediaVolumeFraction(context: Context): Float {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return 0.5f
        val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val cur = am.getStreamVolume(AudioManager.STREAM_MUSIC)
        return (cur.toFloat() / max.toFloat()).coerceIn(0f, 1f)
    }

    fun setMediaVolumeFraction(context: Context, fraction: Float) {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val target = (fraction.coerceIn(0f, 1f) * max).toInt()
        am.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
    }

    fun isAutoRotateEnabled(context: Context): Boolean {
        return try {
            Settings.System.getInt(context.contentResolver, Settings.System.ACCELEROMETER_ROTATION, 0) == 1
        } catch (_: Throwable) {
            false
        }
    }

    fun toggleAutoRotate(context: Context): Boolean {
        if (!Settings.System.canWrite(context)) {
            Toast.makeText(context, "Grant Modify System Settings to toggle rotation", Toast.LENGTH_SHORT).show()
            PermissionManager.openWriteSettingsPermission(context)
            return isAutoRotateEnabled(context)
        }
        val next = if (isAutoRotateEnabled(context)) 0 else 1
        Settings.System.putInt(context.contentResolver, Settings.System.ACCELEROMETER_ROTATION, next)
        return next == 1
    }

    fun toggleFlashlight(context: Context, enable: Boolean): Boolean {
        return try {
            val cm = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
            val cameraId = cm.cameraIdList.firstOrNull { id ->
                val chars = cm.getCameraCharacteristics(id)
                val hasFlash = chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
                val lensFacing = chars.get(CameraCharacteristics.LENS_FACING)
                hasFlash && lensFacing == CameraCharacteristics.LENS_FACING_BACK
            } ?: cm.cameraIdList.firstOrNull() ?: return false
            cm.setTorchMode(cameraId, enable)
            true
        } catch (_: Throwable) {
            Toast.makeText(context, "Flashlight unavailable or Camera permission needed", Toast.LENGTH_SHORT).show()
            false
        }
    }

    fun sendMediaKey(context: Context, keyCode: Int) {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        am.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
        am.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
    }

    fun lockScreen(context: Context): Boolean {
        // Prefer Accessibility on Android 9+ (preserves biometrics)
        if (IosAccessibilityService.instance?.lockScreenNow() == true) {
            return true
        }
        // Fallback to Device Admin lockNow
        val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as? DevicePolicyManager
        val admin = ComponentName(context, IosDeviceAdminReceiver::class.java)
        if (dpm != null && dpm.isAdminActive(admin)) {
            dpm.lockNow()
            return true
        }
        Toast.makeText(context, "Enable Accessibility or Screen Lock Admin in iOS Setup", Toast.LENGTH_SHORT).show()
        return false
    }

    fun isWifiConnected(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
    }

    fun getBatteryPercent(context: Context): Int {
        val bm = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager ?: return 100
        return bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY).coerceIn(0, 100)
    }

    fun isCharging(context: Context): Boolean {
        val bm = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager ?: return false
        return bm.isCharging
    }

    fun openWifiPanel(context: Context) {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            Intent(Settings.Panel.ACTION_INTERNET_CONNECTIVITY)
        } else {
            Intent(Settings.ACTION_WIFI_SETTINGS)
        }
        startSafely(context, intent)
    }

    fun openBluetoothSettings(context: Context) {
        startSafely(context, Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
    }

    fun openAirplaneSettings(context: Context) {
        startSafely(context, Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS))
    }

    fun openSystemSettings(context: Context) {
        startSafely(context, Intent(Settings.ACTION_SETTINGS))
    }

    fun openCamera(context: Context) {
        startSafely(context, Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA))
    }

    private fun startSafely(context: Context, intent: Intent) {
        try {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } catch (_: Throwable) {
            val fallback = Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(fallback)
        }
    }
}
