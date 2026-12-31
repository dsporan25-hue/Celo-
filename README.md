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

## GitHub Actions (Release APK & AAB CI)

This repository includes two workflows:

1. **`.github/workflows/android-build.yml`** — Uses **JDK 21**, runs unit tests (`poran-calc-unit-test-report`), stops safely if signing secrets are missing (no debug fallback), builds & verifies signed Release APK/AAB (`apksigner` + `jarsigner` + `aapt` offline/metadata checks), and uploads:
   - **`PORAN-CALC-LATEST-RELEASE-APK`** (`PORAN-CALC-v1.0.0-release.apk`)
   - **`PORAN-CALC-LATEST-RELEASE-AAB`** (`PORAN-CALC-v1.0.0-release.aab`)
2. **`.github/workflows/generate-release-keystore.yml`** — Manual workflow (`workflow_dispatch`) to securely generate a permanent RSA-2048 upload keystore (`alias: upload`), validate it, encrypt it via GitHub's repository public key, and store it directly in **`KEYSTORE_BASE64`** (never prints passwords or uploads raw `.jks` files).

### Required Release Signing Secrets

Add these **Repository Secrets** under **Settings → Secrets and variables → Actions**:
- `KEYSTORE_BASE64`: Base64-encoded contents of your permanent `.jks` release keystore (`keyAlias`: `upload`)
- `STORE_PASSWORD`: Keystore password
- `KEY_PASSWORD`: Key password

If any of these secrets are missing, the release build stops safely instead of uploading a debug-signed APK.

## Privacy Policy

- Source file: `docs/privacy-policy.html`
- Expected GitHub Pages URL (after enabling **Settings → Pages → `main` / `/docs`**): `https://dsporan25-hue.github.io/Celo-/privacy-policy.html`
