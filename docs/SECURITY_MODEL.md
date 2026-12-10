# Security model

AppLock88 is built to stop a person who picks up your unlocked phone from opening your private apps. It is not a defence against a determined attacker with tools.

## What it does well

- Asks for a PIN or fingerprint when a locked app comes to the front.
- Stores the PIN as a salted PBKDF2 hash. The PIN is never shown.
- Slows down guessing with waiting times after five wrong tries.
- Hides its own screens from screenshots and the recent apps list.
- Does not back up its data to the cloud.
- Can lock Settings and installers, so protection cannot be switched off casually.

## What it cannot do

- It cannot stop someone who can turn off Accessibility in Settings, unless Settings is locked too.
- It cannot stop someone who restarts the phone in safe mode, uses a computer with USB debugging, or has root.
- It cannot protect the content of notifications.
- A locked app may be visible for a fraction of a second before the lock appears, because Android only reports the app after it opens.
- A factory reset or clearing the app's data removes protection.

## Recommendations

1. Use a PIN that is not your phone's unlock code.
2. Lock **Settings** and the installer using the shortcut on the home screen.
3. Turn on **Prevent uninstall**.
4. Keep Android and AppLock88 up to date.
