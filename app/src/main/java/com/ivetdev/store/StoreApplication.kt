package com.ivetdev.store

import android.app.Application
import com.ivetdev.store.core.di.AppContainer

class StoreApplication : Application() {

    val appContainer: AppContainer by lazy {
        AppContainer(applicationContext)
    }
}