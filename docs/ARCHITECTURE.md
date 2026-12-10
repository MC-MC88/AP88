# Architecture

| File | Role |
| --- | --- |
| `Store.kt` | Settings, locked and ignored apps, PIN hashing, waiting time after wrong guesses |
| `Guard.kt` | `Session` keeps which apps are unlocked. `Guard` decides when to show the lock |
| `AppLockAccessibilityService.kt` | Main detection engine, reports the app that came to the front |
| `LockService.kt` | Backup engine using Usage access, runs only when Accessibility is off |
| `LockActivity.kt` | The lock screen shown above a locked app |
| `MainActivity.kt` | The app itself, protected by the same PIN |
| `Biometrics.kt` | Fingerprint prompt |
| `Status.kt` | Permission checks for the setup checklist |
| `RestartReceiver.kt` | Restarts protection after a reboot or an update |
| `ui/` | Theme, components and screens built with Jetpack Compose |

## How a lock decision is made

1. The engine reports the package that came to the front.
2. `Guard` ignores keyboards, system windows and anything on the helper list.
3. `Session` marks every other unlocked app as left, then answers whether this app is still unlocked and within the delay.
4. If the app is locked and not unlocked, `LockActivity` opens above it.
5. A correct PIN or fingerprint marks the app as unlocked.
