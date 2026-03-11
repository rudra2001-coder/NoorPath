package com.rudra.noorpath

import android.app.Application
import com.rudra.noorpath.data.seeder.DatabaseSeeder
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class NoorPathApp : Application() {
    override fun onCreate() {
        super.onCreate()
        DatabaseSeeder.seedIfEmpty(this)
    }
}
