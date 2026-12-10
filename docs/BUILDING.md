# Building

## From your phone

Run the **Release** workflow. See [RELEASING.md](RELEASING.md).

## From a computer

Requires JDK 17, the Android SDK and Gradle 8.9.

```bash
gradle assembleDebug
```

The APK is at `app/build/outputs/apk/debug/app-debug.apk`. A debug build uses your local debug key, so it cannot update an official release.
