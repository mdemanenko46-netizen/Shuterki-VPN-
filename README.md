# SHUTERKI VPN

Android VPN client built with Kotlin, Jetpack Compose and the WireGuard tunnel library.

## Current status

- SHUTERKI VPN Android interface
- Real WireGuard tunnel integration
- Android VPN permission prompt
- Connect and disconnect controls
- WireGuard configuration is entered in the app and kept in memory only
- A working WireGuard server is still required; the app does not provide VPN servers by itself

## Getting started

1. Build and install the Android app.
2. Obtain a WireGuard client configuration from a VPN server you are authorized to use.
3. Open SHUTERKI VPN and paste the complete configuration into the configuration field.
4. Tap Connect and approve Android's VPN permission prompt.
5. Tap Disconnect to stop the tunnel.

## Security

- Never commit WireGuard configuration files, private keys, server passwords, or tokens to GitHub.
- Do not share a configuration containing a `PrivateKey` or a peer's `PresharedKey`.
- The app currently keeps the pasted configuration in memory for the current app session; avoid screenshots or sharing the screen while it is visible.
- Use only VPN servers you own or have permission to use.

## Build

Open the project in Android Studio and sync Gradle, or use the GitHub Actions Android build workflow.

- Package: `com.shuterki.vpn`
- Version: `0.2.0`
