# Axey Doppelganger

Early Android prototype for an independent app-virtualization manager.

## Current milestone (0.1.0)
- Dark Axey-branded dashboard.
- Lists launchable applications installed on the host Android device.
- Search by app name or package name.
- Opens the original app when its row is tapped.
- Shows an explicit status that the virtualization engine is **not yet connected**.

## Important: cloning is not implemented yet
The Clone button is intentionally non-operational in this prototype. It does not create a second app, bypass app integrity checks, or hide virtualization. A real implementation requires a compatible virtualization engine and extensive Android-version/device testing.

The VSPhone guide says its VS Cloner flow requires granting root access to Termux inside the VSPhone cloud device and restarting that cloud device. That is not equivalent to a normal non-root Android phone. See:
- https://www.vsphone.com/help/how-to-split-screen-and-clone

## Build
- Android Gradle Plugin 8.7.3
- Java 17
- compileSdk 35 / targetSdk 35
- minSdk 28 (Android 9)
- Debug APK: app/build/outputs/apk/debug/app-debug.apk

GitHub Actions builds the APK on pushes to the axey-doppelganger branch and uploads it as an artifact.

## Engine integration gate
Before selecting an engine, verify:
1. License permits redistribution and modification.
2. Source builds reproducibly from a pinned commit.
3. ARM64 support.
4. Android 9, 10, 11, 12, 13, 14, 15 and 16 behavior.
5. Independent app data and process lifecycle.
6. Notifications, storage picker, camera, WebView, Google Play Services and native libraries.
7. Clear limitations for apps using device integrity/anti-tamper systems.

No guarantee is made that every app will run inside a virtual container.
