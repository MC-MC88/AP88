<p align="center">
  <img src="assets/banner.png" alt="AppLock88" width="100%">
</p>

<p align="center">
  <a href="https://github.com/MC-MC88/AP88/releases/latest"><img alt="release" src="https://img.shields.io/github/v/release/MC-MC88/AP88?color=5BC0BE&label=release"></a>
  <img alt="Android" src="https://img.shields.io/badge/Android-8.0%2B-0B132B?logo=android&logoColor=5BC0BE">
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-Compose-0B132B?logo=kotlin&logoColor=5BC0BE">
  <img alt="No internet" src="https://img.shields.io/badge/internet-not%20used-5BC0BE">
</p>

# AppLock88

A free app lock for Android. Choose the apps you want to protect, set a PIN, and AppLock88 asks for it whenever one of those apps opens.

**Website:** https://mc-mc88.github.io/AP88/

## Why it is different

- **Smart sessions.** An app you unlocked stays unlocked while you use it. Pop-ups, keyboards and system dialogs no longer ask for the PIN again.
- **A real PIN protection.** The PIN is salted and hashed, never shown, and wrong guesses trigger growing waiting times.
- **Protect the protector.** One tap locks Settings and app installers, and Device admin makes uninstalling harder.
- **Fingerprint** with strong biometrics, plus an automatic lock when the screen turns off.
- **Six themes**, English and French.
- **No internet permission.** No ads, no accounts, no trackers.

## Install

1. Download `AppLock88.apk` from the [latest release](https://github.com/MC-MC88/AP88/releases/latest) and open it.
2. Open AppLock88, create a PIN, then enable **Accessibility**.
3. On Android 13 or newer, if the switch is greyed out, open the app's **App info**, tap the three dots and choose **Allow restricted settings**.
4. Choose your apps and tap **Start protection**.

More detail is in the [user guide](docs/USER_GUIDE.md).

## Documentation

| Document | What it covers |
| --- | --- |
| [User guide](docs/USER_GUIDE.md) | Setup, daily use and troubleshooting |
| [Security model](docs/SECURITY_MODEL.md) | What the app protects, and what it cannot |
| [Architecture](docs/ARCHITECTURE.md) | How the code is organized |
| [Privacy](docs/PRIVACY.md) | What data exists and where it stays |
| [Building](docs/BUILDING.md) | Build it yourself |
| [Releasing](docs/RELEASING.md) | Publish a new version from a phone |
| [Changelog](CHANGELOG.md) | What changed in each version |

## Branding

Logo files are in [`branding`](branding). The app icon, banner and previews are in [`assets`](assets).

## License

See [LICENSE](LICENSE). © 2026 MC88.
