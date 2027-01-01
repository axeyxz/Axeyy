# Engine evaluation

## Why the engine is not bundled in prototype 0.1.0
VSPhone's public instructions for VS Cloner require root permission for Termux in its cloud device, followed by a device restart. A regular Android app cannot assume that it has this level of system access.

VirtualApp_16 is a possible research candidate, not a production-ready dependency. Its public README warns that it is unstable and documents tested compatibility through Android 14. It must not be advertised as Android 16 compatible without independent tests.

## Candidate
- Repository: https://github.com/f0restw0w/VirtualApp_16
- License stated in its README: Apache-2.0
- Reported capabilities: virtual package management, process/UID virtualization and file redirection.
- Public status: unstable / active development; reported test device is a Redmi running Android 14.

## Next milestone
Pin and audit the upstream source, reproduce its build in CI, then integrate behind a dedicated adapter. Do not implement stealth or bypasses for app security checks. Expose compatibility warnings instead.
