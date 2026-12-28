package com.ivetdev.store_mango

import android.app.Application
import com.ivetdev.store_mango.core.di.AppContainer

class StoreMangoApplication : Application() {

    val appContainer: AppContainer by lazy {
        AppContainer(applicationContext)
    }
}