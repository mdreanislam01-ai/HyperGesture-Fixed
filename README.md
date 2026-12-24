<p align="center">
  <img src="assets/icon.png" alt="HyperGesture Fixed logo" width="140" />
</p>

<h1 align="center">HyperGesture Fixed</h1>

<p align="center">
  Gesture navigation for HyperOS with any third-party launcher — by <b>Rean Islam</b>.
</p>

HyperGesture Fixed brings full-screen gesture navigation back on Xiaomi / Redmi phones running HyperOS, even when you use a third-party launcher such as Nova Launcher. No root is required.

- **Side swipe** = Back
- **Bottom swipe** = Home
- **Bottom swipe and hold** = Recent Apps
- Hides the 3-button navigation bar
- বাংলা + English language support
- In-app update — update and install from inside the app
- Completely free

## Features
- Back, Home, Recents, optional previous/next-app switching and Circle to Search integration.
- Per-edge gesture settings, sizing/sensitivity/timing controls, landscape confirmation, haptics, edge exclusions and pause tile.
- Setup checklist, live service diagnostics, Recovery/Troubleshooting, battery/autostart/Recents guidance and optional navigation-bar keeper (requires the documented user-granted ADB `WRITE_SECURE_SETTINGS` permission).
- Apps without gestures and Apps without the service.
- Settings backup/restore, update checking against this app's GitHub releases, dark/light/system theme support and multiple translations, including Bengali.
- Accessibility configuration does not retrieve screen content for gesture recognition. App names are read only for the user-requested app exclusions/service-off feature; usage access is needed for the app switcher.

## Download
Latest release: https://github.com/mdreanislam01-ai/HyperGesture-Fixed/releases/latest

Download file: **HyperGestureFixed.apk**

## Setup
Install the APK, allow restricted settings if Android 13+ blocks the Accessibility switch, enable the service, then follow the in-app Setup checklist. OEM-only steps such as Recents lock and Autostart require manual confirmation and vary by device. No root is required. Optional advanced navigation-bar hiding requires ADB/Shizuku-granted `WRITE_SECURE_SETTINGS` and is not needed for ordinary gestures.

Targets Android 11 (API 30) and later.

## Build
The project uses Kotlin, Jetpack Compose, Material 3, DataStore, JDK 21, Gradle 9.9.3 and Android SDK 37.2. GitHub Actions runs lint, JVM tests and debug/release builds; release APKs are published as `HyperGestureFixed.apk`.

A 100% identical experience cannot be promised across all phones: accessibility, app switching, Circle to Search, battery management and navigation-bar control are constrained by Android version, vendor firmware and permissions.

## Developer
**Rean Islam**
- WhatsApp: +8801411109007
- Call: +8809649997742

## License
GPL-3.0 — see `LICENSE` and `NOTICE`.
