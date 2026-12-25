package com.banku.ioslauncher.data

import android.content.Context

class LauncherPrefs(context: Context) {
    private val prefs = context.getSharedPreferences("ios_launcher_prefs", Context.MODE_PRIVATE)

    var wallpaperIndex: Int
        get() = prefs.getInt("wallpaper_index", 0)
        set(value) = prefs.edit().putInt("wallpaper_index", value).apply()

    var dynamicIslandOverlayEnabled: Boolean
        get() = prefs.getBoolean("dynamic_island_overlay", true)
        set(value) = prefs.edit().putBoolean("dynamic_island_overlay", value).apply()

    var iosLockScreenEnabled: Boolean
        get() = prefs.getBoolean("ios_lock_screen_enabled", true)
        set(value) = prefs.edit().putBoolean("ios_lock_screen_enabled", value).apply()

    var hasCompletedOnboarding: Boolean
        get() = prefs.getBoolean("completed_onboarding", false)
        set(value) = prefs.edit().putBoolean("completed_onboarding", value).apply()
}
