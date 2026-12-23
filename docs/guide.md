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

