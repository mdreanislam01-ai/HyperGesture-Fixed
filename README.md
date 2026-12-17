# HyperGesture Fixed

A lightweight Android edge-gesture navigation helper for HyperOS and other Android devices. Use your preferred launcher without root access.

## Gestures
- Swipe inward from either screen edge — Back
- Swipe upward from anywhere along the bottom edge — Home
- Touch and hold the bottom edge — Recents

## Setup
1. Install the APK and open **HyperGesture Fixed**.
2. Open **Accessibility service** in the setup screen and enable the service. On Android 13+, if Android warns that the setting is restricted, open App info → ⋮ → **Allow restricted settings** first.
3. Optionally disable battery optimization and enable HyperOS Autostart to improve reliability after reboot.
4. Select your preferred Home app. Use Android's navigation settings if you also want to hide the three-button navigation bar.

Gesture overlays use Android's accessibility overlay window type; they do not require the separate “Display over other apps” permission. The accessibility service does not retrieve window content. The app makes no network requests and needs no account or root access.

## Language
English is selected on first launch. Bengali and English are available in the app, and the selection is saved on the device.

## Build
GitHub Actions builds the debug APK and uploads it as an artifact on pushes and manual workflow runs. App icon assets are checked into `app/src/main/res/mipmap-*`.
