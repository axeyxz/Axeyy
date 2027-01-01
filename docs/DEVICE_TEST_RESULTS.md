# Axey Doppelganger — device test log

## Test environment
- Device reported by tester: Redmi Note 13 Pro 5G
- Android: 16
- Architecture: ARM64
- Candidate: standalone Axey-branded build of the pinned ISEKHON/VirtualApp engine
- Test evidence: tester-provided screen recording (18 seconds)

## Observed result
- The engine launcher opens.
- WhatsApp Business is listed and can be launched from the virtual-app home.
- The launched WhatsApp Business screen displays **“You have been logged out”**.
- The original WhatsApp Business installation outside the virtual environment remains logged in, according to the tester.
- The engine settings screen is reachable.
- The recording does not show a crash, an Android system error dialog, or a successful login inside the virtual instance.

## What this does and does not prove
- It proves the engine can start and dispatch the virtual app launch on this device.
- It does not prove that app data is correctly isolated or persisted across process/device restarts.
- It does not establish why WhatsApp Business shows a logged-out state. A newly installed virtual instance normally has its own empty app data and does not inherit the original app's login session. A logout screen alone is not evidence of a virtualization defect.
- Do not clear data, uninstall, or modify the original WhatsApp Business installation as part of diagnosis.
- Do not enable Xposed or add compatibility/stealth hooks as a workaround for third-party account-security checks.

## Required next validation gates
1. Use a benign test app with a simple locally stored value (for example, a notes/test app) to verify that the virtual instance's data is separate from the host installation.
2. Set a test value in the virtual instance, force-stop the virtual app, relaunch it, and confirm the value remains.
3. Close and reopen the engine, then confirm the value remains.
4. If safe and practical, reboot the phone and repeat the persistence check.
5. Only after these pass, assess supported app compatibility, notifications, keyboard/IME, file picker, camera, WebView, and Google Play Services.
6. Capture Android/engine logs for any reproducible crash or data-loss issue before changing engine code.

## Product status
The current device-tested APK is a standalone upstream-engine candidate with Axey branding. It is not yet integrated into the separate Axey dashboard application. A successful engine build is not a production-ready release. Keep this candidate marked experimental until the validation gates above pass.
