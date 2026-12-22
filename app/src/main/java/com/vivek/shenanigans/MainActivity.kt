package com.vivek.shenanigans

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.vivek.shenanigans.data.prefs.UserPreferences
import com.vivek.shenanigans.notifications.NotificationScheduler
import com.vivek.shenanigans.ui.navigation.AppNavigation
import com.vivek.shenanigans.ui.theme.ShenanigansTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Schedule notification on first launch if not already scheduled.
        CoroutineScope(Dispatchers.IO).launch {
            val prefs = UserPreferences(applicationContext)
            if (prefs.notificationsEnabled.first()) {
                val hour = prefs.notificationHour.first()
                val minute = prefs.notificationMinute.first()
                NotificationScheduler.schedule(applicationContext, hour, minute)
            }
        }

        setContent {
            ShenanigansTheme {
                AppNavigation()
            }
        }
    }
}
