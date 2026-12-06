package com.vyxorix.clyro

import android.app.Application

/**
 * Application entry point initializing CLYRO's local container.
 */
class ClyroApplication : Application() {

    lateinit var appContainer: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        appContainer = DefaultAppContainer(this)
    }

    internal fun setAppContainerForTest(container: AppContainer) {
        appContainer = container
    }
}
