# NeonPulse

Interactive multi-touch neon particle, ripple, fireworks, and aurora visualizer built with Kotlin and Android SDK 36 (AGP 9.5.3 / Gradle 9.9.4) directly in Termux.

- **Package:** `com.vivekdomadiya.neonpulse`
- **Version:** `1.0.0` (`versionCode = 1`)
- **Min / Target SDK:** `26` / `36`

## Modes
- **Ripples** — expanding concentric neon rings with radial sparks
- **Fireworks** — explosive colorful bursts with gravity & bounce
- **Aurora** — drifting luminous orbs following touch trails

## Build
```bash
gradle assembleDebug --no-daemon
```
Output APK: `app/build/outputs/apk/debug/NeonPulse-1.0.0.apk`

## Install via ADB
```bash
adb install -r app/build/outputs/apk/debug/NeonPulse-1.0.0.apk
```

## Signing & Auto Release
- Local builds automatically load `~/.android-keys/neonpulse/neonpulse.env` when `KEYSTORE_FILE` is not set (falling back to debug signing if absent).
- Release signing in GitHub Actions uses repository secrets: `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, and `KEY_PASSWORD`.
- Build a signed release APK locally:
  ```bash
  ./gradlew assembleRelease --no-daemon
  ```
- Pushing a `v*` tag (or running the **Build & Release Android APK** workflow manually with `create_release` enabled) automatically builds the signed APK, generates a SHA-256 checksum, and publishes a GitHub Release.
