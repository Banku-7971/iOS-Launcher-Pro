package com.banku.ioslauncher.system

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.util.TypedValue
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.banku.ioslauncher.data.LauncherPrefs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class DynamicIslandOverlayService : Service() {

    private var windowManager: WindowManager? = null
    private var rootView: LinearLayout? = null
    private var titleView: TextView? = null
    private var subtitleView: TextView? = null
    private var actionsRow: LinearLayout? = null
    private var isExpanded = false
    private val serviceScope = CoroutineScope(Dispatchers.Main + Job())

    private val screenWakeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == Intent.ACTION_SCREEN_ON) {
                val prefs = LauncherPrefs(applicationContext)
                if (prefs.iosLockScreenEnabled) {
                    val lockIntent = Intent(applicationContext, IosLockScreenActivity::class.java).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                    }
                    try {
                        startActivity(lockIntent)
                    } catch (_: Throwable) {
                        // Ignore if blocked by OEM
                    }
                }
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        instance = this
        startAsForeground()
        registerScreenReceiver()
        if (Settings.canDrawOverlays(this)) {
            attachIslandView()
            observeNotifications()
        }
    }

    override fun onDestroy() {
        instance = null
        serviceScope.cancel()
        try {
            unregisterReceiver(screenWakeReceiver)
        } catch (_: Throwable) {
            // Ignore
        }
        try {
            rootView?.let { windowManager?.removeView(it) }
        } catch (_: Throwable) {
            // Already detached
        }
        rootView = null
        super.onDestroy()
    }

    fun updateLauncherVisibility(launcherVisible: Boolean) {
        rootView?.post {
            val prefs = LauncherPrefs(applicationContext)
            rootView?.visibility =
                if (!launcherVisible && prefs.dynamicIslandOverlayEnabled) View.VISIBLE else View.GONE
        }
    }

    private fun registerScreenReceiver() {
        val filter = IntentFilter(Intent.ACTION_SCREEN_ON)
        ContextCompat.registerReceiver(this, screenWakeReceiver, filter, ContextCompat.RECEIVER_EXPORTED)
    }

    private fun startAsForeground() {
        val channelId = "dynamic_island_channel"
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            channelId,
            "iOS System Services",
            NotificationManager.IMPORTANCE_MIN
        ).apply {
            setShowBadge(false)
        }
        nm.createNotificationChannel(channel)

        val notification: Notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .setContentTitle("iOS Launcher Pro Active")
            .setContentText("Dynamic Island & iOS Lock Screen active.")
            .setOngoing(true)
            .setSilent(true)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                1001,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(1001, notification)
        }
    }

    private fun attachIslandView() {
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            visibility = if (isLauncherInForeground) View.GONE else View.VISIBLE
            setPadding(dp(16), dp(6), dp(16), dp(6))
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#F2000000"))
                cornerRadius = dp(24).toFloat()
                setStroke(dp(1), Color.parseColor("#33FFFFFF"))
            }
        }

        val title = TextView(this).apply {
            text = "●  ${SystemControlHelper.getBatteryPercent(this@DynamicIslandOverlayService)}%"
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            maxLines = 1
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(this).apply {
            text = ""
            setTextColor(Color.parseColor("#CCFFFFFF"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
            maxLines = 2
            gravity = Gravity.CENTER
            visibility = View.GONE
        }

        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            visibility = View.GONE
            setPadding(0, dp(6), 0, dp(2))
        }

        controls.addView(makeChip("⏮") {
            SystemControlHelper.sendMediaKey(this, KeyEvent.KEYCODE_MEDIA_PREVIOUS)
        })
        controls.addView(makeChip("⏯") {
            SystemControlHelper.sendMediaKey(this, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
        })
        controls.addView(makeChip("⏭") {
            SystemControlHelper.sendMediaKey(this, KeyEvent.KEYCODE_MEDIA_NEXT)
        })
        controls.addView(makeChip("🔒") {
            SystemControlHelper.lockScreen(this)
        })

        container.addView(title)
        container.addView(subtitle)
        container.addView(controls)

        container.setOnClickListener {
            isExpanded = !isExpanded
            subtitle.visibility = if (isExpanded && subtitle.text.isNotEmpty()) View.VISIBLE else View.GONE
            controls.visibility = if (isExpanded) View.VISIBLE else View.GONE
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            y = dp(8)
        }

        rootView = container
        titleView = title
        subtitleView = subtitle
        actionsRow = controls

        try {
            windowManager?.addView(container, params)
        } catch (_: Throwable) {
            // Overlay unavailable
        }
    }

    private fun makeChip(label: String, onClick: () -> Unit): TextView {
        return TextView(this).apply {
            text = label
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            setPadding(dp(12), dp(4), dp(12), dp(4))
            setOnClickListener { onClick() }
        }
    }

    private fun observeNotifications() {
        serviceScope.launch {
            IosNotificationListenerService.notifications.collectLatest { items ->
                val latest = items.firstOrNull()
                val battery = SystemControlHelper.getBatteryPercent(this@DynamicIslandOverlayService)
                val charging = if (SystemControlHelper.isCharging(this@DynamicIslandOverlayService)) "⚡" else ""
                if (latest != null) {
                    val shortApp = latest.appName.take(14)
                    titleView?.text = "$shortApp • $charging$battery%"
                    subtitleView?.text = "${latest.title}: ${latest.text}".take(64)
                    if (isExpanded) subtitleView?.visibility = View.VISIBLE
                } else {
                    titleView?.text = "●  $charging$battery%"
                    subtitleView?.text = ""
                    subtitleView?.visibility = View.GONE
                }
            }
        }
    }

    private fun dp(value: Int): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            resources.displayMetrics
        ).toInt()
    }

    companion object {
        @Volatile
        private var instance: DynamicIslandOverlayService? = null

        @Volatile
        private var isLauncherInForeground: Boolean = true

        fun setLauncherActive(active: Boolean) {
            isLauncherInForeground = active
            instance?.updateLauncherVisibility(active)
        }

        fun start(context: Context) {
            val intent = Intent(context, DynamicIslandOverlayService::class.java)
            context.startForegroundService(intent)
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, DynamicIslandOverlayService::class.java))
        }
    }
}
