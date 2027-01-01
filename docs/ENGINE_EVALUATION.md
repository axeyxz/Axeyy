# Virtualization engine decision — January 2027

## Candidate under evaluation

Repository: https://github.com/ISEKHON/VirtualApp  
Pinned source commit: `b3c634ad7941765df3da84a207aca94b7861afae`  
License: Apache-2.0.  
Architecture: in-process app virtualization with virtual package/process management, UID virtualization, Binder service proxies, and native file-path redirection.

## Current upstream compatibility evidence

The pinned upstream revision contains a January 2027 compatibility update describing Android 11–16 fixes, including Android 16 transaction handling, hidden-API fallback strategies, Android 11+ storage fallback, Android 13+ receiver flags, and foreground-service permission updates. Its commit message reports a successful EditText/IME test on an API 35 emulator. The README's physical-device test table still identifies a Redmi device running Android 14. These are upstream claims, not proof that Axey works on the user's Android 16 phone.

The project itself explicitly describes the engine as highly unstable and not recommended for production. It uses compileSdk 34, AGP 7.4.2, Gradle 7.5, and NDK 21.4.7075529. Building the upstream APK is only the first gate.

Known limitations documented upstream include:
- Some apps may fail strict signature or certificate checks because fallback parsing can expose a fake signature.
- Cloned processes share the host app's SELinux context, so some system resources may be unavailable.
- Background activity launch restrictions, dynamic code loading, native libraries, and device-vendor behavior require real-device testing.
- Xposed is disabled on Android 14+ due to ART incompatibility; Axey does not need to enable it.

## VSPhone comparison

VSPhone's public VS Cloner guide says to grant root access to Termux in the cloud-device Toolbox and restart the cloud device. This is a cloud-device-specific setup and cannot be assumed to work on a normal non-root Android phone.

## Integration gates

Do not bundle the candidate into the production Axey APK until:
1. Its source builds reproducibly in CI from the pinned commit.
2. A test APK installs and launches on the target ARM64 phone.
3. A benign test app can be installed, launched, and given separate app data in two virtual instances.
4. Core functions such as keyboard, camera, notifications, storage picker, WebView, and Play Services are evaluated.
5. License notices and third-party attributions are preserved.
6. Known compatibility failures are shown honestly in the UI.

Axey's goal is independent app data and multiple legitimate app sessions. It will not promise invisibility to third-party apps or bypass their integrity, anti-abuse, or account-security checks.


## Axey three-clone target

The product target is three independent virtual instances of WhatsApp Business in addition to the untouched original installation. The pinned VirtualApp source remains an experimental candidate only. Do not label the three-clone feature supported until three instances pass independent-data persistence, restart, and per-instance deletion tests on the target device.
