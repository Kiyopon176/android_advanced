package com.example.practice_3_1

import android.app.Application
import com.example.practice_3_1.di.AppComponent
import com.example.practice_3_1.di.DaggerAppComponent

/**
 * Application class that builds the Dagger component on startup
 * and holds a reference to it for field injection in Activities.
 */
class App : Application() {

    lateinit var appComponent: AppComponent
        private set

    override fun onCreate() {
        super.onCreate()
        appComponent = DaggerAppComponent.builder()
            .application(this)
            .build()
    }
}
