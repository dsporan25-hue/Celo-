# PORAN CALC — V1 Offline

**Developer:** Poran Studio  
**Package Name:** `com.poranstudio.porancalc`  
**Version:** `1.0.0` (versionCode `1`)

A fast, lightweight, 100% offline **Standard & Scientific Android Calculator** built with **Kotlin**, **Jetpack Compose**, **Material 3**, and **Room**.

## Features

- **Standard Calculator**
  - Addition (`+`), Subtraction (`−`), Multiplication (`×`), Division (`÷`), Percentage (`%`)
  - Decimal numbers, parentheses `( )`, full BODMAS/PEMDAS precedence
  - Clear (`AC`), Delete (`DEL`), Plus/Minus (`+/−`), Equals (`=`)
- **Scientific Calculator**
  - `sin`, `cos`, `tan` and inverse `sin⁻¹`, `cos⁻¹`, `tan⁻¹`
  - `√`, `∛`, `x²`, `x³`, `xʸ`, `1/x`
  - `log`, `ln`, `π`, `e`, Factorial (`!`), Absolute value (`|x|`)
  - `DEG` / `RAD` modes and Scientific Notation toggle (`SCI`)
- **Interface & Themes**
  - Animated splash screen and adaptive launcher icon using the official PORAN CALC logo
  - Dark Navy Neon theme (default) and crisp Light theme
  - Smooth Standard/Scientific mode switching, Copy & History controls, Haptics
  - Adaptive layout for phones, foldables, and tablets
- **100% Offline Persistent History**
  - Powered by local SQLite via **Room** — survives closing and reopening the app
  - Reuse expression or result with one tap, delete individual items, or clear all
  - Zero login, zero Firebase, zero internet required

## Local Build Instructions

Requires **JDK 21** (required for Robolectric SDK 36 unit tests).

```bash
# Run unit tests
./gradlew :app:testDebugUnitTest

# Build Debug APK
./gradlew :app:assembleDebug

# Build Release APK & AAB (requires signing environment variables)
KEYSTORE_PATH=/path/to/my-upload-key.jks \
STORE_PASSWORD=your_store_password \
KEY_PASSWORD=your_key_password \
./gradlew :app:assembleRelease :app:bundleRelease
```

> Note: `debug.keystore` is gitignored. On CI (or a fresh clone without `debug.keystore`), decode `debug.keystore.base64` into `debug.keystore` or generate one with `keytool` before running `assembleDebug` (`.github/workflows/android-build.yml` does this automatically).

## GitHub Actions (APK & AAB CI)

This repository includes `.github/workflows/android-build.yml`, which uses **JDK 21**, automatically provisions `debug.keystore`, accepts Android SDK licenses, runs unit tests, builds APK & AAB artifacts, and uploads them for download.

### Optional Release Signing Secrets
To produce signed release APK & AAB files in GitHub Actions, add these **Repository Secrets**:
- `KEYSTORE_BASE64`: Base64-encoded contents of your release `.jks` keystore (`keyAlias`: `upload`)
- `STORE_PASSWORD`: Keystore password
- `KEY_PASSWORD`: Key password

If those secrets are not configured, the workflow still builds and uploads the debug APK and debug AAB artifacts safely.
