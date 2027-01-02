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
./gradlew assembleDebug --no-daemon
```
Output APK: `app/build/outputs/apk/debug/NeonPulse-1.0.0.apk`

## Install via ADB
```bash
adb install -r app/build/outputs/apk/debug/NeonPulse-1.0.0.apk
```
