package com.amrita.cys.snoozesentry.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.amrita.cys.snoozesentry.SnoozeSentryApp

class ScreenStateReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "ScreenStateReceiver"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val repo = SnoozeSentryApp.instance.repository

        when (intent.action) {
            Intent.ACTION_SCREEN_OFF -> {
                Log.d(TAG, "Screen Turned OFF -> Arming Unattended Intrusion Monitor")
                repo.armSession(isAutomatic = true)
                IntrusionMonitorService.start(context)
            }
            Intent.ACTION_USER_PRESENT -> {
                Log.d(TAG, "User Unlocked Device -> Phone Returned / Disarming Session")
                repo.disarmSession()
            }
            Intent.ACTION_SCREEN_ON -> {
                Log.d(TAG, "Screen Turned ON")
            }
        }
    }
}
