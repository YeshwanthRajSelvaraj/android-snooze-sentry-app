# Snooze Sentry

Review screen events, sensor telemetry and app usage during a monitoring session.

[Download debug builds](https://github.com/YeshwanthRajSelvaraj/snooze-sentry/releases/latest) · Minimum Android API 26

## Build from source

Use JDK 21 and Android Studio with the Android SDK. Set ANDROID_HOME or open the project in Android Studio to configure the SDK. Install the platform requested by Gradle. The first build downloads dependencies.

\`\`\`sh
git clone https://github.com/YeshwanthRajSelvaraj/snooze-sentry.git
cd snooze-sentry
./gradlew assembleDebug testDebugUnitTest
\`\`\`

On Windows use \`gradlew.bat\` in place of \`./gradlew\`. Unit test tasks may report NO-SOURCE in modules without tests.

## Install and check

Connect one test device or start an emulator. With platform-tools on PATH, run

\`\`\`sh
adb install -r app/build/outputs/apk/debug/app-debug.apk
\`\`\`

Use only your own test device with consent. Review camera and usage permissions before starting monitoring. Lock and unlock the device, stop monitoring and inspect the timeline.

## Project layout

- [app](app/src/main) contains the manifest, code and resources for \`com.amrita.cys.snoozesentry\`.

Release APKs are debug builds for testing. Local builds use your own debug key. Switching signatures may require uninstalling the previous build, which clears local data.
