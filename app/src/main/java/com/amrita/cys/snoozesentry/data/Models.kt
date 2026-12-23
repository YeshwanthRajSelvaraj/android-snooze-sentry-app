package com.amrita.cys.snoozesentry.data

/**
 * Data models for Problem Statement 9:
 * Unattended Phone Intrusion & Snooze Detector
 * Student: Tamizh Selvi L (Roll No: CH.SC.U4CYS23019)
 * Course: 24CYS284 - Android Application Development
 */

enum class SessionStatus {
    IDLE,
    ARMED,
    INTRUSION_DETECTED,
    RESOLVED_SAFE
}

enum class EventSeverity {
    INFO,
    LOW,
    MEDIUM,
    HIGH,
    CRITICAL
}

data class MonitoringSession(
    val id: Long = System.currentTimeMillis(),
    val startTime: Long = System.currentTimeMillis(),
    val endTime: Long = 0L,
    val status: SessionStatus = SessionStatus.IDLE,
    val motionEventsCount: Int = 0,
    val maxMotionG: Float = 0.0f,
    val snoozeDetected: Boolean = false,
    val appsOpenedCount: Int = 0
)

data class IntrusionEvent(
    val id: Long = System.currentTimeMillis(),
    val sessionId: Long,
    val timestamp: Long = System.currentTimeMillis(),
    val eventType: String,
    val details: String,
    val photoPath: String? = null,
    val severity: EventSeverity = EventSeverity.INFO
)

data class AppUsageItem(
    val packageName: String,
    val appName: String,
    val lastTimeUsed: Long,
    val foregroundTimeMs: Long,
    val isSuspicious: Boolean,
    val category: String,
    val formattedTime: String
)

data class SensorTelemetry(
    val x: Float = 0f,
    val y: Float = 0f,
    val z: Float = 9.81f,
    val magnitude: Float = 9.81f,
    val delta: Float = 0f,
    val isStill: Boolean = true
)
