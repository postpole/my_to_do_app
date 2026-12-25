package com.dayline.postpole

import android.app.Application
import com.dayline.postpole.data.local.LocalJsonStorage
import com.dayline.postpole.data.local.SettingsDataStore
import com.dayline.postpole.data.repository.DaylineRepository
import com.dayline.postpole.notifications.ReminderScheduler
import java.io.File

class DaylineApplication : Application() {

    lateinit var reminderScheduler: ReminderScheduler
        private set

    lateinit var repository: DaylineRepository
        private set

    override fun onCreate() {
        super.onCreate()
        val storageDir = File(filesDir, "dayline_data")
        val jsonStorage = LocalJsonStorage(storageDir)
        val settingsDataStore = SettingsDataStore(this)
        reminderScheduler = ReminderScheduler(this)
        repository = DaylineRepository(
            storage = jsonStorage,
            settingsStorage = settingsDataStore,
            reminderScheduler = reminderScheduler
        )
    }
}
