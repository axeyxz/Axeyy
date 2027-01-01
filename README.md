# Axey Doppelganger

Independent Android app-virtualization project. Axey's UI and product identity are developed separately; the VirtualApp project is used only as the underlying engine candidate.

## Current engineering milestone

- Axey host app package: `com.axey.doppelganger`
- Minimum Android version: Android 9 (API 28)
- Target/compile SDK: 35
- Pinned engine candidate: [ISEKHON/VirtualApp](https://github.com/ISEKHON/VirtualApp/tree/b3c634ad7941765df3da84a207aca94b7861afae)
- Engine module: upstream `lib/` (Java virtualization core + native library)
- Initial `VirtualCore` application bootstrap added.
- Clone action now attempts to install the selected host APK into the virtual container and launch it, instead of showing a fake success message.
- The host/original app is not uninstalled or modified by this clone operation.

## Important compatibility status

The engine candidate is explicitly described by its upstream maintainer as unstable and not production-ready. The upstream README advertises Android 5–14. Some notes describe partial Android 15/16 work, but that is not a guarantee of compatibility. **Android 16 support is not yet verified on a physical device.**

A successful CI build proves only that the APK compiles and packages engine code. It does not prove that VirtualCore starts, that apps launch, or that virtual data persists. The Clone action must remain a test feature until physical-device checks pass.

## Build

- Android Gradle Plugin 8.7.3
- Java 17
- compileSdk 35 / targetSdk 35
- minSdk 28 (Android 9)
- Pinned upstream engine source is checked out by GitHub Actions into `engine-upstream/`; it is not vendored in this repository.
- Main workflow builds the Axey APK with the engine module.
- `engine-integration-probe.yml` verifies that VirtualCore classes and the ARM64 native library are packaged.

## Required release gates

1. Install and launch Axey on Android 9, 14, and 16.
2. Verify engine bootstrap without fatal errors.
3. Clone a harmless test app and launch it.
4. Force-stop/reopen Axey and verify the cloned app's data persists.
5. Clone the same app twice (where supported) and verify private data separation.
6. Confirm clearing/uninstalling a virtual app never changes the host installation.
7. Test permissions, notifications, storage picker, camera, microphone, WebView, and split APKs.
8. Document apps that cannot run because of integrity checks or unsupported platform APIs.

Axey does not attempt to bypass Play Integrity, app anti-tamper systems, or third-party security controls. Some apps may refuse to run in a virtual environment.

## Third-party engine license

The selected VirtualApp engine candidate is distributed under Apache License 2.0. A copy is kept in `third_party/virtualapp/LICENSE`. See `docs/ENGINE-INTEGRATION.md` for the pinned revision, integration details, and outstanding validation work.
