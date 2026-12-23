package com.amrita.cys.snoozesentry.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.amrita.cys.snoozesentry.SnoozeSentryApp
import com.amrita.cys.snoozesentry.data.*
import com.amrita.cys.snoozesentry.service.IntrusionMonitorService
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {

    private val repository = SnoozeSentryApp.instance.repository

    val currentSession: StateFlow<MonitoringSession?> = repository.currentSession
    val currentEvents: StateFlow<List<IntrusionEvent>> = repository.currentEvents
    val currentAppUsage: StateFlow<List<AppUsageItem>> = repository.currentAppUsage
    val telemetry: StateFlow<SensorTelemetry> = repository.telemetry
    val sensitivity: StateFlow<Float> = repository.sensitivity
    val allSessions: StateFlow<List<MonitoringSession>> = repository.allSessions

    fun toggleArm(context: Context) {
        val session = currentSession.value
        if (session != null && session.status == SessionStatus.ARMED) {
            repository.disarmSession()
            IntrusionMonitorService.stop(context)
        } else {
            repository.armSession(isAutomatic = false)
            IntrusionMonitorService.start(context)
        }
    }

    fun onSensitivityChanged(value: Float) {
        repository.setSensitivity(value)
    }

    fun simulatePickup() {
        repository.simulatePickupTrigger()
    }

    fun simulateAppSnoop() {
        repository.simulateAppSnooping()
    }

    fun isUsagePermissionGranted(): Boolean {
        return repository.isUsagePermissionGranted()
    }

    fun openUsageSettings(context: Context) {
        repository.openUsageSettings(context)
    }

    fun generateIncidentReport(): String {
        val session = currentSession.value ?: MonitoringSession()
        return repository.generateForensicReport(session)
    }
}
