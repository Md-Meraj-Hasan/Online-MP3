# SoundCut MP3 Studio — Delivery & Quality Report

- **Package:** `com.soundcut.mp3studio`
- **Supported Android Versions:** API 24–34
- **Sections Generated:** HomeDashboard, AudioTrimmer, AudioMerger, SavedExports, StudioSettings

## Storage Strategy
Room SQLite local database with Android SAF support where applicable.

## Permissions & Rationale
- No special broad permissions required (uses SAF / app-private storage).

## Known Limitations (Honest Scope)
- Verify runtime permissions, storage behavior, and UI layout on a physical Android device.

## Automated Verification Note
- CI executes `gradle testDebugUnitTest assembleDebug --no-daemon --stacktrace`.
- Compiling an APK does NOT verify physical SD card permissions, codec rendering, or real-device performance. Test on an Android phone before production release.
