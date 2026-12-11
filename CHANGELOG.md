# Changelog

## [2.0.2] - 2026-12-11

### Changed
- A cleaner README with illustrations.
- The website deploys with every release.

## [2.0.0] - 2026-12-10

### Added
- New interface built with Jetpack Compose.
- Smart sessions: an unlocked app stays unlocked while you use it, and keyboards, pop-ups and system dialogs are ignored.
- Helper windows screen to ignore any window that wrongly triggers the lock.
- Choose how long an app stays unlocked after you leave it, including Immediately.
- Lock again when the screen turns off.
- Waiting time after five wrong PINs, growing with each mistake.
- PIN confirmation, and the current PIN is required to change it.
- One tap to protect Settings and app installers.
- Setup checklist with live permission status.
- English and French.
- Signed release builds and a project website.

### Changed
- The PIN is stored as a salted hash and is never displayed. Old plain PINs are converted on first start.
- Accessibility no longer asks to read window content.
- PINs can now be 4 to 8 digits everywhere.
- Backups of app data are disabled.
- Only one detection engine runs at a time.

### Fixed
- Repeated PIN requests inside apps such as YouTube.
- The backup engine treating an app as open for ten seconds after leaving it.
- The recents and main screens showing the PIN.
