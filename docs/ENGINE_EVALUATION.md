# Virtualization engine decision — January 2027

## Candidate under evaluation

Repository: https://github.com/ISEKHON/VirtualApp
License file in the repository: Apache-2.0.
Candidate architecture: in-process app virtualization with virtual package/process management, UID virtualization, Binder service proxies, and native file-path redirection.

## Why this is only a candidate

The upstream README calls the project highly unstable and not recommended for production. Its app module is configured for compileSdk 34, AGP 7.4.2, Gradle 7.5 and NDK 21.4.7075529. The documentation includes Android 15/16 issue notes, but the README's tested-device table specifically reports Android 14 on a Redmi device. Documentation claims are not a substitute for testing on Axey's target phone.

Known limitations documented upstream include:
- Hidden API exemptions can fail on Android 15–16 and may cause initialization crashes.
- Background activity launch restrictions can stop some launches.
- Certificate parsing fallback may present a fake signature, causing some apps (including apps with strict signature checks) to refuse to run.
- Cloned processes share the host app's SELinux context, so some system resources can be unavailable.
- Dynamic code loading and native library compatibility require device testing.
- Xposed is disabled on Android 14+ due to ART incompatibility; Axey does not need to enable it.

## VSPhone comparison

VSPhone's public VS Cloner guide says to grant root access to Termux in the cloud-device Toolbox and restart the cloud device. This is a cloud-device-specific setup and cannot be assumed to work on a normal non-root Android phone.

## Integration gates

Do not bundle the candidate into the production Axey APK until:
1. Its source builds reproducibly in CI.
2. A test APK installs and launches on the target ARM64 phone.
3. A benign test app can be installed, launched, and given separate app data in two virtual instances.
4. Core functions such as keyboard, camera, notifications, storage picker, WebView, and Play Services are evaluated.
5. License notices and third-party attributions are preserved.
6. Known compatibility failures are shown honestly in the UI.

Axey's goal is independent app data and multiple legitimate app sessions. It will not promise invisibility to third-party apps or bypass their integrity, anti-abuse, or account-security checks.
