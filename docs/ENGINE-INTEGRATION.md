# Axey Doppelganger — Engine Integration

## Selected candidate

- Upstream: https://github.com/ISEKHON/VirtualApp
- Pinned revision: `b3c634ad7941765df3da84a207aca94b7861afae`
- Upstream license: Apache-2.0
- Engine module: `lib/` (Java virtualization core plus native `libva++.so`)
- Upstream host application package: `io.va.exposed64`
- Axey host package remains: `com.axey.doppelganger`

The upstream repository README explicitly describes this fork as unstable and not recommended for production. Its README advertises Android 5–14; its issue notes describe some Android 15/16 workarounds, but those are not proof of reliable Android 16 operation. Axey must not claim Android 16 support until tested on a physical Android 16 device.

## What the first integration probe does

The `engine-integration-probe.yml` workflow checks out the pinned upstream source into `engine-upstream/`, maps its `lib` module into Axey as `:engine`, and packages the engine Java classes and ARM64 native library into Axey's debug APK. The source checkout is deliberately not committed as a vendored copy.

`AxeyApplication` now contains the initial VirtualCore bootstrap. Startup errors are logged and must be treated as a failed engine initialization; a successful APK build alone does not prove the engine started.

## Not yet complete

- Verify the application bootstrap and server process on a physical device.
- Install a harmless test APK into the virtual space, launch it, and confirm its private data persists after force-stop/relaunch.
- Verify two virtual instances have separate private data.
- Test permissions, storage picker, notifications, camera, microphone, WebView, and split APK installation.
- Test Android 9–16; Android 16 on the primary Redmi device is a required gate.
- Verify crash recovery and that uninstalling/clearing a virtual app never touches the host installation.
- Only after these gates should the Axey UI's Clone button call the engine.

## Safety and compatibility

Axey does not attempt to bypass Play Integrity, app anti-tamper checks, or third-party security controls. Some apps may refuse to run in a virtual environment. The engine's upstream known-issues document records limitations around GMS/FCM, scoped storage, hidden API access, and Android 14+ Xposed support.
