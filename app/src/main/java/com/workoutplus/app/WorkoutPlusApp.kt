package com.workoutplus.app

import android.app.Application
import com.workoutplus.app.data.notifications.WorkoutNotifications
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class WorkoutPlusApp : Application() {
    override fun onCreate() {
        super.onCreate()
        WorkoutNotifications.ensureChannels(this)
    }
}
