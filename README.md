# ALMAS Install

A small native Android installer flow for QazTer.

## What it does

- Shows a short Kazakh onboarding flow. The second screen recreates the Play Market profile-bar illustration from the supplied reference.
- Uses the repository's `логатип.jpg` image as the native Android launcher icon.
- Keeps Google Play Protect enabled. The app never asks the user to turn off malware scanning.
- Downloads the latest QazTer APK directly inside the app from the official `almasoffikal-prog/qazter` GitHub release.
- Accepts only package `kz.qazter`; Android's package installer enforces the installed app's signing-certificate compatibility before it can update an existing installation.
- Requires a SHA-256 digest from GitHub release metadata and verifies the APK before staging it.
- Uses Android's `PackageInstaller` API for installation. Android may display its own confirmation screen; a regular app cannot silently bypass that system security step.
- Requests only the per-app “Allow from this source” setting when the user chooses to install. It does not request broad storage access.

## Build

Open this project in Android Studio (JDK 17, Android SDK 35), or run:

```bash
gradle :app:assembleDebug
```

The GitHub Actions workflow builds a debug APK and uploads it as an artifact.

## Platform behavior

The APK download happens in this app, not in an external browser or Download Manager. The final approval is intentionally handed to Android's system installer. This is required by Android's package-install security model for ordinary apps.
