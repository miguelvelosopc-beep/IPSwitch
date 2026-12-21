# Technical notes

## Current architecture
- Native Android app written in Kotlin.
- WireGuard's maintained Android tunnel library provides the VPN backend and its own declared `VpnService`.
- The app imports a WireGuard profile from the Android document picker and passes the parsed configuration to `GoBackend`.
- Tunnel start/stop work runs on a single background executor so DNS retries and tunnel setup do not block the UI thread.

## Security decisions
- The library-owned VPN service declaration is used instead of redeclaring the service in the app manifest. This avoids manifest-merger conflicts and preserves the library's non-exported service setting.
- Android's system VPN consent flow is required before connecting.
- Profile files are excluded from Git by `.gitignore`; never commit a real profile because it contains private key material.
- No remote server list, analytics, or traffic inspection is implemented.

## Known limitations
- The imported profile currently exists only in Activity memory; it must be imported again after the process is recreated.
- There is no server provisioning or account system.
- The UI reports tunnel state but does not yet verify the external IP, DNS leak behavior, or IPv6 routing.
- A successful Gradle build does not replace device testing.

## Release gate
Do not call this production-ready until CI passes, a debug APK is installed on a physical Android device, connect/disconnect and process recreation are tested, and IPv4/IPv6/DNS behavior is verified with a server the tester is authorized to use.
