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

    var hasCompletedOnboarding: Boolean
        get() = prefs.getBoolean("completed_onboarding", false)
        set(value) = prefs.edit().putBoolean("completed_onboarding", value).apply()

    var showIosStatusBar: Boolean
        get() = prefs.getBoolean("show_ios_status_bar", true)
        set(value) = prefs.edit().putBoolean("show_ios_status_bar", value).apply()
}
