package com.banku.ioslauncher

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.lifecycleScope
import com.banku.ioslauncher.data.AppRepository
import com.banku.ioslauncher.data.LauncherPrefs
import com.banku.ioslauncher.model.AppInfo
import com.banku.ioslauncher.system.DynamicIslandOverlayService
import com.banku.ioslauncher.system.IosNotificationListenerService
import com.banku.ioslauncher.system.PermissionManager
import com.banku.ioslauncher.system.PermissionStatus
import com.banku.ioslauncher.ui.LauncherScreen
import com.banku.ioslauncher.ui.components.IosWallpapers
import com.banku.ioslauncher.ui.theme.IosLauncherTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var repository: AppRepository
    private lateinit var prefs: LauncherPrefs

    private var allApps by mutableStateOf<List<AppInfo>>(emptyList())
    private var dockApps by mutableStateOf<List<AppInfo>>(emptyList())
    private var permissionStatus by mutableStateOf(
        PermissionStatus(
            isDefaultHome = false,
            canDrawOverlays = false,
            isAccessibilityEnabled = false,
            isNotificationAccessEnabled = false,
            canWriteSettings = false,
            isIosKeyboardEnabled = false,
            hasRuntimePermissions = false
        )
    )
    private var wallpaperIndex by mutableIntStateOf(0)
    private var dynamicIslandOverlayEnabled by mutableStateOf(true)
    private var iosLockScreenEnabled by mutableStateOf(true)
    private var showPermissionSheet by mutableStateOf(false)

    private val runtimePermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        refreshPermissionsAndServices()
    }

    private val packageChangeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            reloadApps()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        hideSystemBarsImmersively()

        repository = AppRepository(applicationContext)
        prefs = LauncherPrefs(applicationContext)
        wallpaperIndex = prefs.wallpaperIndex
        dynamicIslandOverlayEnabled = prefs.dynamicIslandOverlayEnabled
        iosLockScreenEnabled = prefs.iosLockScreenEnabled
        showPermissionSheet = !prefs.hasCompletedOnboarding

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (showPermissionSheet) {
                    showPermissionSheet = false
                    prefs.hasCompletedOnboarding = true
                }
            }
        })

        registerPackageReceiver()
        reloadApps()
        refreshPermissionsAndServices()

        setContent {
            val notifications by IosNotificationListenerService.notifications.collectAsState()

            IosLauncherTheme {
                LauncherScreen(
                    allApps = allApps,
                    dockApps = dockApps,
                    notifications = notifications,
                    permissionStatus = permissionStatus,
                    wallpaperIndex = wallpaperIndex,
                    dynamicIslandOverlayEnabled = dynamicIslandOverlayEnabled,
                    iosLockScreenEnabled = iosLockScreenEnabled,
                    showPermissionSheet = showPermissionSheet,
                    onDismissPermissionSheet = {
                        showPermissionSheet = false
                        prefs.hasCompletedOnboarding = true
                    },
                    onOpenPermissionSheet = {
                        refreshPermissionsAndServices()
                        showPermissionSheet = true
                    },
                    onToggleDynamicIslandOverlay = { enabled ->
                        dynamicIslandOverlayEnabled = enabled
                        prefs.dynamicIslandOverlayEnabled = enabled
                        if (enabled || iosLockScreenEnabled) {
                            DynamicIslandOverlayService.start(this)
                        } else {
                            DynamicIslandOverlayService.stop(this)
                        }
                    },
                    onToggleIosLockScreen = { enabled ->
                        iosLockScreenEnabled = enabled
                        prefs.iosLockScreenEnabled = enabled
                        if (enabled || dynamicIslandOverlayEnabled) {
                            DynamicIslandOverlayService.start(this)
                        } else {
                            DynamicIslandOverlayService.stop(this)
                        }
                    },
                    onRequestRuntimePermissions = {
                        runtimePermissionLauncher.launch(PermissionManager.requiredRuntimePermissions())
                    },
                    onCycleWallpaper = {
                        wallpaperIndex = (wallpaperIndex + 1) % IosWallpapers.size
                        prefs.wallpaperIndex = wallpaperIndex
                    },
                    onLaunchApp = { app -> repository.launchApp(app) },
                    onUninstallApp = { app -> repository.uninstallApp(app.packageName) }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        hideSystemBarsImmersively()
        DynamicIslandOverlayService.setLauncherActive(true)
        refreshPermissionsAndServices()
    }

    override fun onPause() {
        super.onPause()
        DynamicIslandOverlayService.setLauncherActive(false)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            hideSystemBarsImmersively()
        }
    }

    override fun onDestroy() {
        try {
            unregisterReceiver(packageChangeReceiver)
        } catch (_: Throwable) {
            // Ignore
        }
        super.onDestroy()
    }

    private fun hideSystemBarsImmersively() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes.layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        }
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }

    private fun reloadApps() {
        lifecycleScope.launch {
            val loaded = repository.loadInstalledApps()
            allApps = loaded
            dockApps = repository.pickDefaultDockApps(loaded)
        }
    }

    private fun refreshPermissionsAndServices() {
        val status = PermissionManager.getStatus(this)
        permissionStatus = status
        if ((dynamicIslandOverlayEnabled && status.canDrawOverlays) || iosLockScreenEnabled) {
            DynamicIslandOverlayService.start(this)
        }
    }

    private fun registerPackageReceiver() {
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addDataScheme("package")
        }
        ContextCompat.registerReceiver(
            this,
            packageChangeReceiver,
            filter,
            ContextCompat.RECEIVER_EXPORTED
        )
    }
}
