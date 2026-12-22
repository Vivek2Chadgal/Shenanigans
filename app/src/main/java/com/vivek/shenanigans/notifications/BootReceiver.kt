package com.vivek.shenanigans.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.vivek.shenanigans.data.prefs.UserPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

// Re-schedules the daily reminder after a device reboot.
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val prefs = UserPreferences(context)
        CoroutineScope(Dispatchers.IO).launch {
            val enabled = prefs.notificationsEnabled.first()
            if (enabled) {
                val hour = prefs.notificationHour.first()
                val minute = prefs.notificationMinute.first()
                NotificationScheduler.schedule(context, hour, minute)
            }
        }
    }
}
