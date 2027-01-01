# Axey Doppelganger

Axey is being built as an independent Android app-space manager. The first isolation backend is Android's official Managed Work Profile, not a fake duplicate shortcut and not a copied Blackbox/Island interface.

## Current milestone: native Work Profile

- App ID: `com.axey.doppelganger`
- Minimum Android version: Android 9 (API 28)
- Compile/target SDK: 35
- Axey asks Android's provisioning wizard to create a managed Work Profile.
- The profile is owned by Axey's Device Admin receiver after Android completes provisioning.
- App installation is routed into the managed profile using Android's `DevicePolicyManager.installExistingPackage`.
- An app installed in the managed profile has a separate Android user/profile data directory, login state, app preferences, and private storage from the personal-profile copy.
- The original app in the personal profile is not uninstalled or modified.

## Important: one Work Profile is not ten clones

Android normally allows one managed Work Profile per Android user. Within that one profile, the same package can only be installed once. Therefore, this native Work Profile backend currently provides **one isolated copy of each app**, not ten copies of WhatsApp.

The requested target is up to ten independent instances of the same app, each with separate private data, media, login/session, preferences, and lifecycle. That requires an additional multi-instance backend (for example, a separately isolated virtual-user/container layer) or OS-level user/profile support that an ordinary app cannot silently create. We must not fake this by creating ten launcher icons that all open the same package/data.

The engineering plan is:
1. Finish and validate the official Work Profile path as the stable first isolation space.
2. Integrate a multi-instance backend for additional copies, with a unique virtual user/data namespace per instance.
3. Verify with a harmless test app that writes different marker data in every instance; force-stop/restart and delete one instance without affecting the others.
4. Test WhatsApp only after the isolation tests pass. Some apps may reject virtualized environments; Axey will not bypass Play Integrity, app anti-tamper, or other security controls.

## Compatibility and release gates

A successful CI build only proves that the APK compiles. It does not prove that profile provisioning works on every device. Android 9, Android 14, and Android 16 must be tested on physical devices. Work Profile availability can also be restricted by the device manufacturer, existing profiles, or device policy.

Before a release is called ready:
- Create and remove a Work Profile successfully.
- Install and launch a harmless app in the Work Profile.
- Confirm the personal-profile copy and data remain untouched.
- Confirm profile app data persists after force-stop and reboot.
- For multi-instance release: create ten instances of one test app and verify ten independent data stores, logins, and media directories.
- Verify deleting/resetting one instance never changes the other nine or the original app.
- Test notifications, permissions, storage picker, camera, microphone, WebView, and split APKs.

## Build

GitHub Actions builds the debug APK with Java 17 and Gradle 8.9. The APK is not considered a release candidate until physical-device checks above pass.
