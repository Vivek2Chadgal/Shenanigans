package com.vivek.shenanigans

import android.app.Application
import com.vivek.shenanigans.notifications.NotificationHelper

class ShenanigansApp : Application() {
    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createNotificationChannel(this)
    }
}
