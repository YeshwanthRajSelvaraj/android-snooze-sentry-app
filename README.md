# Snooze Sentry

Review screen activity and motion events from a consented monitoring session on a test device.

[Download debug APKs](https://github.com/YeshwanthRajSelvaraj/snooze-sentry-android-app/releases/tag/debug-1) &middot; [Build instructions](#build-and-install) &middot; [End-to-end verification](#end-to-end-verification)

## End-to-End Architecture

A foreground service runs a visible task with an ongoing notification. Sensor events indicate activity and cannot identify a person.

```mermaid
flowchart TD
    A["Compose dashboard"] -->|User Input / Trigger| B["IntrusionMonitorService and screen receiver"]
    B -->|Validation & Processing| C["IntrusionRepository and Room"]
    C -->|Persistence / System Output| D["Session timeline"]
    classDef input fill:#dbeafe,stroke:#2563eb,color:#172554
    classDef core fill:#f1f5f9,stroke:#475569,color:#0f172a
    classDef result fill:#ccfbf1,stroke:#0f766e,color:#134e4a
    class A input
    class B,C core
    class D result
```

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


## Build and install

Use JDK 21, Android Studio and an Android SDK. Install the SDK platform listed below, accept its licenses and set ANDROID_HOME. Gradle downloads dependencies on the first build. No API key is required for the default build.

| Module | Application ID | Minimum API | Compile API | Source |
|---|---|---|---|---|
| app | `com.yesh.snoozesentry` | 26 | 34 | [Kotlin](app/src/main/java) |

```sh
git clone https://github.com/YeshwanthRajSelvaraj/snooze-sentry-android-app.git
cd snooze-sentry-android-app
./gradlew assembleDebug testDebugUnitTest
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

On Windows use `gradlew.bat` instead of `./gradlew`. Connect one test device or boot an emulator before running adb. Locally generated debug keys can differ from the release key. Uninstalling a mismatched build removes its local data.

## End-to-End Verification

Use your own test device. Review permissions, start monitoring, lock and unlock, then stop and inspect the timeline. Camera and usage access are sensitive. Never collect bystander images.

### Verification Checklist

Record the Android API level, granted permissions, test inputs, expected result, and observed result. Repeat after restarting the activity to confirm state persistence. Distinguish a denied permission or unavailable sensor from a logic error. Gradle reports `NO-SOURCE` when a module has no unit tests.

Debug builds are provided for local testing and verification.
