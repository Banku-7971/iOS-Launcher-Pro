# iOS Launcher Pro

A clean, lightweight Android Home Launcher built with Kotlin & Jetpack Compose that transforms your Android home experience into an iOS 18-inspired interface—compiled automatically into an installable APK via GitHub Actions.

## Features
- **True Default Home Launcher**: Replaces your Android home screen with smooth horizontal sliding app pages (`HorizontalPager`), iOS squircle icon masking, frosted-glass Dock, and Jiggle Mode (long-press any app to uninstall).
- **iOS Widgets**: Live iOS Calendar widget (tap to switch between 4 built-in iOS 18 mesh wallpapers) and Battery + Setup status widget.
- **App Library**: Swipe left past your last app page for auto-categorized iOS App Library folders (Social, Entertainment, Productivity, Utilities, Games, Other).
- **Spotlight Search**: Swipe down anywhere on the left/center of the screen or tap the Search pill above the Dock.
- **Control Center**: Swipe down from the top-right (or tap the battery/signal area) for real Brightness & Volume sliders, Flashlight toggle, Rotation Lock, Media controls, Connectivity shortcuts, and instant Screen Lock.
- **Dynamic Island**: Built into the launcher status bar and optionally floats system-wide over other apps when Overlay + Notification Access permissions are enabled.
- **iOS Lock Screen Overlay**: Tap the top-left clock to preview the iOS Lock Screen with live notifications, Flashlight, and Camera quick actions.
- **Guided All-Permissions Setup**: One-screen setup wizard for Default Home App, Display Over Other Apps, Accessibility Service, Device Admin, Notification Access, Modify System Settings, and Camera/Notification permissions.

## Automated APK Build (GitHub Actions)
Every push to `main` (or manual run in the **Actions** tab) compiles `iOS-Launcher-Pro.apk` using Gradle 8.7 + JDK 17 and publishes it to:
1. **GitHub Releases** (`latest-build`) — direct APK download on your phone.
2. **GitHub Actions Artifacts** (`iOS-Launcher-Pro-APK`).
