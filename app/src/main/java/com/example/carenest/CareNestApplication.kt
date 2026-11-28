package com.example.carenest

import android.app.Application
import com.example.carenest.di.AppContainer

class CareNestApplication : Application() {

    /** App-wide dependencies (database, repositories). */
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
