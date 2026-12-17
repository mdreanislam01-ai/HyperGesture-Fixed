# HyperGesture Fixed

HyperGesture Fixed targets Android 11 (API 30) and later. It is a modified, GPL-3.0-or-later build based on [HyperGesture v2.4.0](https://github.com/h3nc4/HyperGesture/tree/v2.4.0). It keeps the reference gesture engine and its setup/features while changing the app identity, package name, launcher branding, language startup behavior, navigation menu and update feed. See `NOTICE` and `LICENSE` for attribution and terms.

## Included reference functionality
- Back, Home, Recents, optional previous/next-app switching and Circle to Search integration.
- Per-edge gesture settings, sizing/sensitivity/timing controls, landscape confirmation, haptics, edge exclusions and pause tile.
- Setup checklist, live service diagnostics, Recovery/Troubleshooting, battery/autostart/Recents guidance and optional navigation-bar keeper (requires the documented user-granted ADB `WRITE_SECURE_SETTINGS` permission).
- Apps without gestures and Apps without the service, with the reference implementation's required usage access / secure-settings gates.
- Settings backup/restore, update checking against this fork's GitHub releases, dark/light/system theme support and multiple translations, including Bengali.
- Accessibility configuration does not retrieve screen content for gesture recognition. App names are read only for the user-requested app exclusions/service-off feature; usage access is needed for the app switcher.

## Setup
Install the APK, allow restricted settings if Android 13+ blocks the Accessibility switch, enable the service, then follow the in-app Setup checklist. OEM-only steps such as Recents lock and Autostart require manual confirmation and vary by device. No root is required. Optional advanced navigation-bar hiding requires ADB/Shizuku-granted `WRITE_SECURE_SETTINGS` and is not needed for ordinary gestures.

## Build
The project uses Kotlin, Jetpack Compose, Material 3, DataStore, JDK 21, Gradle 9.9.3 and Android SDK 37.2, matching the v2.4.0 source toolchain. GitHub Actions runs lint, JVM tests and debug/release builds; release APKs are published as `hypergesture.apk` for the opt-in updater.

A 100% identical experience cannot be promised across all phones: accessibility, app switching, Circle to Search, battery management and navigation-bar control are constrained by Android version, vendor firmware and permissions. The public upstream code is retained so the feature behavior is based on the actual reference rather than a UI-only imitation.
