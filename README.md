# NotiKavacha

Android application that registers itself as an `http`/`https` link handler, checks the clicked URL with a simple rule, and either opens it directly or shows a warning dialog before allowing the user to continue.

## What This App Currently Does

1. User opens a web link from any app.
2. Android can route the link to `LinkHandlerActivity` (if this app is selected as handler).
3. `LinkHandlerActivity` reads the URL and runs `isSafeUrl(url)`.
4. If safe, it launches Chrome with the link.
5. If unsafe, it opens `UnsafeLinkDialogActivity` with a warning UI.
6. In warning UI:
   - `Stay Safe` closes dialog.
   - `Proceed` tries Chrome first; if Chrome is unavailable, falls back to default browser.

## Current Safety Rule (Important)

The safety check is placeholder logic:

- In active source set (`app/src/main`), URL is treated unsafe only when it contains `"facebook"`.
- There is no domain reputation API, no phishing model, no allowlist/denylist backend, and no URL normalization/homograph detection.

So this project is currently a **link-routing proof of concept**, not a production-grade threat detector.

## Tech Stack

- Kotlin (JVM target 11)
- Android Gradle Plugin `8.9.0`
- Gradle Wrapper `8.11.1`
- compileSdk / targetSdk `35`
- minSdk `24`
- AndroidX + Material Components
- JUnit4 + AndroidX instrumented test libs

## Project Layout

```text
.
├── app/
│   ├── build.gradle.kts
│   ├── src/
│   │   ├── main/                       # active Android source set
│   │   │   ├── AndroidManifest.xml
│   │   │   ├── java/com/example/ekavacha/
│   │   │   │   ├── MainActivity.kt
│   │   │   │   ├── LinkHandlerActivity.kt
│   │   │   │   └── UnsafeLinkDialogActivity.kt
│   │   │   └── res/                    # dialog layout, themes, icons, values
│   │   ├── test/                       # sample local unit test
│   │   └── androidTest/                # sample instrumented test
│   └── release/
│       ├── app-release.apk             # checked-in release artifact
│       └── output-metadata.json
├── gradle/
│   ├── libs.versions.toml
│   └── wrapper/gradle-wrapper.properties
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
└── README.md
```

## Duplicate Legacy Source Folder

Repository also contains `app/src/src/main/...` with package `com.example.safelink`.

- This is **not** the default Android source set and is not referenced by Gradle config.
- It looks like an older copy of the app with slightly different placeholder rules and layout.
- Active app code used by build is under `app/src/main/...`.

## Manifest and Intent Behavior

`app/src/main/AndroidManifest.xml` declares:

- `MainActivity` as launcher activity.
- `LinkHandlerActivity` with `VIEW` + `BROWSABLE` intent filter for `http` and `https`.
- `UnsafeLinkDialogActivity` as a dialog-themed screen.

This allows the app to appear in Android's "open with" flow for web links.

## Build and Run

### Prerequisites

- JDK 11+
- Android SDK / Build-Tools compatible with API 35
- Android Studio (recommended) or command-line Gradle

### Commands

```bash
# Debug APK
./gradlew assembleDebug

# Release APK
./gradlew assembleRelease

# Unit tests
./gradlew test

# Instrumented tests (device/emulator required)
./gradlew connectedAndroidTest
```

## Manual QA Flow

1. Install app on device/emulator.
2. Set app as default link handler for web links (when prompted by Android).
3. Open a normal URL and confirm direct open behavior.
4. Open URL containing `facebook` and confirm warning dialog appears.
5. Test both dialog buttons (`Stay Safe`, `Proceed`).
6. Optionally test on device without Chrome to verify fallback path from warning dialog.

## Known Limitations and Risks

- URL check is simplistic and easy to bypass.
- Safe-path open (`openInChrome`) does not catch `ActivityNotFoundException`; if Chrome is missing, safe links may fail.
- Most tests are template tests and do not validate link-classification logic.
- Some resources/themes look scaffold-generated and are partially unused.
- Release binaries are committed to git (`app/release/*`), which may not fit all workflows.

## Immediate Improvement Ideas

1. Replace `isSafeUrl` with structured URL parsing + allowlist/denylist + threat intel source.
2. Add fallback when Chrome is unavailable in safe path.
3. Add unit tests for URL classification and intent routing decisions.
4. Remove or archive `app/src/src/main` to avoid confusion.
5. Move hardcoded UI strings into `strings.xml`.
