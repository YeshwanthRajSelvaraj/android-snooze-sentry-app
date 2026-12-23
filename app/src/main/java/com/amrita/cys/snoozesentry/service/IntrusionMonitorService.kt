package com.amrita.cys.snoozesentry.service

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import com.amrita.cys.snoozesentry.R
import com.amrita.cys.snoozesentry.SnoozeSentryApp
import com.amrita.cys.snoozesentry.ui.MainActivity
import kotlin.math.abs
import kotlin.math.sqrt

class IntrusionMonitorService : Service(), SensorEventListener {

    companion object {
        private const val TAG = "IntrusionMonitorService"
        private const val NOTIFICATION_ID = 2026
        private const val ACTION_STOP = "com.amrita.cys.snoozesentry.STOP_SERVICE"

        fun start(context: Context) {
            val intent = Intent(context, IntrusionMonitorService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            val intent = Intent(context, IntrusionMonitorService::class.java)
            context.stopService(intent)
        }
    }

    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null
    private val screenReceiver = ScreenStateReceiver()
    private var lastTriggerTime = 0L

    override fun onCreate() {
        super.onCreate()
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        // Register dynamic receiver for screen lock/unlock
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_USER_PRESENT)
        }
        registerReceiver(screenReceiver, filter)

        // Register accelerometer listener
        accelerometer?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }

        startForeground(NOTIFICATION_ID, buildForegroundNotification("SnoozeSentry: Unattended Monitor Active"))
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            SnoozeSentryApp.instance.repository.disarmSession()
            stopSelf()
            return START_NOT_STICKY
        }
        return START_STICKY
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null || event.sensor.type != Sensor.TYPE_ACCELEROMETER) return

        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]

        val magnitude = sqrt((x * x + y * y + z * z).toDouble()).toFloat()
        val delta = abs(magnitude - SensorManager.GRAVITY_EARTH)

        val repo = SnoozeSentryApp.instance.repository
        val isStill = delta < 0.4f

        repo.updateTelemetry(x, y, z, magnitude, delta, isStill)

        val threshold = repo.sensitivity.value
        val now = System.currentTimeMillis()

        if (delta > threshold && (now - lastTriggerTime > 2000L)) {
            lastTriggerTime = now
            Log.d(TAG, "Movement threshold exceeded: delta=$delta, threshold=$threshold")
            repo.onPickupDetected(delta, x, y, z)
            updateNotification("🚨 INTRUSION DETECTED! Physical movement spike: ${"%.2f".format(delta)} m/s²")
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    private fun buildForegroundNotification(content: String): Notification {
        val tapIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            tapIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val stopIntent = Intent(this, IntrusionMonitorService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPendingIntent = PendingIntent.getService(
            this,
            1,
            stopIntent,
            PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, SnoozeSentryApp.CHANNEL_ID)
            .setContentTitle("SnoozeSentry // Unattended Intrusion Monitor")
            .setContentText(content)
            .setSmallIcon(R.drawable.amrita_logo)
            .setContentIntent(pendingIntent)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Disarm & Stop", stopPendingIntent)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun updateNotification(content: String) {
        val notification = buildForegroundNotification(content)
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
        manager.notify(NOTIFICATION_ID, notification)
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            sensorManager.unregisterListener(this)
            unregisterReceiver(screenReceiver)
        } catch (e: Exception) {
            Log.e(TAG, "Error unregistering listeners: ${e.message}")
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
