package com.amrita.cys.snoozesentry

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.amrita.cys.snoozesentry.data.IntrusionRepository

class SnoozeSentryApp : Application() {

    companion object {
        const val CHANNEL_ID = "snooze_sentry_monitor"
        const val CHANNEL_ALERT_ID = "snooze_sentry_alerts"
        lateinit var instance: SnoozeSentryApp
            private set
    }

    lateinit var repository: IntrusionRepository
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this
        repository = IntrusionRepository(this)
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val monitorChannel = NotificationChannel(
                CHANNEL_ID,
                "Intrusion Monitor Background Service",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shows persistent status while monitoring unattended phone physical motion"
            }

            val alertChannel = NotificationChannel(
                CHANNEL_ALERT_ID,
                "Intrusion Detection Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alerts the owner when unauthorized movement or phone pickup is detected"
                enableVibration(true)
            }

            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(monitorChannel)
            manager.createNotificationChannel(alertChannel)
        }
    }
}
