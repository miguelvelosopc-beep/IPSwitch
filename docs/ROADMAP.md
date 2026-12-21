# Roadmap

## Milestone 0 — prototype
- [x] Android project scaffold
- [x] WireGuard profile import
- [x] Android VPN permission flow
- [x] Connect/disconnect controls
- [x] GitHub Actions debug build workflow

## Milestone 1 — validation
- [ ] Confirm CI build succeeds
- [ ] Test install and launch on Android 12
- [ ] Validate tunnel start/stop and reconnect
- [ ] Verify IPv4, IPv6 and DNS behavior
- [ ] Improve user-facing error reporting

## Milestone 2 — product hardening
- [ ] Add persistent profile storage with Android Keystore-backed protection where appropriate
- [ ] Add connection diagnostics without collecting browsing data
- [ ] Add automated unit and instrumentation tests
- [ ] Review foreground-service lifecycle and current Android target requirements

A working VPN server and a valid WireGuard profile are required for real connectivity. This app does not provide VPN infrastructure.
