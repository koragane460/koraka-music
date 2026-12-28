package com.example

import android.app.Application
import com.example.di.AppContainer

class KorakaApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        configureAppCheck(this, null)
        container = AppContainer(this)
    }
}
