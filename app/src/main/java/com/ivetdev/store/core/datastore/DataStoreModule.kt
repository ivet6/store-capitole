package com.ivetdev.store.core.datastore

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore

/**
 * Provides the application's Preferences DataStore instance.
 */
val Context.dataStore by preferencesDataStore(
    name = "store_preferences"
)