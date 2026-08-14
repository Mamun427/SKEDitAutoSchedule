package com.example

import android.app.Application
import com.example.data.database.AppDatabase
import com.example.engine.notifications.NotificationHelper

class AutoScheduleApp : Application() {

    val database: AppDatabase by lazy {
        AppDatabase.getInstance(this)
    }

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.initChannels(this)
    }
}
