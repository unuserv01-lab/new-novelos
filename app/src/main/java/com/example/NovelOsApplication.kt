package com.example

import android.app.Application
import com.example.data.local.NovelOsDatabase
import com.example.data.local.SettingsStore
import com.example.data.repository.NovelOsRepository

class NovelOsApplication : Application() {
    val database: NovelOsDatabase by lazy { NovelOsDatabase.getInstance(this) }
    val settingsStore: SettingsStore by lazy { SettingsStore(this) }
    val repository: NovelOsRepository by lazy {
        NovelOsRepository(database.novelOsDao(), this)
    }
}
