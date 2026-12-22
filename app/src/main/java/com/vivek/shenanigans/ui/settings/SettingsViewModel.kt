package com.vivek.shenanigans.ui.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.vivek.shenanigans.data.prefs.UserPreferences
import com.vivek.shenanigans.notifications.NotificationScheduler
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class SettingsViewModel(app: Application) : AndroidViewModel(app) {
    private val prefs = UserPreferences(app)

    val notificationsEnabled = prefs.notificationsEnabled
    val notificationHour = prefs.notificationHour
    val notificationMinute = prefs.notificationMinute

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setNotificationsEnabled(enabled)
            if (enabled) {
                val hour = prefs.notificationHour.first()
                val minute = prefs.notificationMinute.first()
                NotificationScheduler.schedule(getApplication(), hour, minute)
            } else {
                NotificationScheduler.cancel(getApplication())
            }
        }
    }

    fun setNotificationTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            prefs.setNotificationTime(hour, minute)
            val enabled = prefs.notificationsEnabled.first()
            if (enabled) {
                NotificationScheduler.schedule(getApplication(), hour, minute)
            }
        }
    }
}
