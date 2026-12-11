<p align="center">
  <img src="assets/icon-512.png" width="112" alt="AppLock88 logo">
</p>

<h1 align="center">AppLock88</h1>

<p align="center">
  <b>Lock your apps. Keep your privacy.</b><br>
  A free app lock for Android with smart sessions, fingerprint and six themes.
</p>

<p align="center">
  <a href="https://github.com/MC-MC88/AP88/releases/latest/download/AppLock88.apk"><img alt="Download APK" src="https://img.shields.io/badge/Download-APK-5BC0BE?style=for-the-badge&logo=android&logoColor=0B132B"></a>
  <a href="https://mc-mc88.github.io/AP88/"><img alt="Website" src="https://img.shields.io/badge/Website-open-1C2541?style=for-the-badge"></a>
</p>

<p align="center">
  <a href="https://github.com/MC-MC88/AP88/releases/latest"><img alt="release" src="https://img.shields.io/github/v/release/MC-MC88/AP88?color=5BC0BE&label=release"></a>
  <img alt="Android 8.0+" src="https://img.shields.io/badge/Android-8.0%2B-0B132B?logo=android&logoColor=5BC0BE">
  <img alt="Kotlin Compose" src="https://img.shields.io/badge/Kotlin-Compose-0B132B?logo=kotlin&logoColor=5BC0BE">
  <img alt="No internet permission" src="https://img.shields.io/badge/internet-not%20used-5BC0BE">
</p>

<p align="center">
  <img src="assets/steps.png" width="100%" alt="Choose your apps, set your PIN, relax">
</p>

## Highlights

<table>
  <tr>
    <td width="33%" valign="top"><h3>🧠 Smart sessions</h3>Unlock an app once and use it freely. Keyboards, sign-in pop-ups and system dialogs never ask again.</td>
    <td width="33%" valign="top"><h3>⏱ Your delay</h3>Lock again immediately, or up to five minutes after you leave. The screen turning off locks everything.</td>
    <td width="33%" valign="top"><h3>🛡 Protect the protector</h3>One tap locks Settings and app installers. Device admin makes uninstalling harder.</td>
  </tr>
  <tr>
    <td valign="top"><h3>🔢 A real PIN</h3>Salted and hashed, never shown, with waiting times after wrong guesses.</td>
    <td valign="top"><h3>👆 Fingerprint</h3>Quick unlock with strong biometrics. The PIN is always the fallback.</td>
    <td valign="top"><h3>🔒 Private by design</h3>No internet permission. No ads, accounts or trackers. Nothing leaves your phone.</td>
  </tr>
</table>

<p align="center">
  <img src="assets/themes.png" width="100%" alt="Six themes">
</p>

## Install

1. Download [`AppLock88.apk`](https://github.com/MC-MC88/AP88/releases/latest/download/AppLock88.apk) and open it.
2. Open AppLock88, create a PIN, then enable **Accessibility**.
3. Choose your apps and tap **Start protection**.

<details>
<summary><b>The Accessibility switch is greyed out</b></summary>

On Android 13 or newer, apps installed from a file are restricted. Open **Settings, Apps, AppLock88**, tap the three dots and choose **Allow restricted settings**. Then enable Accessibility again.
</details>

<details>
<summary><b>A pop-up still asks for the PIN by mistake</b></summary>

Open **Settings, Helper windows** in AppLock88, use the app for a moment, come back and switch on the window that appeared. It will be ignored from then on.
</details>

## Be honest about limits

> AppLock88 stops people who pick up your phone. It is not a shield against someone with root or a computer. Lock **Settings** with one tap and turn on **Prevent uninstall** to close the easy doors. Read the [security model](docs/SECURITY_MODEL.md).

## Documentation

| | |
| --- | --- |
| 📘 [User guide](docs/USER_GUIDE.md) | Setup, daily use and troubleshooting |
| 🛡 [Security model](docs/SECURITY_MODEL.md) | What the app protects, and what it cannot |
| 🧩 [Architecture](docs/ARCHITECTURE.md) | How the code is organized |
| 🔏 [Privacy](docs/PRIVACY.md) | What data exists and where it stays |
| 🔧 [Building](docs/BUILDING.md) | Build it yourself |
| 🚀 [Releasing](docs/RELEASING.md) | Publish a new version from a phone |
| 📝 [Changelog](CHANGELOG.md) | What changed in each version |

Logo files are in [`branding`](branding). The icon, banner and previews are in [`assets`](assets).

<p align="center">
  <sub>© 2026 MC88 · See <a href="LICENSE">LICENSE</a></sub>
</p>
