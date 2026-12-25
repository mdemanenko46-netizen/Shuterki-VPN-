# SHUTERKI VPN

Android VPN client starter project.

## Current status

- Kotlin + Jetpack Compose Android project scaffold
- Dark SHUTERKI VPN interface
- Selectable server-location UI
- Connection is intentionally disabled until a real VPN server is configured

## Next development steps

1. Set up a VPN server with a responsible adult or administrator.
2. Create a WireGuard peer configuration for each server.
3. Integrate the official WireGuard Android tunnel library.
4. Add Android VPN permission handling and real connection-state reporting.
5. Build and test the APK.

## Security

Never commit WireGuard private keys, server passwords, or other secrets to GitHub. Keep private configuration out of the repository.

## Build

Open the project in Android Studio and sync Gradle. The GitHub Actions workflow also checks whether the Android project builds.

- Package: `com.shuterki.vpn`
- Version: `0.1.0`
