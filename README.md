# Snooze Sentry

Review screen activity and motion events from a consented monitoring session on a test device.

[Download debug APKs](https://github.com/YeshwanthRajSelvaraj/android-snooze-sentry-app/releases/tag/debug-1) &middot; [Architecture](#end-to-end-architecture) &middot; [Tech stack](#tech-stack) &middot; [Build and install](#build-and-install)

## End-to-End Architecture

A foreground service runs a visible task with an ongoing notification. Sensor events indicate activity and cannot identify a person.

```mermaid
flowchart LR
    subgraph UI["Jetpack Compose UI"]
        Dash["Monitor & Sensitivity Controls"]
        Rep["Timeline & Forensic Report"]
    end
    subgraph Svc["Background Monitoring"]
        FGS["IntrusionMonitorService"]
        SSR["ScreenStateReceiver"]
        SM["Accelerometer Spike Detector"]
    end
    subgraph Data["Forensic Store"]
        Repo["IntrusionRepository"]
        DB["Room / SQLite Database"]
    end
    Dash --> FGS --> SSR --> Repo
    FGS --> SM --> Repo --> DB --> Rep
```

## Tech Stack

| Layer | Technology |
|---|---|
| **Language** | Kotlin |
| **UI Framework** | Jetpack Compose + Material 3 |
| **Core APIs & Libraries** | Foreground Service, SensorManager, BroadcastReceiver, Room / SQLite, Camera2 |
| **Build System** | Gradle Kotlin DSL + JDK 21 |

## Annotated UI Walkthrough

Each numbered red circle highlights the interactive component and its role in the end-to-end flow.
| Annotated Screen | Result State |
|---|---|
| ![IntrusionSnoozeDetector annotated](docs/IntrusionSnoozeDetector-annotated.png) | Verified on Android 14 emulator |

| Step | Component | Behavior |
|---|---|---|
| **1** | 3-Axis Motion Telemetry | Monitors accelerometer X/Y/Z axes and computes physical motion delta. |
| **2** | Sensitivity Presets | Configures pickup motion threshold (High, Normal, Low) in m/s². |
| **3** | Arm / Simulate | Starts foreground monitoring service or simulates a device pickup event. |
| **4** | Forensic Navigation | Switches between Motion Monitor, App Usage, and Audit Report views. |


## Build and Install

Use **JDK 21**, Android Studio, and an Android SDK with the target platform installed. Gradle downloads dependencies automatically on the first build, and no API key is required for the default build.

| Module | Application ID | Minimum API | Compile API | Source |
|---|---|---|---|---|
| `app` | `com.yesh.snoozesentry` | 26 | 34 | [Kotlin](app/src/main/java) |

```sh
git clone https://github.com/YeshwanthRajSelvaraj/android-snooze-sentry-app.git
cd android-snooze-sentry-app
./gradlew assembleDebug testDebugUnitTest
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

On Windows, use `gradlew.bat` instead of `./gradlew`. Connect a physical device or boot an emulator before running `adb`.

## End-to-End Verification

Use your own test device. Review permissions, start monitoring, lock and unlock, then stop and inspect the timeline. Camera and usage access are sensitive. Never collect bystander images.

### Verification Checklist

- Record the Android API level, granted runtime permissions, test inputs, expected outcome, and observed behavior.
- Restart the activity or process to confirm state persistence where applicable.
- Distinguish denied permissions or unavailable emulator sensors from application logic errors.

Debug builds are provided for local testing and verification.

---

If you find this project useful, please consider giving it a ⭐ star!
